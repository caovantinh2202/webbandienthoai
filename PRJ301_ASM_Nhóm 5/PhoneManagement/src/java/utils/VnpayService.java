package utils;

import jakarta.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import model.OrderSummary;

public class VnpayService {

    private static final String VERSION = "2.1.0";
    private static final String COMMAND_PAY = "pay";
    private static final String CURRENCY = "VND";
    private static final String LOCALE = "vn";
    private static final String ORDER_TYPE = "other";

    public boolean isConfigured() {
        return IntegrationConfig.has("vnpay.tmnCode")
                && IntegrationConfig.has("vnpay.hashSecret")
                && IntegrationConfig.has("vnpay.payUrl")
                && IntegrationConfig.has("vnpay.returnUrl");
    }

    public String buildPaymentUrl(HttpServletRequest request, OrderSummary order, String txnRef) {
        if (!isConfigured()) {
            throw new IllegalStateException("VNPay chưa được cấu hình.");
        }

        Map<String, String> params = new HashMap<>();
        params.put("vnp_Version", VERSION);
        params.put("vnp_Command", COMMAND_PAY);
        params.put("vnp_TmnCode", IntegrationConfig.get("vnpay.tmnCode"));
        params.put("vnp_Amount", toVnpayAmount(order.getTotalAmount()));
        params.put("vnp_CurrCode", CURRENCY);
        params.put("vnp_TxnRef", txnRef);
        params.put("vnp_OrderInfo", "Thanh toan don hang " + order.getOrderCode());
        params.put("vnp_OrderType", ORDER_TYPE);
        params.put("vnp_Locale", LOCALE);
        params.put("vnp_ReturnUrl", IntegrationConfig.get("vnpay.returnUrl"));
        params.put("vnp_IpAddr", clientIp(request));
        params.put("vnp_CreateDate", currentVnTime());

        String query = buildQuery(params);
        String secureHash = hmacSha512(IntegrationConfig.get("vnpay.hashSecret"), buildHashData(params));
        return IntegrationConfig.get("vnpay.payUrl") + "?" + query + "&vnp_SecureHash=" + secureHash;
    }

    public boolean verifySignature(HttpServletRequest request) {
        Map<String, String> params = extractParams(request);
        String receivedHash = params.remove("vnp_SecureHash");
        params.remove("vnp_SecureHashType");
        if (receivedHash == null || receivedHash.trim().isEmpty()) {
            return false;
        }
        String calculatedHash = hmacSha512(IntegrationConfig.get("vnpay.hashSecret"), buildHashData(params));
        return calculatedHash.equalsIgnoreCase(receivedHash);
    }

    public Map<String, String> extractParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Enumeration<String> names = request.getParameterNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            String value = request.getParameter(name);
            if (value != null && !value.trim().isEmpty()) {
                params.put(name, value.trim());
            }
        }
        return params;
    }

    public String rawParams(HttpServletRequest request) {
        return buildQuery(extractParams(request));
    }

    public BigDecimal responseAmount(HttpServletRequest request) {
        String amount = request.getParameter("vnp_Amount");
        if (amount == null || !amount.matches("\\d+")) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(amount).divide(new BigDecimal("100"));
    }

    public boolean isSuccess(HttpServletRequest request) {
        return "00".equals(request.getParameter("vnp_ResponseCode"))
                && "00".equals(request.getParameter("vnp_TransactionStatus"));
    }

    private String toVnpayAmount(BigDecimal amount) {
        return amount.multiply(new BigDecimal("100")).setScale(0).toPlainString();
    }

    private String currentVnTime() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        formatter.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        return formatter.format(new Date());
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        String remoteAddr = request.getRemoteAddr();
        return remoteAddr == null || remoteAddr.trim().isEmpty() ? "127.0.0.1" : remoteAddr;
    }

    private String buildHashData(Map<String, String> params) {
        List<String> fieldNames = new ArrayList<>(params.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        for (String fieldName : fieldNames) {
            String value = params.get(fieldName);
            if (value == null || value.trim().isEmpty()) {
                continue;
            }
            if (hashData.length() > 0) {
                hashData.append('&');
            }
            hashData.append(fieldName).append('=').append(urlEncode(value));
        }
        return hashData.toString();
    }

    private String buildQuery(Map<String, String> params) {
        List<String> fieldNames = new ArrayList<>(params.keySet());
        Collections.sort(fieldNames);
        StringBuilder query = new StringBuilder();
        for (String fieldName : fieldNames) {
            String value = params.get(fieldName);
            if (value == null || value.trim().isEmpty()) {
                continue;
            }
            if (query.length() > 0) {
                query.append('&');
            }
            query.append(urlEncode(fieldName)).append('=').append(urlEncode(value));
        }
        return query.toString();
    }

    private String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException("UTF-8 is not supported", ex);
        }
    }

    private String hmacSha512(String key, String data) {
        try {
            Mac hmac512 = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac512.init(secretKey);
            byte[] bytes = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hash = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                hash.append(String.format("%02x", b));
            }
            return hash.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot create VNPay secure hash", ex);
        }
    }
}
