package model;

import java.math.BigDecimal;

public class DashboardStats {

    private int totalOrders;
    private int pendingOrders;
    private int shippingOrders;
    private int deliveredOrders;
    private int completedOrders;
    private int lowStockVariants;
    private int totalProducts;
    private int activePromotions;
    private int activeBanners;
    private int activeVouchers;
    private int pendingReviews;
    private int totalCustomers;
    private int totalEmployees;
    private int lockedAccounts;
    private BigDecimal revenue = BigDecimal.ZERO;

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public int getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(int pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    public int getShippingOrders() {
        return shippingOrders;
    }

    public void setShippingOrders(int shippingOrders) {
        this.shippingOrders = shippingOrders;
    }

    public int getDeliveredOrders() {
        return deliveredOrders;
    }

    public void setDeliveredOrders(int deliveredOrders) {
        this.deliveredOrders = deliveredOrders;
    }

    public int getCompletedOrders() {
        return completedOrders;
    }

    public void setCompletedOrders(int completedOrders) {
        this.completedOrders = completedOrders;
    }

    public int getLowStockVariants() {
        return lowStockVariants;
    }

    public void setLowStockVariants(int lowStockVariants) {
        this.lowStockVariants = lowStockVariants;
    }

    public int getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(int totalProducts) {
        this.totalProducts = totalProducts;
    }

    public int getActivePromotions() {
        return activePromotions;
    }

    public void setActivePromotions(int activePromotions) {
        this.activePromotions = activePromotions;
    }

    public int getActiveBanners() {
        return activeBanners;
    }

    public void setActiveBanners(int activeBanners) {
        this.activeBanners = activeBanners;
    }

    public int getActiveVouchers() {
        return activeVouchers;
    }

    public void setActiveVouchers(int activeVouchers) {
        this.activeVouchers = activeVouchers;
    }

    public int getPendingReviews() {
        return pendingReviews;
    }

    public void setPendingReviews(int pendingReviews) {
        this.pendingReviews = pendingReviews;
    }

    public int getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(int totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public int getTotalEmployees() {
        return totalEmployees;
    }

    public void setTotalEmployees(int totalEmployees) {
        this.totalEmployees = totalEmployees;
    }

    public int getLockedAccounts() {
        return lockedAccounts;
    }

    public void setLockedAccounts(int lockedAccounts) {
        this.lockedAccounts = lockedAccounts;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
}
