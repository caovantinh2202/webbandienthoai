package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.ProductSummary;

public class WishlistDAO {

    private static final String DEFAULT_VARIANT_APPLY =
            PromotionPricingSql.cheapestVariantApply("p", "defaultVariant");

    public int count(int accountID) {
        String sql = "SELECT COUNT(*) FROM Wishlists WHERE AccountID = ? AND IsDeleted = 0";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            if (isMissingTable(ex)) {
                return 0;
            }
            throw new RuntimeException("Không đếm được danh sách yêu thích", ex);
        }
    }

    public boolean isWishlisted(int accountID, int productID) {
        String sql = "SELECT 1 FROM Wishlists WHERE AccountID = ? AND ProductID = ? AND IsDeleted = 0";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setInt(2, productID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            if (isMissingTable(ex)) {
                return false;
            }
            throw new RuntimeException("Không kiểm tra được danh sách yêu thích", ex);
        }
    }

    public void markWishlisted(int accountID, Collection<? extends ProductSummary> products) {
        if (products == null || products.isEmpty()) {
            return;
        }
        Set<Integer> ids = new HashSet<>();
        for (ProductSummary product : products) {
            ids.add(product.getProductID());
        }
        Set<Integer> wished = findWishlistedProductIDs(accountID, ids);
        for (ProductSummary product : products) {
            product.setWishlisted(wished.contains(product.getProductID()));
        }
    }

    public List<ProductSummary> findWishlistProducts(int accountID) {
        String sql = "SELECT p.ProductID, p.ProductName, p.Slug, c.CategoryName, b.BrandName, "
                + "COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, "
                + "defaultVariant.Price AS Price, defaultVariant.OldPrice AS OldPrice, SUM(v.Stock) AS TotalStock, "
                + "COALESCE(sold.SoldQuantity, 0) AS SoldQuantity, "
                + "defaultVariant.VariantID AS DefaultVariantID, "
                + "COALESCE(reviewStats.AverageRating, 0) AS AverageRating, "
                + "COALESCE(reviewStats.ReviewCount, 0) AS ReviewCount, "
                + "p.CreatedAt AS CreatedAt "
                + "FROM Wishlists w "
                + "INNER JOIN Products p ON p.ProductID = w.ProductID "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN Brands b ON b.BrandID = p.BrandID "
                + "INNER JOIN ProductVariants v ON v.ProductID = p.ProductID AND v.IsDeleted = 0 AND v.IsActive = 1 "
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
                + "WHERE w.AccountID = ? AND w.IsDeleted = 0 AND p.IsDeleted = 0 AND p.IsActive = 1 "
                + "GROUP BY p.ProductID, p.ProductName, p.Slug, c.CategoryName, b.BrandName, img.ImageUrl, sold.SoldQuantity, p.CreatedAt, defaultVariant.VariantID, defaultVariant.Price, defaultVariant.OldPrice, reviewStats.AverageRating, reviewStats.ReviewCount, w.CreatedAt "
                + "ORDER BY w.CreatedAt DESC";
        List<ProductSummary> products = new ProductDAO().queryProductSummariesForWishlist(sql, accountID);
        for (ProductSummary product : products) {
            product.setWishlisted(true);
        }
        return products;
    }

    public boolean toggle(int accountID, int productID) {
        String selectSql = "SELECT WishlistID, IsDeleted FROM Wishlists WHERE AccountID = ? AND ProductID = ?";
        String updateSql = "UPDATE Wishlists SET IsDeleted = ?, UpdatedAt = SYSDATETIME(), DeletedAt = CASE WHEN ? = 1 THEN SYSDATETIME() ELSE NULL END WHERE WishlistID = ?";
        String insertSql = "INSERT INTO Wishlists (AccountID, ProductID) VALUES (?, ?)";
        try (Connection connection = new DBContext().getConnection()) {
            try (PreparedStatement select = connection.prepareStatement(selectSql)) {
                select.setInt(1, accountID);
                select.setInt(2, productID);
                try (ResultSet resultSet = select.executeQuery()) {
                    if (resultSet.next()) {
                        int wishlistID = resultSet.getInt("WishlistID");
                        boolean deleted = resultSet.getBoolean("IsDeleted");
                        boolean nextDeleted = !deleted;
                        try (PreparedStatement update = connection.prepareStatement(updateSql)) {
                            update.setBoolean(1, nextDeleted);
                            update.setBoolean(2, nextDeleted);
                            update.setInt(3, wishlistID);
                            update.executeUpdate();
                        }
                        return deleted;
                    }
                }
            }

            try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
                insert.setInt(1, accountID);
                insert.setInt(2, productID);
                insert.executeUpdate();
                return true;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được danh sách yêu thích. Hãy chạy migration_customer_experience.sql nếu bảng Wishlists chưa tồn tại.", ex);
        }
    }

    private Set<Integer> findWishlistedProductIDs(int accountID, Set<Integer> productIDs) {
        Set<Integer> result = new HashSet<>();
        if (productIDs.isEmpty()) {
            return result;
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < productIDs.size(); i++) {
            if (i > 0) {
                placeholders.append(',');
            }
            placeholders.append('?');
        }
        String sql = "SELECT ProductID FROM Wishlists WHERE AccountID = ? AND IsDeleted = 0 AND ProductID IN (" + placeholders + ")";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            int index = 2;
            for (Integer productID : productIDs) {
                statement.setInt(index++, productID);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    result.add(resultSet.getInt("ProductID"));
                }
            }
        } catch (SQLException ex) {
            if (isMissingTable(ex)) {
                return result;
            }
            throw new RuntimeException("Không tải được mã sản phẩm yêu thích", ex);
        }
        return result;
    }

    private boolean isMissingTable(SQLException ex) {
        return ex.getMessage() != null && ex.getMessage().toLowerCase().contains("wishlists");
    }
}
