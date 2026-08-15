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

@WebServlet(name = "AdminRealtimeServlet", urlPatterns = {
    "/admin/realtime/summary", "/admin/realtime/notifications/read",
    "/admin/realtime/notifications/read-one", "/admin/realtime/notifications/open"
})
public class AdminRealtimeServlet extends AdminServletSupport {

    private final ChatDAO chatDAO = new ChatDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = currentAccount(request);
        if ("/admin/realtime/notifications/open".equals(request.getServletPath())) {
            if (account == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            String target = notificationDAO.markReadAndGetLink(
                    parseInt(request.getParameter("id"), 0), account.getAccountID());
            redirectToTarget(request, response, target);
            return;
        }
        if (account == null || !hasAnyRole(account, "Admin", "Staff", "Marketer", "Shipper")) {
            writeJson(response, new JSONObject().put("success", false).put("message", "Bạn cần đăng nhập."));
            return;
        }
        JSONObject data = new JSONObject()
                .put("success", true)
                .put("chatUnreadCount", chatDAO.countUnreadInternalMessages(account.getAccountID()))
                .put("chatItems", jsonArray(chatDAO.findHeaderChatItems(account.getAccountID())))
                .put("notificationUnreadCount", notificationDAO.countUnread(account.getAccountID()))
                .put("notificationItems", jsonArray(notificationDAO.findHeaderNotifications(account.getAccountID())));
        writeJson(response, data);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = currentAccount(request);
        if (account == null) {
            writeJson(response, new JSONObject().put("success", false));
            return;
        }
        if ("/admin/realtime/notifications/read".equals(request.getServletPath())) {
            notificationDAO.markAllRead(account.getAccountID());
            writeJson(response, new JSONObject().put("success", true));
            return;
        }
        if ("/admin/realtime/notifications/read-one".equals(request.getServletPath())) {
            notificationDAO.markRead(parseInt(request.getParameter("id"), 0), account.getAccountID());
            writeJson(response, new JSONObject().put("success", true));
            return;
        }
        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    private void redirectToTarget(HttpServletRequest request, HttpServletResponse response, String target)
            throws IOException {
        String safeTarget = target == null || target.trim().isEmpty() ? "/admin/dashboard" : target.trim();
        String contextPath = request.getContextPath();
        if (safeTarget.startsWith(contextPath + "/")) {
            response.sendRedirect(safeTarget);
            return;
        }
        if (safeTarget.startsWith("/") && !safeTarget.startsWith("//")) {
            response.sendRedirect(contextPath + safeTarget);
            return;
        }
        if (!safeTarget.contains("://") && !safeTarget.startsWith("//")) {
            response.sendRedirect(contextPath + "/" + safeTarget);
            return;
        }
        response.sendRedirect(contextPath + "/admin/dashboard");
    }

    private void writeJson(HttpServletResponse response, JSONObject object) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(object.toString());
    }

    private JSONArray jsonArray(List<Map<String, Object>> rows) {
        JSONArray array = new JSONArray();
        for (Map<String, Object> row : rows) {
            JSONObject object = new JSONObject();
            for (Map.Entry<String, Object> entry : row.entrySet()) {
                Object value = entry.getValue();
                object.put(entry.getKey(), value == null ? JSONObject.NULL : value.toString());
            }
            array.put(object);
        }
        return array;
    }
}
