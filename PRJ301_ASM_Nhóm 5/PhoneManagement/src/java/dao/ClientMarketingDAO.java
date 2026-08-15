package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.CartItem;
import model.CartView;

public class ClientMarketingDAO {

    public List<Map<String, Object>> findActiveBanners(String position, int limit) {
        List<Map<String, Object>> banners = new ArrayList<>();
        String sql = "SELECT TOP (?) BannerID, Title, Subtitle, ImageUrl, LinkUrl, Position, DisplayOrder "
                + "FROM Banners "
                + "WHERE IsDeleted = 0 AND IsActive = 1 "
                + "AND (? = '' OR Position = ?) "
                + "AND (StartAt IS NULL OR StartAt <= SYSDATETIME()) "
                + "AND (EndAt IS NULL OR EndAt >= SYSDATETIME()) "
                + "ORDER BY DisplayOrder ASC, BannerID DESC";
        String safePosition = position == null ? "" : position.trim();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            statement.setString(2, safePosition);
            statement.setString(3, safePosition);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Map<String, Object> banner = new LinkedHashMap<>();
                    banner.put("BannerID", resultSet.getInt("BannerID"));
                    banner.put("Title", resultSet.getString("Title"));
                    banner.put("Subtitle", resultSet.getString("Subtitle"));
                    banner.put("ImageUrl", resultSet.getString("ImageUrl"));
                    banner.put("LinkUrl", resultSet.getString("LinkUrl"));
                    banner.put("Position", resultSet.getString("Position"));
                    banner.put("DisplayOrder", resultSet.getInt("DisplayOrder"));
                    banners.add(banner);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được banner hiển thị", ex);
        }
        return banners;
    }

    public List<Map<String, Object>> findAvailableVouchers(BigDecimal subtotal, int accountID) {
        return findAvailableVouchers(null, subtotal, accountID);
    }

    public List<Map<String, Object>> findAvailableVouchers(CartView cart, int accountID) {
        return findAvailableVouchers(cart, cart == null ? BigDecimal.ZERO : cart.getSubtotal(), accountID);
    }

    private List<Map<String, Object>> findAvailableVouchers(CartView cart, BigDecimal subtotal, int accountID) {
        List<Map<String, Object>> vouchers = new ArrayList<>();
        String sql = "SELECT TOP 50 v.VoucherID, v.VoucherCode, v.VoucherName, v.Description, v.DiscountType, "
                + "v.DiscountValue, v.MaxDiscountAmount, v.MinOrderAmount, v.EndAt, v.ApplyScope, "
                + "v.ProductID, v.VariantID, v.CategoryID, v.BrandID, v.IsPrivate "
                + "FROM Vouchers v "
                + "WHERE v.IsDeleted = 0 AND v.IsActive = 1 "
                + "AND v.StartAt <= SYSDATETIME() AND v.EndAt >= SYSDATETIME() "
                + "AND v.MinOrderAmount <= ? "
                + "AND (v.UsageLimit IS NULL OR v.UsedCount < v.UsageLimit) "
                + "AND (v.IsPrivate = 0 OR EXISTS ("
                + "SELECT 1 FROM VoucherCustomers vc WHERE vc.VoucherID = v.VoucherID AND vc.AccountID = ?"
                + ")) "
                + "AND (v.UsageLimitPerCustomer IS NULL OR ("
                + "SELECT COUNT(*) FROM VoucherUsages vu WHERE vu.VoucherID = v.VoucherID AND vu.AccountID = ?"
                + ") < v.UsageLimitPerCustomer) "
                + "ORDER BY v.MinOrderAmount DESC, v.DiscountValue DESC, v.VoucherID DESC";
        try (Connection connection = new DBContext().getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, safeAmount(subtotal));
            statement.setInt(2, accountID);
            statement.setInt(3, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next() && vouchers.size() < 50) {
                    Map<String, Object> voucher = mapVoucher(resultSet, subtotal, cart);
                    if (appliesToCart(voucher, cart)) {
                        vouchers.add(voucher);
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được voucher khả dụng", ex);
        }
        vouchers.sort((left, right) -> {
            BigDecimal leftDiscount = safeAmount((BigDecimal) left.get("CalculatedDiscount"));
            BigDecimal rightDiscount = safeAmount((BigDecimal) right.get("CalculatedDiscount"));
            int discountOrder = rightDiscount.compareTo(leftDiscount);
            if (discountOrder != 0) {
                return discountOrder;
            }
            BigDecimal leftMinimum = safeAmount((BigDecimal) left.get("MinOrderAmount"));
            BigDecimal rightMinimum = safeAmount((BigDecimal) right.get("MinOrderAmount"));
            return rightMinimum.compareTo(leftMinimum);
        });
        return vouchers;
    }

    public Map<String, Object> findAvailableVoucher(String voucherCode, BigDecimal subtotal, int accountID) {
        return findAvailableVoucher(voucherCode, null, subtotal, accountID);
    }

    public Map<String, Object> findAvailableVoucher(String voucherCode, CartView cart, int accountID) {
        return findAvailableVoucher(voucherCode, cart, cart == null ? BigDecimal.ZERO : cart.getSubtotal(), accountID);
    }

    private Map<String, Object> findAvailableVoucher(String voucherCode, CartView cart, BigDecimal subtotal, int accountID) {
        if (voucherCode == null || voucherCode.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT TOP 1 v.VoucherID, v.VoucherCode, v.VoucherName, v.Description, v.DiscountType, "
                + "v.DiscountValue, v.MaxDiscountAmount, v.MinOrderAmount, v.EndAt, v.ApplyScope, "
                + "v.ProductID, v.VariantID, v.CategoryID, v.BrandID, v.IsPrivate "
                + "FROM Vouchers v "
                + "WHERE v.IsDeleted = 0 AND v.IsActive = 1 "
                + "AND UPPER(v.VoucherCode) = UPPER(?) "
                + "AND v.StartAt <= SYSDATETIME() AND v.EndAt >= SYSDATETIME() "
                + "AND v.MinOrderAmount <= ? "
                + "AND (v.UsageLimit IS NULL OR v.UsedCount < v.UsageLimit) "
                + "AND (v.IsPrivate = 0 OR EXISTS ("
                + "SELECT 1 FROM VoucherCustomers vc WHERE vc.VoucherID = v.VoucherID AND vc.AccountID = ?"
                + ")) "
                + "AND (v.UsageLimitPerCustomer IS NULL OR ("
                + "SELECT COUNT(*) FROM VoucherUsages vu WHERE vu.VoucherID = v.VoucherID AND vu.AccountID = ?"
                + ") < v.UsageLimitPerCustomer)";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, voucherCode.trim());
            statement.setBigDecimal(2, safeAmount(subtotal));
            statement.setInt(3, accountID);
            statement.setInt(4, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Map<String, Object> voucher = mapVoucher(resultSet, subtotal, cart);
                    return appliesToCart(voucher, cart) ? voucher : null;
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được voucher", ex);
        }
        return null;
    }

    public BigDecimal calculateDiscount(Map<String, Object> voucher, BigDecimal subtotal) {
        return calculateDiscount(voucher, subtotal, BigDecimal.ZERO);
    }

    public BigDecimal calculateDiscount(Map<String, Object> voucher, CartView cart) {
        BigDecimal subtotal = cart == null ? BigDecimal.ZERO : cart.getSubtotal();
        return calculateDiscount(voucher, eligibleSubtotal(voucher, cart, subtotal), BigDecimal.ZERO);
    }

    public BigDecimal calculateDiscount(Map<String, Object> voucher, CartView cart, BigDecimal shippingFee) {
        if (isFreeship(voucher)) {
            return calculateDiscount(voucher, cart == null ? BigDecimal.ZERO : cart.getSubtotal(), shippingFee);
        }
        BigDecimal subtotal = cart == null ? BigDecimal.ZERO : cart.getSubtotal();
        return calculateDiscount(voucher, eligibleSubtotal(voucher, cart, subtotal), shippingFee);
    }

    public BigDecimal calculateDiscount(Map<String, Object> voucher, BigDecimal subtotal, BigDecimal shippingFee) {
        if (voucher == null || subtotal == null || subtotal.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        String discountType = String.valueOf(voucher.get("DiscountType"));
        if ("FREESHIP".equalsIgnoreCase(discountType)) {
            return safeAmount(shippingFee).setScale(2, RoundingMode.DOWN);
        }
        BigDecimal discountValue = (BigDecimal) voucher.get("DiscountValue");
        BigDecimal discount = "PERCENT".equalsIgnoreCase(discountType)
                ? subtotal.multiply(discountValue).divide(new BigDecimal("100"), 0, RoundingMode.DOWN)
                : discountValue;
        BigDecimal maxDiscountAmount = (BigDecimal) voucher.get("MaxDiscountAmount");
        if (maxDiscountAmount != null && maxDiscountAmount.signum() > 0 && discount.compareTo(maxDiscountAmount) > 0) {
            discount = maxDiscountAmount;
        }
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        return safeAmount(discount).setScale(2, RoundingMode.DOWN);
    }

    private Map<String, Object> mapVoucher(ResultSet resultSet, BigDecimal subtotal, CartView cart) throws SQLException {
        Map<String, Object> voucher = new LinkedHashMap<>();
        voucher.put("VoucherID", resultSet.getInt("VoucherID"));
        voucher.put("VoucherCode", resultSet.getString("VoucherCode"));
        voucher.put("VoucherName", resultSet.getString("VoucherName"));
        voucher.put("Description", resultSet.getString("Description"));
        voucher.put("DiscountType", resultSet.getString("DiscountType"));
        voucher.put("DiscountValue", resultSet.getBigDecimal("DiscountValue"));
        voucher.put("MaxDiscountAmount", resultSet.getBigDecimal("MaxDiscountAmount"));
        voucher.put("MinOrderAmount", resultSet.getBigDecimal("MinOrderAmount"));
        voucher.put("EndAt", resultSet.getTimestamp("EndAt"));
        voucher.put("ApplyScope", resultSet.getString("ApplyScope"));
        voucher.put("ProductID", nullableInt(resultSet, "ProductID"));
        voucher.put("VariantID", nullableInt(resultSet, "VariantID"));
        voucher.put("CategoryID", nullableInt(resultSet, "CategoryID"));
        voucher.put("BrandID", nullableInt(resultSet, "BrandID"));
        voucher.put("IsPrivate", resultSet.getBoolean("IsPrivate"));
        BigDecimal discountBase = eligibleSubtotal(voucher, cart, subtotal);
        voucher.put("EligibleSubtotal", discountBase);
        voucher.put("CalculatedDiscount", isFreeship(voucher)
                ? BigDecimal.ZERO
                : calculateDiscount(voucher, discountBase));
        return voucher;
    }

    private boolean appliesToCart(Map<String, Object> voucher, CartView cart) {
        if (cart == null) {
            return true;
        }
        String scope = String.valueOf(voucher.get("ApplyScope"));
        if (scope == null || "ALL".equalsIgnoreCase(scope) || "null".equalsIgnoreCase(scope)) {
            return true;
        }
        Integer targetProductID = numberValue(voucher.get("ProductID"));
        Integer targetVariantID = numberValue(voucher.get("VariantID"));
        Integer targetCategoryID = numberValue(voucher.get("CategoryID"));
        Integer targetBrandID = numberValue(voucher.get("BrandID"));
        for (CartItem item : cart.getItems()) {
            if ("PRODUCT".equalsIgnoreCase(scope) && targetProductID != null && item.getProductID() == targetProductID) {
                return true;
            }
            if ("VARIANT".equalsIgnoreCase(scope) && targetVariantID != null && item.getVariantID() == targetVariantID) {
                return true;
            }
            if ("CATEGORY".equalsIgnoreCase(scope) && targetCategoryID != null && item.getCategoryID() == targetCategoryID) {
                return true;
            }
            if ("BRAND".equalsIgnoreCase(scope) && targetBrandID != null && item.getBrandID() == targetBrandID) {
                return true;
            }
        }
        return false;
    }

    private BigDecimal eligibleSubtotal(Map<String, Object> voucher, CartView cart, BigDecimal subtotal) {
        if (voucher == null || cart == null) {
            return safeAmount(subtotal);
        }
        String scope = String.valueOf(voucher.get("ApplyScope"));
        if (scope == null || "ALL".equalsIgnoreCase(scope) || "null".equalsIgnoreCase(scope)) {
            return safeAmount(subtotal);
        }
        BigDecimal eligibleSubtotal = BigDecimal.ZERO;
        for (CartItem item : cart.getItems()) {
            if (matchesScope(voucher, item)) {
                eligibleSubtotal = eligibleSubtotal.add(item.getLineTotal());
            }
        }
        return safeAmount(eligibleSubtotal);
    }

    private boolean matchesScope(Map<String, Object> voucher, CartItem item) {
        if (voucher == null || item == null) {
            return false;
        }
        String scope = String.valueOf(voucher.get("ApplyScope"));
        Integer targetProductID = numberValue(voucher.get("ProductID"));
        Integer targetVariantID = numberValue(voucher.get("VariantID"));
        Integer targetCategoryID = numberValue(voucher.get("CategoryID"));
        Integer targetBrandID = numberValue(voucher.get("BrandID"));
        if ("PRODUCT".equalsIgnoreCase(scope)) {
            return targetProductID != null && item.getProductID() == targetProductID;
        }
        if ("VARIANT".equalsIgnoreCase(scope)) {
            return targetVariantID != null && item.getVariantID() == targetVariantID;
        }
        if ("CATEGORY".equalsIgnoreCase(scope)) {
            return targetCategoryID != null && item.getCategoryID() == targetCategoryID;
        }
        if ("BRAND".equalsIgnoreCase(scope)) {
            return targetBrandID != null && item.getBrandID() == targetBrandID;
        }
        return true;
    }

    private boolean isFreeship(Map<String, Object> voucher) {
        return voucher != null && "FREESHIP".equalsIgnoreCase(String.valueOf(voucher.get("DiscountType")));
    }

    private Integer nullableInt(ResultSet resultSet, String column) throws SQLException {
        int value = resultSet.getInt(column);
        return resultSet.wasNull() ? null : value;
    }

    private Integer numberValue(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : null;
    }

    private BigDecimal safeAmount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value.max(BigDecimal.ZERO);
    }
}
