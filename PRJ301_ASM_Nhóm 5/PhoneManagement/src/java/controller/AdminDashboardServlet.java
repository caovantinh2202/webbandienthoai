package controller;

import dao.DashboardDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.Account;

@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/admin/dashboard"})
public class AdminDashboardServlet extends AdminServletSupport {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireRoles(request, response, "Admin", "Staff", "Marketer", "Shipper")) {
            return;
        }
        Account account = currentAccount(request);
        String roleName = account.getRoleName();
        request.setAttribute("stats", dashboardDAO.loadStats());
        if ("Marketer".equalsIgnoreCase(roleName)) {
            request.setAttribute("marketingOverviewData", dashboardDAO.loadMarketingOverview());
            request.setAttribute("marketingTaskItems", dashboardDAO.loadMarketingTaskItems());
        } else if ("Admin".equalsIgnoreCase(roleName)) {
            request.setAttribute("dashboardTrendData", dashboardDAO.loadOrderTrend(roleName, account.getAccountID()));
            request.setAttribute("adminHealthData", dashboardDAO.loadAdminHealthData());
            request.setAttribute("adminAlertItems", dashboardDAO.loadAdminAlertItems());
        } else {
            request.setAttribute("dashboardStatusData", dashboardDAO.loadOrderStatusData(roleName, account.getAccountID()));
            request.setAttribute("dashboardTrendData", dashboardDAO.loadOrderTrend(roleName, account.getAccountID()));
            request.setAttribute("dashboardWorkItems", dashboardDAO.loadDashboardWorkItems(roleName, account.getAccountID()));
        }
        request.getRequestDispatcher("/jsp/admin/dashboard/index.jsp").forward(request, response);
    }
}
