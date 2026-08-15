package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class OrderSummary {

    private static final DateTimeFormatter DISPLAY_DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int orderID;
    private String orderCode;
    private int accountID;
    private String customerName;
    private String orderStatus;
    private String paymentStatus;
    private String paymentMethod;
    private String receiverName;
    private String receiverPhone;
    private String receiverEmail;
    private String shippingAddress;
    private BigDecimal subtotalAmount;
    private BigDecimal discountAmount;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String carrierName;
    private String carrierShortName;
    private String serviceName;
    private String shippingStatusCode;
    private String shippingStatusText;
    private LocalDateTime estimatedDeliveryAt;
    private Integer assignedStaffID;
    private String assignedStaffName;
    private LocalDateTime staffAssignedAt;
    private Integer shipperID;
    private String shipperName;
    private LocalDateTime shipperAssignedAt;
    private int itemCount;
    private int reviewedItemCount;
    private final List<OrderItem> items = new ArrayList<>();

    public int getOrderID() {
        return orderID;
    }

    public void setOrderID(int orderID) {
        this.orderID = orderID;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public int getAccountID() {
        return accountID;
    }

    public void setAccountID(int accountID) {
        this.accountID = accountID;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentMethodDisplay() {
        if ("VNPAY".equalsIgnoreCase(paymentMethod)) {
            return "VNPay";
        }
        if ("COD".equalsIgnoreCase(paymentMethod)) {
            return "COD";
        }
        return paymentMethod == null ? "" : paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public void setReceiverEmail(String receiverEmail) {
        this.receiverEmail = receiverEmail;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public BigDecimal getSubtotalAmount() {
        return subtotalAmount;
    }

    public void setSubtotalAmount(BigDecimal subtotalAmount) {
        this.subtotalAmount = subtotalAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getShippingFee() {
        return shippingFee;
    }

    public void setShippingFee(BigDecimal shippingFee) {
        this.shippingFee = shippingFee;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCreatedAtDisplay() {
        return createdAt == null ? "" : createdAt.format(DISPLAY_DATE_TIME);
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public String getCompletedAtDisplay() {
        return completedAt == null ? "" : completedAt.format(DISPLAY_DATE_TIME);
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getCarrierName() {
        return carrierName;
    }

    public void setCarrierName(String carrierName) {
        this.carrierName = carrierName;
    }

    public String getCarrierShortName() {
        return carrierShortName;
    }

    public void setCarrierShortName(String carrierShortName) {
        this.carrierShortName = carrierShortName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getShippingStatusCode() {
        return shippingStatusCode;
    }

    public void setShippingStatusCode(String shippingStatusCode) {
        this.shippingStatusCode = shippingStatusCode;
    }

    public String getShippingStatusText() {
        return shippingStatusText;
    }

    public void setShippingStatusText(String shippingStatusText) {
        this.shippingStatusText = shippingStatusText;
    }

    public LocalDateTime getEstimatedDeliveryAt() {
        return estimatedDeliveryAt;
    }

    public void setEstimatedDeliveryAt(LocalDateTime estimatedDeliveryAt) {
        this.estimatedDeliveryAt = estimatedDeliveryAt;
    }

    public String getEstimatedDeliveryDisplay() {
        if ("Delivered".equals(orderStatus) || "Completed".equals(orderStatus)) {
            return "Đã giao hàng";
        }
        long days = 0;
        if (estimatedDeliveryAt != null) {
            LocalDateTime start = createdAt == null ? LocalDateTime.now() : createdAt;
            days = Math.max(1, ChronoUnit.DAYS.between(start.toLocalDate(), estimatedDeliveryAt.toLocalDate()));
        }
        if (days <= 0) {
            String service = serviceName == null ? "" : serviceName.toLowerCase();
            if (service.contains("nhanh") || service.contains("fast")) {
                days = 1;
            } else if (service.contains("tiết kiệm") || service.contains("economy")) {
                days = 5;
            } else {
                days = 3;
            }
        }
        return "Dự kiến giao " + days + " ngày";
    }

    public Integer getAssignedStaffID() {
        return assignedStaffID;
    }

    public void setAssignedStaffID(Integer assignedStaffID) {
        this.assignedStaffID = assignedStaffID;
    }

    public String getAssignedStaffName() {
        return assignedStaffName;
    }

    public void setAssignedStaffName(String assignedStaffName) {
        this.assignedStaffName = assignedStaffName;
    }

    public LocalDateTime getStaffAssignedAt() {
        return staffAssignedAt;
    }

    public String getStaffAssignedAtDisplay() {
        return staffAssignedAt == null ? "" : staffAssignedAt.format(DISPLAY_DATE_TIME);
    }

    public void setStaffAssignedAt(LocalDateTime staffAssignedAt) {
        this.staffAssignedAt = staffAssignedAt;
    }

    public Integer getShipperID() {
        return shipperID;
    }

    public void setShipperID(Integer shipperID) {
        this.shipperID = shipperID;
    }

    public String getShipperName() {
        return shipperName;
    }

    public void setShipperName(String shipperName) {
        this.shipperName = shipperName;
    }

    public LocalDateTime getShipperAssignedAt() {
        return shipperAssignedAt;
    }

    public String getShipperAssignedAtDisplay() {
        return shipperAssignedAt == null ? "" : shipperAssignedAt.format(DISPLAY_DATE_TIME);
    }

    public void setShipperAssignedAt(LocalDateTime shipperAssignedAt) {
        this.shipperAssignedAt = shipperAssignedAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public boolean isCodPaymentPending() {
        return "COD".equalsIgnoreCase(paymentMethod) && !"Paid".equalsIgnoreCase(paymentStatus);
    }

    public int getItemCount() {
        return itemCount > 0 ? itemCount : items.size();
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public int getReviewedItemCount() {
        return reviewedItemCount;
    }

    public void setReviewedItemCount(int reviewedItemCount) {
        this.reviewedItemCount = reviewedItemCount;
    }

    public boolean isReviewPending() {
        return "Completed".equals(orderStatus) && getItemCount() > reviewedItemCount;
    }

    public boolean isFullyReviewed() {
        return "Completed".equals(orderStatus) && getItemCount() > 0 && reviewedItemCount >= getItemCount();
    }

    public String getOrderStatusClass() {
        if ("Pending".equals(orderStatus) || "PendingPayment".equals(orderStatus)) {
            return "admin-status-pending";
        }
        if ("Confirmed".equals(orderStatus) || "Processing".equals(orderStatus)) {
            return "admin-status-processing";
        }
        if ("Shipping".equals(orderStatus)) {
            return "admin-status-shipping";
        }
        if ("Delivered".equals(orderStatus)) {
            return "admin-status-delivered";
        }
        if ("Completed".equals(orderStatus)) {
            return "admin-status-completed";
        }
        if ("Cancelled".equals(orderStatus)) {
            return "admin-status-cancelled";
        }
        return "admin-status-neutral";
    }

    public String getPaymentStatusClass() {
        if ("Paid".equals(paymentStatus)) {
            return "admin-status-completed";
        }
        if ("Pending".equals(paymentStatus)) {
            return "admin-status-pending";
        }
        if ("Unpaid".equals(paymentStatus)) {
            return "admin-status-neutral";
        }
        if ("Failed".equals(paymentStatus)) {
            return "admin-status-cancelled";
        }
        if ("Refunded".equals(paymentStatus)) {
            return "admin-status-shipping";
        }
        return "admin-status-neutral";
    }
}
