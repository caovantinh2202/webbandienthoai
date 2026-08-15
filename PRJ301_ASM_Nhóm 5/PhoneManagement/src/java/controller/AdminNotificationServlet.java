package controller;

import dao.NotificationDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import model.Account;
import model.AdminPage;

@WebServlet(name = "AdminNotificationServlet", urlPatterns = {"/admin/notifications"})
public class AdminNotificationServlet extends AdminServletSupport {

    private static final int PAGE_SIZE = 5;
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireRoles(request, response, "Admin", "Staff", "Marketer", "Shipper")) {
            return;
        }
        Account account = currentAccount(request);
        String type = param(request, "type");
        String status = param(request, "status");
        int page = Math.max(1, parseInt(request.getParameter("page"), 1));
        int total = notificationDAO.countNotifications(account.getAccountID(), type, status);
        int totalPages = Math.max(1, (int) Math.ceil(total * 1.0 / PAGE_SIZE));
        if (page > totalPages) {
            page = totalPages;
        }
        List<Map<String, Object>> notifications = notificationDAO.findNotifications(
                account.getAccountID(), type, status, page, PAGE_SIZE);
        request.setAttribute("pageData", new AdminPage<>(notifications, page, PAGE_SIZE, total,
                "", type, status, buildQueryString(request)));
        request.setAttribute("selectedType", type);
        request.setAttribute("selectedStatus", status);
        setListMeta(request, "/admin/notifications");
        request.getRequestDispatcher("/jsp/admin/notification/index.jsp").forward(request, response);
    }
}
