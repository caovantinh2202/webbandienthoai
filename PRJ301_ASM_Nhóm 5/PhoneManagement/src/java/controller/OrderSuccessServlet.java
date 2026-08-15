package controller;

import dao.CategoryDAO;
import dao.OrderDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.Account;
import model.OrderSummary;

@WebServlet(name = "OrderSuccessServlet", urlPatterns = {"/order-success"})
public class OrderSuccessServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = (Account) request.getSession().getAttribute("account");
        int orderID = parseInt(request.getParameter("id"), 0);
        if (orderID <= 0 || account == null || !orderDAO.belongsToCustomer(orderID, account.getAccountID())) {
            response.sendRedirect(request.getContextPath() + "/orders");
            return;
        }

        OrderSummary order = orderDAO.findOrderDetail(orderID);
        if (order == null) {
            response.sendRedirect(request.getContextPath() + "/orders");
            return;
        }

        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        request.setAttribute("order", order);
        moveFlash(request, "orderMessage");
        moveFlash(request, "orderError");
        request.getRequestDispatcher("/jsp/client/checkout/success.jsp").forward(request, response);
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private void moveFlash(HttpServletRequest request, String name) {
        Object value = request.getSession().getAttribute(name);
        if (value != null) {
            request.setAttribute(name, value);
            request.getSession().removeAttribute(name);
        }
    }
}
