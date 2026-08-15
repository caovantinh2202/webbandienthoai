package controller;

import dao.AccountDAO;
import dao.CategoryDAO;
import dao.OrderDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Account;
import model.OrderSummary;
import utils.IntegrationConfig;

@WebServlet(name = "CustomerOrderServlet", urlPatterns = {"/orders", "/orders/detail", "/orders/confirm", "/orders/cancel"})
public class CustomerOrderServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = (Account) request.getSession().getAttribute("account");
        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());

        if ("/orders/detail".equals(request.getServletPath())) {
            int orderID = parseInt(request.getParameter("id"), 0);
            if (!orderDAO.belongsToCustomer(orderID, account.getAccountID())) {
                response.sendRedirect(request.getContextPath() + "/orders");
                return;
            }
            OrderSummary order = orderDAO.findOrderDetail(orderID);
            request.setAttribute("profileAccount", accountDAO.findById(account.getAccountID()));
            request.setAttribute("order", order);
            request.setAttribute("orderHistories", orderDAO.findOrderStatusHistory(orderID));
            request.setAttribute("brandfetchClientID", IntegrationConfig.get("brandfetch.clientId"));
            moveFlash(request, "orderMessage");
            moveFlash(request, "orderError");
            request.getRequestDispatcher("/jsp/client/order/detail.jsp").forward(request, response);
            return;
        }

        prepareOrderList(request, account);
        request.getRequestDispatcher("/jsp/client/order/list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = (Account) request.getSession().getAttribute("account");
        int orderID = parseInt(request.getParameter("orderID"), 0);
        if ("/orders/confirm".equals(request.getServletPath())
                && orderDAO.belongsToCustomer(orderID, account.getAccountID())) {
            OrderSummary order = orderDAO.findOrderDetail(orderID);
            if (order != null && "Delivered".equals(order.getOrderStatus())) {
                orderDAO.updateStatus(orderID, "Completed", account.getAccountID(), "Khách hàng đã xác nhận nhận hàng");
                request.getSession().setAttribute("orderMessage", "Đã xác nhận nhận hàng.");
            }
            response.sendRedirect(request.getContextPath() + "/orders/detail?id=" + orderID);
            return;
        }
        if ("/orders/cancel".equals(request.getServletPath())
                && orderDAO.belongsToCustomer(orderID, account.getAccountID())) {
            OrderSummary order = orderDAO.findOrderDetail(orderID);
            if (order != null && canCustomerCancel(order)) {
                orderDAO.updateStatus(orderID, "Cancelled", account.getAccountID(), "Khách hàng đã hủy đơn hàng");
                request.getSession().setAttribute("orderMessage", "Đã hủy đơn hàng.");
            } else {
                request.getSession().setAttribute("orderError", "Chỉ có thể hủy đơn khi đơn còn chờ xác nhận hoặc đã xác nhận.");
            }
            response.sendRedirect(request.getContextPath() + "/orders/detail?id=" + orderID);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/orders/detail?id=" + orderID);
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private void prepareOrderList(HttpServletRequest request, Account account) {
        List<OrderSummary> allOrders = orderDAO.findCustomerOrders(account.getAccountID());
        String status = normalizeStatus(request.getParameter("status"));
        List<OrderSummary> filtered = new ArrayList<>();
        for (OrderSummary order : allOrders) {
            if (matchesStatus(order.getOrderStatus(), status)) {
                filtered.add(order);
            }
        }

        int pageSize = 5;
        int currentPage = Math.max(1, parseInt(request.getParameter("page"), 1));
        int totalPages = Math.max(1, (int) Math.ceil(filtered.size() / (double) pageSize));
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }
        int from = Math.min((currentPage - 1) * pageSize, filtered.size());
        int to = Math.min(from + pageSize, filtered.size());

        request.setAttribute("profileAccount", accountDAO.findById(account.getAccountID()));
        request.setAttribute("activeAccountTab", "orders");
        request.setAttribute("orders", filtered.subList(from, to));
        request.setAttribute("statusFilter", status);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("hasPreviousPage", currentPage > 1);
        request.setAttribute("hasNextPage", currentPage < totalPages);
        request.setAttribute("allOrderCount", allOrders.size());
        request.setAttribute("pendingOrderCount", countStatus(allOrders, "pending"));
        request.setAttribute("processingOrderCount", countStatus(allOrders, "processing"));
        request.setAttribute("shippingOrderCount", countStatus(allOrders, "shipping"));
        request.setAttribute("deliveredOrderCount", countStatus(allOrders, "delivered"));
        request.setAttribute("cancelledOrderCount", countStatus(allOrders, "cancelled"));
        moveFlash(request, "orderMessage");
        moveFlash(request, "orderError");
    }

    private int countStatus(List<OrderSummary> orders, String status) {
        int count = 0;
        for (OrderSummary order : orders) {
            if (matchesStatus(order.getOrderStatus(), status)) {
                count++;
            }
        }
        return count;
    }

    private String normalizeStatus(String value) {
        if (value == null) {
            return "all";
        }
        String status = value.trim().toLowerCase();
        switch (status) {
            case "pending":
            case "processing":
            case "shipping":
            case "delivered":
            case "cancelled":
                return status;
            default:
                return "all";
        }
    }

    private boolean matchesStatus(String orderStatus, String filter) {
        if ("all".equals(filter)) {
            return true;
        }
        if ("pending".equals(filter)) {
            return "Pending".equals(orderStatus);
        }
        if ("processing".equals(filter)) {
            return "Confirmed".equals(orderStatus) || "Processing".equals(orderStatus);
        }
        if ("shipping".equals(filter)) {
            return "Shipping".equals(orderStatus);
        }
        if ("delivered".equals(filter)) {
            return "Delivered".equals(orderStatus) || "Completed".equals(orderStatus);
        }
        if ("cancelled".equals(filter)) {
            return "Cancelled".equals(orderStatus);
        }
        return true;
    }

    private boolean canCustomerCancel(OrderSummary order) {
        if (order == null || "Paid".equalsIgnoreCase(order.getPaymentStatus())) {
            return false;
        }
        String orderStatus = order.getOrderStatus();
        return "Pending".equals(orderStatus) || "Confirmed".equals(orderStatus);
    }

    private void moveFlash(HttpServletRequest request, String name) {
        Object value = request.getSession().getAttribute(name);
        if (value != null) {
            request.setAttribute(name, value);
            request.getSession().removeAttribute(name);
        }
    }
}
