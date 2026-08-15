package controller;

import dao.NotificationDAO;
import dao.OrderDAO;
import dao.ShippingDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import model.Account;
import model.OrderSummary;
import org.json.JSONObject;

@WebServlet(name = "AdminOrderServlet", urlPatterns = {"/admin/orders", "/admin/orders/detail", "/admin/orders/update"})
public class AdminOrderServlet extends AdminServletSupport {

    private final OrderDAO orderDAO = new OrderDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final ShippingDAO shippingDAO = new ShippingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireRoles(request, response, "Admin", "Staff", "Shipper")) {
            return;
        }
        if ("/admin/orders/detail".equals(request.getServletPath())) {
            showDetail(request, response);
            return;
        }
        Account account = (Account) request.getSession().getAttribute("account");
        setListMeta(request, "/admin/orders");
        request.setAttribute("summaryCards", orderDAO.findAdminOrderSummaryCards(account.getRoleName(), account.getAccountID()));
        request.setAttribute("pageData", orderDAO.findAdminOrdersPage(account.getRoleName(), account.getAccountID(), param(request, "keyword"),
                param(request, "orderStatus"), param(request, "paymentStatus"), param(request, "sort"),
                param(request, "direction"), parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/order/list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!requireRoles(request, response, "Admin", "Staff", "Shipper")) {
            return;
        }
        Account account = (Account) request.getSession().getAttribute("account");
        int orderID = parseInt(request.getParameter("orderID"), 0);
        OrderSummary order = orderDAO.findOrderDetail(orderID);

        if (order != null) {
            if (!canAccessOrder(account, order)) {
                response.sendRedirect(request.getContextPath() + "/access-denied");
                return;
            }
            String action = param(request, "adminAction");
            if ("Admin".equals(account.getRoleName())) {
                if ("reassignStaff".equals(action) && canAdminReassignStaff(order)) {
                    orderDAO.reassignStaff(orderID, parseInt(request.getParameter("staffID"), 0),
                            account.getAccountID(), param(request, "reason"));
                }
                response.sendRedirect(redirectBack(request, "/admin/orders"));
                return;
            }
            if ("shippingProgress".equals(action) && "Shipper".equals(account.getRoleName())) {
                updateShippingProgress(request, order, account);
                response.sendRedirect(redirectBack(request, "/admin/orders"));
                return;
            }
            if ("collectCod".equals(action) && "Shipper".equals(account.getRoleName()) && canCollectCod(order)) {
                orderDAO.markCodCollectedAndDelivered(orderID, account.getAccountID(),
                        "Nhân viên giao hàng đã thu COD " + formatMoney(order.getTotalAmount()) + " và xác nhận đã giao hàng");
                response.sendRedirect(redirectBack(request, "/admin/orders"));
                return;
            }
            String nextStatus = resolveAllowedStatus(param(request, "orderStatus"), order, account.getRoleName());
            if (nextStatus != null) {
                if ("Delivered".equals(nextStatus)) {
                    orderDAO.updateStatus(orderID, nextStatus, account.getAccountID(), statusNote(nextStatus, account.getRoleName()));
                } else {
                    orderDAO.updateAdminOrderStatusOnly(orderID, nextStatus, account.getAccountID(), statusNote(nextStatus, account.getRoleName()));
                    if ("Shipping".equals(nextStatus)) {
                        notifyShipperOrderReadyForPickup(orderID);
                    }
                }
            }
        }

        response.sendRedirect(redirectBack(request, "/admin/orders"));
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int orderID = parseInt(request.getParameter("id"), 0);
        OrderSummary order = orderDAO.findOrderDetail(orderID);
        if (order == null) {
            response.sendRedirect(request.getContextPath() + "/admin/orders");
            return;
        }
        Account account = (Account) request.getSession().getAttribute("account");
        if (!canAccessOrder(account, order)) {
            response.sendRedirect(request.getContextPath() + "/access-denied");
            return;
        }
        boolean canReassignStaff = "Admin".equals(account.getRoleName()) && canAdminReassignStaff(order);
        List<Map<String, Object>> orderVouchers = orderDAO.findOrderVouchers(orderID);
        request.setAttribute("order", order);
        request.setAttribute("orderVouchers", orderVouchers);
        request.setAttribute("productVoucherDiscountAmount", sumVoucherDiscount(orderVouchers, false));
        request.setAttribute("shippingVoucherDiscountAmount", sumVoucherDiscount(orderVouchers, true));
        request.setAttribute("orderHistories", orderDAO.findOrderStatusHistory(orderID));
        request.setAttribute("shippingProgressDisplay", shippingProgressDisplay(order));
        request.setAttribute("shippingNextCode", nextShippingProgressCode(order));
        request.setAttribute("shippingNextLabel", shippingProgressLabel(nextShippingProgressCode(order)));
        request.setAttribute("shippingCanDeliver", canShipperDeliver(order));
        request.setAttribute("codCollectionRequired", canCollectCod(order));
        request.setAttribute("canReassignStaff", canReassignStaff);
        if (canReassignStaff) {
            request.setAttribute("staffAssignmentOptions", orderDAO.findAssignmentCandidates("Staff"));
        }
        request.getRequestDispatcher("/jsp/admin/order/detail.jsp").forward(request, response);
    }

    private BigDecimal sumVoucherDiscount(List<Map<String, Object>> vouchers, boolean freeship) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> voucher : vouchers) {
            boolean isFreeship = Boolean.TRUE.equals(voucher.get("Freeship"));
            if (isFreeship != freeship) {
                continue;
            }
            Object value = voucher.get("DiscountAmount");
            if (value instanceof BigDecimal) {
                total = total.add((BigDecimal) value);
            }
        }
        return total;
    }

    private boolean canAccessOrder(Account account, OrderSummary order) {
        if (account == null || order == null) {
            return false;
        }
        String roleName = account.getRoleName();
        if ("Admin".equals(roleName)) {
            return true;
        }
        if ("Staff".equals(roleName)) {
            return order.getAssignedStaffID() != null && order.getAssignedStaffID() == account.getAccountID();
        }
        if ("Shipper".equals(roleName)) {
            return order.getShipperID() != null
                    && order.getShipperID() == account.getAccountID()
                    && ("Shipping".equals(order.getOrderStatus()) || "Delivered".equals(order.getOrderStatus()) || "Completed".equals(order.getOrderStatus()));
        }
        return false;
    }

    private boolean canAdminReassignStaff(OrderSummary order) {
        return order != null
                && ("Pending".equals(order.getOrderStatus())
                || "Confirmed".equals(order.getOrderStatus())
                || "Processing".equals(order.getOrderStatus()));
    }

    private void notifyShipperOrderReadyForPickup(int orderID) {
        try {
            OrderSummary updatedOrder = orderDAO.findOrderDetail(orderID);
            if (updatedOrder == null) {
                return;
            }
            String orderCode = updatedOrder.getOrderCode();
            Integer shipperID = updatedOrder.getShipperID();
            if (shipperID != null && shipperID > 0) {
                notificationDAO.notifyOrderReadyForPickup(shipperID, orderID, orderCode);
                RealtimeEndpoint.sendToAccount(shipperID, new JSONObject()
                        .put("type", "notification_new")
                        .put("notificationType", "ORDER_READY_PICKUP")
                        .put("title", "Đơn hàng sẵn sàng lấy")
                        .put("linkUrl", "/admin/orders/detail?id=" + orderID));
                return;
            }
            for (Integer accountID : notificationDAO.notifyOrderReadyWithoutShipper(orderID, orderCode)) {
                RealtimeEndpoint.sendToAccount(accountID, new JSONObject()
                        .put("type", "notification_new")
                        .put("notificationType", "ORDER_READY_PICKUP")
                        .put("title", "Đơn chờ lấy hàng chưa có shipper")
                        .put("linkUrl", "/admin/orders/detail?id=" + orderID));
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void updateShippingProgress(HttpServletRequest request, OrderSummary order, Account account) {
        if (!"Shipping".equals(order.getOrderStatus())) {
            return;
        }
        String requestedCode = param(request, "shippingStatusCode");
        String nextCode = nextShippingProgressCode(order);
        if (nextCode == null || !nextCode.equals(requestedCode)) {
            return;
        }
        String label = shippingProgressLabel(requestedCode);
        shippingDAO.updateManualProgress(order.getOrderID(), requestedCode, label,
                "Nhân viên giao hàng cập nhật: " + label);
        orderDAO.updateAdminOrderStatusOnly(order.getOrderID(), "Shipping", account.getAccountID(),
                "Nhân viên giao hàng cập nhật: " + label);
    }

    private String resolveAllowedStatus(String requestedStatus, OrderSummary order, String roleName) {
        String currentStatus = order.getOrderStatus();
        if (requestedStatus == null || requestedStatus.isEmpty() || requestedStatus.equals(currentStatus)) {
            return null;
        }
        boolean staffLike = "Staff".equals(roleName);
        boolean shipperLike = "Shipper".equals(roleName);

        if (staffLike) {
            if ("Pending".equals(currentStatus)
                    && ("Confirmed".equals(requestedStatus) || "Cancelled".equals(requestedStatus))) {
                return requestedStatus;
            }
            if ("Confirmed".equals(currentStatus)
                    && ("Processing".equals(requestedStatus) || "Cancelled".equals(requestedStatus))) {
                return requestedStatus;
            }
            if ("Processing".equals(currentStatus)
                    && ("Shipping".equals(requestedStatus) || "Cancelled".equals(requestedStatus))) {
                return requestedStatus;
            }
        }
        if (shipperLike && "Shipping".equals(currentStatus) && "Delivered".equals(requestedStatus)
                && canShipperDeliver(order)) {
            return requestedStatus;
        }
        return null;
    }

    private String statusNote(String nextStatus, String roleName) {
        boolean shipperLike = "Shipper".equals(roleName);
        switch (nextStatus == null ? "" : nextStatus) {
            case "Confirmed":
                return "Nhân viên đã xác nhận đơn hàng";
            case "Processing":
                return "Nhân viên chuyển đơn sang xử lý";
            case "Shipping":
                return "Nhân viên chuyển đơn sang chờ shipper lấy hàng";
            case "Delivered":
                return shipperLike ? "Nhân viên giao hàng xác nhận đã giao" : "Đã cập nhật trạng thái giao hàng";
            case "Cancelled":
                return "Nhân viên đã hủy đơn hàng";
            default:
                return "Đã cập nhật trạng thái đơn hàng";
        }
    }

    private boolean canShipperDeliver(OrderSummary order) {
        return order != null
                && "Shipping".equals(order.getOrderStatus())
                && !order.isCodPaymentPending()
                && isOutForDeliveryProgress(order);
    }

    private boolean canCollectCod(OrderSummary order) {
        return order != null
                && "Shipping".equals(order.getOrderStatus())
                && order.isCodPaymentPending()
                && isOutForDeliveryProgress(order);
    }

    private boolean isOutForDeliveryProgress(OrderSummary order) {
        if (order == null) {
            return false;
        }
        String code = normalizeShippingCode(order.getShippingStatusCode());
        if ("OUT_FOR_DELIVERY".equals(code) || "DELIVERING".equals(code) || "SHIPPING".equals(code)) {
            return true;
        }
        String text = order.getShippingStatusText();
        return text != null && text.toLowerCase().contains("đang giao");
    }

    private String nextShippingProgressCode(OrderSummary order) {
        if (order == null || !"Shipping".equals(order.getOrderStatus())) {
            return null;
        }
        String current = normalizeShippingCode(order.getShippingStatusCode());
        if (current.isEmpty() || "GOSHIP_RATE_SELECTED".equals(current) || "WAITING_FOR_PROCESSING".equals(current)) {
            return "PICKING_UP";
        }
        if ("PICKING_UP".equals(current)) {
            return "PICKED_UP";
        }
        if ("PICKED_UP".equals(current)) {
            return "OUT_FOR_DELIVERY";
        }
        return null;
    }

    private String shippingProgressDisplay(OrderSummary order) {
        if (order == null || !"Shipping".equals(order.getOrderStatus())) {
            return "";
        }
        String label = shippingProgressLabel(normalizeShippingCode(order.getShippingStatusCode()));
        if (!label.isEmpty()) {
            return label;
        }
        String text = order.getShippingStatusText();
        return text == null || text.trim().isEmpty() ? "Chờ shipper lấy hàng" : text;
    }

    private String shippingProgressLabel(String code) {
        switch (normalizeShippingCode(code)) {
            case "PICKING_UP":
                return "Đang lấy hàng";
            case "PICKED_UP":
                return "Đã lấy hàng";
            case "OUT_FOR_DELIVERY":
                return "Đang giao hàng";
            case "DELIVERED":
                return "Đã giao hàng";
            default:
                return "";
        }
    }

    private String normalizeShippingCode(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toUpperCase().replace('-', '_').replace(' ', '_');
    }

    private String formatMoney(java.math.BigDecimal value) {
        if (value == null) {
            return "0 ₫";
        }
        return String.format("%,.0f ₫", value).replace(',', '.');
    }
}
