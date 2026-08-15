package controller;

import dao.ChatDAO;
import dao.NotificationDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import model.Account;
import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet(name = "AdminChatServlet", urlPatterns = {
    "/admin/internal-chat", "/admin/support-chat",
    "/admin/chat/data", "/admin/chat/messages", "/admin/chat/internal/start",
    "/admin/chat/support/take", "/admin/chat/support/close", "/admin/chat/read"
})
public class AdminChatServlet extends AdminServletSupport {

    private final ChatDAO chatDAO = new ChatDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = currentAccount(request);
        String path = request.getServletPath();

        if ("/admin/internal-chat".equals(path)) {
            if (!requireRoles(request, response, "Admin", "Staff", "Marketer")) {
                return;
            }
            request.setAttribute("chatMode", "internal");
            request.setAttribute("chatTitle", "Chat nội bộ");
            request.getRequestDispatcher("/jsp/admin/chat/index.jsp").forward(request, response);
            return;
        }

        if ("/admin/support-chat".equals(path)) {
            if (!requireRoles(request, response, "Staff")) {
                return;
            }
            RealtimeEndpoint.runSupportMaintenance();
            chatDAO.setStaffOnline(account.getAccountID(), true);
            Map<String, Object> assigned = chatDAO.assignWaitingSupportToStaff(account.getAccountID());
            if (!assigned.isEmpty()) {
                RealtimeEndpoint.broadcastConversationEvent(asInt(assigned.get("ConversationID")), "support_assigned", assigned);
            }
            request.setAttribute("chatMode", "support");
            request.setAttribute("chatTitle", "Hỗ trợ khách hàng");
            request.getRequestDispatcher("/jsp/admin/chat/index.jsp").forward(request, response);
            return;
        }

        if ("/admin/chat/data".equals(path)) {
            String mode = param(request, "mode");
            if ("support".equalsIgnoreCase(mode) && !hasAnyRole(account, "Staff")) {
                writeJson(response, error("Bạn không có quyền xem hỗ trợ khách hàng."));
                return;
            }
            if ("support".equalsIgnoreCase(mode)) {
                RealtimeEndpoint.runSupportMaintenance();
            }
            if (!"support".equalsIgnoreCase(mode) && !hasAnyRole(account, "Admin", "Staff", "Marketer")) {
                writeJson(response, error("Bạn không có quyền xem chat nội bộ."));
                return;
            }
            JSONObject data = new JSONObject()
                    .put("success", true)
                    .put("mode", "support".equalsIgnoreCase(mode) ? "support" : "internal")
                    .put("threads", jsonArray(chatDAO.findThreads(account, mode)));
            if (!"support".equalsIgnoreCase(mode)) {
                data.put("contacts", jsonArray(chatDAO.findInternalContacts(account.getAccountID())));
            }
            writeJson(response, data);
            return;
        }

        if ("/admin/chat/messages".equals(path)) {
            int conversationID = parseInt(request.getParameter("conversationID"), 0);
            JSONObject data = new JSONObject()
                    .put("success", true)
                    .put("conversation", json(chatDAO.findConversation(conversationID, account.getAccountID())))
                    .put("messages", jsonArray(chatDAO.findMessages(conversationID, account.getAccountID())));
            chatDAO.markRead(conversationID, account.getAccountID());
            notificationDAO.markSupportConversationRead(account.getAccountID(), conversationID);
            RealtimeEndpoint.broadcastReadEvent(conversationID, account.getAccountID());
            writeJson(response, data);
            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Account account = currentAccount(request);
        String path = request.getServletPath();

        try {
            if ("/admin/chat/internal/start".equals(path)) {
                if (!hasAnyRole(account, "Admin", "Staff", "Marketer")) {
                    writeJson(response, error("Bạn không có quyền tạo chat nội bộ."));
                    return;
                }
                Map<String, Object> conversation = chatDAO.createOrOpenInternalConversation(
                        account.getAccountID(), parseInt(request.getParameter("targetID"), 0));
                writeJson(response, ok().put("conversation", json(conversation)));
                return;
            }

            if ("/admin/chat/support/take".equals(path)) {
                if (!hasAnyRole(account, "Staff")) {
                    writeJson(response, error("Chỉ Staff được nhận hỗ trợ khách hàng."));
                    return;
                }
                int conversationID = parseInt(request.getParameter("conversationID"), 0);
                boolean taken = chatDAO.takeWaitingSupportConversation(conversationID, account.getAccountID());
                if (!taken) {
                    writeJson(response, error("Bạn đang bận hoặc cuộc hỗ trợ này đã được nhận."));
                    return;
                }
                Map<String, Object> conversation = chatDAO.findConversation(conversationID, account.getAccountID());
                notificationDAO.markSupportConversationRead(account.getAccountID(), conversationID);
                RealtimeEndpoint.broadcastConversationEvent(conversationID, "support_assigned", conversation);
                writeJson(response, ok().put("conversation", json(conversation)));
                return;
            }

            if ("/admin/chat/support/close".equals(path)) {
                if (!hasAnyRole(account, "Staff")) {
                    writeJson(response, error("Chỉ Staff được đóng hỗ trợ khách hàng."));
                    return;
                }
                int conversationID = parseInt(request.getParameter("conversationID"), 0);
                if (!chatDAO.closeSupportConversation(conversationID, account.getAccountID(), param(request, "note"))) {
                    writeJson(response, error("Không đóng được cuộc hỗ trợ này."));
                    return;
                }
                RealtimeEndpoint.broadcastConversationEvent(conversationID, "support_closed",
                        chatDAO.findConversation(conversationID, account.getAccountID()));
                notificationDAO.markSupportConversationRead(account.getAccountID(), conversationID);
                Map<String, Object> next = chatDAO.assignWaitingSupportToStaff(account.getAccountID());
                if (!next.isEmpty()) {
                    RealtimeEndpoint.broadcastConversationEvent(asInt(next.get("ConversationID")), "support_assigned", next);
                }
                writeJson(response, ok());
                return;
            }

            if ("/admin/chat/read".equals(path)) {
                int conversationID = parseInt(request.getParameter("conversationID"), 0);
                chatDAO.markRead(conversationID, account.getAccountID());
                notificationDAO.markSupportConversationRead(account.getAccountID(), conversationID);
                RealtimeEndpoint.broadcastReadEvent(conversationID, account.getAccountID());
                writeJson(response, ok());
                return;
            }
        } catch (IllegalArgumentException ex) {
            writeJson(response, error(ex.getMessage()));
            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    private JSONObject ok() {
        return new JSONObject().put("success", true);
    }

    private JSONObject error(String message) {
        return new JSONObject().put("success", false).put("message", message);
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
