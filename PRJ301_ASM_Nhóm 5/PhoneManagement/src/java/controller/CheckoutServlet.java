package controller;

import dao.CartDAO;
import dao.CategoryDAO;
import dao.ClientMarketingDAO;
import dao.NotificationDAO;
import dao.OrderDAO;
import dao.ProfileDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import model.Account;
import model.CartView;
import model.CustomerAddress;
import model.OrderSummary;
import utils.GoshipService;
import utils.IntegrationConfig;
import utils.MailService;
import utils.VnpayService;
import org.json.JSONObject;

@WebServlet(name = "CheckoutServlet", urlPatterns = {"/checkout"})
public class CheckoutServlet extends HttpServlet {

    private final CartDAO cartDAO = new CartDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ClientMarketingDAO clientMarketingDAO = new ClientMarketingDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProfileDAO profileDAO = new ProfileDAO();
    private final VnpayService vnpayService = new VnpayService();
    private final GoshipService goshipService = new GoshipService();
    private final MailService mailService = new MailService();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = (Account) request.getSession().getAttribute("account");
        List<Integer> selectedCartItemIDs = parseSelectedCartItemIDs(request);
        CartView cart = cartDAO.getCart(account.getAccountID(), selectedCartItemIDs);
        if (cart.isEmpty()) {
            if (selectedCartItemIDs != null) {
                request.getSession().setAttribute("cartError", "Vui lòng chọn ít nhất một sản phẩm để thanh toán.");
            }
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }
        if (cartDAO.hasStockIssues(account.getAccountID(), selectedCartItemIDs)) {
            request.getSession().setAttribute("cartError", "Một số sản phẩm trong giỏ đã hết hàng hoặc vượt tồn kho. Vui lòng kiểm tra lại trước khi thanh toán.");
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        request.setAttribute("cart", cart);
        request.setAttribute("brandfetchClientID", IntegrationConfig.get("brandfetch.clientId"));
        request.setAttribute("availableVouchers", clientMarketingDAO.findAvailableVouchers(cart, account.getAccountID()));
        request.setAttribute("addresses", profileDAO.findAddresses(account.getAccountID()));
        CustomerAddress defaultAddress = profileDAO.findDefaultAddress(account.getAccountID());
        request.setAttribute("defaultAddress", defaultAddress);
        request.setAttribute("shippingFee", new BigDecimal("30000"));
        request.getRequestDispatcher("/jsp/client/checkout/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Account account = (Account) request.getSession().getAttribute("account");
        String receiverName = trim(request.getParameter("receiverName"));
        String receiverPhone = trim(request.getParameter("receiverPhone"));
        String receiverEmail = trim(request.getParameter("receiverEmail"));
        if (receiverEmail.isEmpty()) {
            receiverEmail = trim(account.getEmail());
        }
        String provinceName = trim(request.getParameter("provinceName"));
        String districtName = trim(request.getParameter("districtName"));
        String wardName = trim(request.getParameter("wardName"));
        String provinceCode = trim(request.getParameter("provinceCode"));
        String districtCode = trim(request.getParameter("districtCode"));
        String wardCode = trim(request.getParameter("wardCode"));
        String addressLine = trim(request.getParameter("addressLine"));
        String customerNote = trim(request.getParameter("customerNote"));
        String paymentMethod = "VNPAY".equalsIgnoreCase(trim(request.getParameter("paymentMethod"))) ? "VNPAY" : "COD";
        String shippingRateID = trim(request.getParameter("shippingRateID"));
        String productVoucherCode = trim(request.getParameter("productVoucherCode")).toUpperCase(Locale.ROOT);
        String shippingVoucherCode = trim(request.getParameter("shippingVoucherCode")).toUpperCase(Locale.ROOT);
        List<Integer> selectedCartItemIDs = parseSelectedCartItemIDs(request);

        List<String> errors = validateCheckout(receiverName, receiverPhone, receiverEmail, provinceName, districtName, wardName, addressLine);
        CartView cart = cartDAO.getCart(account.getAccountID(), selectedCartItemIDs);
        if (cart.isEmpty()) {
            errors.add("Vui lòng chọn ít nhất một sản phẩm để thanh toán.");
        }
        Integer productVoucherID = null;
        Integer shippingVoucherID = null;
        BigDecimal productDiscountAmount = BigDecimal.ZERO;
        BigDecimal shippingDiscountAmount = BigDecimal.ZERO;
        Map<String, Object> selectedProductVoucher = null;
        Map<String, Object> selectedShippingVoucher = null;
        boolean duplicateVoucherSlots = !productVoucherCode.isEmpty() && productVoucherCode.equals(shippingVoucherCode);
        if (duplicateVoucherSlots) {
            errors.add("Không thể dùng cùng một voucher cho cả giảm sản phẩm và freeship.");
        }
        if (!duplicateVoucherSlots && !productVoucherCode.isEmpty()) {
            selectedProductVoucher = clientMarketingDAO.findAvailableVoucher(productVoucherCode, cart, account.getAccountID());
            if (selectedProductVoucher == null || isFreeshipVoucher(selectedProductVoucher)) {
                errors.add("Mã giảm giá sản phẩm không hợp lệ, đã hết hạn hoặc chưa đạt điều kiện.");
            }
        }
        if (!duplicateVoucherSlots && !shippingVoucherCode.isEmpty()) {
            selectedShippingVoucher = clientMarketingDAO.findAvailableVoucher(shippingVoucherCode, cart, account.getAccountID());
            if (selectedShippingVoucher == null || !isFreeshipVoucher(selectedShippingVoucher)) {
                errors.add("Ưu đãi phí vận chuyển không hợp lệ, đã hết hạn hoặc chưa đạt điều kiện.");
            }
        }
        if ("VNPAY".equals(paymentMethod) && !vnpayService.isConfigured()) {
            errors.add("VNPay chưa được cấu hình. Vui lòng chọn thanh toán khi nhận hàng hoặc kiểm tra file cấu hình.");
        }
        if (cartDAO.hasStockIssues(account.getAccountID(), selectedCartItemIDs)) {
            errors.add("Một số sản phẩm trong giỏ đã hết hàng hoặc vượt tồn kho.");
        }
        if (!errors.isEmpty()) {
            request.setAttribute("errorMessage", String.join(" ", errors));
            keepCheckoutValues(request, receiverName, receiverPhone, receiverEmail, provinceName, districtName, wardName,
                    provinceCode, districtCode, wardCode, addressLine, customerNote, paymentMethod,
                    productVoucherCode, shippingVoucherCode);
            doGet(request, response);
            return;
        }

        try {
            BigDecimal codAmount = "COD".equals(paymentMethod) ? cart.getSubtotal() : BigDecimal.ZERO;
            GoshipService.GoshipRate shippingRate = goshipService.findSelectedRateByCodes(provinceCode, districtCode,
                    wardCode, provinceName, districtName, wardName, addressLine, codAmount, cart.getSubtotal(), shippingRateID);
            if (selectedProductVoucher != null) {
                productVoucherID = (Integer) selectedProductVoucher.get("VoucherID");
                productDiscountAmount = clientMarketingDAO.calculateDiscount(selectedProductVoucher, cart);
            }
            if (selectedShippingVoucher != null) {
                shippingVoucherID = (Integer) selectedShippingVoucher.get("VoucherID");
                shippingDiscountAmount = clientMarketingDAO.calculateDiscount(selectedShippingVoucher, cart, shippingRate.getTotalFee());
            }
            int orderID = orderDAO.createOrder(
                    account.getAccountID(),
                    receiverName,
                    receiverPhone,
                    receiverEmail,
                    provinceName,
                    districtName,
                    wardName,
                    addressLine,
                    customerNote,
                    paymentMethod,
                    shippingRate,
                    productVoucherID,
                    productDiscountAmount,
                    shippingVoucherID,
                    shippingDiscountAmount,
                    selectedCartItemIDs
            );
            OrderSummary createdOrder = orderDAO.findOrderDetail(orderID);
            notifyAdminNewOrder(orderID, createdOrder);
            if ("VNPAY".equals(paymentMethod)) {
                String txnRef = "ORDER" + orderID + System.currentTimeMillis();
                String paymentUrl = vnpayService.buildPaymentUrl(request, createdOrder, txnRef);
                orderDAO.attachVnpayPayment(orderID, txnRef, paymentUrl);
                response.sendRedirect(paymentUrl);
                return;
            }
            trySendOrderMail(receiverEmail, createdOrder);
            response.sendRedirect(request.getContextPath() + "/order-success?id=" + orderID);
        } catch (RuntimeException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            keepCheckoutValues(request, receiverName, receiverPhone, receiverEmail, provinceName, districtName, wardName,
                    provinceCode, districtCode, wardCode, addressLine, customerNote, paymentMethod,
                    productVoucherCode, shippingVoucherCode);
            doGet(request, response);
        }
    }

    private boolean isFreeshipVoucher(Map<String, Object> voucher) {
        return voucher != null && "FREESHIP".equalsIgnoreCase(String.valueOf(voucher.get("DiscountType")));
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private void notifyAdminNewOrder(int orderID, OrderSummary order) {
        try {
            String orderCode = order == null ? "" : order.getOrderCode();
            for (Integer accountID : notificationDAO.notifyNewOrder(orderID, orderCode)) {
                RealtimeEndpoint.sendToAccount(accountID, new JSONObject()
                        .put("type", "notification_new")
                        .put("notificationType", "ORDER_NEW")
                        .put("title", "Đơn hàng mới " + (orderCode == null || orderCode.isEmpty() ? ("#" + orderID) : orderCode))
                        .put("linkUrl", "/admin/orders/detail?id=" + orderID));
            }
        } catch (RuntimeException ignored) {
        }
    }

    private List<Integer> parseSelectedCartItemIDs(HttpServletRequest request) {
        String[] values = request.getParameterValues("selectedCartItemID");
        if (values != null) {
            return parsePositiveIDs(values);
        }
        String items = trim(request.getParameter("items"));
        if (items.isEmpty()) {
            return null;
        }
        return parsePositiveIDs(items.split(","));
    }

    private List<Integer> parsePositiveIDs(String[] values) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (String value : values) {
            try {
                int id = Integer.parseInt(trim(value));
                if (id > 0) {
                    ids.add(id);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return new ArrayList<>(ids);
    }

    private List<String> validateCheckout(String receiverName, String receiverPhone, String receiverEmail, String provinceName,
            String districtName, String wardName, String addressLine) {
        List<String> errors = new ArrayList<>();
        if (receiverName.length() < 2 || receiverName.length() > 100) {
            errors.add("Tên người nhận phải có từ 2 đến 100 ký tự.");
        }
        if (!receiverPhone.matches("0\\d{9,10}")) {
            errors.add("Số điện thoại phải bắt đầu bằng 0 và có 10-11 chữ số.");
        }
        if (!receiverEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            errors.add("Email nhận hàng không hợp lệ.");
        }
        if (provinceName.isEmpty() || districtName.isEmpty() || wardName.isEmpty()) {
            errors.add("Vui lòng nhập đầy đủ tỉnh/thành phố, quận/huyện và phường/xã.");
        }
        if (addressLine.length() < 5 || addressLine.length() > 255) {
            errors.add("Địa chỉ cụ thể phải có từ 5 đến 255 ký tự.");
        }
        return errors;
    }

    private void keepCheckoutValues(HttpServletRequest request, String receiverName, String receiverPhone, String receiverEmail,
            String provinceName, String districtName, String wardName, String provinceCode, String districtCode,
            String wardCode, String addressLine, String customerNote, String paymentMethod,
            String productVoucherCode, String shippingVoucherCode) {
        request.setAttribute("receiverName", receiverName);
        request.setAttribute("receiverPhone", receiverPhone);
        request.setAttribute("receiverEmail", receiverEmail);
        request.setAttribute("provinceName", provinceName);
        request.setAttribute("districtName", districtName);
        request.setAttribute("wardName", wardName);
        request.setAttribute("provinceCode", provinceCode);
        request.setAttribute("districtCode", districtCode);
        request.setAttribute("wardCode", wardCode);
        request.setAttribute("addressLine", addressLine);
        request.setAttribute("customerNote", customerNote);
        request.setAttribute("paymentMethod", paymentMethod);
        request.setAttribute("productVoucherCode", productVoucherCode);
        request.setAttribute("shippingVoucherCode", shippingVoucherCode);
    }

    private void trySendOrderMail(String email, OrderSummary order) {
        if (order == null || email == null || email.trim().isEmpty() || !mailService.isConfigured()) {
            return;
        }
        try {
            mailService.sendOrderConfirmation(email, order.getOrderCode());
        } catch (RuntimeException ignored) {
        }
    }
}
