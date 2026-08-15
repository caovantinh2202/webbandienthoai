package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

public class AdminInventoryDAO extends AdminBaseDAO {

    private static final int DEFAULT_PAGE_SIZE = 5;

    public AdminPage<Map<String, Object>> listSuppliers(String keyword, String status, String sort,
            String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("name", "s.SupplierName");
        sorts.put("contact", "s.ContactName");
        sorts.put("status", "s.IsActive");
        sorts.put("created", "s.CreatedAt");
        String sortKey = sortKey(sort, sorts, "name");
        String orderBy = resolveSort(sort, sorts, "name") + " " + safeDirection(direction) + ", s.SupplierID DESC";
        String from = " FROM Suppliers s WHERE s.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (s.SupplierName LIKE ? OR s.ContactName LIKE ? OR s.Phone LIKE ? OR s.Email LIKE ? OR s.TaxCode LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if ("1".equals(status) || "0".equals(status)) {
            from += "AND s.IsActive = ? ";
            params.add(Boolean.valueOf("1".equals(status)));
        }
        String select = "SELECT s.SupplierID, s.SupplierName, s.ContactName, s.Phone, s.Email, s.Address, s.TaxCode, s.IsActive " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findSupplier(int id) {
        return findOne("SELECT SupplierID, SupplierName, ContactName, Phone, Email, Address, TaxCode, IsActive "
                + "FROM Suppliers WHERE SupplierID = ? AND IsDeleted = 0", id);
    }

    public void saveSupplier(int id, String supplierName, String contactName, String phone, String email,
            String address, String taxCode, boolean active, int accountID) {
        if (id > 0) {
            update("UPDATE Suppliers SET SupplierName = ?, ContactName = ?, Phone = ?, Email = ?, Address = ?, TaxCode = ?, "
                    + "IsActive = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE SupplierID = ?",
                    ps -> {
                        ps.setString(1, supplierName);
                        ps.setString(2, contactName);
                        ps.setString(3, phone);
                        ps.setString(4, email);
                        ps.setString(5, address);
                        ps.setString(6, taxCode);
                        ps.setBoolean(7, active);
                        ps.setInt(8, accountID);
                        ps.setInt(9, id);
                    });
            return;
        }
        update("INSERT INTO Suppliers (SupplierName, ContactName, Phone, Email, Address, TaxCode, IsActive, CreatedBy) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                ps -> {
                    ps.setString(1, supplierName);
                    ps.setString(2, contactName);
                    ps.setString(3, phone);
                    ps.setString(4, email);
                    ps.setString(5, address);
                    ps.setString(6, taxCode);
                    ps.setBoolean(7, active);
                    ps.setInt(8, accountID);
                });
    }

    public void softDeleteSupplier(int id, int accountID) {
        update("UPDATE Suppliers SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE SupplierID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
    }

    public AdminPage<Map<String, Object>> listImports(String keyword, Integer supplierID, String status, String sort,
            String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("code", "ir.ReceiptCode");
        sorts.put("supplier", "s.SupplierName");
        sorts.put("date", "ir.ImportDate");
        sorts.put("total", "ir.TotalAmount");
        sorts.put("status", "ir.Status");
        String sortKey = sortKey(sort, sorts, "date");
        String orderBy = resolveSort(sort, sorts, "date") + " " + safeDirection(direction) + ", ir.ImportReceiptID DESC";
        String from = " FROM ImportReceipts ir INNER JOIN Suppliers s ON s.SupplierID = ir.SupplierID ";
        String where = " WHERE 1 = 1 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            where += "AND (ir.ReceiptCode LIKE ? OR s.SupplierName LIKE ? OR ir.Note LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (supplierID != null) {
            where += "AND ir.SupplierID = ? ";
            params.add(supplierID);
        }
        if (status != null && !status.trim().isEmpty()) {
            where += "AND ir.Status = ? ";
            params.add(status);
        }
        String select = "SELECT ir.ImportReceiptID, ir.SupplierID, s.SupplierName, ir.ReceiptCode, ir.ImportDate, "
                + "ir.TotalAmount, ir.Status, ir.Note, COUNT(ird.ImportReceiptDetailID) AS DetailCount "
                + from + "LEFT JOIN ImportReceiptDetails ird ON ird.ImportReceiptID = ir.ImportReceiptID "
                + where
                + "GROUP BY ir.ImportReceiptID, ir.SupplierID, s.SupplierName, ir.ReceiptCode, ir.ImportDate, ir.TotalAmount, ir.Status, ir.Note ";
        String count = "SELECT COUNT(*) AS Total " + from + where;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findImport(int id) {
        return findOne("SELECT ir.ImportReceiptID, ir.SupplierID, s.SupplierName, ir.ReceiptCode, ir.ImportDate, ir.TotalAmount, ir.Status, ir.Note "
                + "FROM ImportReceipts ir INNER JOIN Suppliers s ON s.SupplierID = ir.SupplierID WHERE ir.ImportReceiptID = ?", id);
    }

    public int saveImport(int id, int supplierID, String receiptCode, String note, int accountID) {
        if (id > 0) {
            update("UPDATE ImportReceipts SET SupplierID = ?, ReceiptCode = ?, Note = ?, UpdatedAt = SYSDATETIME() "
                    + "WHERE ImportReceiptID = ? AND Status = N'Draft'",
                    ps -> {
                        ps.setInt(1, supplierID);
                        ps.setString(2, receiptCode);
                        ps.setString(3, note);
                        ps.setInt(4, id);
                    });
            return id;
        }
        String sql = "INSERT INTO ImportReceipts (SupplierID, ReceiptCode, Status, Note, CreatedBy) "
                + "VALUES (?, ?, N'Draft', ?, ?)";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, supplierID);
            statement.setString(2, receiptCode);
            statement.setString(3, note);
            statement.setInt(4, accountID);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không lưu được phiếu nhập kho", ex);
        }
    }

    public List<Map<String, Object>> findImportDetails(int importReceiptID) {
        String sql = "SELECT ird.ImportReceiptDetailID, ird.ImportReceiptID, ird.VariantID, p.ProductName, v.VariantName, v.SKU, "
                + "ird.Quantity, ird.UnitCost, ird.LineTotal "
                + "FROM ImportReceiptDetails ird "
                + "INNER JOIN ProductVariants v ON v.VariantID = ird.VariantID "
                + "INNER JOIN Products p ON p.ProductID = v.ProductID "
                + "WHERE ird.ImportReceiptID = ? ORDER BY ird.ImportReceiptDetailID DESC";
        return query(sql, List.of(importReceiptID));
    }

    public void addImportDetail(int importReceiptID, int variantID, int quantity, BigDecimal unitCost) {
        update("INSERT INTO ImportReceiptDetails (ImportReceiptID, VariantID, Quantity, UnitCost) "
                + "SELECT ?, ?, ?, ? WHERE EXISTS (SELECT 1 FROM ImportReceipts WHERE ImportReceiptID = ? AND Status = N'Draft')",
                ps -> {
                    ps.setInt(1, importReceiptID);
                    ps.setInt(2, variantID);
                    ps.setInt(3, quantity);
                    ps.setBigDecimal(4, unitCost);
                    ps.setInt(5, importReceiptID);
                });
        recalculateImportTotal(importReceiptID);
    }

    public void deleteImportDetail(int importReceiptDetailID, int importReceiptID) {
        update("DELETE ird FROM ImportReceiptDetails ird "
                + "INNER JOIN ImportReceipts ir ON ir.ImportReceiptID = ird.ImportReceiptID "
                + "WHERE ird.ImportReceiptDetailID = ? AND ir.ImportReceiptID = ? AND ir.Status = N'Draft'",
                ps -> {
                    ps.setInt(1, importReceiptDetailID);
                    ps.setInt(2, importReceiptID);
                });
        recalculateImportTotal(importReceiptID);
    }

    public void completeImport(int importReceiptID, int accountID) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                Map<String, Object> receipt = findImportForUpdate(connection, importReceiptID);
                if (receipt.isEmpty() || !"Draft".equals(receipt.get("Status"))) {
                    connection.rollback();
                    return;
                }
                List<Map<String, Object>> details = findImportDetails(connection, importReceiptID);
                if (details.isEmpty()) {
                    connection.rollback();
                    return;
                }
                BigDecimal total = BigDecimal.ZERO;
                for (Map<String, Object> detail : details) {
                    int detailID = ((Number) detail.get("ImportReceiptDetailID")).intValue();
                    int variantID = ((Number) detail.get("VariantID")).intValue();
                    int quantity = ((Number) detail.get("Quantity")).intValue();
                    BigDecimal unitCost = (BigDecimal) detail.get("UnitCost");
                    total = total.add(unitCost.multiply(BigDecimal.valueOf(quantity)));
                    applyImportToVariant(connection, detailID, variantID, quantity, unitCost, accountID);
                }
                try (PreparedStatement ps = connection.prepareStatement("UPDATE ImportReceipts SET TotalAmount = ?, Status = N'Completed', UpdatedAt = SYSDATETIME() WHERE ImportReceiptID = ?")) {
                    ps.setBigDecimal(1, total.setScale(2, RoundingMode.HALF_UP));
                    ps.setInt(2, importReceiptID);
                    ps.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không hoàn tất được phiếu nhập kho", ex);
        }
    }

    public void cancelImport(int importReceiptID) {
        update("UPDATE ImportReceipts SET Status = N'Cancelled', UpdatedAt = SYSDATETIME() WHERE ImportReceiptID = ? AND Status = N'Draft'",
                ps -> ps.setInt(1, importReceiptID));
    }

    public AdminPage<Map<String, Object>> listInventoryVariants(String keyword, Integer categoryID, Integer brandID,
            String stockStatus, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("name", "p.ProductName");
        sorts.put("sku", "v.SKU");
        sorts.put("stock", "v.Stock");
        sorts.put("reserved", "v.ReservedStock");
        sorts.put("cost", "v.CostPrice");
        sorts.put("price", "v.SellingPrice");
        sorts.put("margin", "v.ProfitMarginTarget");
        String sortKey = sortKey(sort, sorts, "name");
        String orderBy = resolveSort(sort, sorts, "name") + " " + safeDirection(direction) + ", v.VariantID DESC";

        String baseFrom = " FROM ProductVariants v "
                + "INNER JOIN Products p ON p.ProductID = v.ProductID "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID ";
        String imageApply = "OUTER APPLY ("
                + " SELECT TOP 1 pi.ImageUrl "
                + " FROM ProductImages pi "
                + " WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 "
                + " ORDER BY CASE WHEN pi.VariantID = v.VariantID THEN 0 WHEN pi.IsMain = 1 THEN 1 ELSE 2 END, pi.DisplayOrder, pi.ImageID"
                + ") img ";
        String where = "WHERE v.IsDeleted = 0 AND p.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            where += "AND (p.ProductName LIKE ? OR v.VariantName LIKE ? OR v.SKU LIKE ? OR c.CategoryName LIKE ? OR b.BrandName LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (categoryID != null) {
            where += "AND p.CategoryID = ? ";
            params.add(categoryID);
        }
        if (brandID != null) {
            where += "AND p.BrandID = ? ";
            params.add(brandID);
        }
        if ("out".equals(stockStatus)) {
            where += "AND v.Stock <= 0 ";
        } else if ("low".equals(stockStatus)) {
            where += "AND v.Stock > 0 AND v.Stock < 10 ";
        } else if ("over".equals(stockStatus)) {
            where += "AND v.Stock > 70 ";
        } else if ("available".equals(stockStatus)) {
            where += "AND v.Stock >= 10 AND v.Stock <= 70 ";
        }

        String select = "SELECT v.VariantID, v.ProductID, p.ProductName, v.VariantName, v.SKU, "
                + "v.Stock, v.ReservedStock, v.ReorderLevel, CASE WHEN v.ReorderLevel > 0 THEN v.ReorderLevel ELSE 3 END AS ReorderThreshold, "
                + "v.CostPrice, v.ProfitMarginTarget, "
                + "v.SuggestedPrice, v.SellingPrice, v.IsPriceManual, v.IsActive, "
                + "c.CategoryName, b.BrandName, COALESCE(img.ImageUrl, '') AS ImageUrl "
                + baseFrom + imageApply + where;
        String count = "SELECT COUNT(*) AS Total " + baseFrom + where;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findInventoryVariant(int variantID) {
        String sql = "SELECT v.VariantID, v.ProductID, p.ProductName, v.VariantName, v.SKU, "
                + "v.Stock, v.ReservedStock, v.ReorderLevel, CASE WHEN v.ReorderLevel > 0 THEN v.ReorderLevel ELSE 3 END AS ReorderThreshold, "
                + "v.CostPrice, v.ProfitMarginTarget, "
                + "v.SuggestedPrice, v.SellingPrice, v.IsPriceManual, v.IsActive, "
                + "c.CategoryName, b.BrandName, COALESCE(img.ImageUrl, '') AS ImageUrl "
                + "FROM ProductVariants v "
                + "INNER JOIN Products p ON p.ProductID = v.ProductID "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "OUTER APPLY ("
                + " SELECT TOP 1 pi.ImageUrl "
                + " FROM ProductImages pi "
                + " WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 "
                + " ORDER BY CASE WHEN pi.VariantID = v.VariantID THEN 0 WHEN pi.IsMain = 1 THEN 1 ELSE 2 END, pi.DisplayOrder, pi.ImageID"
                + ") img "
                + "WHERE v.VariantID = ? AND v.IsDeleted = 0 AND p.IsDeleted = 0";
        return findOne(sql, variantID);
    }

    public List<Map<String, Object>> listImportHistoryForVariant(int variantID) {
        String sql = "SELECT it.InventoryTransactionID, it.VariantID, it.QuantityChange, it.UnitCost, "
                + "CAST(COALESCE(it.UnitCost, 0) * it.QuantityChange AS DECIMAL(18, 2)) AS LineTotal, "
                + "it.CreatedAt, it.Note, a.FullName "
                + "FROM InventoryTransactions it "
                + "LEFT JOIN Accounts a ON a.AccountID = it.CreatedBy "
                + "WHERE it.VariantID = ? AND it.TransactionType = N'IMPORT' "
                + "ORDER BY it.CreatedAt DESC, it.InventoryTransactionID DESC";
        return query(sql, List.of(variantID));
    }

    public void importVariantStock(int variantID, int quantity, BigDecimal unitCost, BigDecimal profitMargin, int accountID) {
        importVariantStock(variantID, quantity, unitCost, profitMargin, null, null, accountID);
    }

    public void importVariantStock(int variantID, int quantity, BigDecimal unitCost, BigDecimal profitMargin,
            BigDecimal manualSellingPrice, Boolean manualPrice, int accountID) {
        if (variantID <= 0 || quantity < 0) {
            return;
        }
        BigDecimal safeUnitCost = unitCost == null ? BigDecimal.ZERO : unitCost;
        if (safeUnitCost.compareTo(BigDecimal.ZERO) < 0
                || (profitMargin != null && profitMargin.compareTo(BigDecimal.ZERO) < 0)
                || (manualSellingPrice != null && manualSellingPrice.compareTo(BigDecimal.ZERO) < 0)) {
            return;
        }
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                applyImportToVariant(connection, null, variantID, quantity, safeUnitCost, profitMargin,
                        manualSellingPrice, manualPrice, accountID, "Nhập kho thủ công");
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không nhập kho được biến thể", ex);
        }
    }

    public AdminPage<Map<String, Object>> listInventoryTransactions(String keyword, Integer variantID, String type,
            String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("date", "it.CreatedAt");
        sorts.put("type", "it.TransactionType");
        sorts.put("variant", "p.ProductName");
        sorts.put("quantity", "it.QuantityChange");
        sorts.put("stock", "it.StockAfter");
        String sortKey = sortKey(sort, sorts, "date");
        String resolvedDirection = (direction == null || direction.trim().isEmpty()) ? "desc" : direction;
        String orderBy = resolveSort(sort, sorts, "date") + " " + safeDirection(resolvedDirection) + ", it.InventoryTransactionID DESC";
        String from = " FROM InventoryTransactions it "
                + "INNER JOIN ProductVariants v ON v.VariantID = it.VariantID "
                + "INNER JOIN Products p ON p.ProductID = v.ProductID WHERE 1 = 1 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (p.ProductName LIKE ? OR v.VariantName LIKE ? OR v.SKU LIKE ? OR it.Note LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (variantID != null) {
            from += "AND it.VariantID = ? ";
            params.add(variantID);
        }
        if (type != null && !type.trim().isEmpty()) {
            from += "AND it.TransactionType = ? ";
            params.add(type);
        }
        String select = "SELECT it.InventoryTransactionID, it.VariantID, p.ProductName, v.VariantName, v.SKU, "
                + "it.TransactionType, it.QuantityChange, it.StockAfter, it.ReservedStockAfter, it.UnitCost, it.Note, it.CreatedAt " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, resolvedDirection, page);
    }

    public List<Map<String, Object>> listSupplierOptions() {
        return query("SELECT SupplierID AS id, SupplierName AS name FROM Suppliers WHERE IsDeleted = 0 ORDER BY SupplierName", new ArrayList<>());
    }

    public List<Map<String, Object>> supplierSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalSuppliers, "
                + "SUM(CASE WHEN IsActive = 1 THEN 1 ELSE 0 END) AS ActiveSuppliers, "
                + "SUM(CASE WHEN IsActive = 0 THEN 1 ELSE 0 END) AS InactiveSuppliers, "
                + "(SELECT COUNT(DISTINCT SupplierID) FROM ImportReceipts) AS SuppliersWithImports "
                + "FROM Suppliers WHERE IsDeleted = 0";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalSuppliers"), "Tổng nhà cung cấp", "bg-info", "bi-truck", "/admin/suppliers", "Xem tất cả"));
        cards.add(summaryCard(counts.get("ActiveSuppliers"), "Đang hợp tác", "bg-success", "bi-check-circle-fill", "/admin/suppliers?status=1", "Đang bật"));
        cards.add(summaryCard(counts.get("InactiveSuppliers"), "Tạm khóa", "bg-danger", "bi-pause-circle-fill", "/admin/suppliers?status=0", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("SuppliersWithImports"), "Đã nhập hàng", "bg-primary", "bi-box-arrow-in-down", "/admin/imports", "Xem phiếu nhập"));
        return cards;
    }

    public List<Map<String, Object>> importSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalImports, "
                + "SUM(CASE WHEN Status = N'Draft' THEN 1 ELSE 0 END) AS DraftImports, "
                + "SUM(CASE WHEN Status = N'Completed' THEN 1 ELSE 0 END) AS CompletedImports, "
                + "SUM(CASE WHEN Status = N'Cancelled' THEN 1 ELSE 0 END) AS CancelledImports "
                + "FROM ImportReceipts";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalImports"), "Tổng phiếu nhập", "bg-info", "bi-receipt", "/admin/imports", "Xem tất cả"));
        cards.add(summaryCard(counts.get("DraftImports"), "Phiếu nháp", "bg-warning", "bi-pencil-square", "/admin/imports?status=Draft", "Cần hoàn tất"));
        cards.add(summaryCard(counts.get("CompletedImports"), "Đã nhập kho", "bg-success", "bi-check-circle-fill", "/admin/imports?status=Completed", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("CancelledImports"), "Đã hủy", "bg-danger", "bi-x-circle-fill", "/admin/imports?status=Cancelled", "Xem chi tiết"));
        return cards;
    }

    public List<Map<String, Object>> inventoryStockSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalVariants, "
                + "SUM(CASE WHEN Stock >= 10 AND Stock <= 70 THEN 1 ELSE 0 END) AS AvailableVariants, "
                + "SUM(CASE WHEN Stock > 0 AND Stock < 10 THEN 1 ELSE 0 END) AS LowStockVariants, "
                + "SUM(CASE WHEN Stock <= 0 THEN 1 ELSE 0 END) AS OutOfStockVariants "
                + "FROM ProductVariants WHERE IsDeleted = 0";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalVariants"), "Tổng SKU", "bg-info", "bi-boxes", "/admin/imports", "Xem tất cả"));
        cards.add(summaryCard(counts.get("AvailableVariants"), "Còn hàng", "bg-success", "bi-check-circle-fill", "/admin/imports?stockStatus=available", "Ổn định"));
        cards.add(summaryCard(counts.get("LowStockVariants"), "Sắp hết", "bg-warning", "bi-exclamation-triangle-fill", "/admin/imports?stockStatus=low", "Cần nhập"));
        cards.add(summaryCard(counts.get("OutOfStockVariants"), "Hết hàng", "bg-danger", "bi-x-circle-fill", "/admin/imports?stockStatus=out", "Nhập ngay"));
        return cards;
    }

    public List<Map<String, Object>> inventoryTransactionSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalTransactions, "
                + "SUM(CASE WHEN TransactionType = N'IMPORT' THEN 1 ELSE 0 END) AS ImportTransactions, "
                + "SUM(CASE WHEN TransactionType = N'RESERVE' THEN 1 ELSE 0 END) AS ReserveTransactions, "
                + "SUM(CASE WHEN TransactionType IN (N'SALE', N'CANCEL_ORDER', N'RELEASE_RESERVE', N'RETURN', N'ADJUSTMENT') THEN 1 ELSE 0 END) AS OtherTransactions "
                + "FROM InventoryTransactions";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalTransactions"), "Tổng giao dịch kho", "bg-info", "bi-arrow-left-right", "/admin/inventory-transactions", "Xem tất cả"));
        cards.add(summaryCard(counts.get("ImportTransactions"), "Nhập kho", "bg-success", "bi-box-arrow-in-down", "/admin/inventory-transactions?type=IMPORT", "Xem nhập kho"));
        cards.add(summaryCard(counts.get("ReserveTransactions"), "Giữ hàng", "bg-warning", "bi-lock-fill", "/admin/inventory-transactions?type=RESERVE", "Theo dõi giữ hàng"));
        cards.add(summaryCard(counts.get("OtherTransactions"), "Bán / hoàn / chỉnh", "bg-primary", "bi-shuffle", "/admin/inventory-transactions", "Xem chi tiết"));
        return cards;
    }

    private void applyImportToVariant(Connection connection, int detailID, int variantID, int quantity,
            BigDecimal unitCost, int accountID) throws SQLException {
        applyImportToVariant(connection, Integer.valueOf(detailID), variantID, quantity, unitCost, null, null, null,
                accountID, "Nhập kho từ phiếu nhập");
    }

    private void applyImportToVariant(Connection connection, Integer detailID, int variantID, int quantity,
            BigDecimal unitCost, BigDecimal profitMargin, BigDecimal manualSellingPrice, Boolean manualPrice,
            int accountID, String note) throws SQLException {
        String selectSql = "SELECT Stock, ReservedStock, CostPrice, ProfitMarginTarget, SellingPrice, IsPriceManual "
                + "FROM ProductVariants WITH (UPDLOCK, ROWLOCK) WHERE VariantID = ?";
        int oldStock;
        int reservedStock;
        BigDecimal oldCost;
        BigDecimal margin;
        BigDecimal currentSelling;
        boolean priceManual;
        try (PreparedStatement ps = connection.prepareStatement(selectSql)) {
            ps.setInt(1, variantID);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Variant not found: " + variantID);
                }
                oldStock = rs.getInt("Stock");
                reservedStock = rs.getInt("ReservedStock");
                oldCost = rs.getBigDecimal("CostPrice");
                margin = rs.getBigDecimal("ProfitMarginTarget");
                currentSelling = rs.getBigDecimal("SellingPrice");
                priceManual = rs.getBoolean("IsPriceManual");
            }
        }
        if (oldCost == null) {
            oldCost = BigDecimal.ZERO;
        }
        if (margin == null) {
            margin = BigDecimal.ZERO;
        }
        if (currentSelling == null) {
            currentSelling = BigDecimal.ZERO;
        }
        if (unitCost == null) {
            unitCost = BigDecimal.ZERO;
        }
        BigDecimal finalMargin = profitMargin == null ? margin : profitMargin;
        boolean finalManualPrice = manualPrice == null ? priceManual : manualPrice.booleanValue();
        int newStock = oldStock + quantity;
        BigDecimal newCost = oldCost;
        if (quantity > 0 && newStock > 0) {
            newCost = oldCost.multiply(BigDecimal.valueOf(oldStock))
                    .add(unitCost.multiply(BigDecimal.valueOf(quantity)))
                    .divide(BigDecimal.valueOf(newStock), 2, RoundingMode.HALF_UP);
        }
        BigDecimal suggestedPrice = newCost.multiply(BigDecimal.ONE.add(finalMargin.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal sellingPrice = finalManualPrice
                ? (manualSellingPrice == null ? currentSelling : manualSellingPrice)
                : suggestedPrice;

        try (PreparedStatement ps = connection.prepareStatement("UPDATE ProductVariants SET Stock = ?, CostPrice = ?, ProfitMarginTarget = ?, SuggestedPrice = ?, "
                + "SellingPrice = ?, IsPriceManual = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE VariantID = ?")) {
            ps.setInt(1, newStock);
            ps.setBigDecimal(2, newCost);
            ps.setBigDecimal(3, finalMargin);
            ps.setBigDecimal(4, suggestedPrice);
            ps.setBigDecimal(5, sellingPrice);
            ps.setBoolean(6, finalManualPrice);
            ps.setInt(7, accountID);
            ps.setInt(8, variantID);
            ps.executeUpdate();
        }
        if (quantity <= 0) {
            return;
        }
        try (PreparedStatement ps = connection.prepareStatement("INSERT INTO InventoryTransactions "
                + "(VariantID, ImportReceiptDetailID, TransactionType, QuantityChange, StockAfter, ReservedStockAfter, UnitCost, Note, CreatedBy) "
                + "VALUES (?, ?, N'IMPORT', ?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, variantID);
            if (detailID == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, detailID);
            }
            ps.setInt(3, quantity);
            ps.setInt(4, newStock);
            ps.setInt(5, reservedStock);
            ps.setBigDecimal(6, unitCost);
            ps.setString(7, note);
            ps.setInt(8, accountID);
            ps.executeUpdate();
        }
    }

    private Map<String, Object> findImportForUpdate(Connection connection, int importReceiptID) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT ImportReceiptID, Status FROM ImportReceipts WITH (UPDLOCK, ROWLOCK) WHERE ImportReceiptID = ?")) {
            ps.setInt(1, importReceiptID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : new LinkedHashMap<>();
            }
        }
    }

    private List<Map<String, Object>> findImportDetails(Connection connection, int importReceiptID) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement("SELECT ImportReceiptDetailID, VariantID, Quantity, UnitCost FROM ImportReceiptDetails WHERE ImportReceiptID = ?")) {
            ps.setInt(1, importReceiptID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapRow(rs));
                }
            }
        }
        return rows;
    }

    private void recalculateImportTotal(int importReceiptID) {
        update("UPDATE ImportReceipts SET TotalAmount = COALESCE((SELECT SUM(LineTotal) FROM ImportReceiptDetails WHERE ImportReceiptID = ?), 0), "
                + "UpdatedAt = SYSDATETIME() WHERE ImportReceiptID = ? AND Status = N'Draft'",
                ps -> {
                    ps.setInt(1, importReceiptID);
                    ps.setInt(2, importReceiptID);
                });
    }

    private AdminPage<Map<String, Object>> page(String selectSql, String countSql, List<Object> params, List<Object> countParams,
            String orderBy, String keyword, String sort, String direction, int requestedPage) {
        int page = safePage(requestedPage);
        int pageSize = DEFAULT_PAGE_SIZE;
        int total = count(countSql, countParams);
        int offset = (page - 1) * pageSize;
        List<Object> pageParams = new ArrayList<>(params);
        pageParams.add(offset);
        pageParams.add(pageSize);
        String sql = selectSql + " ORDER BY " + orderBy + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        List<Map<String, Object>> items = query(sql, pageParams);
        return new AdminPage<>(items, page, pageSize, total, keyword, sort, direction, "");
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
            throw new RuntimeException("Không truy vấn được dữ liệu kho hàng", ex);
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
            throw new RuntimeException("Không đếm được dữ liệu kho hàng", ex);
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
            throw new RuntimeException("Không tải được mục kho hàng", ex);
        }
    }

    private Map<String, Object> querySingle(String sql) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? mapRow(resultSet) : new LinkedHashMap<>();
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được tổng quan kho hàng", ex);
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

    private void update(String sql, StatementBinder binder) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được dữ liệu kho hàng", ex);
        }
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

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }
}
