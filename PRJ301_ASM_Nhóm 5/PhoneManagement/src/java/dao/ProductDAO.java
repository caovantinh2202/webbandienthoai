package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.ProductDetail;
import model.ProductSpecification;
import model.ProductSummary;
import model.ProductVariant;

public class ProductDAO {

    private static final String PROMOTIONAL_EFFECTIVE_PRICE =
            PromotionPricingSql.effectivePrice("v", "promo");
    private static final String PROMOTIONAL_PRICE = "MIN(" + PROMOTIONAL_EFFECTIVE_PRICE + ")";
    private static final String PROMOTIONAL_OLD_PRICE =
            "MAX(CASE WHEN promo.PromotionID IS NOT NULL AND " + PROMOTIONAL_EFFECTIVE_PRICE + " < v.SellingPrice "
            + "THEN v.SellingPrice ELSE 0 END)";
    private static final String PROMOTIONAL_VARIANT_OLD_PRICE =
            PromotionPricingSql.oldPrice("v", "promo");
    private static final String ACTIVE_PROMOTION_APPLY =
            PromotionPricingSql.activePromotionApply("p", "v", "promo");
    private static final String DEFAULT_VARIANT_APPLY =
            PromotionPricingSql.cheapestVariantApply("p", "defaultVariant");

    public List<ProductSummary> findNewArrivals(int limit) {
        return search(null, null, null, null, null, "new", "newest", 1, limit);
    }

    public List<ProductSummary> findRandomProducts(int limit) {
        return search(null, null, null, null, null, null, "random", 1, limit);
    }

    public List<ProductSummary> findBestSelling(int limit) {
        return search(null, null, null, null, null, "hot", "bestselling", 1, limit);
    }

    public List<ProductSummary> findSaleProducts(int limit) {
        String sql = "SELECT TOP (?) p.ProductID, p.ProductName, p.Slug, c.CategoryName, b.BrandName, "
                + "COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, "
                + "defaultVariant.Price AS Price, defaultVariant.OldPrice AS OldPrice, SUM(v.Stock) AS TotalStock, "
                + "COALESCE(sold.SoldQuantity, 0) AS SoldQuantity, "
                + "defaultVariant.VariantID AS DefaultVariantID, "
                + "COALESCE(reviewStats.AverageRating, 0) AS AverageRating, "
                + "COALESCE(reviewStats.ReviewCount, 0) AS ReviewCount, "
                + "p.CreatedAt AS CreatedAt "
                + "FROM Products p "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "INNER JOIN ProductVariants v ON v.ProductID = p.ProductID AND v.IsDeleted = 0 AND v.IsActive = 1 "
                + ACTIVE_PROMOTION_APPLY
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder) img "
                + "OUTER APPLY ("
                + "    SELECT SUM(od.Quantity) AS SoldQuantity "
                + "    FROM OrderDetails od "
                + "    INNER JOIN Orders o ON o.OrderID = od.OrderID "
                + "    INNER JOIN ProductVariants sv ON sv.VariantID = od.VariantID "
                + "    WHERE sv.ProductID = p.ProductID AND o.OrderStatus <> N'Cancelled'"
                + ") sold "
                + DEFAULT_VARIANT_APPLY
                + "OUTER APPLY ("
                + "    SELECT AVG(CAST(r.Rating AS FLOAT)) AS AverageRating, COUNT(*) AS ReviewCount "
                + "    FROM Reviews r "
                + "    WHERE r.ProductID = p.ProductID AND r.IsDeleted = 0"
                + ") reviewStats "
                + "WHERE p.IsDeleted = 0 AND p.IsActive = 1 "
                + "GROUP BY p.ProductID, p.ProductName, p.Slug, c.CategoryName, b.BrandName, img.ImageUrl, sold.SoldQuantity, p.CreatedAt, defaultVariant.VariantID, defaultVariant.Price, defaultVariant.OldPrice, reviewStats.AverageRating, reviewStats.ReviewCount "
                + "HAVING defaultVariant.OldPrice > defaultVariant.Price "
                + "ORDER BY (defaultVariant.OldPrice - defaultVariant.Price) DESC, p.ProductID DESC";
        return queryProductSummaries(sql, ps -> ps.setInt(1, limit));
    }

    public List<ProductSummary> search(String keyword, Integer categoryID, int page, int pageSize) {
        return search(keyword, categoryID, null, null, null, "newest", page, pageSize);
    }

    public List<ProductSummary> search(String keyword, Integer categoryID, Integer brandID,
            BigDecimal minPrice, BigDecimal maxPrice, String sort, int page, int pageSize) {
        return search(keyword, categoryID, brandID, minPrice, maxPrice, null, sort, page, pageSize);
    }

    public List<ProductSummary> search(String keyword, Integer categoryID, Integer brandID,
            BigDecimal minPrice, BigDecimal maxPrice, String productType, String sort, int page, int pageSize) {
        List<Object> params = new ArrayList<>();
        String where = buildSearchWhere(keyword, categoryID, brandID, params);
        String having = buildProductHaving(minPrice, maxPrice, productType, params);
        String sql = "SELECT p.ProductID, p.ProductName, p.Slug, c.CategoryName, b.BrandName, "
                + "COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, "
                + "defaultVariant.Price AS Price, defaultVariant.OldPrice AS OldPrice, SUM(v.Stock) AS TotalStock, "
                + "COALESCE(sold.SoldQuantity, 0) AS SoldQuantity, "
                + "defaultVariant.VariantID AS DefaultVariantID, "
                + "COALESCE(reviewStats.AverageRating, 0) AS AverageRating, "
                + "COALESCE(reviewStats.ReviewCount, 0) AS ReviewCount, "
                + "p.CreatedAt AS CreatedAt "
                + "FROM Products p "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "INNER JOIN ProductVariants v ON v.ProductID = p.ProductID AND v.IsDeleted = 0 AND v.IsActive = 1 "
                + ACTIVE_PROMOTION_APPLY
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder) img "
                + "OUTER APPLY ("
                + "    SELECT SUM(od.Quantity) AS SoldQuantity "
                + "    FROM OrderDetails od "
                + "    INNER JOIN Orders o ON o.OrderID = od.OrderID "
                + "    INNER JOIN ProductVariants sv ON sv.VariantID = od.VariantID "
                + "    WHERE sv.ProductID = p.ProductID AND o.OrderStatus <> N'Cancelled'"
                + ") sold "
                + DEFAULT_VARIANT_APPLY
                + "OUTER APPLY ("
                + "    SELECT AVG(CAST(r.Rating AS FLOAT)) AS AverageRating, COUNT(*) AS ReviewCount "
                + "    FROM Reviews r "
                + "    WHERE r.ProductID = p.ProductID AND r.IsDeleted = 0"
                + ") reviewStats "
                + where
                + "GROUP BY p.ProductID, p.ProductName, p.Slug, c.CategoryName, b.BrandName, img.ImageUrl, sold.SoldQuantity, p.CreatedAt, defaultVariant.VariantID, defaultVariant.Price, defaultVariant.OldPrice, reviewStats.AverageRating, reviewStats.ReviewCount "
                + having
                + "ORDER BY " + productOrderBy(sort) + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        int offset = Math.max(0, page - 1) * pageSize;
        params.add(offset);
        params.add(pageSize);
        return queryProductSummaries(sql, statement -> bind(statement, params));
    }

    public int countSearch(String keyword, Integer categoryID) {
        return countSearch(keyword, categoryID, null, null, null);
    }

    public int countSearch(String keyword, Integer categoryID, Integer brandID, BigDecimal minPrice, BigDecimal maxPrice) {
        return countSearch(keyword, categoryID, brandID, minPrice, maxPrice, null);
    }

    public int countSearch(String keyword, Integer categoryID, Integer brandID, BigDecimal minPrice, BigDecimal maxPrice,
            String productType) {
        List<Object> params = new ArrayList<>();
        String where = buildSearchWhere(keyword, categoryID, brandID, params);
        String having = buildProductHaving(minPrice, maxPrice, productType, params);
        String sql = "SELECT COUNT(*) AS Total FROM ("
                + "SELECT p.ProductID "
                + "FROM Products p "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "INNER JOIN ProductVariants v ON v.ProductID = p.ProductID AND v.IsDeleted = 0 AND v.IsActive = 1 "
                + ACTIVE_PROMOTION_APPLY
                + "OUTER APPLY ("
                + "    SELECT SUM(od.Quantity) AS SoldQuantity "
                + "    FROM OrderDetails od "
                + "    INNER JOIN Orders o ON o.OrderID = od.OrderID "
                + "    INNER JOIN ProductVariants sv ON sv.VariantID = od.VariantID "
                + "    WHERE sv.ProductID = p.ProductID AND o.OrderStatus <> N'Cancelled'"
                + ") sold "
                + DEFAULT_VARIANT_APPLY
                + where
                + "GROUP BY p.ProductID "
                + having
                + ") filtered";

        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("Total") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không đếm được sản phẩm", ex);
        }
    }

    public ProductDetail findDetail(int productID) {
        String sql = "SELECT p.ProductID, p.ProductName, p.Slug, p.ShortDescription, p.Description, p.WarrantyMonths, "
                + "c.CategoryName, b.BrandName, COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, "
                + "defaultVariant.Price AS Price, defaultVariant.OldPrice AS OldPrice, SUM(v.Stock) AS TotalStock, "
                + "COALESCE(sold.SoldQuantity, 0) AS SoldQuantity, p.CreatedAt AS CreatedAt "
                + "FROM Products p "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "INNER JOIN ProductVariants v ON v.ProductID = p.ProductID AND v.IsDeleted = 0 AND v.IsActive = 1 "
                + ACTIVE_PROMOTION_APPLY
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder) img "
                + "OUTER APPLY ("
                + "    SELECT SUM(od.Quantity) AS SoldQuantity "
                + "    FROM OrderDetails od "
                + "    INNER JOIN Orders o ON o.OrderID = od.OrderID "
                + "    INNER JOIN ProductVariants sv ON sv.VariantID = od.VariantID "
                + "    WHERE sv.ProductID = p.ProductID AND o.OrderStatus <> N'Cancelled'"
                + ") sold "
                + DEFAULT_VARIANT_APPLY
                + "WHERE p.ProductID = ? AND p.IsDeleted = 0 AND p.IsActive = 1 "
                + "GROUP BY p.ProductID, p.ProductName, p.Slug, p.ShortDescription, p.Description, p.WarrantyMonths, c.CategoryName, b.BrandName, img.ImageUrl, sold.SoldQuantity, p.CreatedAt, defaultVariant.Price, defaultVariant.OldPrice";

        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    ProductDetail detail = new ProductDetail();
                    fillProductSummary(detail, resultSet);
                    detail.setShortDescription(resultSet.getString("ShortDescription"));
                    detail.setDescription(resultSet.getString("Description"));
                    detail.setWarrantyMonths(resultSet.getInt("WarrantyMonths"));
                    detail.getImages().addAll(findProductImages(productID, detail.getImageUrl()));
                    detail.getVariants().addAll(findVariants(productID));
                    detail.getSpecifications().addAll(findSpecifications(productID));
                    return detail;
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được chi tiết sản phẩm", ex);
        }
        return null;
    }

    public List<ProductSummary> findRelatedProducts(int productID, int limit) {
        String sql = "SELECT TOP (?) p.ProductID, p.ProductName, p.Slug, c.CategoryName, b.BrandName, "
                + "COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, "
                + "defaultVariant.Price AS Price, defaultVariant.OldPrice AS OldPrice, SUM(v.Stock) AS TotalStock, "
                + "COALESCE(sold.SoldQuantity, 0) AS SoldQuantity, "
                + "defaultVariant.VariantID AS DefaultVariantID, "
                + "COALESCE(reviewStats.AverageRating, 0) AS AverageRating, "
                + "COALESCE(reviewStats.ReviewCount, 0) AS ReviewCount, "
                + "p.CreatedAt AS CreatedAt "
                + "FROM Products target "
                + "INNER JOIN Products p ON p.CategoryID = target.CategoryID AND p.ProductID <> target.ProductID "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "INNER JOIN ProductVariants v ON v.ProductID = p.ProductID AND v.IsDeleted = 0 AND v.IsActive = 1 "
                + ACTIVE_PROMOTION_APPLY
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder) img "
                + "OUTER APPLY ("
                + "    SELECT SUM(od.Quantity) AS SoldQuantity "
                + "    FROM OrderDetails od "
                + "    INNER JOIN Orders o ON o.OrderID = od.OrderID "
                + "    INNER JOIN ProductVariants sv ON sv.VariantID = od.VariantID "
                + "    WHERE sv.ProductID = p.ProductID AND o.OrderStatus <> N'Cancelled'"
                + ") sold "
                + DEFAULT_VARIANT_APPLY
                + "OUTER APPLY ("
                + "    SELECT AVG(CAST(r.Rating AS FLOAT)) AS AverageRating, COUNT(*) AS ReviewCount "
                + "    FROM Reviews r "
                + "    WHERE r.ProductID = p.ProductID AND r.IsDeleted = 0"
                + ") reviewStats "
                + "WHERE target.ProductID = ? "
                + "AND p.IsDeleted = 0 AND p.IsActive = 1 "
                + "GROUP BY p.ProductID, p.ProductName, p.Slug, p.CategoryID, p.BrandID, target.BrandID, "
                + "c.CategoryName, b.BrandName, img.ImageUrl, sold.SoldQuantity, defaultVariant.VariantID, defaultVariant.Price, defaultVariant.OldPrice, "
                + "reviewStats.AverageRating, reviewStats.ReviewCount, p.CreatedAt "
                + "ORDER BY CASE "
                + "    WHEN ISNULL(p.BrandID, -1) = ISNULL(target.BrandID, -1) THEN 0 "
                + "    ELSE 1 END, "
                + "SoldQuantity DESC, AverageRating DESC, p.ProductID DESC";
        return queryProductSummaries(sql, statement -> {
            statement.setInt(1, limit);
            statement.setInt(2, productID);
        });
    }

    public List<Map<String, Object>> findActiveBrandsWithProductCount() {
        String sql = "SELECT b.BrandID, b.BrandName, COUNT(DISTINCT p.ProductID) AS ProductCount "
                + "FROM Brands b "
                + "LEFT JOIN Products p ON p.BrandID = b.BrandID AND p.IsDeleted = 0 AND p.IsActive = 1 "
                + "WHERE b.IsDeleted = 0 AND b.IsActive = 1 "
                + "GROUP BY b.BrandID, b.BrandName "
                + "ORDER BY b.BrandName";
        List<Map<String, Object>> brands = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Map<String, Object> brand = new LinkedHashMap<>();
                brand.put("brandID", resultSet.getInt("BrandID"));
                brand.put("brandName", resultSet.getString("BrandName"));
                brand.put("productCount", resultSet.getInt("ProductCount"));
                brands.add(brand);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được thương hiệu", ex);
        }
        return brands;
    }

    public Map<Integer, List<Map<String, Object>>> findActiveBrandsGroupedByCategory() {
        String sql = "SELECT p.CategoryID, b.BrandID, b.BrandName, b.LogoUrl, COUNT(DISTINCT p.ProductID) AS ProductCount "
                + "FROM Products p "
                + "INNER JOIN Brands b ON b.BrandID = p.BrandID "
                + "WHERE p.IsDeleted = 0 AND p.IsActive = 1 "
                + "AND b.IsDeleted = 0 AND b.IsActive = 1 "
                + "GROUP BY p.CategoryID, b.BrandID, b.BrandName, b.LogoUrl "
                + "ORDER BY p.CategoryID, b.BrandName";
        Map<Integer, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                int categoryID = resultSet.getInt("CategoryID");
                Map<String, Object> brand = new LinkedHashMap<>();
                brand.put("brandID", resultSet.getInt("BrandID"));
                brand.put("brandName", resultSet.getString("BrandName"));
                brand.put("logoUrl", resultSet.getString("LogoUrl"));
                brand.put("productCount", resultSet.getInt("ProductCount"));
                grouped.computeIfAbsent(categoryID, key -> new ArrayList<>()).add(brand);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được thương hiệu theo danh mục", ex);
        }
        return grouped;
    }

    public ProductVariant findVariant(int variantID) {
        String sql = "SELECT v.VariantID, v.ProductID, v.SKU, v.VariantName, " + PROMOTIONAL_EFFECTIVE_PRICE + " AS SellingPrice, "
                + PROMOTIONAL_VARIANT_OLD_PRICE + " AS OldPrice, v.Stock, v.ReservedStock, "
                + "COALESCE(attrs.AttributesText, '') AS AttributesText "
                + "FROM ProductVariants v "
                + "INNER JOIN Products p ON p.ProductID = v.ProductID "
                + ACTIVE_PROMOTION_APPLY
                + "OUTER APPLY ("
                + "    SELECT STRING_AGG(CONCAT(a.AttributeName, ': ', av.ValueName), ', ') AS AttributesText "
                + "    FROM ProductVariantAttributeValues pvav "
                + "    INNER JOIN Attributes a ON a.AttributeID = pvav.AttributeID "
                + "    INNER JOIN AttributeValues av ON av.AttributeValueID = pvav.AttributeValueID "
                + "    WHERE pvav.VariantID = v.VariantID"
                + ") attrs "
                + "WHERE v.VariantID = ? AND v.IsDeleted = 0 AND v.IsActive = 1";

        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, variantID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapVariant(resultSet);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được biến thể sản phẩm", ex);
        }
        return null;
    }

    public List<Map<String, Object>> findChatPickerProducts(String keyword, int limit) {
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        String likeKeyword = "%" + normalizedKeyword + "%";
        String sql = "SELECT TOP (?) p.ProductID, p.ProductName, c.CategoryName, "
                + "COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, "
                + "defaultVariant.VariantID AS VariantID, defaultVariant.Price AS Price, "
                + "defaultVariant.OldPrice AS OldPrice, "
                + "CONCAT('/product-detail?id=', p.ProductID, '&variantID=', defaultVariant.VariantID) AS DetailUrl "
                + "FROM Products p "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi "
                + "    WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder, pi.ImageID) img "
                + DEFAULT_VARIANT_APPLY
                + "WHERE p.IsDeleted = 0 AND p.IsActive = 1 AND defaultVariant.VariantID IS NOT NULL "
                + "AND (? = N'' OR p.ProductName LIKE ? OR c.CategoryName LIKE ? OR b.BrandName LIKE ?) "
                + "ORDER BY p.ProductName ASC, p.ProductID DESC";
        return queryRows(sql, statement -> {
            statement.setInt(1, Math.max(1, Math.min(limit, 30)));
            statement.setString(2, normalizedKeyword);
            statement.setString(3, likeKeyword);
            statement.setString(4, likeKeyword);
            statement.setString(5, likeKeyword);
        });
    }

    public List<ProductSummary> queryProductSummariesForWishlist(String sql, int accountID) {
        return queryProductSummaries(sql, statement -> statement.setInt(1, accountID));
    }

    private List<ProductVariant> findVariants(int productID) {
        String sql = "SELECT v.VariantID, v.ProductID, v.SKU, v.VariantName, " + PROMOTIONAL_EFFECTIVE_PRICE + " AS SellingPrice, "
                + PROMOTIONAL_VARIANT_OLD_PRICE + " AS OldPrice, v.Stock, v.ReservedStock, "
                + "COALESCE(attrs.AttributesText, '') AS AttributesText "
                + "FROM ProductVariants v "
                + "INNER JOIN Products p ON p.ProductID = v.ProductID "
                + ACTIVE_PROMOTION_APPLY
                + "OUTER APPLY ("
                + "    SELECT STRING_AGG(CONCAT(a.AttributeName, ': ', av.ValueName), ', ') AS AttributesText "
                + "    FROM ProductVariantAttributeValues pvav "
                + "    INNER JOIN Attributes a ON a.AttributeID = pvav.AttributeID "
                + "    INNER JOIN AttributeValues av ON av.AttributeValueID = pvav.AttributeValueID "
                + "    WHERE pvav.VariantID = v.VariantID"
                + ") attrs "
                + "WHERE v.ProductID = ? AND v.IsDeleted = 0 AND v.IsActive = 1 "
                + "ORDER BY " + PROMOTIONAL_EFFECTIVE_PRICE;

        List<ProductVariant> variants = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    variants.add(mapVariant(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được danh sách biến thể", ex);
        }
        return variants;
    }

    private List<String> findProductImages(int productID, String fallbackImage) {
        String sql = "SELECT ImageUrl FROM ProductImages "
                + "WHERE ProductID = ? AND IsDeleted = 0 "
                + "ORDER BY IsMain DESC, DisplayOrder, ImageID";
        List<String> images = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String image = resultSet.getString("ImageUrl");
                    if (image != null && !image.trim().isEmpty() && !images.contains(image)) {
                        images.add(image);
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được ảnh sản phẩm", ex);
        }
        if (images.isEmpty()) {
            images.add(fallbackImage == null || fallbackImage.trim().isEmpty() ? "product-1.png" : fallbackImage);
        }
        return images;
    }

    private List<ProductSpecification> findSpecifications(int productID) {
        String sql = "SELECT SpecGroup, SpecName, SpecValue FROM ProductSpecifications WHERE ProductID = ? ORDER BY DisplayOrder, SpecificationID";
        List<ProductSpecification> specifications = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    ProductSpecification specification = new ProductSpecification();
                    specification.setSpecGroup(resultSet.getString("SpecGroup"));
                    specification.setSpecName(resultSet.getString("SpecName"));
                    specification.setSpecValue(resultSet.getString("SpecValue"));
                    specifications.add(specification);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được thông số sản phẩm", ex);
        }
        return specifications;
    }

    private List<ProductSummary> queryProductSummaries(String sql, StatementBinder binder) {
        List<ProductSummary> products = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    ProductSummary product = new ProductSummary();
                    fillProductSummary(product, resultSet);
                    products.add(product);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được sản phẩm", ex);
        }
        return products;
    }

    private List<Map<String, Object>> queryRows(String sql, StatementBinder binder) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                ResultSetMetaData metaData = resultSet.getMetaData();
                while (resultSet.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= metaData.getColumnCount(); i++) {
                        row.put(metaData.getColumnLabel(i), resultSet.getObject(i));
                    }
                    rows.add(row);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được dữ liệu sản phẩm", ex);
        }
        return rows;
    }

    private void fillProductSummary(ProductSummary product, ResultSet resultSet) throws SQLException {
        product.setProductID(resultSet.getInt("ProductID"));
        product.setProductName(resultSet.getString("ProductName"));
        product.setSlug(resultSet.getString("Slug"));
        product.setCategoryName(resultSet.getString("CategoryName"));
        product.setBrandName(resultSet.getString("BrandName"));
        product.setImageUrl(resultSet.getString("ImageUrl"));
        product.setPrice(nullToZero(resultSet.getBigDecimal("Price")));
        product.setOldPrice(nullToZero(resultSet.getBigDecimal("OldPrice")));
        product.setTotalStock(resultSet.getInt("TotalStock"));
        product.setSoldQuantity(resultSet.getInt("SoldQuantity"));
        if (hasColumn(resultSet, "CreatedAt")) {
            product.setCreatedAt(resultSet.getTimestamp("CreatedAt"));
        }
        if (hasColumn(resultSet, "DefaultVariantID")) {
            product.setDefaultVariantID(resultSet.getInt("DefaultVariantID"));
        }
        if (hasColumn(resultSet, "AverageRating")) {
            product.setAverageRating(resultSet.getDouble("AverageRating"));
        }
        if (hasColumn(resultSet, "ReviewCount")) {
            product.setReviewCount(resultSet.getInt("ReviewCount"));
        }
    }

    private boolean hasColumn(ResultSet resultSet, String columnName) throws SQLException {
        ResultSetMetaData metaData = resultSet.getMetaData();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            if (columnName.equalsIgnoreCase(metaData.getColumnLabel(i))) {
                return true;
            }
        }
        return false;
    }

    private String buildSearchWhere(String keyword, Integer categoryID, Integer brandID, List<Object> params) {
        StringBuilder where = new StringBuilder("WHERE p.IsDeleted = 0 AND p.IsActive = 1 ");
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        if (!normalizedKeyword.isEmpty()) {
            where.append("AND (p.ProductName LIKE ? OR b.BrandName LIKE ? OR c.CategoryName LIKE ?) ");
            String likeKeyword = "%" + normalizedKeyword + "%";
            params.add(likeKeyword);
            params.add(likeKeyword);
            params.add(likeKeyword);
        }
        if (categoryID != null) {
            where.append("AND p.CategoryID = ? ");
            params.add(categoryID);
        }
        if (brandID != null) {
            where.append("AND p.BrandID = ? ");
            params.add(brandID);
        }
        return where.toString();
    }

    private String buildProductHaving(BigDecimal minPrice, BigDecimal maxPrice, String productType, List<Object> params) {
        StringBuilder having = new StringBuilder("HAVING 1 = 1 ");
        if (minPrice != null) {
            having.append("AND ").append(PROMOTIONAL_PRICE).append(" >= ? ");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            having.append("AND ").append(PROMOTIONAL_PRICE).append(" <= ? ");
            params.add(maxPrice);
        }
        if ("new".equalsIgnoreCase(productType)) {
            having.append("AND MAX(p.CreatedAt) >= DATEADD(DAY, -7, SYSDATETIME()) ");
        } else if ("hot".equalsIgnoreCase(productType)) {
            having.append("AND COALESCE(MAX(sold.SoldQuantity), 0) >= 10 ");
        } else if ("sale".equalsIgnoreCase(productType)) {
            having.append("AND MAX(CASE WHEN defaultVariant.OldPrice > defaultVariant.Price THEN 1 ELSE 0 END) = 1 ");
        }
        return having.toString();
    }

    private String productOrderBy(String sort) {
        if ("oldest".equalsIgnoreCase(sort)) {
            return "MAX(p.CreatedAt) ASC, p.ProductID ASC";
        }
        if ("name_asc".equalsIgnoreCase(sort)) {
            return "p.ProductName ASC, p.ProductID DESC";
        }
        if ("name_desc".equalsIgnoreCase(sort)) {
            return "p.ProductName DESC, p.ProductID DESC";
        }
        if ("price_asc".equalsIgnoreCase(sort)) {
            return PROMOTIONAL_PRICE + " ASC, p.ProductID DESC";
        }
        if ("price_desc".equalsIgnoreCase(sort)) {
            return PROMOTIONAL_PRICE + " DESC, p.ProductID DESC";
        }
        if ("bestselling".equalsIgnoreCase(sort)) {
            return "SoldQuantity DESC, p.ProductID DESC";
        }
        if ("random".equalsIgnoreCase(sort)) {
            return "NEWID()";
        }
        return "MAX(p.CreatedAt) DESC, p.ProductID DESC";
    }

    private void bind(PreparedStatement statement, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object value = params.get(i);
            int index = i + 1;
            if (value instanceof Integer) {
                statement.setInt(index, (Integer) value);
            } else if (value instanceof BigDecimal) {
                statement.setBigDecimal(index, (BigDecimal) value);
            } else if (value == null) {
                statement.setNull(index, Types.NULL);
            } else {
                statement.setString(index, value.toString());
            }
        }
    }

    private ProductVariant mapVariant(ResultSet resultSet) throws SQLException {
        ProductVariant variant = new ProductVariant();
        variant.setVariantID(resultSet.getInt("VariantID"));
        variant.setProductID(resultSet.getInt("ProductID"));
        variant.setSku(resultSet.getString("SKU"));
        variant.setVariantName(resultSet.getString("VariantName"));
        variant.setSellingPrice(resultSet.getBigDecimal("SellingPrice"));
        if (hasColumn(resultSet, "OldPrice")) {
            variant.setOldPrice(nullToZero(resultSet.getBigDecimal("OldPrice")));
        }
        variant.setStock(resultSet.getInt("Stock"));
        variant.setReservedStock(resultSet.getInt("ReservedStock"));
        variant.setAttributes(resultSet.getString("AttributesText"));
        return variant;
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }
}
