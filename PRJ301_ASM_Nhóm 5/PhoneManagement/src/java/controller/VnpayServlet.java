package controller;

import dao.OrderDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import model.OrderSummary;
import utils.VnpayService;

@WebServlet(name = "VnpayServlet", urlPatterns = {"/vnpay/return", "/vnpay/ipn"})
public class VnpayServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final VnpayService vnpayService = new VnpayService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/vnpay/ipn".equals(request.getServletPath())) {
            handleIpn(request, response);
            return;
        }
        handleReturn(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    private void handleReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String txnRef = request.getParameter("vnp_TxnRef");
        int orderID = txnRef == null ? 0 : orderDAO.findOrderIDByVnpTxnRef(txnRef);
        if (orderID <= 0) {
            request.getSession().setAttribute("orderError", "Không tìm thấy đơn hàng thanh toán VNPay.");
            response.sendRedirect(request.getContextPath() + "/orders");
            return;
        }

        if (!vnpayService.verifySignature(request)) {
            request.getSession().setAttribute("orderError", "Chữ ký VNPay không hợp lệ. Vui lòng liên hệ cửa hàng để kiểm tra.");
            response.sendRedirect(request.getContextPath() + "/orders/detail?id=" + orderID);
            return;
        }

        String transactionNo = request.getParameter("vnp_TransactionNo");
        String transactionCode = request.getParameter("vnp_BankTranNo");
        String rawResponse = vnpayService.rawParams(request);
        BigDecimal expectedAmount = orderDAO.findPaymentAmountByVnpTxnRef(txnRef);
        BigDecimal responseAmount = vnpayService.responseAmount(request);

        if (expectedAmount == null || expectedAmount.compareTo(responseAmount) != 0) {
            orderDAO.updateVnpayResult(orderID, "Failed", transactionNo, transactionCode, rawResponse);
            request.getSession().setAttribute("orderError", "Số tiền VNPay trả về không khớp với đơn hàng.");
        } else if (vnpayService.isSuccess(request)) {
            orderDAO.updateVnpayResult(orderID, "Paid", transactionNo, transactionCode, rawResponse);
            request.getSession().setAttribute("orderMessage", "Thanh toán VNPay thành công. Cửa hàng sẽ xử lý đơn hàng của bạn.");
        } else {
            orderDAO.updateVnpayResult(orderID, "Failed", transactionNo, transactionCode, rawResponse);
            request.getSession().setAttribute("orderError", "Thanh toán VNPay chưa thành công hoặc đã bị hủy.");
        }
        if (vnpayService.isSuccess(request) && expectedAmount != null && expectedAmount.compareTo(responseAmount) == 0) {
            response.sendRedirect(request.getContextPath() + "/order-success?id=" + orderID);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/orders/detail?id=" + orderID);
    }

    private void handleIpn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        String txnRef = request.getParameter("vnp_TxnRef");

        if (!vnpayService.verifySignature(request)) {
            writeIpn(response, "97", "Invalid Checksum");
            return;
        }

        int orderID = txnRef == null ? 0 : orderDAO.findOrderIDByVnpTxnRef(txnRef);
        if (orderID <= 0) {
            writeIpn(response, "01", "Order not found");
            return;
        }

        BigDecimal expectedAmount = orderDAO.findPaymentAmountByVnpTxnRef(txnRef);
        if (expectedAmount == null || expectedAmount.compareTo(vnpayService.responseAmount(request)) != 0) {
            writeIpn(response, "04", "Invalid amount");
            return;
        }

        String currentStatus = orderDAO.findPaymentStatusByVnpTxnRef(txnRef);
        if ("Paid".equalsIgnoreCase(currentStatus)) {
            writeIpn(response, "02", "Order already confirmed");
            return;
        }

        OrderSummary order = orderDAO.findOrderDetail(orderID);
        if (order == null) {
            writeIpn(response, "01", "Order not found");
            return;
        }

        String transactionNo = request.getParameter("vnp_TransactionNo");
        String transactionCode = request.getParameter("vnp_BankTranNo");
        String rawResponse = vnpayService.rawParams(request);
        orderDAO.updateVnpayResult(orderID, vnpayService.isSuccess(request) ? "Paid" : "Failed",
                transactionNo, transactionCode, rawResponse);
        writeIpn(response, "00", "Confirm Success");
    }

    private void writeIpn(HttpServletResponse response, String code, String message) throws IOException {
        response.getWriter().write("{\"RspCode\":\"" + code + "\",\"Message\":\"" + message + "\"}");
    }
}
