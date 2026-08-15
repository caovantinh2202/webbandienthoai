package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminReportDAO extends AdminBaseDAO {

    private static final Locale VIETNAM = new Locale("vi", "VN");
    private static final String VIP_THRESHOLD = "100000000";

    public List<Map<String, Object>> overviewCards(String fromDate, String toDate) {
        Map<String, Object> metrics = overviewMetrics(fromDate, toDate);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(formatMoney(metrics.get("Revenue")), "Doanh thu hoàn tất", "bg-success",
                "bi-cash-stack", "/admin/reports", "Theo dõi doanh thu"));
        cards.add(summaryCard(metrics.get("TotalOrders"), "Đơn hàng", "bg-primary",
                "bi-receipt", "/admin/orders", "Mở danh sách"));
        cards.add(summaryCard(metrics.get("VipCustomers"), "Khách hàng VIP", "bg-info",
                "bi-gem", "/admin/customers?sort=points&direction=desc", "Xem khách VIP"));
        cards.add(summaryCard(metrics.get("LowStock"), "Sắp hết hàng", "bg-warning",
                "bi-exclamation-triangle-fill", "/admin/variants", "Kiểm tra kho"));
        return cards;
    }

    public Map<String, Object> overviewMetrics(String fromDate, String toDate) {
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("Revenue", scalar("SELECT COALESCE(SUM(TotalAmount), 0) FROM Orders "
                + "WHERE OrderStatus = N'Completed' AND CAST(COALESCE(CompletedAt, CreatedAt) AS DATE) BETWEEN ? AND ?",
                fromDate, toDate));
        metrics.put("TotalOrders", scalar("SELECT COUNT(*) FROM Orders WHERE CAST(CreatedAt AS DATE) BETWEEN ? AND ?",
                fromDate, toDate));
        metrics.put("AverageOrderValue", scalar("SELECT COALESCE(AVG(CASE WHEN OrderStatus = N'Completed' THEN TotalAmount END), 0) "
                + "FROM Orders WHERE CAST(CreatedAt AS DATE) BETWEEN ? AND ?",
                fromDate, toDate));
        metrics.put("CompletedOrders", scalar("SELECT COUNT(*) FROM Orders WHERE OrderStatus = N'Completed' "
                + "AND CAST(COALESCE(CompletedAt, CreatedAt) AS DATE) BETWEEN ? AND ?",
                fromDate, toDate));
        metrics.put("CancelledOrders", scalar("SELECT COUNT(*) FROM Orders WHERE OrderStatus = N'Cancelled' "
                + "AND CAST(COALESCE(CancelledAt, CreatedAt) AS DATE) BETWEEN ? AND ?",
                fromDate, toDate));
        metrics.put("VipCustomers", scalar("SELECT COUNT(*) FROM ("
                + "SELECT o.AccountID FROM Orders o "
                + "INNER JOIN Accounts a ON a.AccountID = o.AccountID "
                + "INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "WHERE a.IsDeleted = 0 AND r.RoleName = N'Customer' AND o.OrderStatus = N'Completed' "
                + "AND CAST(COALESCE(o.CompletedAt, o.CreatedAt) AS DATE) BETWEEN ? AND ? "
                + "GROUP BY o.AccountID HAVING COALESCE(SUM(o.TotalAmount), 0) >= " + VIP_THRESHOLD
                + ") vip",
                fromDate, toDate));
        metrics.put("LowStock", scalar("SELECT COUNT(*) FROM ProductVariants "
                + "WHERE IsDeleted = 0 AND IsActive = 1 AND Stock > 0 AND Stock < 10"));
        metrics.put("ImportAmount", scalar("SELECT COALESCE(SUM(CONVERT(DECIMAL(18,2), QuantityChange) * COALESCE(UnitCost, 0)), 0) "
                + "FROM InventoryTransactions WHERE TransactionType = N'IMPORT' AND QuantityChange > 0 "
                + "AND CAST(CreatedAt AS DATE) BETWEEN ? AND ?",
                fromDate, toDate));
        return metrics;
    }

    public List<Map<String, Object>> revenueTrend(String fromDate, String toDate, boolean monthly) {
        String periodExpression = monthly
                ? "CONVERT(CHAR(7), o.CreatedAt, 120)"
                : "CONVERT(CHAR(10), CAST(o.CreatedAt AS DATE), 120)";
        String sql = "SELECT " + periodExpression + " AS Label, "
                + "COALESCE(SUM(CASE WHEN o.OrderStatus = N'Completed' THEN o.TotalAmount ELSE 0 END), 0) AS Revenue, "
                + "COUNT(*) AS Orders "
                + "FROM Orders o "
                + "WHERE CAST(o.CreatedAt AS DATE) BETWEEN ? AND ? "
                + "GROUP BY " + periodExpression + " "
                + "ORDER BY Label";
        return query(sql, fromDate, toDate);
    }

    public Map<String, Object> orderOutcomeSummary(String fromDate, String toDate) {
        String sql = "SELECT COUNT(*) AS TotalOrders, "
                + "COALESCE(SUM(CASE WHEN OrderStatus = N'Completed' THEN 1 ELSE 0 END), 0) AS CompletedOrders, "
                + "COALESCE(SUM(CASE WHEN OrderStatus = N'Cancelled' THEN 1 ELSE 0 END), 0) AS CancelledOrders, "
                + "COALESCE(SUM(CASE WHEN OrderStatus IN (N'Pending', N'Confirmed', N'Processing', N'Shipping', N'Delivered') THEN 1 ELSE 0 END), 0) AS ActiveOrders, "
                + "CAST(COALESCE(SUM(CASE WHEN OrderStatus = N'Completed' THEN 1 ELSE 0 END) * 100.0 / NULLIF(COUNT(*), 0), 0) AS DECIMAL(8,2)) AS CompletionRate, "
                + "CAST(COALESCE(SUM(CASE WHEN OrderStatus = N'Cancelled' THEN 1 ELSE 0 END) * 100.0 / NULLIF(COUNT(*), 0), 0) AS DECIMAL(8,2)) AS CancellationRate "
                + "FROM Orders WHERE CAST(CreatedAt AS DATE) BETWEEN ? AND ?";
        List<Map<String, Object>> rows = query(sql, fromDate, toDate);
        return rows.isEmpty() ? new LinkedHashMap<>() : rows.get(0);
    }

    public List<Map<String, Object>> paymentMethodDistribution(String fromDate, String toDate) {
        String sql = "SELECT CASE o.PaymentMethod WHEN N'COD' THEN N'Thanh toán khi nhận hàng' "
                + "WHEN N'VNPAY' THEN N'VNPAY' ELSE o.PaymentMethod END AS Label, "
                + "o.PaymentMethod AS PaymentMethod, COUNT(*) AS TotalOrders, "
                + "COALESCE(SUM(o.TotalAmount), 0) AS Amount, "
                + "COALESCE(SUM(CASE WHEN o.PaymentStatus = N'Paid' THEN 1 ELSE 0 END), 0) AS PaidOrders, "
                + "COALESCE(SUM(CASE WHEN o.PaymentStatus IN (N'Unpaid', N'Pending') THEN 1 ELSE 0 END), 0) AS PendingPayments, "
                + "CAST(COUNT(*) * 100.0 / NULLIF(SUM(COUNT(*)) OVER(), 0) AS DECIMAL(8,2)) AS PercentValue "
                + "FROM Orders o "
                + "WHERE CAST(o.CreatedAt AS DATE) BETWEEN ? AND ? "
                + "GROUP BY o.PaymentMethod "
                + "ORDER BY TotalOrders DESC, Amount DESC";
        return query(sql, fromDate, toDate);
    }

    public List<Map<String, Object>> voucherPerformance(String fromDate, String toDate) {
        String sql = "SELECT TOP 8 v.VoucherCode AS Label, v.VoucherName, v.DiscountType, COUNT(vu.VoucherUsageID) AS UsedCount, "
                + "COALESCE(SUM(vu.DiscountAmount), 0) AS DiscountAmount, "
                + "COALESCE(SUM(CASE WHEN o.OrderStatus <> N'Cancelled' THEN o.TotalAmount ELSE 0 END), 0) AS Revenue, "
                + "CAST(COALESCE(SUM(vu.DiscountAmount) * 100.0 / NULLIF(SUM(o.SubtotalAmount + o.ShippingFee), 0), 0) AS DECIMAL(8,2)) AS DiscountRate "
                + "FROM VoucherUsages vu "
                + "INNER JOIN Vouchers v ON v.VoucherID = vu.VoucherID "
                + "INNER JOIN Orders o ON o.OrderID = vu.OrderID "
                + "WHERE CAST(vu.UsedAt AS DATE) BETWEEN ? AND ? "
                + "GROUP BY v.VoucherCode, v.VoucherName, v.DiscountType "
                + "ORDER BY DiscountAmount DESC, UsedCount DESC";
        return query(sql, fromDate, toDate);
    }

    public List<Map<String, Object>> vipCustomerTrend(String fromDate, String toDate, boolean monthly) {
        String periodExpression = monthly
                ? "CONVERT(CHAR(7), MAX(COALESCE(o.CompletedAt, o.CreatedAt)), 120)"
                : "CONVERT(CHAR(10), CAST(MAX(COALESCE(o.CompletedAt, o.CreatedAt)) AS DATE), 120)";
        String sql = "SELECT Label, COUNT(*) AS VipCustomers FROM ("
                + "SELECT o.AccountID, " + periodExpression + " AS Label, COALESCE(SUM(o.TotalAmount), 0) AS TotalSpent "
                + "FROM Orders o "
                + "INNER JOIN Accounts a ON a.AccountID = o.AccountID "
                + "INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "WHERE a.IsDeleted = 0 AND r.RoleName = N'Customer' AND o.OrderStatus = N'Completed' "
                + "AND CAST(COALESCE(o.CompletedAt, o.CreatedAt) AS DATE) BETWEEN ? AND ? "
                + "GROUP BY o.AccountID HAVING COALESCE(SUM(o.TotalAmount), 0) >= " + VIP_THRESHOLD
                + ") vip GROUP BY Label ORDER BY Label";
        return query(sql, fromDate, toDate);
    }

    public List<Map<String, Object>> orderStatusDistribution(String fromDate, String toDate) {
        String sql = "SELECT CASE o.OrderStatus "
                + "WHEN N'PendingPayment' THEN N'Chờ thanh toán' "
                + "WHEN N'Pending' THEN N'Chờ xác nhận' "
                + "WHEN N'Confirmed' THEN N'Đã xác nhận' "
                + "WHEN N'Processing' THEN N'Đang xử lý' "
                + "WHEN N'Shipping' THEN N'Chờ lấy hàng' "
                + "WHEN N'Delivered' THEN N'Đã giao hàng' "
                + "WHEN N'Completed' THEN N'Hoàn tất' "
                + "WHEN N'Cancelled' THEN N'Đã hủy' "
                + "ELSE o.OrderStatus END AS Label, "
                + "COUNT(*) AS Total, COALESCE(SUM(o.TotalAmount), 0) AS Amount, "
                + "CAST(COUNT(*) * 100.0 / NULLIF(SUM(COUNT(*)) OVER(), 0) AS DECIMAL(8,2)) AS PercentValue "
                + "FROM Orders o "
                + "WHERE CAST(o.CreatedAt AS DATE) BETWEEN ? AND ? "
                + "GROUP BY o.OrderStatus "
                + "ORDER BY Total DESC";
        return query(sql, fromDate, toDate);
    }

    public List<Map<String, Object>> topSellingProducts(String fromDate, String toDate) {
        String sql = "SELECT TOP 8 od.ProductName AS ProductName, SUM(od.Quantity) AS SoldQuantity, "
                + "COALESCE(SUM(od.LineTotal), 0) AS Revenue "
                + "FROM OrderDetails od INNER JOIN Orders o ON o.OrderID = od.OrderID "
                + "WHERE o.OrderStatus <> N'Cancelled' AND CAST(o.CreatedAt AS DATE) BETWEEN ? AND ? "
                + "GROUP BY od.ProductName "
                + "ORDER BY SoldQuantity DESC, Revenue DESC";
        return query(sql, fromDate, toDate);
    }

    public List<Map<String, Object>> lowStockVariants() {
        String sql = "SELECT TOP 10 p.ProductName, v.VariantName, v.SKU, v.Stock, v.ReservedStock, 10 AS ReorderLevel, "
                + "CAST(v.Stock * 100.0 / 10 AS DECIMAL(8,2)) AS StockPercent "
                + "FROM ProductVariants v INNER JOIN Products p ON p.ProductID = v.ProductID "
                + "WHERE v.IsDeleted = 0 AND v.IsActive = 1 AND p.IsDeleted = 0 AND v.Stock > 0 AND v.Stock < 10 "
                + "ORDER BY v.Stock ASC, p.ProductName";
        return query(sql);
    }

    public List<Map<String, Object>> inventoryByCategory() {
        String sql = "SELECT TOP 8 c.CategoryName, COUNT(DISTINCT p.ProductID) AS ProductCount, COUNT(v.VariantID) AS VariantCount, "
                + "COALESCE(SUM(v.Stock), 0) AS Stock, COALESCE(SUM(v.ReservedStock), 0) AS ReservedStock, "
                + "COALESCE(SUM(CONVERT(DECIMAL(18,2), v.Stock) * v.CostPrice), 0) AS InventoryValue, "
                + "CAST(COALESCE(SUM(v.Stock), 0) * 100.0 / NULLIF(SUM(SUM(v.Stock)) OVER(), 0) AS DECIMAL(8,2)) AS StockPercent "
                + "FROM Categories c "
                + "LEFT JOIN Products p ON p.CategoryID = c.CategoryID AND p.IsDeleted = 0 "
                + "LEFT JOIN ProductVariants v ON v.ProductID = p.ProductID AND v.IsDeleted = 0 AND v.IsActive = 1 "
                + "WHERE c.IsDeleted = 0 "
                + "GROUP BY c.CategoryName "
                + "ORDER BY Stock DESC, c.CategoryName";
        return query(sql);
    }

    public List<Map<String, Object>> importHistory(String fromDate, String toDate) {
        String sql = "SELECT TOP 10 it.InventoryTransactionID, it.CreatedAt AS ImportDate, "
                + "COALESCE(ir.ReceiptCode, N'Nhập thủ công #' + CAST(it.InventoryTransactionID AS NVARCHAR(20))) AS ReceiptCode, "
                + "COALESCE(s.SupplierName, N'Nhập thủ công') AS SupplierName, "
                + "p.ProductName, v.SKU, v.VariantName, it.QuantityChange AS TotalQuantity, it.UnitCost, "
                + "CAST(COALESCE(it.UnitCost, 0) * it.QuantityChange AS DECIMAL(18, 2)) AS TotalAmount, "
                + "COALESCE(NULLIF(it.Note, N''), N'Nhập kho') AS Note, N'Completed' AS Status "
                + "FROM InventoryTransactions it "
                + "INNER JOIN ProductVariants v ON v.VariantID = it.VariantID "
                + "INNER JOIN Products p ON p.ProductID = v.ProductID "
                + "LEFT JOIN ImportReceiptDetails ird ON ird.ImportReceiptDetailID = it.ImportReceiptDetailID "
                + "LEFT JOIN ImportReceipts ir ON ir.ImportReceiptID = ird.ImportReceiptID "
                + "LEFT JOIN Suppliers s ON s.SupplierID = ir.SupplierID "
                + "WHERE it.TransactionType = N'IMPORT' AND it.QuantityChange > 0 "
                + "AND CAST(it.CreatedAt AS DATE) BETWEEN ? AND ? "
                + "ORDER BY it.CreatedAt DESC, it.InventoryTransactionID DESC";
        return query(sql, fromDate, toDate);
    }

    public List<Map<String, Object>> vipCustomers(String fromDate, String toDate) {
        String sql = "SELECT TOP 10 a.AccountID, a.FullName, a.Email, a.Phone, "
                + "COUNT(o.OrderID) AS CompletedOrders, COALESCE(SUM(o.TotalAmount), 0) AS TotalSpent, "
                + "CAST(FLOOR(COALESCE(SUM(o.TotalAmount), 0) / 1000000) AS INT) AS LoyaltyPoint, "
                + "MAX(COALESCE(o.CompletedAt, o.CreatedAt)) AS LastCompletedOrderAt, N'VIP' AS CustomerRank "
                + "FROM Accounts a "
                + "INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "INNER JOIN Orders o ON o.AccountID = a.AccountID AND o.OrderStatus = N'Completed' "
                + "WHERE a.IsDeleted = 0 AND r.RoleName = N'Customer' "
                + "AND CAST(COALESCE(o.CompletedAt, o.CreatedAt) AS DATE) BETWEEN ? AND ? "
                + "GROUP BY a.AccountID, a.FullName, a.Email, a.Phone "
                + "HAVING COALESCE(SUM(o.TotalAmount), 0) >= " + VIP_THRESHOLD + " "
                + "ORDER BY TotalSpent DESC, CompletedOrders DESC, LastCompletedOrderAt DESC";
        return query(sql, fromDate, toDate);
    }

    private Object scalar(String sql, String... params) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getObject(1) : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được chỉ số báo cáo", ex);
        }
    }

    private List<Map<String, Object>> query(String sql, String... params) {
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
            throw new RuntimeException("Không truy vấn được dữ liệu báo cáo", ex);
        }
        return rows;
    }

    private void bind(PreparedStatement statement, String... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            statement.setString(i + 1, params[i]);
        }
    }

    private String formatMoney(Object value) {
        BigDecimal amount;
        if (value instanceof BigDecimal) {
            amount = (BigDecimal) value;
        } else {
            amount = value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
        }
        return NumberFormat.getInstance(VIETNAM).format(amount) + " ₫";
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
}
