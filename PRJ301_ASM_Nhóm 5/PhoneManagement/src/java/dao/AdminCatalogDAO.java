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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.AdminPage;

public class AdminCatalogDAO extends AdminBaseDAO {

    private static final int DEFAULT_PAGE_SIZE = 5;

    public AdminPage<Map<String, Object>> listCategories(String keyword, String status, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("name", "c.CategoryName");
        sorts.put("display", "c.DisplayOrder");
        sorts.put("status", "c.IsActive");
        sorts.put("products", "ProductCount");
        sorts.put("created", "c.CreatedAt");
        String sortKey = sortKey(sort, sorts, "display");
        String orderBy = resolveSort(sort, sorts, "display") + " " + safeDirection(direction) + ", c.CategoryID DESC";

        String from = " FROM Categories c "
                + "LEFT JOIN Categories parent ON parent.CategoryID = c.ParentCategoryID "
                + "LEFT JOIN Products p ON p.CategoryID = c.CategoryID AND p.IsDeleted = 0 "
                + "WHERE c.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (c.CategoryName LIKE ? OR c.Slug LIKE ? OR c.Description LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if ("1".equals(status) || "0".equals(status)) {
            from += "AND c.IsActive = ? ";
            params.add(Boolean.valueOf("1".equals(status)));
        }

        String select = "SELECT c.CategoryID, c.CategoryName, c.Slug, c.Description, c.ImageUrl, c.DisplayOrder, c.CreatedAt, "
                + "c.IsActive, parent.CategoryName AS ParentCategoryName, COUNT(p.ProductID) AS ProductCount "
                + from
                + "GROUP BY c.CategoryID, c.CategoryName, c.Slug, c.Description, c.ImageUrl, c.DisplayOrder, c.CreatedAt, c.IsActive, parent.CategoryName ";
        String count = "SELECT COUNT(*) AS Total FROM Categories c WHERE c.IsDeleted = 0 ";
        List<Object> countParams = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            count += "AND (c.CategoryName LIKE ? OR c.Slug LIKE ? OR c.Description LIKE ?) ";
            String like = like(keyword);
            countParams.add(like);
            countParams.add(like);
            countParams.add(like);
        }
        if ("1".equals(status) || "0".equals(status)) {
            count += "AND c.IsActive = ? ";
            countParams.add(Boolean.valueOf("1".equals(status)));
        }
        return page(select, count, params, countParams, orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findCategory(int id) {
        return findOne("SELECT CategoryID, ParentCategoryID, CategoryName, Slug, Description, ImageUrl, DisplayOrder, IsActive "
                + "FROM Categories WHERE CategoryID = ? AND IsDeleted = 0", id);
    }

    public boolean categorySlugExists(String slug, int excludedID) {
        if (slug == null || slug.trim().isEmpty()) {
            return false;
        }
        List<Object> params = new ArrayList<>();
        params.add(slug.trim());
        String sql = "SELECT COUNT(*) AS Total FROM Categories WHERE Slug = ?";
        if (excludedID > 0) {
            sql += " AND CategoryID <> ?";
            params.add(excludedID);
        }
        return count(sql, params) > 0;
    }

    public void saveCategory(int id, Integer parentID, String name, String slug, String description,
            String imageUrl, int displayOrder, boolean active, int accountID) {
        if (id > 0) {
            String sql = "UPDATE Categories SET ParentCategoryID = ?, CategoryName = ?, Slug = ?, Description = ?, ImageUrl = ?, "
                    + "DisplayOrder = ?, IsActive = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE CategoryID = ?";
            update(sql, ps -> {
                setNullableInt(ps, 1, parentID);
                ps.setString(2, name);
                ps.setString(3, slug);
                ps.setString(4, description);
                ps.setString(5, imageUrl);
                ps.setInt(6, displayOrder);
                ps.setBoolean(7, active);
                ps.setInt(8, accountID);
                ps.setInt(9, id);
            });
            return;
        }
        String sql = "INSERT INTO Categories (ParentCategoryID, CategoryName, Slug, Description, ImageUrl, DisplayOrder, IsActive, CreatedBy) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        update(sql, ps -> {
            setNullableInt(ps, 1, parentID);
            ps.setString(2, name);
            ps.setString(3, slug);
            ps.setString(4, description);
            ps.setString(5, imageUrl);
            ps.setInt(6, displayOrder);
            ps.setBoolean(7, active);
            ps.setInt(8, accountID);
        });
    }

    public void softDeleteCategory(int id, int accountID) {
        update("UPDATE Categories SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE CategoryID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
    }

    public AdminPage<Map<String, Object>> listBrands(String keyword, String status, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("name", "b.BrandName");
        sorts.put("status", "b.IsActive");
        sorts.put("products", "ProductCount");
        sorts.put("created", "b.CreatedAt");
        String sortKey = sortKey(sort, sorts, "name");
        String orderBy = resolveSort(sort, sorts, "name") + " " + safeDirection(direction) + ", b.BrandID DESC";
        String from = " FROM Brands b LEFT JOIN Products p ON p.BrandID = b.BrandID AND p.IsDeleted = 0 WHERE b.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (b.BrandName LIKE ? OR b.Description LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
        }
        if ("1".equals(status) || "0".equals(status)) {
            from += "AND b.IsActive = ? ";
            params.add(Boolean.valueOf("1".equals(status)));
        }
        String select = "SELECT b.BrandID, b.BrandName, b.LogoUrl, b.Description, b.IsActive, b.CreatedAt, COUNT(p.ProductID) AS ProductCount "
                + from + "GROUP BY b.BrandID, b.BrandName, b.LogoUrl, b.Description, b.IsActive, b.CreatedAt ";
        String count = "SELECT COUNT(*) AS Total FROM Brands b WHERE b.IsDeleted = 0 ";
        List<Object> countParams = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            count += "AND (b.BrandName LIKE ? OR b.Description LIKE ?) ";
            String like = like(keyword);
            countParams.add(like);
            countParams.add(like);
        }
        if ("1".equals(status) || "0".equals(status)) {
            count += "AND b.IsActive = ? ";
            countParams.add(Boolean.valueOf("1".equals(status)));
        }
        return page(select, count, params, countParams, orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findBrand(int id) {
        return findOne("SELECT BrandID, BrandName, LogoUrl, Description, IsActive FROM Brands WHERE BrandID = ? AND IsDeleted = 0", id);
    }

    public boolean brandNameExists(String name, int excludedID) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        List<Object> params = new ArrayList<>();
        params.add(name.trim());
        String sql = "SELECT COUNT(*) AS Total FROM Brands WHERE BrandName = ?";
        if (excludedID > 0) {
            sql += " AND BrandID <> ?";
            params.add(excludedID);
        }
        return count(sql, params) > 0;
    }

    public void saveBrand(int id, String name, String logoUrl, String description, boolean active, int accountID) {
        if (id > 0) {
            update("UPDATE Brands SET BrandName = ?, LogoUrl = ?, Description = ?, IsActive = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE BrandID = ?",
                    ps -> {
                        ps.setString(1, name);
                        ps.setString(2, logoUrl);
                        ps.setString(3, description);
                        ps.setBoolean(4, active);
                        ps.setInt(5, accountID);
                        ps.setInt(6, id);
                    });
            return;
        }
        update("INSERT INTO Brands (BrandName, LogoUrl, Description, IsActive, CreatedBy) VALUES (?, ?, ?, ?, ?)",
                ps -> {
                    ps.setString(1, name);
                    ps.setString(2, logoUrl);
                    ps.setString(3, description);
                    ps.setBoolean(4, active);
                    ps.setInt(5, accountID);
                });
    }

    public void softDeleteBrand(int id, int accountID) {
        update("UPDATE Brands SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE BrandID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
    }

    public AdminPage<Map<String, Object>> listProducts(String keyword, Integer categoryID, Integer brandID,
            String stockFilter, String status, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("id", "p.ProductID");
        sorts.put("name", "p.ProductName");
        sorts.put("category", "c.CategoryName");
        sorts.put("brand", "b.BrandName");
        sorts.put("stock", "stats.TotalStock");
        sorts.put("variants", "stats.VariantCount");
        sorts.put("status", "p.IsActive");
        sorts.put("created", "p.CreatedAt");
        String sortKey = sortKey(sort, sorts, "name");
        String orderBy = resolveSort(sort, sorts, "name") + " " + safeDirection(direction)
                + ("id".equals(sortKey) ? "" : ", p.ProductID DESC");
        String from = " FROM Products p "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "OUTER APPLY ("
                + " SELECT TOP 1 pi.ImageUrl FROM ProductImages pi "
                + " WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 AND pi.IsActive = 1 "
                + " ORDER BY pi.IsMain DESC, pi.DisplayOrder, pi.ImageID"
                + ") mainImage "
                + "OUTER APPLY ("
                + " SELECT COUNT(v.VariantID) AS VariantCount, COALESCE(SUM(v.Stock), 0) AS TotalStock, "
                + " COALESCE(SUM(v.ReservedStock), 0) AS ReservedStock "
                + " FROM ProductVariants v WHERE v.ProductID = p.ProductID AND v.IsDeleted = 0"
                + ") stats "
                + "WHERE p.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (p.ProductName LIKE ? OR p.Slug LIKE ? OR c.CategoryName LIKE ? OR b.BrandName LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (categoryID != null) {
            from += "AND p.CategoryID = ? ";
            params.add(categoryID);
        }
        if (brandID != null) {
            from += "AND p.BrandID = ? ";
            params.add(brandID);
        }
        if ("1".equals(status) || "0".equals(status)) {
            from += "AND p.IsActive = ? ";
            params.add(Boolean.valueOf("1".equals(status)));
        }
        if ("out".equals(stockFilter)) {
            from += "AND stats.TotalStock <= 0 ";
        } else if ("low".equals(stockFilter)) {
            from += "AND stats.TotalStock > 0 AND stats.TotalStock < 10 ";
        } else if ("over".equals(stockFilter)) {
            from += "AND stats.TotalStock > 70 ";
        } else if ("in".equals(stockFilter)) {
            from += "AND stats.TotalStock >= 10 AND stats.TotalStock <= 70 ";
        }
        String select = "SELECT p.ProductID, p.ProductName, p.Slug, p.ShortDescription, p.WarrantyMonths, p.IsActive, p.CreatedAt, "
                + "c.CategoryName, b.BrandName, mainImage.ImageUrl AS MainImageUrl, stats.VariantCount, stats.TotalStock, "
                + "stats.ReservedStock "
                + from;
        String count = "SELECT COUNT(*) AS Total FROM Products p "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "OUTER APPLY ("
                + " SELECT COALESCE(SUM(v.Stock), 0) AS TotalStock FROM ProductVariants v "
                + " WHERE v.ProductID = p.ProductID AND v.IsDeleted = 0"
                + ") stats "
                + "WHERE p.IsDeleted = 0 ";
        List<Object> countParams = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            count += "AND (p.ProductName LIKE ? OR p.Slug LIKE ? OR c.CategoryName LIKE ? OR b.BrandName LIKE ?) ";
            String like = like(keyword);
            countParams.add(like);
            countParams.add(like);
            countParams.add(like);
            countParams.add(like);
        }
        if (categoryID != null) {
            count += "AND p.CategoryID = ? ";
            countParams.add(categoryID);
        }
        if (brandID != null) {
            count += "AND p.BrandID = ? ";
            countParams.add(brandID);
        }
        if ("1".equals(status) || "0".equals(status)) {
            count += "AND p.IsActive = ? ";
            countParams.add(Boolean.valueOf("1".equals(status)));
        }
        if ("out".equals(stockFilter)) {
            count += "AND stats.TotalStock <= 0 ";
        } else if ("low".equals(stockFilter)) {
            count += "AND stats.TotalStock > 0 AND stats.TotalStock < 10 ";
        } else if ("over".equals(stockFilter)) {
            count += "AND stats.TotalStock > 70 ";
        } else if ("in".equals(stockFilter)) {
            count += "AND stats.TotalStock >= 10 AND stats.TotalStock <= 70 ";
        }
        return page(select, count, params, countParams, orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findProduct(int id) {
        return findOne("SELECT ProductID, BrandID, CategoryID, ProductName, Slug, ShortDescription, Description, WarrantyMonths, IsActive "
                + "FROM Products WHERE ProductID = ? AND IsDeleted = 0", id);
    }

    public boolean productSlugExists(String slug, int excludedID) {
        if (slug == null || slug.trim().isEmpty()) {
            return false;
        }
        List<Object> params = new ArrayList<>();
        params.add(slug.trim());
        String sql = "SELECT COUNT(*) AS Total FROM Products WHERE Slug = ?";
        if (excludedID > 0) {
            sql += " AND ProductID <> ?";
            params.add(excludedID);
        }
        return count(sql, params) > 0;
    }

    public int saveProduct(int id, Integer brandID, int categoryID, String name, String slug, String shortDescription,
            String description, int warrantyMonths, boolean active, int accountID) {
        if (id > 0) {
            update("UPDATE Products SET BrandID = ?, CategoryID = ?, ProductName = ?, Slug = ?, ShortDescription = ?, Description = ?, "
                    + "WarrantyMonths = ?, IsActive = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE ProductID = ?",
                    ps -> {
                        setNullableInt(ps, 1, brandID);
                        ps.setInt(2, categoryID);
                        ps.setString(3, name);
                        ps.setString(4, slug);
                        ps.setString(5, shortDescription);
                        ps.setString(6, description);
                        ps.setInt(7, warrantyMonths);
                        ps.setBoolean(8, active);
                        ps.setInt(9, accountID);
                        ps.setInt(10, id);
                    });
            return id;
        }
        String sql = "INSERT INTO Products (BrandID, CategoryID, ProductName, Slug, ShortDescription, Description, WarrantyMonths, IsActive, CreatedBy) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setNullableInt(ps, 1, brandID);
            ps.setInt(2, categoryID);
            ps.setString(3, name);
            ps.setString(4, slug);
            ps.setString(5, shortDescription);
            ps.setString(6, description);
            ps.setInt(7, warrantyMonths);
            ps.setBoolean(8, active);
            ps.setInt(9, accountID);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không lưu được sản phẩm", ex);
        }
        return id;
    }

    public void softDeleteProduct(int id, int accountID) {
        update("UPDATE Products SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE ProductID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
    }

    public List<Map<String, Object>> listVariantsForProduct(int productID) {
        String sql = "SELECT v.VariantID, v.ProductID, p.ProductName, v.SKU, v.VariantName, v.CostPrice, v.ProfitMarginTarget, "
                + "v.SuggestedPrice, v.SellingPrice, v.IsPriceManual, v.Stock, v.ReservedStock, v.ReorderLevel, v.IsActive, "
                + "COALESCE(attrs.AttributesText, '') AS AttributesText "
                + variantFrom()
                + "AND v.ProductID = ? ORDER BY v.VariantID DESC";
        List<Object> params = new ArrayList<>();
        params.add(productID);
        return query(sql, params);
    }

    public List<Map<String, Object>> listImagesForProduct(int productID) {
        String sql = "SELECT pi.ImageID, pi.ProductID, pi.VariantID, v.VariantName, pi.ImageUrl, pi.AltText, "
                + "pi.DisplayOrder, pi.IsMain, pi.IsActive "
                + "FROM ProductImages pi "
                + "LEFT JOIN ProductVariants v ON v.VariantID = pi.VariantID "
                + "WHERE pi.IsDeleted = 0 AND pi.ProductID = ? "
                + "ORDER BY pi.IsMain DESC, pi.DisplayOrder, pi.ImageID DESC";
        List<Object> params = new ArrayList<>();
        params.add(productID);
        return query(sql, params);
    }

    public List<Map<String, Object>> listSpecificationsForProduct(int productID) {
        String sql = "SELECT SpecificationID, ProductID, SpecGroup, SpecName, SpecValue, DisplayOrder "
                + "FROM ProductSpecifications WHERE ProductID = ? ORDER BY DisplayOrder, SpecificationID";
        List<Object> params = new ArrayList<>();
        params.add(productID);
        return query(sql, params);
    }

    public Map<String, Object> productCompletion(int productID) {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM ProductVariants WHERE ProductID = ? AND IsDeleted = 0) AS VariantCount, "
                + "(SELECT COUNT(*) FROM ProductVariants WHERE ProductID = ? AND IsDeleted = 0 AND IsActive = 1 AND SellingPrice > 0) AS PricedVariantCount, "
                + "(SELECT COALESCE(SUM(Stock), 0) FROM ProductVariants WHERE ProductID = ? AND IsDeleted = 0) AS TotalStock, "
                + "(SELECT COUNT(*) FROM ProductImages WHERE ProductID = ? AND IsDeleted = 0) AS ImageCount, "
                + "(SELECT COUNT(*) FROM ProductImages WHERE ProductID = ? AND IsDeleted = 0 AND IsMain = 1) AS MainImageCount, "
                + "(SELECT COUNT(*) FROM ProductSpecifications WHERE ProductID = ?) AS SpecCount";
        List<Object> params = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            params.add(productID);
        }
        List<Map<String, Object>> rows = query(sql, params);
        return rows.isEmpty() ? new LinkedHashMap<>() : rows.get(0);
    }

    public AdminPage<Map<String, Object>> listAttributes(String keyword, String status, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("name", "a.AttributeName");
        sorts.put("values", "ValueCount");
        sorts.put("status", "a.IsActive");
        sorts.put("created", "a.CreatedAt");
        String sortKey = sortKey(sort, sorts, "name");
        String orderBy = resolveSort(sort, sorts, "name") + " " + safeDirection(direction) + ", a.AttributeID DESC";
        String from = " FROM Attributes a LEFT JOIN AttributeValues av ON av.AttributeID = a.AttributeID AND av.IsDeleted = 0 WHERE a.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (a.AttributeName LIKE ? OR a.Description LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
        }
        if ("1".equals(status) || "0".equals(status)) {
            from += "AND a.IsActive = ? ";
            params.add(Boolean.valueOf("1".equals(status)));
        }
        String select = "SELECT a.AttributeID, a.AttributeName, a.Description, a.IsActive, a.CreatedAt, COUNT(av.AttributeValueID) AS ValueCount "
                + from + "GROUP BY a.AttributeID, a.AttributeName, a.Description, a.IsActive, a.CreatedAt ";
        String count = "SELECT COUNT(*) AS Total FROM Attributes a WHERE a.IsDeleted = 0 ";
        List<Object> countParams = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            count += "AND (a.AttributeName LIKE ? OR a.Description LIKE ?) ";
            String like = like(keyword);
            countParams.add(like);
            countParams.add(like);
        }
        if ("1".equals(status) || "0".equals(status)) {
            count += "AND a.IsActive = ? ";
            countParams.add(Boolean.valueOf("1".equals(status)));
        }
        return page(select, count, params, countParams, orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findAttribute(int id) {
        return findOne("SELECT AttributeID, AttributeName, Description, IsActive FROM Attributes WHERE AttributeID = ? AND IsDeleted = 0", id);
    }

    public boolean attributeNameExists(String name, int excludedID) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        List<Object> params = new ArrayList<>();
        params.add(name.trim());
        String sql = "SELECT COUNT(*) AS Total FROM Attributes WHERE AttributeName = ?";
        if (excludedID > 0) {
            sql += " AND AttributeID <> ?";
            params.add(excludedID);
        }
        return count(sql, params) > 0;
    }

    public List<Map<String, Object>> listAttributesForConfig() {
        return listAttributesForConfig("", "", "name", "asc");
    }

    public List<Map<String, Object>> listAttributesForConfig(String keyword, String status, String sort, String direction) {
        return listAttributesForConfig(keyword, status, sort, direction, 1).getItems();
    }

    public AdminPage<Map<String, Object>> listAttributesForConfig(String keyword, String status, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("name", "a.AttributeName");
        sorts.put("values", "ValueCount");
        sorts.put("categories", "CategoryCount");
        sorts.put("status", "a.IsActive");
        String sortKey = sortKey(sort, sorts, "name");
        String orderBy = resolveSort(sort, sorts, "name") + " " + safeDirection(direction) + ", a.AttributeID DESC";
        String from = " FROM Attributes a "
                + "LEFT JOIN AttributeValues av ON av.AttributeID = a.AttributeID AND av.IsDeleted = 0 "
                + "LEFT JOIN CategoryAttributes ca ON ca.AttributeID = a.AttributeID "
                + "WHERE a.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        List<Object> countParams = new ArrayList<>();
        String count = "SELECT COUNT(*) AS Total FROM Attributes a WHERE a.IsDeleted = 0 ";
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (a.AttributeName LIKE ? OR a.Description LIKE ?) ";
            count += "AND (a.AttributeName LIKE ? OR a.Description LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            countParams.add(like);
            countParams.add(like);
        }
        if ("1".equals(status) || "0".equals(status)) {
            from += "AND a.IsActive = ? ";
            count += "AND a.IsActive = ? ";
            params.add(Boolean.valueOf("1".equals(status)));
            countParams.add(Boolean.valueOf("1".equals(status)));
        }
        String select = "SELECT a.AttributeID, a.AttributeName, a.Description, a.IsActive, "
                + "COUNT(DISTINCT av.AttributeValueID) AS ValueCount, "
                + "COUNT(DISTINCT ca.CategoryID) AS CategoryCount "
                + from
                + "GROUP BY a.AttributeID, a.AttributeName, a.Description, a.IsActive ";
        return page(select, count, params, countParams, orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findAttributeConfig(int id) {
        String sql = "SELECT a.AttributeID, a.AttributeName, a.Description, a.IsActive, "
                + "COUNT(DISTINCT av.AttributeValueID) AS ValueCount, "
                + "COUNT(DISTINCT ca.CategoryID) AS CategoryCount, "
                + "COUNT(DISTINCT CASE WHEN ca.IsRequired = 1 THEN ca.CategoryID END) AS RequiredCount "
                + "FROM Attributes a "
                + "LEFT JOIN AttributeValues av ON av.AttributeID = a.AttributeID AND av.IsDeleted = 0 "
                + "LEFT JOIN CategoryAttributes ca ON ca.AttributeID = a.AttributeID "
                + "WHERE a.AttributeID = ? AND a.IsDeleted = 0 "
                + "GROUP BY a.AttributeID, a.AttributeName, a.Description, a.IsActive";
        List<Object> params = new ArrayList<>();
        params.add(id);
        List<Map<String, Object>> rows = query(sql, params);
        return rows.isEmpty() ? new LinkedHashMap<>() : rows.get(0);
    }

    public void saveAttribute(int id, String name, String description, boolean active, int accountID) {
        if (id > 0) {
            update("UPDATE Attributes SET AttributeName = ?, Description = ?, IsActive = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE AttributeID = ?",
                    ps -> {
                        ps.setString(1, name);
                        ps.setString(2, description);
                        ps.setBoolean(3, active);
                        ps.setInt(4, accountID);
                        ps.setInt(5, id);
                    });
            return;
        }
        update("INSERT INTO Attributes (AttributeName, Description, IsActive, CreatedBy) VALUES (?, ?, ?, ?)",
                ps -> {
                    ps.setString(1, name);
                    ps.setString(2, description);
                    ps.setBoolean(3, active);
                    ps.setInt(4, accountID);
                });
    }

    public void softDeleteAttribute(int id, int accountID) {
        update("UPDATE Attributes SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE AttributeID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
    }

    public AdminPage<Map<String, Object>> listAttributeValues(String keyword, Integer attributeID, String status,
            String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("attribute", "a.AttributeName");
        sorts.put("value", "av.ValueName");
        sorts.put("display", "av.DisplayOrder");
        sorts.put("status", "av.IsActive");
        String sortKey = sortKey(sort, sorts, "attribute");
        String orderBy = resolveSort(sort, sorts, "attribute") + " " + safeDirection(direction) + ", av.DisplayOrder, av.AttributeValueID DESC";
        String from = " FROM AttributeValues av INNER JOIN Attributes a ON a.AttributeID = av.AttributeID WHERE av.IsDeleted = 0 AND a.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (av.ValueName LIKE ? OR a.AttributeName LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
        }
        if (attributeID != null) {
            from += "AND av.AttributeID = ? ";
            params.add(attributeID);
        }
        if ("1".equals(status) || "0".equals(status)) {
            from += "AND av.IsActive = ? ";
            params.add(Boolean.valueOf("1".equals(status)));
        }
        String select = "SELECT av.AttributeValueID, av.AttributeID, a.AttributeName, av.ValueName, av.DisplayOrder, av.IsActive " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findAttributeValue(int id) {
        return findOne("SELECT AttributeValueID, AttributeID, ValueName, DisplayOrder, IsActive FROM AttributeValues WHERE AttributeValueID = ? AND IsDeleted = 0", id);
    }

    public boolean attributeValueExists(int attributeID, String valueName, int excludedID) {
        if (attributeID <= 0 || valueName == null || valueName.trim().isEmpty()) {
            return false;
        }
        List<Object> params = new ArrayList<>();
        params.add(attributeID);
        params.add(valueName.trim());
        String sql = "SELECT COUNT(*) AS Total FROM AttributeValues WHERE AttributeID = ? AND ValueName = ?";
        if (excludedID > 0) {
            sql += " AND AttributeValueID <> ?";
            params.add(excludedID);
        }
        return count(sql, params) > 0;
    }

    public List<Map<String, Object>> listAttributeValuesForConfig() {
        String sql = "SELECT av.AttributeValueID, av.AttributeID, a.AttributeName, av.ValueName, av.DisplayOrder, av.IsActive "
                + "FROM AttributeValues av "
                + "INNER JOIN Attributes a ON a.AttributeID = av.AttributeID "
                + "WHERE av.IsDeleted = 0 AND a.IsDeleted = 0 "
                + "ORDER BY a.AttributeName, av.DisplayOrder, av.ValueName";
        return query(sql, new ArrayList<>());
    }

    public List<Map<String, Object>> listAttributeValuesByAttribute(int attributeID) {
        String sql = "SELECT av.AttributeValueID, av.AttributeID, a.AttributeName, av.ValueName, av.DisplayOrder, av.IsActive "
                + "FROM AttributeValues av "
                + "INNER JOIN Attributes a ON a.AttributeID = av.AttributeID "
                + "WHERE av.IsDeleted = 0 AND a.IsDeleted = 0 AND av.AttributeID = ? "
                + "ORDER BY av.DisplayOrder, av.ValueName";
        List<Object> params = new ArrayList<>();
        params.add(attributeID);
        return query(sql, params);
    }

    public void saveAttributeValue(int id, int attributeID, String valueName, int displayOrder, boolean active, int accountID) {
        if (id > 0) {
            update("UPDATE AttributeValues SET AttributeID = ?, ValueName = ?, DisplayOrder = ?, IsActive = ?, UpdatedAt = SYSDATETIME() WHERE AttributeValueID = ?",
                    ps -> {
                        ps.setInt(1, attributeID);
                        ps.setString(2, valueName);
                        ps.setInt(3, displayOrder);
                        ps.setBoolean(4, active);
                        ps.setInt(5, id);
                    });
            return;
        }
        update("INSERT INTO AttributeValues (AttributeID, ValueName, DisplayOrder, IsActive) VALUES (?, ?, ?, ?)",
                ps -> {
                    ps.setInt(1, attributeID);
                    ps.setString(2, valueName);
                    ps.setInt(3, displayOrder);
                    ps.setBoolean(4, active);
                });
    }

    public void softDeleteAttributeValue(int id, int accountID) {
        update("UPDATE AttributeValues SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE AttributeValueID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
    }

    public AdminPage<Map<String, Object>> listCategoryAttributes(Integer categoryID, String keyword, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("category", "c.CategoryName");
        sorts.put("attribute", "a.AttributeName");
        sorts.put("display", "ca.DisplayOrder");
        String sortKey = sortKey(sort, sorts, "category");
        String orderBy = resolveSort(sort, sorts, "category") + " " + safeDirection(direction) + ", ca.DisplayOrder, ca.CategoryAttributeID DESC";
        String from = " FROM CategoryAttributes ca INNER JOIN Categories c ON c.CategoryID = ca.CategoryID "
                + "INNER JOIN Attributes a ON a.AttributeID = ca.AttributeID WHERE c.IsDeleted = 0 AND a.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (categoryID != null) {
            from += "AND ca.CategoryID = ? ";
            params.add(categoryID);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (c.CategoryName LIKE ? OR a.AttributeName LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
        }
        String select = "SELECT ca.CategoryAttributeID, ca.CategoryID, ca.AttributeID, c.CategoryName, a.AttributeName, ca.IsRequired, ca.DisplayOrder " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public void saveCategoryAttribute(int categoryID, int attributeID, boolean required, int displayOrder) {
        update("IF EXISTS (SELECT 1 FROM CategoryAttributes WHERE CategoryID = ? AND AttributeID = ?) "
                + "UPDATE CategoryAttributes SET IsRequired = ?, DisplayOrder = ? WHERE CategoryID = ? AND AttributeID = ? "
                + "ELSE INSERT INTO CategoryAttributes (CategoryID, AttributeID, IsRequired, DisplayOrder) VALUES (?, ?, ?, ?)",
                ps -> {
                    ps.setInt(1, categoryID);
                    ps.setInt(2, attributeID);
                    ps.setBoolean(3, required);
                    ps.setInt(4, displayOrder);
                    ps.setInt(5, categoryID);
                    ps.setInt(6, attributeID);
                    ps.setInt(7, categoryID);
                    ps.setInt(8, attributeID);
                    ps.setBoolean(9, required);
                    ps.setInt(10, displayOrder);
                });
    }

    public void deleteCategoryAttribute(int id) {
        update("DELETE FROM CategoryAttributes WHERE CategoryAttributeID = ?", ps -> ps.setInt(1, id));
    }

    public List<Map<String, Object>> listCategoryAttributesForConfig() {
        String sql = "SELECT ca.CategoryAttributeID, ca.CategoryID, c.CategoryName, ca.AttributeID, a.AttributeName, ca.IsRequired, ca.DisplayOrder "
                + "FROM CategoryAttributes ca "
                + "INNER JOIN Categories c ON c.CategoryID = ca.CategoryID "
                + "INNER JOIN Attributes a ON a.AttributeID = ca.AttributeID "
                + "WHERE c.IsDeleted = 0 AND a.IsDeleted = 0 "
                + "ORDER BY c.DisplayOrder, c.CategoryName, ca.DisplayOrder, a.AttributeName";
        return query(sql, new ArrayList<>());
    }

    public List<Map<String, Object>> listCategoryAttributesByAttribute(int attributeID) {
        String sql = "SELECT ca.CategoryAttributeID, ca.CategoryID, c.CategoryName, ca.AttributeID, a.AttributeName, ca.IsRequired, ca.DisplayOrder "
                + "FROM CategoryAttributes ca "
                + "INNER JOIN Categories c ON c.CategoryID = ca.CategoryID "
                + "INNER JOIN Attributes a ON a.AttributeID = ca.AttributeID "
                + "WHERE c.IsDeleted = 0 AND a.IsDeleted = 0 AND ca.AttributeID = ? "
                + "ORDER BY c.DisplayOrder, c.CategoryName";
        List<Object> params = new ArrayList<>();
        params.add(attributeID);
        return query(sql, params);
    }

    public AdminPage<Map<String, Object>> listVariants(String keyword, Integer productID, String status, String stockFilter,
            String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("product", "p.ProductName");
        sorts.put("sku", "v.SKU");
        sorts.put("name", "v.VariantName");
        sorts.put("stock", "v.Stock");
        sorts.put("price", "v.SellingPrice");
        sorts.put("margin", "v.ProfitMarginTarget");
        sorts.put("status", "v.IsActive");
        String sortKey = sortKey(sort, sorts, "product");
        String orderBy = resolveSort(sort, sorts, "product") + " " + safeDirection(direction) + ", v.VariantID DESC";
        String from = variantFrom();
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (p.ProductName LIKE ? OR v.SKU LIKE ? OR v.VariantName LIKE ? OR attrs.AttributesText LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (productID != null) {
            from += "AND v.ProductID = ? ";
            params.add(productID);
        }
        if ("1".equals(status) || "0".equals(status)) {
            from += "AND v.IsActive = ? ";
            params.add(Boolean.valueOf("1".equals(status)));
        }
        if ("out".equals(stockFilter)) {
            from += "AND v.Stock <= 0 ";
        } else if ("low".equals(stockFilter)) {
            from += "AND v.Stock > 0 AND v.Stock < 10 ";
        } else if ("over".equals(stockFilter)) {
            from += "AND v.Stock > 70 ";
        } else if ("available".equals(stockFilter)) {
            from += "AND v.Stock >= 10 AND v.Stock <= 70 ";
        }
        String select = "SELECT v.VariantID, v.ProductID, p.ProductName, v.SKU, v.VariantName, v.CostPrice, v.ProfitMarginTarget, "
                + "v.SuggestedPrice, v.SellingPrice, v.IsPriceManual, v.Stock, v.ReservedStock, v.ReorderLevel, v.IsActive, COALESCE(attrs.AttributesText, '') AS AttributesText "
                + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findVariantAdmin(int id) {
        return findOne("SELECT VariantID, ProductID, SKU, VariantName, CostPrice, ProfitMarginTarget, SuggestedPrice, SellingPrice, "
                + "IsPriceManual, Stock, ReservedStock, ReorderLevel, IsActive FROM ProductVariants WHERE VariantID = ? AND IsDeleted = 0", id);
    }

    public boolean variantSkuExists(String sku, int excludedID) {
        if (sku == null || sku.trim().isEmpty()) {
            return false;
        }
        List<Object> params = new ArrayList<>();
        params.add(sku.trim());
        String sql = "SELECT COUNT(*) AS Total FROM ProductVariants WHERE SKU = ?";
        if (excludedID > 0) {
            sql += " AND VariantID <> ?";
            params.add(excludedID);
        }
        return count(sql, params) > 0;
    }

    public Map<Integer, Integer> findVariantAttributeValues(int variantID) {
        Map<Integer, Integer> values = new LinkedHashMap<>();
        String sql = "SELECT AttributeID, AttributeValueID FROM ProductVariantAttributeValues WHERE VariantID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, variantID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    values.put(resultSet.getInt("AttributeID"), resultSet.getInt("AttributeValueID"));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được thuộc tính biến thể", ex);
        }
        return values;
    }

    public Map<Integer, Map<Integer, Integer>> listVariantAttributeSelectionsForProduct(int productID) {
        Map<Integer, Map<Integer, Integer>> selections = new LinkedHashMap<>();
        String sql = "SELECT v.VariantID, pvav.AttributeID, pvav.AttributeValueID "
                + "FROM ProductVariants v "
                + "LEFT JOIN ProductVariantAttributeValues pvav ON pvav.VariantID = v.VariantID "
                + "WHERE v.ProductID = ? AND v.IsDeleted = 0 "
                + "ORDER BY v.VariantID, pvav.AttributeID";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int variantID = resultSet.getInt("VariantID");
                    Map<Integer, Integer> values = selections.computeIfAbsent(variantID, key -> new LinkedHashMap<>());
                    Object attributeID = resultSet.getObject("AttributeID");
                    Object attributeValueID = resultSet.getObject("AttributeValueID");
                    if (attributeID instanceof Number && attributeValueID instanceof Number) {
                        values.put(((Number) attributeID).intValue(), ((Number) attributeValueID).intValue());
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được thuộc tính biến thể", ex);
        }
        return selections;
    }

    public void saveVariant(int id, int productID, String sku, String variantName, BigDecimal costPrice,
            BigDecimal profitMargin, BigDecimal sellingPrice, boolean priceManual, int reorderLevel,
            boolean active, Map<Integer, Integer> attributeValues, int accountID) {
        BigDecimal safeCost = costPrice == null ? BigDecimal.ZERO : costPrice;
        BigDecimal safeMargin = profitMargin == null ? BigDecimal.ZERO : profitMargin;
        BigDecimal suggested = safeCost.multiply(BigDecimal.ONE.add(safeMargin.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal finalSelling = priceManual ? (sellingPrice == null ? suggested : sellingPrice) : suggested;

        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                int variantID = id;
                if (id > 0) {
                    try (PreparedStatement ps = connection.prepareStatement("UPDATE ProductVariants SET ProductID = ?, SKU = ?, VariantName = ?, CostPrice = ?, "
                            + "ProfitMarginTarget = ?, SuggestedPrice = ?, SellingPrice = ?, IsPriceManual = ?, ReorderLevel = ?, IsActive = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE VariantID = ?")) {
                        ps.setInt(1, productID);
                        ps.setString(2, sku);
                        ps.setString(3, variantName);
                        ps.setBigDecimal(4, safeCost);
                        ps.setBigDecimal(5, safeMargin);
                        ps.setBigDecimal(6, suggested);
                        ps.setBigDecimal(7, finalSelling);
                        ps.setBoolean(8, priceManual);
                        ps.setInt(9, reorderLevel);
                        ps.setBoolean(10, active);
                        ps.setInt(11, accountID);
                        ps.setInt(12, id);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = connection.prepareStatement("INSERT INTO ProductVariants "
                            + "(ProductID, SKU, VariantName, CostPrice, ProfitMarginTarget, SuggestedPrice, SellingPrice, IsPriceManual, ReorderLevel, IsActive, CreatedBy) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, productID);
                        ps.setString(2, sku);
                        ps.setString(3, variantName);
                        ps.setBigDecimal(4, safeCost);
                        ps.setBigDecimal(5, safeMargin);
                        ps.setBigDecimal(6, suggested);
                        ps.setBigDecimal(7, finalSelling);
                        ps.setBoolean(8, priceManual);
                        ps.setInt(9, reorderLevel);
                        ps.setBoolean(10, active);
                        ps.setInt(11, accountID);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) {
                                variantID = keys.getInt(1);
                            }
                        }
                    }
                }
                try (PreparedStatement ps = connection.prepareStatement("DELETE FROM ProductVariantAttributeValues WHERE VariantID = ?")) {
                    ps.setInt(1, variantID);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = connection.prepareStatement("INSERT INTO ProductVariantAttributeValues (VariantID, AttributeID, AttributeValueID) VALUES (?, ?, ?)")) {
                    for (Map.Entry<Integer, Integer> entry : attributeValues.entrySet()) {
                        if (entry.getValue() != null && entry.getValue() > 0) {
                            ps.setInt(1, variantID);
                            ps.setInt(2, entry.getKey());
                            ps.setInt(3, entry.getValue());
                            ps.addBatch();
                        }
                    }
                    ps.executeBatch();
                }
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không lưu được biến thể", ex);
        }
    }

    public void updateVariantQuick(int id, int productID, String sku, String variantName, boolean active,
            Map<Integer, Integer> attributeValues, int accountID) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement ps = connection.prepareStatement("UPDATE ProductVariants SET SKU = ?, VariantName = ?, "
                        + "IsActive = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() "
                        + "WHERE VariantID = ? AND ProductID = ? AND IsDeleted = 0")) {
                    ps.setString(1, sku);
                    ps.setString(2, variantName);
                    ps.setBoolean(3, active);
                    ps.setInt(4, accountID);
                    ps.setInt(5, id);
                    ps.setInt(6, productID);
                    ps.executeUpdate();
                }
                replaceVariantAttributes(connection, id, attributeValues);
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được biến thể", ex);
        }
    }

    @SuppressWarnings("unchecked")
    public int createVariantDrafts(int productID, List<Map<String, Object>> drafts, BigDecimal costPrice,
            BigDecimal profitMargin, BigDecimal sellingPrice, boolean priceManual, int reorderLevel,
            boolean active, int accountID) {
        BigDecimal safeCost = costPrice == null ? BigDecimal.ZERO : costPrice;
        BigDecimal safeMargin = profitMargin == null ? BigDecimal.ZERO : profitMargin;
        BigDecimal suggested = safeCost.multiply(BigDecimal.ONE.add(safeMargin.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal finalSelling = priceManual ? (sellingPrice == null ? suggested : sellingPrice) : suggested;

        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                Set<String> existingSkus = existingVariantSkus(connection);
                Set<String> existingCombinations = existingCombinationKeys(connection, productID);
                int created = 0;
                for (Map<String, Object> draft : drafts) {
                    String sku = String.valueOf(draft.get("sku"));
                    String variantName = String.valueOf(draft.get("variantName"));
                    Map<Integer, Integer> attributeValues = (Map<Integer, Integer>) draft.get("attributeValues");
                    String combinationKey = combinationKey(attributeValues);
                    if (sku.trim().isEmpty() || existingSkus.contains(sku.toUpperCase()) || existingCombinations.contains(combinationKey)) {
                        continue;
                    }
                    int variantID;
                    try (PreparedStatement ps = connection.prepareStatement("INSERT INTO ProductVariants "
                            + "(ProductID, SKU, VariantName, CostPrice, ProfitMarginTarget, SuggestedPrice, SellingPrice, IsPriceManual, ReorderLevel, IsActive, CreatedBy) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, productID);
                        ps.setString(2, sku);
                        ps.setString(3, variantName);
                        ps.setBigDecimal(4, safeCost);
                        ps.setBigDecimal(5, safeMargin);
                        ps.setBigDecimal(6, suggested);
                        ps.setBigDecimal(7, finalSelling);
                        ps.setBoolean(8, priceManual);
                        ps.setInt(9, reorderLevel);
                        ps.setBoolean(10, active);
                        ps.setInt(11, accountID);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next()) {
                                continue;
                            }
                            variantID = keys.getInt(1);
                        }
                    }
                    insertVariantAttributes(connection, variantID, attributeValues);
                    existingSkus.add(sku.toUpperCase());
                    existingCombinations.add(combinationKey);
                    created++;
                }
                connection.commit();
                return created;
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tạo được biến thể từ thuộc tính", ex);
        }
    }

    private void replaceVariantAttributes(Connection connection, int variantID, Map<Integer, Integer> attributeValues)
            throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM ProductVariantAttributeValues WHERE VariantID = ?")) {
            ps.setInt(1, variantID);
            ps.executeUpdate();
        }
        insertVariantAttributes(connection, variantID, attributeValues);
    }

    private void insertVariantAttributes(Connection connection, int variantID, Map<Integer, Integer> attributeValues)
            throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("INSERT INTO ProductVariantAttributeValues (VariantID, AttributeID, AttributeValueID) VALUES (?, ?, ?)")) {
            for (Map.Entry<Integer, Integer> entry : attributeValues.entrySet()) {
                if (entry.getValue() != null && entry.getValue() > 0) {
                    ps.setInt(1, variantID);
                    ps.setInt(2, entry.getKey());
                    ps.setInt(3, entry.getValue());
                    ps.addBatch();
                }
            }
            ps.executeBatch();
        }
    }

    private Set<String> existingVariantSkus(Connection connection) throws SQLException {
        Set<String> skus = new HashSet<>();
        try (PreparedStatement ps = connection.prepareStatement("SELECT SKU FROM ProductVariants");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                skus.add(rs.getString("SKU").toUpperCase());
            }
        }
        return skus;
    }

    private Set<String> existingCombinationKeys(Connection connection, int productID) throws SQLException {
        Map<Integer, Map<Integer, Integer>> combinations = new LinkedHashMap<>();
        String sql = "SELECT v.VariantID, pvav.AttributeID, pvav.AttributeValueID "
                + "FROM ProductVariants v "
                + "LEFT JOIN ProductVariantAttributeValues pvav ON pvav.VariantID = v.VariantID "
                + "WHERE v.ProductID = ? AND v.IsDeleted = 0 "
                + "ORDER BY v.VariantID, pvav.AttributeID";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, productID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int variantID = rs.getInt("VariantID");
                    Map<Integer, Integer> values = combinations.computeIfAbsent(variantID, key -> new LinkedHashMap<>());
                    Object attributeID = rs.getObject("AttributeID");
                    Object attributeValueID = rs.getObject("AttributeValueID");
                    if (attributeID instanceof Number && attributeValueID instanceof Number) {
                        values.put(((Number) attributeID).intValue(), ((Number) attributeValueID).intValue());
                    }
                }
            }
        }
        Set<String> keys = new HashSet<>();
        for (Map<Integer, Integer> values : combinations.values()) {
            keys.add(combinationKey(values));
        }
        return keys;
    }

    private String combinationKey(Map<Integer, Integer> attributeValues) {
        StringBuilder key = new StringBuilder();
        attributeValues.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> key.append(entry.getKey()).append(':').append(entry.getValue()).append('|'));
        return key.toString();
    }

    public void softDeleteVariant(int id, int accountID) {
        update("UPDATE ProductVariants SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE VariantID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
    }

    public AdminPage<Map<String, Object>> listImages(String keyword, Integer productID, String status, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("product", "p.ProductName");
        sorts.put("display", "pi.DisplayOrder");
        sorts.put("status", "pi.IsActive");
        sorts.put("created", "pi.CreatedAt");
        String sortKey = sortKey(sort, sorts, "product");
        String orderBy = resolveSort(sort, sorts, "product") + " " + safeDirection(direction) + ", pi.DisplayOrder, pi.ImageID DESC";
        String from = " FROM ProductImages pi INNER JOIN Products p ON p.ProductID = pi.ProductID "
                + "LEFT JOIN ProductVariants v ON v.VariantID = pi.VariantID WHERE pi.IsDeleted = 0 AND p.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (p.ProductName LIKE ? OR pi.ImageUrl LIKE ? OR pi.AltText LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (productID != null) {
            from += "AND pi.ProductID = ? ";
            params.add(productID);
        }
        if ("1".equals(status) || "0".equals(status)) {
            from += "AND pi.IsActive = ? ";
            params.add(Boolean.valueOf("1".equals(status)));
        }
        String select = "SELECT pi.ImageID, pi.ProductID, p.ProductName, pi.VariantID, v.VariantName, pi.ImageUrl, pi.AltText, pi.DisplayOrder, pi.IsMain, pi.IsActive " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findImage(int id) {
        return findOne("SELECT ImageID, ProductID, VariantID, ImageUrl, AltText, DisplayOrder, IsMain, IsActive FROM ProductImages WHERE ImageID = ? AND IsDeleted = 0", id);
    }

    public void saveImage(int id, int productID, Integer variantID, String imageUrl, String altText, int displayOrder,
            boolean main, boolean active, int accountID) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (main) {
                    try (PreparedStatement ps = connection.prepareStatement("UPDATE ProductImages SET IsMain = 0 WHERE ProductID = ?")) {
                        ps.setInt(1, productID);
                        ps.executeUpdate();
                    }
                }
                if (id > 0) {
                    try (PreparedStatement ps = connection.prepareStatement("UPDATE ProductImages SET ProductID = ?, VariantID = ?, ImageUrl = ?, AltText = ?, DisplayOrder = ?, IsMain = ?, IsActive = ? WHERE ImageID = ?")) {
                        ps.setInt(1, productID);
                        setNullableInt(ps, 2, variantID);
                        ps.setString(3, imageUrl);
                        ps.setString(4, altText);
                        ps.setInt(5, displayOrder);
                        ps.setBoolean(6, main);
                        ps.setBoolean(7, active);
                        ps.setInt(8, id);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = connection.prepareStatement("INSERT INTO ProductImages (ProductID, VariantID, ImageUrl, AltText, DisplayOrder, IsMain, IsActive) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                        ps.setInt(1, productID);
                        setNullableInt(ps, 2, variantID);
                        ps.setString(3, imageUrl);
                        ps.setString(4, altText);
                        ps.setInt(5, displayOrder);
                        ps.setBoolean(6, main);
                        ps.setBoolean(7, active);
                        ps.executeUpdate();
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không lưu được ảnh sản phẩm", ex);
        }
    }

    public void softDeleteImage(int id, int accountID) {
        update("UPDATE ProductImages SET IsDeleted = 1, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE ImageID = ?",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, id);
                });
    }

    public AdminPage<Map<String, Object>> listSpecifications(String keyword, Integer productID, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("product", "p.ProductName");
        sorts.put("group", "ps.SpecGroup");
        sorts.put("name", "ps.SpecName");
        sorts.put("display", "ps.DisplayOrder");
        String sortKey = sortKey(sort, sorts, "product");
        String orderBy = resolveSort(sort, sorts, "product") + " " + safeDirection(direction) + ", ps.DisplayOrder, ps.SpecificationID DESC";
        String from = " FROM ProductSpecifications ps INNER JOIN Products p ON p.ProductID = ps.ProductID WHERE p.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (p.ProductName LIKE ? OR ps.SpecGroup LIKE ? OR ps.SpecName LIKE ? OR ps.SpecValue LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (productID != null) {
            from += "AND ps.ProductID = ? ";
            params.add(productID);
        }
        String select = "SELECT ps.SpecificationID, ps.ProductID, p.ProductName, ps.SpecGroup, ps.SpecName, ps.SpecValue, ps.DisplayOrder " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findSpecification(int id) {
        return findOne("SELECT SpecificationID, ProductID, SpecGroup, SpecName, SpecValue, DisplayOrder FROM ProductSpecifications WHERE SpecificationID = ?", id);
    }

    public void saveSpecification(int id, int productID, String group, String name, String value, int displayOrder) {
        if (id > 0) {
            update("UPDATE ProductSpecifications SET ProductID = ?, SpecGroup = ?, SpecName = ?, SpecValue = ?, DisplayOrder = ?, UpdatedAt = SYSDATETIME() WHERE SpecificationID = ?",
                    ps -> {
                        ps.setInt(1, productID);
                        ps.setString(2, group);
                        ps.setString(3, name);
                        ps.setString(4, value);
                        ps.setInt(5, displayOrder);
                        ps.setInt(6, id);
                    });
            return;
        }
        update("INSERT INTO ProductSpecifications (ProductID, SpecGroup, SpecName, SpecValue, DisplayOrder) VALUES (?, ?, ?, ?, ?)",
                ps -> {
                    ps.setInt(1, productID);
                    ps.setString(2, group);
                    ps.setString(3, name);
                    ps.setString(4, value);
                    ps.setInt(5, displayOrder);
                });
    }

    public void deleteSpecification(int id) {
        update("DELETE FROM ProductSpecifications WHERE SpecificationID = ?", ps -> ps.setInt(1, id));
    }

    public List<Map<String, Object>> listCategoryOptions() {
        return listOptions("SELECT CategoryID AS id, CategoryName AS name FROM Categories WHERE IsDeleted = 0 ORDER BY DisplayOrder, CategoryName");
    }

    public List<Map<String, Object>> listBrandOptions() {
        return listOptions("SELECT BrandID AS id, BrandName AS name FROM Brands WHERE IsDeleted = 0 ORDER BY BrandName");
    }

    public List<Map<String, Object>> listProductOptions() {
        return listOptions("SELECT ProductID AS id, ProductName AS name FROM Products WHERE IsDeleted = 0 ORDER BY ProductName");
    }

    public List<Map<String, Object>> listProductNavigatorOptions() {
        return query("SELECT ProductID AS id, ProductName AS name, CategoryID AS categoryID, BrandID AS brandID "
                + "FROM Products WHERE IsDeleted = 0 ORDER BY ProductName", new ArrayList<>());
    }

    public List<Map<String, Object>> listAttributeOptions() {
        return listOptions("SELECT AttributeID AS id, AttributeName AS name FROM Attributes WHERE IsDeleted = 0 ORDER BY AttributeName");
    }

    public List<Map<String, Object>> listVariantOptions(Integer productID) {
        String sql = "SELECT v.VariantID AS id, CONCAT(p.ProductName, N' - ', v.VariantName, N' (', v.SKU, N')') AS name "
                + "FROM ProductVariants v INNER JOIN Products p ON p.ProductID = v.ProductID WHERE v.IsDeleted = 0 ";
        List<Object> params = new ArrayList<>();
        if (productID != null) {
            sql += "AND v.ProductID = ? ";
            params.add(productID);
        }
        sql += "ORDER BY p.ProductName, v.VariantName";
        return listOptions(sql, params);
    }

    public List<Map<String, Object>> listVariantNavigatorOptions() {
        String sql = "SELECT v.VariantID AS id, CONCAT(p.ProductName, N' - ', v.VariantName, N' (', v.SKU, N')') AS name, "
                + "v.ProductID AS productID, p.CategoryID AS categoryID, p.BrandID AS brandID "
                + "FROM ProductVariants v INNER JOIN Products p ON p.ProductID = v.ProductID "
                + "WHERE v.IsDeleted = 0 AND p.IsDeleted = 0 ORDER BY p.ProductName, v.VariantName";
        return query(sql, new ArrayList<>());
    }

    public List<Map<String, Object>> listAttributesWithValues() {
        String sql = "SELECT a.AttributeID, a.AttributeName, av.AttributeValueID, av.ValueName "
                + "FROM Attributes a LEFT JOIN AttributeValues av ON av.AttributeID = a.AttributeID AND av.IsDeleted = 0 AND av.IsActive = 1 "
                + "WHERE a.IsDeleted = 0 AND a.IsActive = 1 ORDER BY a.AttributeName, av.DisplayOrder, av.ValueName";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                rows.add(mapRow(resultSet));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được thuộc tính và giá trị", ex);
        }
        return rows;
    }

    public List<Map<String, Object>> listAttributesWithValuesForCategory(int categoryID) {
        if (categoryID <= 0) {
            return new ArrayList<>();
        }
        String sql = "SELECT a.AttributeID, a.AttributeName, av.AttributeValueID, av.ValueName "
                + "FROM CategoryAttributes ca "
                + "INNER JOIN Attributes a ON a.AttributeID = ca.AttributeID "
                + "LEFT JOIN AttributeValues av ON av.AttributeID = a.AttributeID AND av.IsDeleted = 0 AND av.IsActive = 1 "
                + "WHERE ca.CategoryID = ? AND a.IsDeleted = 0 AND a.IsActive = 1 "
                + "ORDER BY ca.DisplayOrder, a.AttributeName, av.DisplayOrder, av.ValueName";
        List<Object> params = new ArrayList<>();
        params.add(categoryID);
        return query(sql, params);
    }

    public List<Map<String, Object>> categoryConfigurationOverview() {
        String sql = "SELECT c.CategoryID, c.CategoryName, "
                + "COUNT(DISTINCT ca.AttributeID) AS AttributeCount, "
                + "COUNT(DISTINCT CASE WHEN ca.IsRequired = 1 THEN ca.AttributeID END) AS RequiredCount, "
                + "COUNT(DISTINCT av.AttributeValueID) AS ValueCount, "
                + "COALESCE(attrNames.AttributeNames, '') AS AttributeNames "
                + "FROM Categories c "
                + "LEFT JOIN CategoryAttributes ca ON ca.CategoryID = c.CategoryID "
                + "LEFT JOIN AttributeValues av ON av.AttributeID = ca.AttributeID AND av.IsDeleted = 0 "
                + "OUTER APPLY ("
                + " SELECT STRING_AGG(names.AttributeName, ', ') AS AttributeNames "
                + " FROM ("
                + "  SELECT DISTINCT a.AttributeName "
                + "  FROM CategoryAttributes ca2 "
                + "  INNER JOIN Attributes a ON a.AttributeID = ca2.AttributeID AND a.IsDeleted = 0 "
                + "  WHERE ca2.CategoryID = c.CategoryID"
                + " ) names"
                + ") attrNames "
                + "WHERE c.IsDeleted = 0 "
                + "GROUP BY c.CategoryID, c.CategoryName, c.DisplayOrder, attrNames.AttributeNames "
                + "ORDER BY c.DisplayOrder, c.CategoryName";
        return query(sql, new ArrayList<>());
    }

    public List<Map<String, Object>> attributesMissingValues() {
        String sql = "SELECT a.AttributeID, a.AttributeName, a.Description "
                + "FROM Attributes a "
                + "LEFT JOIN AttributeValues av ON av.AttributeID = a.AttributeID AND av.IsDeleted = 0 "
                + "WHERE a.IsDeleted = 0 AND a.IsActive = 1 "
                + "GROUP BY a.AttributeID, a.AttributeName, a.Description "
                + "HAVING COUNT(av.AttributeValueID) = 0 "
                + "ORDER BY a.AttributeName";
        return query(sql, new ArrayList<>());
    }

    public List<Map<String, Object>> productSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalProducts, "
                + "SUM(CASE WHEN COALESCE(stock.TotalStock, 0) <= 0 THEN 1 ELSE 0 END) AS OutOfStock, "
                + "SUM(CASE WHEN COALESCE(stock.TotalStock, 0) > 0 AND COALESCE(stock.TotalStock, 0) < 10 THEN 1 ELSE 0 END) AS LowStock, "
                + "SUM(CASE WHEN COALESCE(stock.TotalStock, 0) > 70 THEN 1 ELSE 0 END) AS Overstock "
                + "FROM Products p "
                + "OUTER APPLY (SELECT SUM(v.Stock) AS TotalStock FROM ProductVariants v WHERE v.ProductID = p.ProductID AND v.IsDeleted = 0) stock "
                + "WHERE p.IsDeleted = 0";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalProducts"), "Tổng sản phẩm", "bg-info", "bi-box-seam", "/admin/products", "Xem tất cả"));
        cards.add(summaryCard(counts.get("OutOfStock"), "Hết hàng", "bg-danger", "bi-x-circle-fill", "/admin/products?stockFilter=out", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("LowStock"), "Sắp hết (< 10)", "bg-warning", "bi-exclamation-triangle-fill", "/admin/products?stockFilter=low", "Cảnh báo"));
        cards.add(summaryCard(counts.get("Overstock"), "Dư thừa (> 70)", "bg-primary", "bi-building", "/admin/products?stockFilter=over", "Kiểm tra kho"));
        return cards;
    }

    public List<Map<String, Object>> categorySummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalCategories, "
                + "SUM(CASE WHEN IsActive = 1 THEN 1 ELSE 0 END) AS ActiveCategories, "
                + "SUM(CASE WHEN IsActive = 0 THEN 1 ELSE 0 END) AS InactiveCategories, "
                + "SUM(CASE WHEN ParentCategoryID IS NULL THEN 1 ELSE 0 END) AS RootCategories "
                + "FROM Categories WHERE IsDeleted = 0";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalCategories"), "Tổng danh mục", "bg-info", "bi-tags-fill", "/admin/categories", "Xem tất cả"));
        cards.add(summaryCard(counts.get("ActiveCategories"), "Đang bật", "bg-success", "bi-check-circle-fill", "/admin/categories?status=1", "Đang hiển thị"));
        cards.add(summaryCard(counts.get("InactiveCategories"), "Đang tắt", "bg-danger", "bi-pause-circle-fill", "/admin/categories?status=0", "Cần rà soát"));
        cards.add(summaryCard(counts.get("RootCategories"), "Danh mục gốc", "bg-primary", "bi-diagram-3-fill", "/admin/categories?sort=display", "Sắp xếp"));
        return cards;
    }

    public List<Map<String, Object>> brandSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalBrands, "
                + "SUM(CASE WHEN IsActive = 1 THEN 1 ELSE 0 END) AS ActiveBrands, "
                + "SUM(CASE WHEN IsActive = 0 THEN 1 ELSE 0 END) AS InactiveBrands, "
                + "(SELECT COUNT(DISTINCT BrandID) FROM Products WHERE IsDeleted = 0 AND BrandID IS NOT NULL) AS BrandsInUse "
                + "FROM Brands WHERE IsDeleted = 0";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalBrands"), "Tổng hãng", "bg-info", "bi-award-fill", "/admin/brands", "Xem tất cả"));
        cards.add(summaryCard(counts.get("ActiveBrands"), "Đang bán", "bg-success", "bi-check-circle-fill", "/admin/brands?status=1", "Đang bật"));
        cards.add(summaryCard(counts.get("InactiveBrands"), "Tạm tắt", "bg-danger", "bi-x-circle-fill", "/admin/brands?status=0", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("BrandsInUse"), "Có sản phẩm", "bg-primary", "bi-phone-fill", "/admin/products?sort=brand", "Xem sản phẩm"));
        return cards;
    }

    public List<Map<String, Object>> attributeSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalAttributes, "
                + "SUM(CASE WHEN IsActive = 1 THEN 1 ELSE 0 END) AS ActiveAttributes, "
                + "SUM(CASE WHEN IsActive = 0 THEN 1 ELSE 0 END) AS InactiveAttributes, "
                + "(SELECT COUNT(*) FROM AttributeValues WHERE IsDeleted = 0) AS TotalValues "
                + "FROM Attributes WHERE IsDeleted = 0";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalAttributes"), "Tổng thuộc tính", "bg-info", "bi-ui-checks-grid", "/admin/attributes", "Xem tất cả"));
        cards.add(summaryCard(counts.get("ActiveAttributes"), "Đang dùng", "bg-success", "bi-check-circle-fill", "/admin/attributes?status=1", "Đang bật"));
        cards.add(summaryCard(counts.get("InactiveAttributes"), "Tạm tắt", "bg-danger", "bi-x-circle-fill", "/admin/attributes?status=0", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("TotalValues"), "Tổng giá trị", "bg-primary", "bi-list-ul", "/admin/attribute-values", "Quản lý giá trị"));
        return cards;
    }

    public List<Map<String, Object>> productConfigSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalAttributes, "
                + "SUM(CASE WHEN a.IsActive = 1 THEN 1 ELSE 0 END) AS ActiveAttributes, "
                + "SUM(CASE WHEN COALESCE(valuesInfo.ValueCount, 0) = 0 THEN 1 ELSE 0 END) AS MissingValueAttributes, "
                + "SUM(CASE WHEN COALESCE(categoryInfo.CategoryCount, 0) > 0 THEN 1 ELSE 0 END) AS AssignedAttributes "
                + "FROM Attributes a "
                + "OUTER APPLY ("
                + " SELECT COUNT(*) AS ValueCount FROM AttributeValues av "
                + " WHERE av.AttributeID = a.AttributeID AND av.IsDeleted = 0"
                + ") valuesInfo "
                + "OUTER APPLY ("
                + " SELECT COUNT(*) AS CategoryCount FROM CategoryAttributes ca "
                + " WHERE ca.AttributeID = a.AttributeID"
                + ") categoryInfo "
                + "WHERE a.IsDeleted = 0";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalAttributes"), "Tổng thuộc tính", "bg-info", "bi-ui-checks-grid", "/admin/product-config", "Xem tất cả"));
        cards.add(summaryCard(counts.get("ActiveAttributes"), "Đang dùng", "bg-success", "bi-check-circle-fill", "/admin/product-config?status=1", "Đang bật"));
        cards.add(summaryCard(counts.get("MissingValueAttributes"), "Chưa có giá trị", "bg-warning", "bi-exclamation-triangle-fill", "/admin/product-config?sort=values&direction=asc", "Bổ sung giá trị"));
        cards.add(summaryCard(counts.get("AssignedAttributes"), "Đã gán danh mục", "bg-primary", "bi-link-45deg", "/admin/product-config?sort=categories&direction=desc", "Kiểm tra gán"));
        return cards;
    }

    public List<Map<String, Object>> attributeValueSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalValues, "
                + "SUM(CASE WHEN IsActive = 1 THEN 1 ELSE 0 END) AS ActiveValues, "
                + "SUM(CASE WHEN IsActive = 0 THEN 1 ELSE 0 END) AS InactiveValues, "
                + "COUNT(DISTINCT AttributeID) AS AttributesWithValues "
                + "FROM AttributeValues WHERE IsDeleted = 0";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalValues"), "Tổng giá trị", "bg-info", "bi-list-ul", "/admin/attribute-values", "Xem tất cả"));
        cards.add(summaryCard(counts.get("ActiveValues"), "Đang dùng", "bg-success", "bi-check-circle-fill", "/admin/attribute-values?status=1", "Đang bật"));
        cards.add(summaryCard(counts.get("InactiveValues"), "Tạm tắt", "bg-danger", "bi-x-circle-fill", "/admin/attribute-values?status=0", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("AttributesWithValues"), "Thuộc tính có giá trị", "bg-primary", "bi-tags-fill", "/admin/attributes", "Xem thuộc tính"));
        return cards;
    }

    public List<Map<String, Object>> categoryAttributeSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalRules, "
                + "SUM(CASE WHEN IsRequired = 1 THEN 1 ELSE 0 END) AS RequiredRules, "
                + "COUNT(DISTINCT CategoryID) AS CategoriesConfigured, "
                + "COUNT(DISTINCT AttributeID) AS AttributesConfigured "
                + "FROM CategoryAttributes";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalRules"), "Tổng cấu hình", "bg-info", "bi-link-45deg", "/admin/category-attributes", "Xem tất cả"));
        cards.add(summaryCard(counts.get("RequiredRules"), "Bắt buộc", "bg-warning", "bi-exclamation-circle-fill", "/admin/category-attributes?sort=display", "Kiểm tra"));
        cards.add(summaryCard(counts.get("CategoriesConfigured"), "Danh mục đã gán", "bg-success", "bi-tags-fill", "/admin/categories", "Xem danh mục"));
        cards.add(summaryCard(counts.get("AttributesConfigured"), "Thuộc tính đã gán", "bg-primary", "bi-ui-checks-grid", "/admin/attributes", "Xem thuộc tính"));
        return cards;
    }

    public List<Map<String, Object>> variantSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalVariants, "
                + "SUM(CASE WHEN Stock <= 0 THEN 1 ELSE 0 END) AS OutOfStock, "
                + "SUM(CASE WHEN Stock > 0 AND Stock < 10 THEN 1 ELSE 0 END) AS LowStock, "
                + "SUM(CASE WHEN Stock > 70 THEN 1 ELSE 0 END) AS Overstock "
                + "FROM ProductVariants WHERE IsDeleted = 0";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalVariants"), "Tổng biến thể", "bg-info", "bi-diagram-3-fill", "/admin/variants", "Xem tất cả"));
        cards.add(summaryCard(counts.get("OutOfStock"), "Hết hàng", "bg-danger", "bi-x-circle-fill", "/admin/variants?stockFilter=out", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("LowStock"), "Sắp hết (< 10)", "bg-warning", "bi-exclamation-triangle-fill", "/admin/variants?stockFilter=low", "Cảnh báo"));
        cards.add(summaryCard(counts.get("Overstock"), "Dư thừa (> 70)", "bg-primary", "bi-building", "/admin/variants?stockFilter=over", "Kiểm tra kho"));
        return cards;
    }

    public List<Map<String, Object>> imageSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalImages, "
                + "SUM(CASE WHEN IsMain = 1 THEN 1 ELSE 0 END) AS MainImages, "
                + "SUM(CASE WHEN IsActive = 1 THEN 1 ELSE 0 END) AS ActiveImages, "
                + "SUM(CASE WHEN IsActive = 0 THEN 1 ELSE 0 END) AS InactiveImages "
                + "FROM ProductImages WHERE IsDeleted = 0";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalImages"), "Tổng ảnh", "bg-info", "bi-images", "/admin/product-images", "Xem tất cả"));
        cards.add(summaryCard(counts.get("MainImages"), "Ảnh chính", "bg-success", "bi-image-fill", "/admin/product-images?sort=display", "Kiểm tra"));
        cards.add(summaryCard(counts.get("ActiveImages"), "Đang hiện", "bg-primary", "bi-eye-fill", "/admin/product-images?status=1", "Đang hiển thị"));
        cards.add(summaryCard(counts.get("InactiveImages"), "Đang ẩn", "bg-danger", "bi-eye-slash-fill", "/admin/product-images?status=0", "Xem chi tiết"));
        return cards;
    }

    public List<Map<String, Object>> specificationSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalSpecs, "
                + "COUNT(DISTINCT ProductID) AS ProductsWithSpecs, "
                + "COUNT(DISTINCT NULLIF(SpecGroup, '')) AS SpecGroups, "
                + "SUM(CASE WHEN SpecValue IS NULL OR LTRIM(RTRIM(SpecValue)) = '' THEN 1 ELSE 0 END) AS EmptyValues "
                + "FROM ProductSpecifications";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalSpecs"), "Tổng thông số", "bg-info", "bi-card-checklist", "/admin/specifications", "Xem tất cả"));
        cards.add(summaryCard(counts.get("ProductsWithSpecs"), "Sản phẩm có thông số", "bg-success", "bi-phone-fill", "/admin/products", "Xem sản phẩm"));
        cards.add(summaryCard(counts.get("SpecGroups"), "Nhóm thông số", "bg-primary", "bi-collection-fill", "/admin/specifications?sort=group", "Sắp xếp"));
        cards.add(summaryCard(counts.get("EmptyValues"), "Thiếu giá trị", "bg-danger", "bi-exclamation-triangle-fill", "/admin/specifications", "Kiểm tra"));
        return cards;
    }

    private String variantFrom() {
        return " FROM ProductVariants v INNER JOIN Products p ON p.ProductID = v.ProductID "
                + "OUTER APPLY ("
                + " SELECT STRING_AGG(CONCAT(a.AttributeName, ': ', av.ValueName), ', ') AS AttributesText "
                + " FROM ProductVariantAttributeValues pvav "
                + " INNER JOIN Attributes a ON a.AttributeID = pvav.AttributeID "
                + " INNER JOIN AttributeValues av ON av.AttributeValueID = pvav.AttributeValueID "
                + " WHERE pvav.VariantID = v.VariantID"
                + ") attrs WHERE v.IsDeleted = 0 AND p.IsDeleted = 0 ";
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
            throw new RuntimeException("Không truy vấn được dữ liệu cửa hàng", ex);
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
            throw new RuntimeException("Không đếm được dữ liệu cửa hàng", ex);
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
            throw new RuntimeException("Không tải được mục cửa hàng", ex);
        }
    }

    private Map<String, Object> querySingle(String sql) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? mapRow(resultSet) : new LinkedHashMap<>();
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được tổng quan cửa hàng", ex);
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

    private List<Map<String, Object>> listOptions(String sql) {
        return listOptions(sql, new ArrayList<>());
    }

    private List<Map<String, Object>> listOptions(String sql, List<Object> params) {
        return query(sql, params);
    }

    private void update(String sql, StatementBinder binder) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được dữ liệu cửa hàng", ex);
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

    private void setNullableInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null || value <= 0) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }
}
