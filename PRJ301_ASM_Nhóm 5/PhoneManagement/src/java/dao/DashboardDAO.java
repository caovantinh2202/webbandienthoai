package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.DashboardStats;

public class DashboardDAO {

    public DashboardStats loadStats() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalOrders(count("SELECT COUNT(*) FROM Orders"));
        stats.setPendingOrders(count("SELECT COUNT(*) FROM Orders WHERE OrderStatus IN (N'Pending', N'Confirmed', N'Processing')"));
        stats.setShippingOrders(count("SELECT COUNT(*) FROM Orders WHERE OrderStatus = N'Shipping'"));
        stats.setDeliveredOrders(count("SELECT COUNT(*) FROM Orders WHERE OrderStatus = N'Delivered'"));
        stats.setCompletedOrders(count("SELECT COUNT(*) FROM Orders WHERE OrderStatus = N'Completed'"));
        stats.setLowStockVariants(count("SELECT COUNT(*) FROM ProductVariants WHERE IsDeleted = 0 AND IsActive = 1 AND Stock > 0 AND Stock < 10"));
        stats.setTotalProducts(count("SELECT COUNT(*) FROM Products WHERE IsDeleted = 0 AND IsActive = 1"));
        stats.setActivePromotions(count("SELECT COUNT(*) FROM Promotions WHERE IsDeleted = 0 AND IsActive = 1 AND StartAt <= SYSDATETIME() AND EndAt >= SYSDATETIME()"));
        stats.setActiveBanners(count("SELECT COUNT(*) FROM Banners WHERE IsDeleted = 0 AND IsActive = 1"));
        stats.setActiveVouchers(count("SELECT COUNT(*) FROM Vouchers WHERE IsDeleted = 0 AND IsActive = 1 AND StartAt <= SYSDATETIME() AND EndAt >= SYSDATETIME()"));
        stats.setPendingReviews(count("SELECT COUNT(*) FROM Reviews WHERE IsDeleted = 0"));
        stats.setTotalCustomers(count("SELECT COUNT(*) FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID WHERE a.IsDeleted = 0 AND r.RoleName = N'Customer'"));
        stats.setTotalEmployees(count("SELECT COUNT(*) FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID WHERE a.IsDeleted = 0 AND r.RoleName IN (N'Staff', N'Marketer', N'Shipper')"));
        stats.setLockedAccounts(count("SELECT COUNT(*) FROM Accounts WHERE IsDeleted = 0 AND IsLocked = 1"));
        stats.setRevenue(sum("SELECT COALESCE(SUM(TotalAmount), 0) FROM Orders WHERE OrderStatus = N'Completed'"));
        return stats;
    }

    public List<Map<String, Object>> loadOrderStatusData(String roleName, int accountID) {
        String roleFilter = roleOrderFilter(roleName);
        String sql = "SELECT o.OrderStatus AS Label, COUNT(*) AS Total, COALESCE(SUM(o.TotalAmount), 0) AS Amount "
                + "FROM Orders o LEFT JOIN Shipping s ON s.OrderID = o.OrderID "
                + "WHERE 1 = 1 " + roleFilter
                + "GROUP BY o.OrderStatus ORDER BY COUNT(*) DESC";
        return queryList(sql, statement -> bindRoleFilter(statement, roleName, accountID));
    }

    public List<Map<String, Object>> loadOrderTrend(String roleName, int accountID) {
        String roleFilter = roleOrderFilter(roleName);
        String sql = "SELECT CONVERT(VARCHAR(10), o.CreatedAt, 23) AS Label, COUNT(*) AS Orders, "
                + "COALESCE(SUM(CASE WHEN o.OrderStatus IN (N'Delivered', N'Completed') THEN o.TotalAmount ELSE 0 END), 0) AS Revenue "
                + "FROM Orders o LEFT JOIN Shipping s ON s.OrderID = o.OrderID "
                + "WHERE o.CreatedAt >= DATEADD(DAY, -6, CAST(SYSDATETIME() AS DATE)) " + roleFilter
                + "GROUP BY CONVERT(VARCHAR(10), o.CreatedAt, 23) ORDER BY Label";
        return queryList(sql, statement -> bindRoleFilter(statement, roleName, accountID));
    }

    public List<Map<String, Object>> loadDashboardWorkItems(String roleName, int accountID) {
        String sql;
        QueryBinder binder;
        if ("Shipper".equalsIgnoreCase(roleName)) {
            sql = "SELECT TOP 5 o.OrderCode, o.OrderStatus, o.TotalAmount, o.CreatedAt, s.CarrierName "
                    + "FROM Orders o LEFT JOIN Shipping s ON s.OrderID = o.OrderID "
                    + "WHERE o.OrderStatus IN (N'Shipping', N'Delivered') AND (s.ShipperID = ? OR s.ShipperID IS NULL) "
                    + "ORDER BY o.CreatedAt DESC";
            binder = statement -> statement.setInt(1, accountID);
        } else if ("Staff".equalsIgnoreCase(roleName)) {
            sql = "SELECT TOP 5 o.OrderCode, o.OrderStatus, o.TotalAmount, o.CreatedAt, s.CarrierName "
                    + "FROM Orders o LEFT JOIN Shipping s ON s.OrderID = o.OrderID "
                    + "WHERE o.OrderStatus IN (N'Pending', N'Confirmed', N'Processing') "
                    + "ORDER BY o.CreatedAt DESC";
            binder = statement -> {
            };
        } else if ("Marketer".equalsIgnoreCase(roleName)) {
            sql = "SELECT TOP 5 VoucherCode AS OrderCode, "
                    + "CASE WHEN IsActive = 1 AND StartAt <= SYSDATETIME() AND EndAt >= SYSDATETIME() THEN N'Active' ELSE N'Inactive' END AS OrderStatus, "
                    + "CAST(UsedCount AS DECIMAL(18,2)) AS TotalAmount, CreatedAt, VoucherName AS CarrierName "
                    + "FROM Vouchers WHERE IsDeleted = 0 ORDER BY EndAt ASC";
            binder = statement -> {
            };
        } else {
            sql = "SELECT TOP 5 o.OrderCode, o.OrderStatus, o.TotalAmount, o.CreatedAt, s.CarrierName "
                    + "FROM Orders o LEFT JOIN Shipping s ON s.OrderID = o.OrderID ORDER BY o.CreatedAt DESC";
            binder = statement -> {
            };
        }
        return queryList(sql, binder);
    }

    public List<Map<String, Object>> loadMarketingOverview() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(metric("Banner", count("SELECT COUNT(*) FROM Banners WHERE IsDeleted = 0 AND IsActive = 1")));
        rows.add(metric("Promotion", count("SELECT COUNT(*) FROM Promotions WHERE IsDeleted = 0 AND IsActive = 1 AND StartAt <= SYSDATETIME() AND EndAt >= SYSDATETIME()")));
        rows.add(metric("Voucher", count("SELECT COUNT(*) FROM Vouchers WHERE IsDeleted = 0 AND IsActive = 1 AND StartAt <= SYSDATETIME() AND EndAt >= SYSDATETIME()")));
        rows.add(metric("Review", count("SELECT COUNT(*) FROM Reviews WHERE IsDeleted = 0")));
        return rows;
    }

    public List<Map<String, Object>> loadAdminHealthData() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(metric("Sản phẩm", count("SELECT COUNT(*) FROM Products WHERE IsDeleted = 0 AND IsActive = 1")));
        rows.add(metric("Cảnh báo kho", count("SELECT COUNT(*) FROM ProductVariants WHERE IsDeleted = 0 AND IsActive = 1 AND Stock > 0 AND Stock < 10")));
        rows.add(metric("Tài khoản khóa", count("SELECT COUNT(*) FROM Accounts WHERE IsDeleted = 0 AND IsLocked = 1")));
        rows.add(metric("Khuyến mãi", count("SELECT COUNT(*) FROM Promotions WHERE IsDeleted = 0 AND IsActive = 1 AND StartAt <= SYSDATETIME() AND EndAt >= SYSDATETIME()")));
        return rows;
    }

    public List<Map<String, Object>> loadMarketingTaskItems() {
        String sql = "SELECT TOP 8 Area, Title, Status, Value, Note "
                + "FROM ("
                + "SELECT N'Voucher' AS Area, VoucherCode AS Title, "
                + "CASE WHEN IsActive = 0 THEN N'Tạm ẩn' "
                + "WHEN StartAt > SYSDATETIME() THEN N'Sắp chạy' "
                + "WHEN EndAt < SYSDATETIME() THEN N'Hết hạn' "
                + "WHEN EndAt <= DATEADD(DAY, 7, SYSDATETIME()) THEN N'Sắp hết hạn' "
                + "ELSE N'Đang chạy' END AS Status, "
                + "CAST(UsedCount AS DECIMAL(18,2)) AS Value, VoucherName AS Note, EndAt AS SortAt "
                + "FROM Vouchers WHERE IsDeleted = 0 "
                + "UNION ALL "
                + "SELECT N'Khuyến mãi' AS Area, PromotionName AS Title, "
                + "CASE WHEN IsActive = 0 THEN N'Tạm ẩn' "
                + "WHEN StartAt > SYSDATETIME() THEN N'Sắp chạy' "
                + "WHEN EndAt < SYSDATETIME() THEN N'Hết hạn' "
                + "WHEN EndAt <= DATEADD(DAY, 7, SYSDATETIME()) THEN N'Sắp hết hạn' "
                + "ELSE N'Đang chạy' END AS Status, "
                + "DiscountValue AS Value, PromotionType AS Note, EndAt AS SortAt "
                + "FROM Promotions WHERE IsDeleted = 0 "
                + "UNION ALL "
                + "SELECT N'Banner' AS Area, Title, "
                + "CASE WHEN IsActive = 0 THEN N'Tạm ẩn' "
                + "WHEN StartAt IS NOT NULL AND StartAt > SYSDATETIME() THEN N'Sắp hiển thị' "
                + "WHEN EndAt IS NOT NULL AND EndAt < SYSDATETIME() THEN N'Hết lịch' "
                + "ELSE N'Đang bật' END AS Status, "
                + "CAST(DisplayOrder AS DECIMAL(18,2)) AS Value, Position AS Note, COALESCE(EndAt, DATEADD(DAY, 365, SYSDATETIME())) AS SortAt "
                + "FROM Banners WHERE IsDeleted = 0 "
                + "UNION ALL "
                + "SELECT N'Đánh giá' AS Area, p.ProductName AS Title, ReviewStatus AS Status, "
                + "CAST(Rating AS DECIMAL(18,2)) AS Value, COALESCE(Comment, N'Chưa có nội dung') AS Note, r.CreatedAt AS SortAt "
                + "FROM Reviews r INNER JOIN Products p ON p.ProductID = r.ProductID "
                + "WHERE r.IsDeleted = 0 AND r.ReviewStatus = N'Pending'"
                + ") tasks ORDER BY SortAt ASC";
        return queryList(sql, statement -> {
        });
    }

    public List<Map<String, Object>> loadAdminAlertItems() {
        String sql = "SELECT TOP 8 Area, Title, Status, Value, Note "
                + "FROM ("
                + "SELECT N'Kho hàng' AS Area, p.ProductName + N' - ' + pv.VariantName AS Title, N'Sắp hết hàng' AS Status, "
                + "CAST(pv.Stock AS DECIMAL(18,2)) AS Value, N'Còn ' + CAST(pv.Stock AS NVARCHAR(20)) + N' sản phẩm' AS Note, "
                + "COALESCE(pv.UpdatedAt, pv.CreatedAt) AS SortAt "
                + "FROM ProductVariants pv INNER JOIN Products p ON p.ProductID = pv.ProductID "
                + "WHERE pv.IsDeleted = 0 AND pv.IsActive = 1 AND pv.Stock > 0 AND pv.Stock < 10 "
                + "UNION ALL "
                + "SELECT N'Tài khoản' AS Area, a.FullName AS Title, N'Bị khóa' AS Status, CAST(0 AS DECIMAL(18,2)) AS Value, "
                + "COALESCE(a.LockedReason, a.Email) AS Note, COALESCE(a.LockedAt, a.UpdatedAt, a.CreatedAt) AS SortAt "
                + "FROM Accounts a WHERE a.IsDeleted = 0 AND a.IsLocked = 1 "
                + "UNION ALL "
                + "SELECT N'Thanh toán' AS Area, o.OrderCode AS Title, o.PaymentStatus AS Status, o.TotalAmount AS Value, "
                + "N'Cần kiểm tra thanh toán' AS Note, o.CreatedAt AS SortAt "
                + "FROM Orders o WHERE o.PaymentStatus IN (N'Pending', N'Failed') "
                + "UNION ALL "
                + "SELECT N'Marketing' AS Area, PromotionName AS Title, N'Sắp hết hạn' AS Status, DiscountValue AS Value, "
                + "CONVERT(NVARCHAR(10), EndAt, 103) AS Note, EndAt AS SortAt "
                + "FROM Promotions WHERE IsDeleted = 0 AND IsActive = 1 "
                + "AND EndAt >= SYSDATETIME() AND EndAt <= DATEADD(DAY, 7, SYSDATETIME())"
                + ") alerts ORDER BY SortAt DESC";
        return queryList(sql, statement -> {
        });
    }

    private Map<String, Object> metric(String label, int value) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("Label", label);
        row.put("Total", value);
        return row;
    }

    private String roleOrderFilter(String roleName) {
        if ("Shipper".equalsIgnoreCase(roleName)) {
            return "AND (s.ShipperID = ? OR s.ShipperID IS NULL) ";
        }
        return "";
    }

    private void bindRoleFilter(PreparedStatement statement, String roleName, int accountID) throws SQLException {
        if ("Shipper".equalsIgnoreCase(roleName)) {
            statement.setInt(1, accountID);
        }
    }

    private int count(String sql) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new RuntimeException("Không đếm được chỉ số bảng điều khiển", ex);
        }
    }

    private BigDecimal sum(String sql) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getBigDecimal(1) : BigDecimal.ZERO;
        } catch (SQLException ex) {
            throw new RuntimeException("Không tính được chỉ số bảng điều khiển", ex);
        }
    }

    private List<Map<String, Object>> queryList(String sql, QueryBinder binder) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                int columnCount = resultSet.getMetaData().getColumnCount();
                while (resultSet.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        row.put(resultSet.getMetaData().getColumnLabel(i), resultSet.getObject(i));
                    }
                    rows.add(row);
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được dữ liệu bảng điều khiển", ex);
        }
    }

    @FunctionalInterface
    private interface QueryBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }
}
