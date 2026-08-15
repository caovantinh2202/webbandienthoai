package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.AdminPage;

public class AdminMarketingDAO extends AdminBaseDAO {

    private static final int DEFAULT_PAGE_SIZE = 5;

    public AdminPage<Map<String, Object>> listBanners(String keyword, String status, String position,
            String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("title", "b.Title");
        sorts.put("position", "b.Position");
        sorts.put("display", "b.DisplayOrder");
        sorts.put("status", "b.IsActive");
        sorts.put("created", "b.CreatedAt");
        String sortKey = sortKey(sort, sorts, "display");
        String orderBy = resolveSort(sort, sorts, "display") + " " + safeDirection(direction) + ", b.BannerID DESC";
        String from = " FROM Banners b WHERE b.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (b.Title LIKE ? OR b.Subtitle LIKE ? OR b.LinkUrl LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if ("live".equalsIgnoreCase(status)) {
            from += "AND b.IsActive = 1 "
                    + "AND (b.StartAt IS NULL OR b.StartAt <= SYSDATETIME()) "
                    + "AND (b.EndAt IS NULL OR b.EndAt >= SYSDATETIME()) ";
        } else if ("upcoming".equalsIgnoreCase(status)) {
            from += "AND b.IsActive = 1 AND b.StartAt IS NOT NULL AND b.StartAt > SYSDATETIME() ";
        } else if ("expired".equalsIgnoreCase(status)) {
            from += "AND b.IsActive = 1 AND b.EndAt IS NOT NULL AND b.EndAt < SYSDATETIME() ";
        } else if ("1".equals(status) || "0".equals(status)) {
            from += "AND b.IsActive = ? ";
            params.add(Boolean.valueOf("1".equals(status)));
        }
        if (position != null && !position.trim().isEmpty()) {
            from += "AND b.Position = ? ";
            params.add(position.trim());
        }
        String select = "SELECT b.BannerID, b.Title, b.Subtitle, b.ImageUrl, b.LinkUrl, b.Position, b.DisplayOrder, "
                + "b.StartAt, b.EndAt, b.IsActive, "
                + "CASE WHEN b.IsActive = 0 THEN N'Đang tắt' "
                + "WHEN b.StartAt IS NOT NULL AND b.StartAt > SYSDATETIME() THEN N'Sắp chạy' "
                + "WHEN b.EndAt IS NOT NULL AND b.EndAt < SYSDATETIME() THEN N'Hết lịch' "
                + "ELSE N'Đang hiển thị' END AS RuntimeStatus, "
                + "CASE WHEN b.IsActive = 0 THEN N'text-bg-secondary' "
                + "WHEN b.StartAt IS NOT NULL AND b.StartAt > SYSDATETIME() THEN N'text-bg-warning' "
                + "WHEN b.EndAt IS NOT NULL AND b.EndAt < SYSDATETIME() THEN N'text-bg-danger' "
                + "ELSE N'text-bg-success' END AS RuntimeStatusClass "
                + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findBanner(int id) {
        return findOne("SELECT BannerID, Title, Subtitle, ImageUrl, LinkUrl, Position, DisplayOrder, StartAt, EndAt, IsActive "
                + "FROM Banners WHERE BannerID = ? AND IsDeleted = 0", id);
    }

    public int countActiveBannersInSlot(String position, String startAt, String endAt, int excludeID) {
        String sql = "SELECT COUNT(*) AS Total FROM Banners "
                + "WHERE IsDeleted = 0 AND IsActive = 1 AND Position = ? AND BannerID <> ? "
                + "AND (StartAt IS NULL OR StartAt <= ?) "
                + "AND (EndAt IS NULL OR EndAt >= ?)";
        String safeStart = startAt == null || startAt.trim().isEmpty() ? "1900-01-01 00:00:00" : startAt.trim();
        String safeEnd = endAt == null || endAt.trim().isEmpty() ? "9999-12-31 23:59:59" : endAt.trim();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, emptyDefault(position, "HOME_TOP"));
            statement.setInt(2, Math.max(0, excludeID));
            statement.setString(3, safeEnd);
            statement.setString(4, safeStart);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("Total") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không kiểm tra được số lượng banner đang hiển thị", ex);
        }
    }

    public void saveBanner(int id, String title, String subtitle, String imageUrl, String linkUrl,
            String position, int displayOrder, String startAt, String endAt, boolean active, int accountID) {
        if (id > 0) {
            update("UPDATE Banners SET Title = ?, Subtitle = ?, ImageUrl = ?, LinkUrl = ?, Position = ?, DisplayOrder = ?, "
                    + "StartAt = ?, EndAt = ?, IsActive = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE BannerID = ?",
                    ps -> {
                        ps.setString(1, title);
                        ps.setString(2, subtitle);
                        ps.setString(3, imageUrl);
                        ps.setString(4, linkUrl);
                        ps.setString(5, emptyDefault(position, "HOME_TOP"));
                        ps.setInt(6, displayOrder);
                        setNullableDateTime(ps, 7, startAt);
                        setNullableDateTime(ps, 8, endAt);
                        ps.setBoolean(9, active);
                        ps.setInt(10, accountID);
                        ps.setInt(11, id);
                    });
            log(accountID, "UPDATE_BANNER", "Banners", id, "Cập nhật banner " + title);
            return;
        }
        update("INSERT INTO Banners (Title, Subtitle, ImageUrl, LinkUrl, Position, DisplayOrder, StartAt, EndAt, IsActive, CreatedBy) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                ps -> {
                    ps.setString(1, title);
                    ps.setString(2, subtitle);
                    ps.setString(3, imageUrl);
                    ps.setString(4, linkUrl);
                    ps.setString(5, emptyDefault(position, "HOME_TOP"));
                    ps.setInt(6, displayOrder);
                    setNullableDateTime(ps, 7, startAt);
                    setNullableDateTime(ps, 8, endAt);
                    ps.setBoolean(9, active);
                    ps.setInt(10, accountID);
                });
            log(accountID, "CREATE_BANNER", "Banners", null, "Tạo banner " + title);
    }

    public void softDeleteBanner(int id, int accountID) {
        update("UPDATE Banners SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE BannerID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
        log(accountID, "DELETE_BANNER", "Banners", id, "Xóa mềm banner");
    }

    public AdminPage<Map<String, Object>> listPromotions(String keyword, String status, String type,
            String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("name", "p.PromotionName");
        sorts.put("type", "p.PromotionType");
        sorts.put("value", "p.DiscountValue");
        sorts.put("status", "p.IsActive");
        sorts.put("created", "p.CreatedAt");
        String sortKey = sortKey(sort, sorts, "created");
        String orderBy = resolveSort(sort, sorts, "created") + " " + safeDirection(direction) + ", p.PromotionID DESC";
        String from = promotionFrom();
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (p.PromotionName LIKE ? OR p.Description LIKE ? OR pr.ProductName LIKE ? OR c.CategoryName LIKE ? OR b.BrandName LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if ("active".equalsIgnoreCase(status) || "1".equals(status)) {
            from += "AND p.IsActive = 1 AND (p.EndAt IS NULL OR p.EndAt >= SYSDATETIME()) ";
        } else if ("expired".equalsIgnoreCase(status)) {
            from += "AND p.IsActive = 1 AND p.EndAt IS NOT NULL AND p.EndAt < SYSDATETIME() ";
        } else if ("paused".equalsIgnoreCase(status) || "0".equals(status)) {
            from += "AND p.IsActive = 0 ";
        }
        if (type != null && !type.trim().isEmpty()) {
            from += "AND p.PromotionType = ? ";
            params.add(type.trim());
        }
        String select = "SELECT p.PromotionID, p.PromotionName, p.Description, p.PromotionType, p.DiscountType, p.DiscountValue, "
                + "p.ProductID, p.VariantID, p.CategoryID, p.BrandID, pr.ProductName, v.VariantName, c.CategoryName, b.BrandName, "
                + "p.StartAt, p.EndAt, p.IsActive, "
                + "CASE WHEN p.IsActive = 0 THEN N'Paused' "
                + "WHEN p.EndAt IS NOT NULL AND p.EndAt < SYSDATETIME() THEN N'Expired' "
                + "ELSE N'Active' END AS MarketingStatus " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findPromotion(int id) {
        return findOne("SELECT PromotionID, PromotionName, Description, PromotionType, DiscountType, DiscountValue, "
                + "ProductID, VariantID, CategoryID, BrandID, StartAt, EndAt, IsActive "
                + "FROM Promotions WHERE PromotionID = ? AND IsDeleted = 0", id);
    }

    public void savePromotion(int id, String name, String description, String promotionType, String discountType,
            BigDecimal discountValue, Integer productID, Integer variantID, Integer categoryID, Integer brandID,
            String startAt, String endAt, boolean active, int accountID) {
        if (id > 0) {
            update("UPDATE Promotions SET PromotionName = ?, Description = ?, PromotionType = ?, DiscountType = ?, DiscountValue = ?, "
                    + "ProductID = ?, VariantID = ?, CategoryID = ?, BrandID = ?, StartAt = ?, EndAt = ?, IsActive = ?, "
                    + "UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE PromotionID = ?",
                    ps -> bindPromotion(ps, name, description, promotionType, discountType, discountValue,
                            productID, variantID, categoryID, brandID, startAt, endAt, active, accountID, id));
            log(accountID, "UPDATE_PROMOTION", "Promotions", id, "Cập nhật khuyến mãi " + name);
            return;
        }
        update("INSERT INTO Promotions (PromotionName, Description, PromotionType, DiscountType, DiscountValue, ProductID, VariantID, "
                + "CategoryID, BrandID, StartAt, EndAt, IsActive, CreatedBy) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                ps -> bindPromotion(ps, name, description, promotionType, discountType, discountValue,
                        productID, variantID, categoryID, brandID, startAt, endAt, active, accountID, null));
        log(accountID, "CREATE_PROMOTION", "Promotions", null, "Tạo khuyến mãi " + name);
    }

    public void softDeletePromotion(int id, int accountID) {
        update("UPDATE Promotions SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE PromotionID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
        log(accountID, "DELETE_PROMOTION", "Promotions", id, "Xóa mềm khuyến mãi");
    }

    public AdminPage<Map<String, Object>> listVouchers(String keyword, String status, String discountType,
            String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("code", "v.VoucherCode");
        sorts.put("value", "v.DiscountValue");
        sorts.put("used", "v.UsedCount");
        sorts.put("status", "v.IsActive");
        sorts.put("created", "v.CreatedAt");
        String sortKey = sortKey(sort, sorts, "created");
        String orderBy = resolveSort(sort, sorts, "created") + " " + safeDirection(direction) + ", v.VoucherID DESC";
        String from = voucherFrom();
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (v.VoucherCode LIKE ? OR v.VoucherName LIKE ? OR v.Description LIKE ? OR pr.ProductName LIKE ? "
                    + "OR pv.VariantName LIKE ? OR c.CategoryName LIKE ? OR b.BrandName LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if ("active".equalsIgnoreCase(status) || "1".equals(status)) {
            from += "AND v.IsActive = 1 AND (v.EndAt IS NULL OR v.EndAt >= SYSDATETIME()) ";
        } else if ("expired".equalsIgnoreCase(status)) {
            from += "AND v.IsActive = 1 AND v.EndAt IS NOT NULL AND v.EndAt < SYSDATETIME() ";
        } else if ("paused".equalsIgnoreCase(status) || "0".equals(status)) {
            from += "AND v.IsActive = 0 ";
        }
        if (discountType != null && !discountType.trim().isEmpty()) {
            from += "AND v.DiscountType = ? ";
            params.add(discountType.trim());
        }
        String select = "SELECT v.VoucherID, v.VoucherCode, v.VoucherName, v.Description, v.DiscountType, "
                + "v.DiscountValue, v.MaxDiscountAmount, v.MinOrderAmount, v.UsageLimit, v.UsedCount, "
                + "v.UsageLimitPerCustomer, v.ApplyScope, v.ProductID, v.VariantID, v.CategoryID, v.BrandID, "
                + "v.IsPrivate, pr.ProductName, pv.VariantName, c.CategoryName, b.BrandName, v.StartAt, v.EndAt, v.IsActive, "
                + "CASE WHEN v.IsActive = 0 THEN N'Paused' "
                + "WHEN v.EndAt IS NOT NULL AND v.EndAt < SYSDATETIME() THEN N'Expired' "
                + "ELSE N'Active' END AS MarketingStatus " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findVoucher(int id) {
        return findOne("SELECT VoucherID, VoucherCode, VoucherName, Description, DiscountType, DiscountValue, MaxDiscountAmount, "
                + "MinOrderAmount, UsageLimit, UsedCount, UsageLimitPerCustomer, ApplyScope, ProductID, VariantID, CategoryID, "
                + "BrandID, IsPrivate, StartAt, EndAt, IsActive FROM Vouchers WHERE VoucherID = ? AND IsDeleted = 0", id);
    }

    public List<Integer> findVoucherCustomerIDs(int voucherID) {
        List<Integer> ids = new ArrayList<>();
        if (voucherID <= 0) {
            return ids;
        }
        List<Map<String, Object>> rows = query("SELECT AccountID FROM VoucherCustomers WHERE VoucherID = ? ORDER BY AccountID",
                List.of(voucherID));
        for (Map<String, Object> row : rows) {
            Object value = row.get("AccountID");
            if (value instanceof Number) {
                ids.add(((Number) value).intValue());
            }
        }
        return ids;
    }

    public List<Map<String, Object>> listCustomerOptions() {
        return query("SELECT a.AccountID AS id, a.FullName AS name, a.Email AS email, a.Phone AS phone "
                + "FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "WHERE a.IsDeleted = 0 AND a.IsActive = 1 AND r.RoleName = N'Customer' "
                + "ORDER BY a.FullName, a.Email", new ArrayList<>());
    }

    public boolean voucherCodeExists(String code, int excludedID) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        List<Object> params = new ArrayList<>();
        params.add(code.trim());
        String sql = "SELECT COUNT(*) AS Total FROM Vouchers WHERE VoucherCode = ?";
        if (excludedID > 0) {
            sql += " AND VoucherID <> ?";
            params.add(excludedID);
        }
        return count(sql, params) > 0;
    }

    public void saveVoucher(int id, String code, String name, String description, String discountType, BigDecimal discountValue,
            BigDecimal maxDiscountAmount, BigDecimal minOrderAmount, Integer usageLimit, Integer usageLimitPerCustomer,
            String applyScope, Integer productID, Integer variantID, Integer categoryID, Integer brandID,
            boolean privateVoucher, List<Integer> customerIDs, String startAt, String endAt, boolean active, int accountID) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                int savedID = id;
                if (id > 0) {
                    try (PreparedStatement ps = connection.prepareStatement(
                            "UPDATE Vouchers SET VoucherCode = ?, VoucherName = ?, Description = ?, DiscountType = ?, DiscountValue = ?, "
                            + "MaxDiscountAmount = ?, MinOrderAmount = ?, UsageLimit = ?, UsageLimitPerCustomer = ?, ApplyScope = ?, "
                            + "ProductID = ?, VariantID = ?, CategoryID = ?, BrandID = ?, IsPrivate = ?, StartAt = ?, EndAt = ?, IsActive = ?, "
                            + "UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE VoucherID = ?")) {
                        bindVoucher(ps, code, name, description, discountType, discountValue, maxDiscountAmount, minOrderAmount,
                                usageLimit, usageLimitPerCustomer, applyScope, productID, variantID, categoryID, brandID,
                                privateVoucher, startAt, endAt, active, accountID, id);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = connection.prepareStatement(
                            "INSERT INTO Vouchers (VoucherCode, VoucherName, Description, DiscountType, DiscountValue, MaxDiscountAmount, "
                            + "MinOrderAmount, UsageLimit, UsageLimitPerCustomer, ApplyScope, ProductID, VariantID, CategoryID, BrandID, "
                            + "IsPrivate, StartAt, EndAt, IsActive, CreatedBy) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        bindVoucher(ps, code, name, description, discountType, discountValue, maxDiscountAmount, minOrderAmount,
                                usageLimit, usageLimitPerCustomer, applyScope, productID, variantID, categoryID, brandID,
                                privateVoucher, startAt, endAt, active, accountID, null);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) {
                                savedID = keys.getInt(1);
                            }
                        }
                    }
                }
                saveVoucherCustomers(connection, savedID, privateVoucher, customerIDs);
                log(connection, accountID, id > 0 ? "UPDATE_VOUCHER" : "CREATE_VOUCHER", "Vouchers",
                        id > 0 ? id : savedID, (id > 0 ? "Cập nhật voucher " : "Tạo voucher ") + code);
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không lưu được voucher", ex);
        }
    }

    public void softDeleteVoucher(int id, int accountID) {
        update("UPDATE Vouchers SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE VoucherID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
        log(accountID, "DELETE_VOUCHER", "Vouchers", id, "Xóa mềm voucher");
    }

    public AdminPage<Map<String, Object>> listReviews(String keyword, String status, Integer rating,
            String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("created", "r.CreatedAt");
        sorts.put("rating", "r.Rating");
        sorts.put("status", "r.IsDeleted");
        sorts.put("product", "p.ProductName");
        String sortKey = sortKey(sort, sorts, "created");
        String orderBy = resolveSort(sort, sorts, "created") + " " + safeDirection(direction) + ", r.ReviewID DESC";
        String from = " FROM Reviews r "
                + "INNER JOIN Accounts a ON a.AccountID = r.AccountID "
                + "INNER JOIN Products p ON p.ProductID = r.ProductID "
                + "LEFT JOIN ProductVariants v ON v.VariantID = r.VariantID "
                + "OUTER APPLY ("
                + " SELECT TOP 1 pi.ImageUrl FROM ProductImages pi "
                + " WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 AND pi.IsActive = 1 "
                + " ORDER BY pi.IsMain DESC, pi.DisplayOrder, pi.ImageID"
                + ") productImage "
                + "OUTER APPLY (SELECT COUNT(*) AS ImageCount FROM ReviewImages ri WHERE ri.ReviewID = r.ReviewID AND ri.IsDeleted = 0) img "
                + "WHERE 1 = 1 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (a.FullName LIKE ? OR a.Email LIKE ? OR p.ProductName LIKE ? OR r.Comment LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if ("visible".equalsIgnoreCase(status)) {
            from += "AND r.IsDeleted = 0 ";
        } else if ("hidden".equalsIgnoreCase(status)) {
            from += "AND r.IsDeleted = 1 ";
        }
        if (rating != null) {
            from += "AND r.Rating = ? ";
            params.add(rating);
        }
        String select = "SELECT r.ReviewID, r.AccountID, a.FullName, a.Email, r.ProductID, p.ProductName, r.VariantID, "
                + "v.VariantName, COALESCE(productImage.ImageUrl, 'product-1.png') AS ProductImageUrl, r.OrderDetailID, "
                + "r.Rating, r.Comment, r.ReviewStatus, r.CreatedAt, r.IsDeleted, img.ImageCount " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        AdminPage<Map<String, Object>> pageData = page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
        for (Map<String, Object> review : pageData.getItems()) {
            enrichReviewText(review);
        }
        return pageData;
    }

    public List<Map<String, Object>> findReviewImages(int reviewID) {
        return query("SELECT ReviewImageID, ReviewID, ImageUrl, DisplayOrder FROM ReviewImages "
                + "WHERE ReviewID = ? AND IsDeleted = 0 ORDER BY DisplayOrder, ReviewImageID", List.of(reviewID));
    }

    public Map<String, Object> findReviewDetail(int reviewID) {
        Map<String, Object> review = findOne("SELECT r.ReviewID, r.AccountID, a.FullName, a.Email, r.ProductID, p.ProductName, "
                + "r.VariantID, v.VariantName, COALESCE(productImage.ImageUrl, 'product-1.png') AS ProductImageUrl, "
                + "r.OrderDetailID, r.Rating, r.Comment, r.ReviewStatus, r.CreatedAt, r.DeletedAt, r.IsDeleted, "
                + "deleter.FullName AS DeletedByName "
                + "FROM Reviews r "
                + "INNER JOIN Accounts a ON a.AccountID = r.AccountID "
                + "INNER JOIN Products p ON p.ProductID = r.ProductID "
                + "LEFT JOIN ProductVariants v ON v.VariantID = r.VariantID "
                + "LEFT JOIN Accounts deleter ON deleter.AccountID = r.DeletedBy "
                + "OUTER APPLY ("
                + " SELECT TOP 1 pi.ImageUrl FROM ProductImages pi "
                + " WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 AND pi.IsActive = 1 "
                + " ORDER BY pi.IsMain DESC, pi.DisplayOrder, pi.ImageID"
                + ") productImage "
                + "WHERE r.ReviewID = ?", reviewID);
        if (!review.isEmpty()) {
            enrichReviewText(review);
        }
        return review;
    }

    public List<Map<String, Object>> findReviewImagesForAdmin(int reviewID) {
        return query("SELECT ReviewImageID, ReviewID, ImageUrl, DisplayOrder, IsDeleted, DeletedAt "
                + "FROM ReviewImages WHERE ReviewID = ? ORDER BY DisplayOrder, ReviewImageID", List.of(reviewID));
    }

    public void updateReviewStatus(int reviewID, String status, int accountID) {
        String safeStatus = "Rejected".equals(status) ? "Rejected" : "Approved";
        update("UPDATE Reviews SET ReviewStatus = ?, ApprovedBy = ?, ApprovedAt = CASE WHEN ? = N'Approved' THEN SYSDATETIME() ELSE ApprovedAt END, "
                + "UpdatedAt = SYSDATETIME() WHERE ReviewID = ?",
                ps -> {
                    ps.setString(1, safeStatus);
                    ps.setInt(2, accountID);
                    ps.setString(3, safeStatus);
                    ps.setInt(4, reviewID);
                });
        log(accountID, "UPDATE_REVIEW_STATUS", "Reviews", reviewID, "Cập nhật trạng thái review " + safeStatus);
    }

    public void softDeleteReview(int reviewID, int accountID) {
        toggleReviewVisibility(reviewID, true, accountID);
    }

    public void toggleReviewVisibility(int reviewID, boolean hidden, int accountID) {
        if (hidden) {
            update("UPDATE Reviews SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ?, UpdatedAt = SYSDATETIME() WHERE ReviewID = ?",
                    ps -> {
                        ps.setInt(1, accountID);
                        ps.setInt(2, reviewID);
                    });
            log(accountID, "HIDE_REVIEW", "Reviews", reviewID, "Ẩn đánh giá");
            return;
        }
        update("UPDATE Reviews SET ReviewStatus = N'Approved', IsDeleted = 0, DeletedAt = NULL, DeletedBy = NULL, UpdatedAt = SYSDATETIME() WHERE ReviewID = ?",
                ps -> ps.setInt(1, reviewID));
        log(accountID, "SHOW_REVIEW", "Reviews", reviewID, "Hiện lại đánh giá");
    }

    public void softDeleteReviewImage(int reviewImageID, int accountID) {
        update("UPDATE ReviewImages SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE ReviewImageID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, reviewImageID);
                });
        log(accountID, "HIDE_REVIEW_IMAGE", "ReviewImages", reviewImageID, "Ẩn ảnh review");
    }

    public void toggleReviewImageVisibility(int reviewImageID, boolean hidden, int accountID) {
        if (hidden) {
            update("UPDATE ReviewImages SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE ReviewImageID = ?",
                    ps -> {
                        ps.setInt(1, accountID);
                        ps.setInt(2, reviewImageID);
                    });
            log(accountID, "HIDE_REVIEW_IMAGE", "ReviewImages", reviewImageID, "Ẩn ảnh review");
            return;
        }
        update("UPDATE ReviewImages SET IsDeleted = 0, DeletedAt = NULL, DeletedBy = NULL WHERE ReviewImageID = ?",
                ps -> ps.setInt(1, reviewImageID));
        log(accountID, "SHOW_REVIEW_IMAGE", "ReviewImages", reviewImageID, "Hiện lại ảnh review");
    }

    private void enrichReviewText(Map<String, Object> review) {
        Object value = review.get("Comment");
        String comment = value == null ? "" : value.toString();
        String normalized = comment.replace("\r\n", "\n").replace('\r', '\n').trim();
        String title = "";
        String body = normalized;
        String[] parts = normalized.split("\\n\\s*\\n", 2);
        if (parts.length == 2) {
            title = parts[0].trim();
            body = parts[1].trim();
        }
        review.put("ReviewTitle", title);
        review.put("ReviewBody", body);
    }

    public List<Map<String, Object>> bannerSummaryCards() {
        Map<String, Object> counts = querySingle("SELECT COUNT(*) AS Total, SUM(CASE WHEN IsActive = 1 THEN 1 ELSE 0 END) AS Active, "
                + "SUM(CASE WHEN IsActive = 0 THEN 1 ELSE 0 END) AS Inactive, SUM(CASE WHEN StartAt > SYSDATETIME() THEN 1 ELSE 0 END) AS Upcoming "
                + "FROM Banners WHERE IsDeleted = 0");
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("Total"), "Tổng banner", "bg-info", "bi-images", "/admin/banners", "Xem tất cả"));
        cards.add(summaryCard(counts.get("Active"), "Đang bật", "bg-success", "bi-eye-fill", "/admin/banners?status=1", "Đang hiển thị"));
        cards.add(summaryCard(counts.get("Inactive"), "Đang tắt", "bg-danger", "bi-eye-slash-fill", "/admin/banners?status=0", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("Upcoming"), "Sắp chạy", "bg-warning", "bi-calendar-event", "/admin/banners", "Kiểm tra lịch"));
        return cards;
    }

    public List<Map<String, Object>> promotionSummaryCards() {
        Map<String, Object> counts = querySingle("SELECT COUNT(*) AS Total, SUM(CASE WHEN IsActive = 1 AND (EndAt IS NULL OR EndAt >= SYSDATETIME()) THEN 1 ELSE 0 END) AS Active, "
                + "SUM(CASE WHEN IsActive = 0 THEN 1 ELSE 0 END) AS Paused, SUM(CASE WHEN IsActive = 1 AND EndAt IS NOT NULL AND EndAt < SYSDATETIME() THEN 1 ELSE 0 END) AS Expired "
                + "FROM Promotions WHERE IsDeleted = 0");
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("Total"), "Tổng khuyến mãi", "bg-info", "bi-percent", "/admin/promotions", "Xem tất cả"));
        cards.add(summaryCard(counts.get("Active"), "Hoạt động", "bg-success", "bi-play-circle-fill", "/admin/promotions?status=active", "Đang bật"));
        cards.add(summaryCard(counts.get("Paused"), "Tạm ngưng", "bg-warning", "bi-pause-circle-fill", "/admin/promotions?status=paused", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("Expired"), "Hết hạn", "bg-danger", "bi-clock-history", "/admin/promotions?status=expired", "Rà soát"));
        return cards;
    }

    public List<Map<String, Object>> voucherSummaryCards() {
        Map<String, Object> counts = querySingle("SELECT COUNT(*) AS Total, SUM(CASE WHEN IsActive = 1 AND (EndAt IS NULL OR EndAt >= SYSDATETIME()) THEN 1 ELSE 0 END) AS Active, "
                + "SUM(UsedCount) AS UsedCount, SUM(CASE WHEN IsPrivate = 1 THEN 1 ELSE 0 END) AS PrivateCount FROM Vouchers WHERE IsDeleted = 0");
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("Total"), "Tổng voucher", "bg-info", "bi-ticket-perforated", "/admin/vouchers", "Xem tất cả"));
        cards.add(summaryCard(counts.get("Active"), "Hoạt động", "bg-success", "bi-check-circle-fill", "/admin/vouchers?status=active", "Đang bật"));
        cards.add(summaryCard(counts.get("UsedCount"), "Lượt sử dụng", "bg-primary", "bi-bag-check-fill", "/admin/vouchers", "Xem thống kê"));
        cards.add(summaryCard(counts.get("PrivateCount"), "Voucher riêng tư", "bg-warning", "bi-person-lock", "/admin/vouchers", "Theo khách"));
        return cards;
    }

    public List<Map<String, Object>> reviewSummaryCards() {
        Map<String, Object> counts = querySingle("SELECT COUNT(*) AS Total, SUM(CASE WHEN IsDeleted = 0 THEN 1 ELSE 0 END) AS Visible, "
                + "SUM(CASE WHEN IsDeleted = 1 THEN 1 ELSE 0 END) AS Hidden, SUM(CASE WHEN Rating = 5 THEN 1 ELSE 0 END) AS FiveStar "
                + "FROM Reviews");
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("Total"), "Tổng đánh giá", "bg-info", "bi-chat-square-heart", "/admin/reviews", "Xem tất cả"));
        cards.add(summaryCard(counts.get("Visible"), "Đang hiển thị", "bg-success", "bi-eye-fill", "/admin/reviews?status=visible", "Xem"));
        cards.add(summaryCard(counts.get("Hidden"), "Đã ẩn", "bg-secondary", "bi-eye-slash-fill", "/admin/reviews?status=hidden", "Quản lý"));
        cards.add(summaryCard(counts.get("FiveStar"), "Đánh giá 5 sao", "bg-warning", "bi-star-fill", "/admin/reviews?rating=5", "Xem"));
        return cards;
    }

    private String voucherFrom() {
        return " FROM Vouchers v "
                + "LEFT JOIN Products pr ON pr.ProductID = v.ProductID "
                + "LEFT JOIN ProductVariants pv ON pv.VariantID = v.VariantID "
                + "LEFT JOIN Categories c ON c.CategoryID = v.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = v.BrandID "
                + "WHERE v.IsDeleted = 0 ";
    }

    private String promotionFrom() {
        return " FROM Promotions p "
                + "LEFT JOIN Products pr ON pr.ProductID = p.ProductID "
                + "LEFT JOIN ProductVariants v ON v.VariantID = p.VariantID "
                + "LEFT JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "WHERE p.IsDeleted = 0 ";
    }

    private void bindPromotion(PreparedStatement ps, String name, String description, String promotionType, String discountType,
            BigDecimal discountValue, Integer productID, Integer variantID, Integer categoryID, Integer brandID,
            String startAt, String endAt, boolean active, int accountID, Integer id) throws SQLException {
        ps.setString(1, name);
        ps.setString(2, description);
        ps.setString(3, emptyDefault(promotionType, "ALL"));
        ps.setString(4, emptyDefault(discountType, "PERCENT"));
        ps.setBigDecimal(5, discountValue);
        setNullableInt(ps, 6, productID);
        setNullableInt(ps, 7, variantID);
        setNullableInt(ps, 8, categoryID);
        setNullableInt(ps, 9, brandID);
        ps.setString(10, startAt);
        ps.setString(11, endAt);
        ps.setBoolean(12, active);
        ps.setInt(13, accountID);
        if (id != null) {
            ps.setInt(14, id);
        }
    }

    private void bindVoucher(PreparedStatement ps, String code, String name, String description, String discountType,
            BigDecimal discountValue, BigDecimal maxDiscountAmount, BigDecimal minOrderAmount,
            Integer usageLimit, Integer usageLimitPerCustomer, String applyScope, Integer productID, Integer variantID,
            Integer categoryID, Integer brandID, boolean privateVoucher, String startAt, String endAt,
            boolean active, int accountID, Integer id) throws SQLException {
        ps.setString(1, code);
        ps.setString(2, name);
        ps.setString(3, description);
        ps.setString(4, emptyDefault(discountType, "PERCENT"));
        ps.setBigDecimal(5, discountValue);
        setNullableDecimal(ps, 6, maxDiscountAmount);
        ps.setBigDecimal(7, minOrderAmount);
        setNullableInt(ps, 8, usageLimit);
        setNullableInt(ps, 9, usageLimitPerCustomer);
        ps.setString(10, emptyDefault(applyScope, "ALL"));
        setNullableInt(ps, 11, productID);
        setNullableInt(ps, 12, variantID);
        setNullableInt(ps, 13, categoryID);
        setNullableInt(ps, 14, brandID);
        ps.setBoolean(15, privateVoucher);
        ps.setString(16, startAt);
        ps.setString(17, endAt);
        ps.setBoolean(18, active);
        ps.setInt(19, accountID);
        if (id != null) {
            ps.setInt(20, id);
        }
    }

    private void saveVoucherCustomers(Connection connection, int voucherID, boolean privateVoucher,
            List<Integer> customerIDs) throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement("DELETE FROM VoucherCustomers WHERE VoucherID = ?")) {
            delete.setInt(1, voucherID);
            delete.executeUpdate();
        }
        if (!privateVoucher || customerIDs == null || customerIDs.isEmpty()) {
            return;
        }
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO VoucherCustomers (VoucherID, AccountID) VALUES (?, ?)")) {
            for (Integer customerID : customerIDs) {
                if (customerID == null || customerID <= 0) {
                    continue;
                }
                insert.setInt(1, voucherID);
                insert.setInt(2, customerID);
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    private AdminPage<Map<String, Object>> page(String selectSql, String countSql, List<Object> params, List<Object> countParams,
            String orderBy, String keyword, String sort, String direction, int requestedPage) {
        int page = safePage(requestedPage);
        int total = count(countSql, countParams);
        int offset = (page - 1) * DEFAULT_PAGE_SIZE;
        List<Object> pageParams = new ArrayList<>(params);
        pageParams.add(offset);
        pageParams.add(DEFAULT_PAGE_SIZE);
        String sql = selectSql + " ORDER BY " + orderBy + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        return new AdminPage<>(query(sql, pageParams), page, DEFAULT_PAGE_SIZE, total, keyword, sort, direction, "");
    }

    private List<Map<String, Object>> query(String sql, List<Object> params) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(mapRow(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không truy vấn được dữ liệu marketing", ex);
        }
        return rows;
    }

    private int count(String sql, List<Object> params) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("Total") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không đếm được dữ liệu marketing", ex);
        }
    }

    private Map<String, Object> findOne(String sql, int id) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapRow(resultSet) : new LinkedHashMap<>();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được mục marketing", ex);
        }
    }

    private Map<String, Object> querySingle(String sql) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? mapRow(resultSet) : new LinkedHashMap<>();
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được tổng quan marketing", ex);
        }
    }

    private void update(String sql, StatementBinder binder) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được dữ liệu marketing", ex);
        }
    }

    private void log(int accountID, String action, String table, Integer targetID, String description) {
        update("INSERT INTO ActivityLogs (AccountID, ActionName, TargetTable, TargetID, Description) VALUES (?, ?, ?, ?, ?)",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setString(2, action);
                    ps.setString(3, table);
                    ps.setString(4, targetID == null ? null : targetID.toString());
                    ps.setString(5, description);
                });
    }

    private void log(Connection connection, int accountID, String action, String table, Integer targetID, String description)
            throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO ActivityLogs (AccountID, ActionName, TargetTable, TargetID, Description) VALUES (?, ?, ?, ?, ?)")) {
            ps.setInt(1, accountID);
            ps.setString(2, action);
            ps.setString(3, table);
            ps.setString(4, targetID == null ? null : targetID.toString());
            ps.setString(5, description);
            ps.executeUpdate();
        }
    }

    private Map<String, Object> summaryCard(Object value, String label, String style, String icon, String href, String footerLabel) {
        Map<String, Object> card = new LinkedHashMap<>();
        card.put("value", value == null ? 0 : value);
        card.put("label", label);
        card.put("style", style);
        card.put("icon", icon);
        card.put("href", href);
        card.put("footerLabel", footerLabel);
        return card;
    }

    private void bind(PreparedStatement statement, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object value = params.get(i);
            int index = i + 1;
            if (value instanceof Integer) {
                statement.setInt(index, (Integer) value);
            } else if (value instanceof Boolean) {
                statement.setBoolean(index, (Boolean) value);
            } else if (value instanceof BigDecimal) {
                statement.setBigDecimal(index, (BigDecimal) value);
            } else {
                statement.setString(index, value == null ? null : value.toString());
            }
        }
    }

    private void setNullableInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null || value <= 0) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }

    private void setNullableDecimal(PreparedStatement statement, int index, BigDecimal value) throws SQLException {
        if (value == null || BigDecimal.ZERO.compareTo(value) == 0) {
            statement.setNull(index, Types.DECIMAL);
        } else {
            statement.setBigDecimal(index, value);
        }
    }

    private void setNullableDateTime(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            statement.setNull(index, Types.TIMESTAMP);
        } else {
            statement.setString(index, value);
        }
    }

    private String emptyDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }
}
