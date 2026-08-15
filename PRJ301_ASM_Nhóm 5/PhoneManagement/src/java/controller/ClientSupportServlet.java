package controller;

import dao.ChatDAO;
import dao.NotificationDAO;
import dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import model.Account;
import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet(name = "ClientSupportServlet", urlPatterns = {
    "/support-chat/start", "/support-chat/messages", "/support-chat/read", "/support-chat/products"
})
public class ClientSupportServlet extends HttpServlet {

    private final ChatDAO chatDAO = new ChatDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = currentAccount(request);
        if (account == null || !account.isCustomer()) {
            writeJson(response, loginRequired(request));
            return;
        }
        if ("/support-chat/products".equals(request.getServletPath())) {
            JSONObject data = new JSONObject()
                    .put("success", true)
                    .put("products", jsonArray(productDAO.findChatPickerProducts(request.getParameter("q"), 20)));
            writeJson(response, data);
            return;
        }
        RealtimeEndpoint.runSupportMaintenance();
        int conversationID = parseInt(request.getParameter("conversationID"), 0);
        Map<String, Object> conversation = conversationID > 0
                ? chatDAO.findConversation(conversationID, account.getAccountID())
                : chatDAO.findOpenSupportConversation(account.getAccountID());
        conversationID = asInt(conversation.get("ConversationID"));
        List<Map<String, Object>> messages = conversationID > 0
                ? chatDAO.findMessages(conversationID, account.getAccountID())
                : java.util.Collections.emptyList();
        JSONObject data = new JSONObject()
                .put("success", true)
                .put("conversation", json(conversation))
                .put("messages", jsonArray(messages));
        if (conversationID > 0 && !isWaitingSupport(conversation)) {
            chatDAO.markRead(conversationID, account.getAccountID());
            RealtimeEndpoint.broadcastReadEvent(conversationID, account.getAccountID());
        }
        writeJson(response, data);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Account account = currentAccount(request);
        if (account == null || !account.isCustomer()) {
            writeJson(response, loginRequired(request));
            return;
        }

        String path = request.getServletPath();
        if ("/support-chat/start".equals(path)) {
            RealtimeEndpoint.runSupportMaintenance();
            String initialMessage = trim(request.getParameter("initialMessage"));
            boolean productStart = "product".equalsIgnoreCase(trim(request.getParameter("startMode")));
            if (initialMessage.isEmpty() && !productStart) {
                writeJson(response, error("Hãy nhập tin nhắn để chat!"));
                return;
            }
            Map<String, Object> conversation = chatDAO.getOrCreateSupportConversation(account);
            int conversationID = asInt(conversation.get("ConversationID"));
            if (!initialMessage.isEmpty()) {
                Map<String, Object> message = chatDAO.sendMessage(conversationID, account.getAccountID(), initialMessage);
                RealtimeEndpoint.broadcastMessageEvent(conversationID, message);
            }
            JSONObject data = new JSONObject()
                    .put("success", true)
                    .put("conversation", json(conversation))
                    .put("messages", jsonArray(chatDAO.findMessages(conversationID, account.getAccountID())));
            if (conversationID > 0) {
                notifySupportRequest(conversation);
                RealtimeEndpoint.broadcastConversationEvent(conversationID, "support_started", conversation);
            }
            writeJson(response, data);
            return;
        }

        if ("/support-chat/read".equals(path)) {
            int conversationID = parseInt(request.getParameter("conversationID"), 0);
            Map<String, Object> conversation = chatDAO.findConversation(conversationID, account.getAccountID());
            if (!isWaitingSupport(conversation)) {
                chatDAO.markRead(conversationID, account.getAccountID());
                RealtimeEndpoint.broadcastReadEvent(conversationID, account.getAccountID());
            }
            writeJson(response, new JSONObject().put("success", true));
            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    private Account currentAccount(HttpServletRequest request) {
        return request.getSession(false) == null ? null : (Account) request.getSession(false).getAttribute("account");
    }

    private void notifySupportRequest(Map<String, Object> conversation) {
        if (!Boolean.parseBoolean(String.valueOf(conversation.get("CreatedNow")))) {
            return;
        }
        int conversationID = asInt(conversation.get("ConversationID"));
        Object rawCustomerName = conversation.get("CustomerName");
        String customerName = rawCustomerName == null || "null".equalsIgnoreCase(String.valueOf(rawCustomerName))
                ? "Khách hàng"
                : String.valueOf(rawCustomerName);
        int staffID = asInt(conversation.get("AssignedStaffID"));
        String link = "/admin/support-chat?conversationID=" + conversationID;
        try {
            if (staffID > 0) {
                notificationDAO.createForAccount(staffID, "SUPPORT_ASSIGNED",
                        "Khách cần hỗ trợ",
                        customerName + " vừa bắt đầu chat hỗ trợ.",
                        link,
                        "SUPPORT_CONVERSATION", conversationID);
                RealtimeEndpoint.sendToAccount(staffID, new JSONObject()
                        .put("type", "notification_new")
                        .put("notificationType", "SUPPORT_ASSIGNED")
                        .put("title", "Khách cần hỗ trợ")
                        .put("linkUrl", link));
                return;
            }
            for (Integer accountID : notificationDAO.notifyRoles(new String[]{"Staff"}, "SUPPORT_WAITING",
                    "Khách đang chờ hỗ trợ",
                    customerName + " đang chờ Staff rảnh.",
                    "/admin/support-chat",
                    "SUPPORT_CONVERSATION", conversationID)) {
                RealtimeEndpoint.sendToAccount(accountID, new JSONObject()
                        .put("type", "notification_new")
                        .put("notificationType", "SUPPORT_WAITING")
                        .put("title", "Khách đang chờ hỗ trợ")
                        .put("linkUrl", "/admin/support-chat"));
            }
        } catch (RuntimeException ignored) {
        }
    }

    private JSONObject loginRequired(HttpServletRequest request) {
        return new JSONObject()
                .put("success", false)
                .put("loginRequired", true)
                .put("message", "Vui lòng đăng nhập để chat với nhân viên.")
                .put("loginUrl", request.getContextPath() + "/login");
    }

    private JSONObject error(String message) {
        return new JSONObject()
                .put("success", false)
                .put("message", message);
    }

    private boolean isWaitingSupport(Map<String, Object> conversation) {
        return "Support".equalsIgnoreCase(trim(String.valueOf(conversation.get("ConversationType"))))
                && "Waiting".equalsIgnoreCase(trim(String.valueOf(conversation.get("Status"))));
    }

    private void writeJson(HttpServletResponse response, JSONObject object) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(object.toString());
    }

    private JSONArray jsonArray(List<Map<String, Object>> rows) {
        JSONArray array = new JSONArray();
        for (Map<String, Object> row : rows) {
            array.put(json(row));
        }
        return array;
    }

    private JSONObject json(Map<String, Object> row) {
        JSONObject object = new JSONObject();
        if (row == null) {
            return object;
        }
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            object.put(entry.getKey(), jsonValue(entry.getValue()));
        }
        return object;
    }

    @SuppressWarnings("unchecked")
    private Object jsonValue(Object value) {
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

    private int parseInt(String value, int defaultValue) {
        try {
            return value == null || value.trim().isEmpty() ? defaultValue : Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private int asInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value == null ? "0" : value.toString());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
