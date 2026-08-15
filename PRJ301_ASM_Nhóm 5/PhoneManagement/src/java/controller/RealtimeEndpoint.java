package controller;

import dao.ChatDAO;
import dao.NotificationDAO;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.CloseReason;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import model.Account;
import org.json.JSONArray;
import org.json.JSONObject;

@ServerEndpoint(value = "/ws/realtime", configurator = RealtimeEndpointConfigurator.class)
public class RealtimeEndpoint {

    public static final int SUPPORT_IDLE_CLOSE_MINUTES = 5;

    private static final ChatDAO CHAT_DAO = new ChatDAO();
    private static final NotificationDAO NOTIFICATION_DAO = new NotificationDAO();
    private static final Map<Integer, Set<Session>> ACCOUNT_SESSIONS = new ConcurrentHashMap<>();
    private static final Map<Session, Account> SESSION_ACCOUNTS = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) throws IOException {
        HttpSession httpSession = (HttpSession) config.getUserProperties().get(HttpSession.class.getName());
        Account account = httpSession == null ? null : (Account) httpSession.getAttribute("account");
        if (account == null) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Login required"));
            return;
        }

        SESSION_ACCOUNTS.put(session, account);
        ACCOUNT_SESSIONS.computeIfAbsent(account.getAccountID(),
                ignored -> Collections.newSetFromMap(new ConcurrentHashMap<>())).add(session);

        sendToSession(session, new JSONObject()
                .put("type", "connected")
                .put("accountID", account.getAccountID())
                .put("roleName", account.getRoleName()));

        if (isRealtimeStaff(account)) {
            CHAT_DAO.setStaffOnline(account.getAccountID(), true);
        }
        if ("Staff".equalsIgnoreCase(account.getRoleName())) {
            Map<String, Object> assigned = CHAT_DAO.assignWaitingSupportToStaff(account.getAccountID());
            if (!assigned.isEmpty()) {
                broadcastConversationEvent(asInt(assigned.get("ConversationID")), "support_assigned", assigned);
            }
        }
    }

    @OnMessage
    public void onMessage(String payload, Session session) {
        Account account = SESSION_ACCOUNTS.get(session);
        if (account == null) {
            return;
        }
        try {
            JSONObject request = new JSONObject(payload);
            String type = request.optString("type", "");
            if ("message_send".equals(type)) {
                handleSendMessage(request, account);
            } else if ("message_product_send".equals(type)) {
                handleSendProductMessage(request, account);
            } else if ("message_delivered".equals(type)) {
                handleDelivered(request, account);
            } else if ("message_read".equals(type)) {
                handleRead(request, account);
            } else if ("typing".equals(type)) {
                handleTyping(request, account);
            } else if ("support_close".equals(type)) {
                handleSupportClose(request, account);
            }
        } catch (RuntimeException ex) {
            sendToSession(session, new JSONObject()
                    .put("type", "error")
                    .put("message", ex.getMessage() == null ? "Không xử lý được realtime." : ex.getMessage()));
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        removeSession(session);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        removeSession(session);
    }

    public static void sendToAccount(int accountID, JSONObject event) {
        Set<Session> sessions = ACCOUNT_SESSIONS.get(accountID);
        if (sessions == null) {
            return;
        }
        for (Session session : sessions) {
            sendToSession(session, event);
        }
    }

    public static void broadcastConversationEvent(int conversationID, String type, Map<String, Object> conversation) {
        JSONObject event = new JSONObject()
                .put("type", type)
                .put("conversationID", conversationID)
                .put("conversation", json(conversation));
        broadcastToConversation(conversationID, event);
    }

    public static void broadcastMessageEvent(int conversationID, Map<String, Object> message) {
        JSONObject event = new JSONObject()
                .put("type", "message_new")
                .put("conversationID", conversationID)
                .put("message", json(message));
        broadcastToConversation(conversationID, event);
    }

    public static void broadcastReadEvent(int conversationID, int accountID) {
        broadcastToConversation(conversationID, new JSONObject()
                .put("type", "message_read")
                .put("conversationID", conversationID)
                .put("accountID", accountID));
    }

    public static void runSupportMaintenance() {
        Set<Integer> availableStaffIDs = new HashSet<>();
        for (Map<String, Object> conversation : CHAT_DAO.closeIdleSupportConversations(SUPPORT_IDLE_CLOSE_MINUTES)) {
            int conversationID = asInt(conversation.get("ConversationID"));
            int staffID = asInt(conversation.get("AssignedStaffID"));
            if (conversationID > 0) {
                broadcastConversationEvent(conversationID, "support_closed", conversation);
            }
            if (staffID > 0) {
                availableStaffIDs.add(staffID);
            }
        }
        for (Integer staffID : availableStaffIDs) {
            Map<String, Object> assigned = CHAT_DAO.assignWaitingSupportToStaff(staffID);
            if (!assigned.isEmpty()) {
                broadcastConversationEvent(asInt(assigned.get("ConversationID")), "support_assigned", assigned);
            }
        }
    }

    private void handleSendProductMessage(JSONObject request, Account account) {
        int conversationID = request.optInt("conversationID", 0);
        JSONArray rawIDs = request.optJSONArray("productIDs");
        List<Integer> productIDs = new ArrayList<>();
        if (rawIDs != null) {
            for (int i = 0; i < rawIDs.length() && productIDs.size() < 4; i++) {
                int productID = rawIDs.optInt(i, 0);
                if (productID > 0 && !productIDs.contains(productID)) {
                    productIDs.add(productID);
                }
            }
        }
        Map<String, Object> message = CHAT_DAO.sendProductMessage(conversationID, account.getAccountID(), productIDs);
        broadcastMessageEvent(conversationID, message);
        notifySupportMessage(conversationID, account, message);
        markSupportNotificationsRead(conversationID, account);
    }

    private void handleSendMessage(JSONObject request, Account account) {
        int conversationID = request.optInt("conversationID", 0);
        String body = request.optString("body", "");
        Map<String, Object> message = CHAT_DAO.sendMessage(conversationID, account.getAccountID(), body);
        broadcastMessageEvent(conversationID, message);
        notifySupportMessage(conversationID, account, message);
        markSupportNotificationsRead(conversationID, account);
    }

    private void notifySupportMessage(int conversationID, Account sender, Map<String, Object> message) {
        if (sender == null || !sender.isCustomer()) {
            return;
        }
        Map<String, Object> conversation = CHAT_DAO.findConversation(conversationID, sender.getAccountID());
        if (!"Support".equalsIgnoreCase(stringValue(conversation.get("ConversationType")))) {
            return;
        }
        String customerName = stringValue(conversation.get("CustomerName"));
        if (customerName.isEmpty()) {
            customerName = stringValue(sender.getFullName());
        }
        if (customerName.isEmpty()) {
            customerName = "Khách hàng";
        }
        String preview = stringValue(message.get("MessageBody"));
        if (preview.isEmpty()) {
            preview = "vừa gửi tin nhắn hỗ trợ.";
        }
        if (preview.length() > 120) {
            preview = preview.substring(0, 117) + "...";
        }
        String link = "/admin/support-chat?conversationID=" + conversationID;
        String body = customerName + ": " + preview;
        try {
            int staffID = asInt(conversation.get("AssignedStaffID"));
            if (staffID > 0) {
                NOTIFICATION_DAO.upsertForAccount(staffID, "SUPPORT_MESSAGE",
                        "Tin nhắn hỗ trợ mới", body, link, "SUPPORT_CONVERSATION", conversationID);
                sendToAccount(staffID, new JSONObject()
                        .put("type", "notification_new")
                        .put("notificationType", "SUPPORT_MESSAGE")
                        .put("title", "Tin nhắn hỗ trợ mới")
                        .put("linkUrl", link));
                return;
            }
            for (Integer accountID : NOTIFICATION_DAO.upsertRoles(new String[]{"Staff"}, "SUPPORT_WAITING",
                    "Khách đang chờ hỗ trợ", body, "/admin/support-chat",
                    "SUPPORT_CONVERSATION", conversationID)) {
                sendToAccount(accountID, new JSONObject()
                        .put("type", "notification_new")
                        .put("notificationType", "SUPPORT_WAITING")
                        .put("title", "Khách đang chờ hỗ trợ")
                        .put("linkUrl", "/admin/support-chat"));
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void handleDelivered(JSONObject request, Account account) {
        int conversationID = request.optInt("conversationID", 0);
        CHAT_DAO.markDelivered(conversationID, account.getAccountID());
        broadcastToConversation(conversationID, new JSONObject()
                .put("type", "message_delivered")
                .put("conversationID", conversationID)
                .put("accountID", account.getAccountID()));
    }

    private void handleRead(JSONObject request, Account account) {
        int conversationID = request.optInt("conversationID", 0);
        Map<String, Object> conversation = CHAT_DAO.findConversation(conversationID, account.getAccountID());
        if (account.isCustomer() && isWaitingSupport(conversation)) {
            return;
        }
        CHAT_DAO.markRead(conversationID, account.getAccountID());
        markSupportNotificationsRead(conversationID, account);
        broadcastReadEvent(conversationID, account.getAccountID());
    }

    private void handleTyping(JSONObject request, Account account) {
        int conversationID = request.optInt("conversationID", 0);
        JSONObject event = new JSONObject()
                .put("type", "typing")
                .put("conversationID", conversationID)
                .put("accountID", account.getAccountID())
                .put("fullName", account.getFullName());
        sendToConversationExcept(conversationID, event, account.getAccountID());
    }

    private void handleSupportClose(JSONObject request, Account account) {
        if (!"Staff".equalsIgnoreCase(account.getRoleName())) {
            throw new IllegalArgumentException("Chỉ Staff được đóng cuộc hỗ trợ.");
        }
        int conversationID = request.optInt("conversationID", 0);
        String note = request.optString("note", "");
        if (!CHAT_DAO.closeSupportConversation(conversationID, account.getAccountID(), note)) {
            throw new IllegalArgumentException("Không đóng được cuộc hỗ trợ này.");
        }
        markSupportNotificationsRead(conversationID, account);
        broadcastConversationEvent(conversationID, "support_closed",
                CHAT_DAO.findConversation(conversationID, account.getAccountID()));
        Map<String, Object> assigned = CHAT_DAO.assignWaitingSupportToStaff(account.getAccountID());
        if (!assigned.isEmpty()) {
            broadcastConversationEvent(asInt(assigned.get("ConversationID")), "support_assigned", assigned);
        }
    }

    private static void broadcastToConversation(int conversationID, JSONObject event) {
        List<Integer> participants = CHAT_DAO.findParticipantIDs(conversationID);
        for (Integer accountID : participants) {
            sendToAccount(accountID, event);
        }
    }

    private static void sendToConversationExcept(int conversationID, JSONObject event, int exceptAccountID) {
        List<Integer> participants = CHAT_DAO.findParticipantIDs(conversationID);
        for (Integer accountID : participants) {
            if (accountID != exceptAccountID) {
                sendToAccount(accountID, event);
            }
        }
    }

    private void markSupportNotificationsRead(int conversationID, Account account) {
        if (account == null || account.isCustomer() || conversationID <= 0) {
            return;
        }
        Map<String, Object> conversation = CHAT_DAO.findConversation(conversationID, account.getAccountID());
        if ("Support".equalsIgnoreCase(stringValue(conversation.get("ConversationType")))) {
            NOTIFICATION_DAO.markSupportConversationRead(account.getAccountID(), conversationID);
        }
    }

    private boolean isWaitingSupport(Map<String, Object> conversation) {
        return "Support".equalsIgnoreCase(stringValue(conversation.get("ConversationType")))
                && "Waiting".equalsIgnoreCase(stringValue(conversation.get("Status")));
    }

    private static void sendToSession(Session session, JSONObject event) {
        if (session == null || !session.isOpen()) {
            return;
        }
        try {
            session.getAsyncRemote().sendText(event.toString());
        } catch (RuntimeException ignored) {
        }
    }

    private static JSONObject json(Map<String, Object> map) {
        JSONObject object = new JSONObject();
        if (map == null) {
            return object;
        }
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            object.put(entry.getKey(), jsonValue(entry.getValue()));
        }
        return object;
    }

    @SuppressWarnings("unchecked")
    private static Object jsonValue(Object value) {
        if (value == null) {
            return JSONObject.NULL;
        }
        if (value instanceof Map) {
            return json((Map<String, Object>) value);
        }
        if (value instanceof Iterable) {
            JSONArray array = new JSONArray();
            for (Object item : (Iterable<?>) value) {
                array.put(jsonValue(item));
            }
            return array;
        }
        return value;
    }

    private static int asInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value == null ? "0" : value.toString());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static String stringValue(Object value) {
        if (value == null || JSONObject.NULL.equals(value)) {
            return "";
        }
        return value.toString().trim();
    }

    private void removeSession(Session session) {
        Account account = SESSION_ACCOUNTS.remove(session);
        if (account == null) {
            return;
        }
        Set<Session> sessions = ACCOUNT_SESSIONS.get(account.getAccountID());
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                ACCOUNT_SESSIONS.remove(account.getAccountID());
                if (isRealtimeStaff(account)) {
                    CHAT_DAO.setStaffOnline(account.getAccountID(), false);
                }
            }
        }
    }

    private boolean isRealtimeStaff(Account account) {
        return account != null && ("Admin".equalsIgnoreCase(account.getRoleName())
                || "Staff".equalsIgnoreCase(account.getRoleName())
                || "Marketer".equalsIgnoreCase(account.getRoleName()));
    }
}
