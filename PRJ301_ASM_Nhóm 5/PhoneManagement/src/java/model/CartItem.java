package model;

import java.math.BigDecimal;

public class CartItem {

    private int cartItemID;
    private int variantID;
    private int productID;
    private int categoryID;
    private int brandID;
    private String productName;
    private String variantName;
    private String sku;
    private String imageUrl;
    private BigDecimal originalUnitPrice;
    private BigDecimal unitPrice;
    private int quantity;
    private int stock;

    public int getCartItemID() {
        return cartItemID;
    }

    public void setCartItemID(int cartItemID) {
        this.cartItemID = cartItemID;
    }

    public int getVariantID() {
        return variantID;
    }

    public void setVariantID(int variantID) {
        this.variantID = variantID;
    }

    public int getProductID() {
        return productID;
    }

    public void setProductID(int productID) {
        this.productID = productID;
    }

    public int getCategoryID() {
        return categoryID;
    }

    public void setCategoryID(int categoryID) {
        this.categoryID = categoryID;
    }

    public int getBrandID() {
        return brandID;
    }

    public void setBrandID(int brandID) {
        this.brandID = brandID;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getVariantName() {
        return variantName;
    }

    public void setVariantName(String variantName) {
        this.variantName = variantName;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getOriginalUnitPrice() {
        return originalUnitPrice == null ? unitPrice : originalUnitPrice;
    }

    public void setOriginalUnitPrice(BigDecimal originalUnitPrice) {
        this.originalUnitPrice = originalUnitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal getOriginalLineTotal() {
        BigDecimal originalPrice = getOriginalUnitPrice();
        return originalPrice == null ? BigDecimal.ZERO : originalPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal getPromotionSavings() {
        BigDecimal savings = getOriginalLineTotal().subtract(getLineTotal());
        return savings.signum() > 0 ? savings : BigDecimal.ZERO;
    }

    public boolean isPromotionApplied() {
        return getPromotionSavings().signum() > 0;
    }
}
