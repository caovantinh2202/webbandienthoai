package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderStatusHistory {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private String oldStatus;
    private String newStatus;
    private String note;
    private LocalDateTime changedAt;

    public String getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public String getDateDisplay() {
        return changedAt == null ? "" : changedAt.format(DATE_FORMAT);
    }

    public String getTimeDisplay() {
        return changedAt == null ? "" : changedAt.format(TIME_FORMAT);
    }

    public String getTransitionLabel() {
        if (oldStatus == null || oldStatus.isBlank()) {
            return displayStatus(newStatus);
        }
        if (oldStatus.equals(newStatus)) {
            return displayStatus(newStatus);
        }
        return displayStatus(oldStatus) + " -> " + displayStatus(newStatus);
    }

    private String displayStatus(String status) {
        if (status == null || status.isBlank()) {
            return "";
        }
        switch (status) {
            case "Pending":
                return "Chờ xác nhận";
            case "PendingPayment":
                return "Chờ thanh toán";
            case "Confirmed":
                return "Đã xác nhận";
            case "Processing":
                return "Đang xử lý";
            case "Shipping":
                return "Chờ lấy hàng";
            case "Delivered":
                return "Đã giao";
            case "Completed":
                return "Hoàn thành";
            case "Cancelled":
                return "Đã hủy";
            default:
                return status;
        }
    }
}
