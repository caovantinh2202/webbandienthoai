package model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class ProductSummary {

    private static final int HOT_SOLD_THRESHOLD = 10;

    private int productID;
    private String productName;
    private String slug;
    private String categoryName;
    private String brandName;
    private String imageUrl;
    private BigDecimal price;
    private BigDecimal oldPrice;
    private int totalStock;
    private int soldQuantity;
    private int defaultVariantID;
    private double averageRating;
    private int reviewCount;
    private boolean wishlisted;
    private Timestamp createdAt;

    public int getProductID() {
        return productID;
    }

    public void setProductID(int productID) {
        this.productID = productID;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getOldPrice() {
        return oldPrice;
    }

    public void setOldPrice(BigDecimal oldPrice) {
        this.oldPrice = oldPrice;
    }

    public int getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(int totalStock) {
        this.totalStock = totalStock;
    }

    public int getSoldQuantity() {
        return soldQuantity;
    }

    public void setSoldQuantity(int soldQuantity) {
        this.soldQuantity = soldQuantity;
    }

    public int getDefaultVariantID() {
        return defaultVariantID;
    }

    public void setDefaultVariantID(int defaultVariantID) {
        this.defaultVariantID = defaultVariantID;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public int getRoundedRating() {
        return (int) Math.round(averageRating);
    }

    public boolean isWishlisted() {
        return wishlisted;
    }

    public void setWishlisted(boolean wishlisted) {
        this.wishlisted = wishlisted;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isNewArrival() {
        return createdAt != null
                && !createdAt.toInstant().isBefore(Instant.now().minus(7, ChronoUnit.DAYS));
    }

    public boolean isSale() {
        return oldPrice != null
                && price != null
                && oldPrice.compareTo(price) > 0;
    }

    public boolean isHot() {
        return soldQuantity >= HOT_SOLD_THRESHOLD;
    }

    public String getBadgeLabel() {
        if (isSale()) {
            return "Sale";
        }
        if (isHot()) {
            return "Hot";
        }
        if (isNewArrival()) {
            return "New";
        }
        return "";
    }

    public String getBadgeClass() {
        if (isSale()) {
            return "product-tag-sale";
        }
        if (isHot()) {
            return "product-tag-hot";
        }
        if (isNewArrival()) {
            return "product-tag-new";
        }
        return "";
    }
}
