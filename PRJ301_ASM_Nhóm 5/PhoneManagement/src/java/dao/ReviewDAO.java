package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReviewDAO {

    public List<Map<String, Object>> findApprovedByProduct(int productID) {
        String sql = "SELECT r.ReviewID, r.AccountID, a.FullName, a.AvatarUrl, r.ProductID, r.VariantID, v.VariantName, "
                + "r.Rating, r.Comment, r.CreatedAt, "
                + "CONVERT(VARCHAR(10), r.CreatedAt, 103) + ' ' + CONVERT(VARCHAR(5), r.CreatedAt, 108) AS ReviewDate "
                + "FROM Reviews r "
                + "INNER JOIN Accounts a ON a.AccountID = r.AccountID "
                + "LEFT JOIN ProductVariants v ON v.VariantID = r.VariantID "
                + "WHERE r.ProductID = ? AND r.IsDeleted = 0 "
                + "ORDER BY r.CreatedAt DESC";
        List<Map<String, Object>> reviews = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Map<String, Object> review = mapRow(resultSet);
                    enrichReviewText(review);
                    review.put("Images", findImages(connection, ((Number) review.get("ReviewID")).intValue()));
                    reviews.add(review);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được đánh giá", ex);
        }
        return reviews;
    }

    public Map<Object, Map<String, Object>> findByOrder(int accountID, int orderID) {
        String sql = "SELECT r.ReviewID, r.OrderDetailID, r.Rating, r.Comment, r.ReviewStatus, r.CreatedAt "
                + "FROM Reviews r "
                + "INNER JOIN OrderDetails od ON od.OrderDetailID = r.OrderDetailID "
                + "INNER JOIN Orders o ON o.OrderID = od.OrderID "
                + "WHERE o.AccountID = ? AND o.OrderID = ? AND r.IsDeleted = 0";
        Map<Object, Map<String, Object>> reviews = new LinkedHashMap<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setInt(2, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Map<String, Object> review = mapRow(resultSet);
                    enrichReviewText(review);
                    int orderDetailID = ((Number) review.get("OrderDetailID")).intValue();
                    review.put("Images", findImages(connection, ((Number) review.get("ReviewID")).intValue()));
                    reviews.put(String.valueOf(orderDetailID), review);
                    reviews.put(orderDetailID, review);
                    reviews.put(Long.valueOf(orderDetailID), review);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được đánh giá theo đơn hàng", ex);
        }
        return reviews;
    }

    public List<Map<String, Object>> findReviewableItems(int accountID, int orderID) {
        String sql = "SELECT od.OrderDetailID, od.VariantID, v.ProductID, od.ProductName, od.VariantName, od.SKU, "
                + "od.Quantity, COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, r.ReviewID, r.Rating, "
                + "r.Comment, r.ReviewStatus "
                + "FROM OrderDetails od "
                + "INNER JOIN Orders o ON o.OrderID = od.OrderID "
                + "INNER JOIN ProductVariants v ON v.VariantID = od.VariantID "
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi WHERE pi.ProductID = v.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder) img "
                + "LEFT JOIN Reviews r ON r.OrderDetailID = od.OrderDetailID AND r.IsDeleted = 0 "
                + "WHERE o.AccountID = ? AND o.OrderID = ? AND o.OrderStatus = N'Completed' "
                + "ORDER BY od.OrderDetailID";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setInt(2, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(mapRow(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được danh sách sản phẩm cần đánh giá", ex);
        }
        return rows;
    }

    public Map<String, Object> findReviewableItemDetail(int accountID, int orderID, int orderDetailID) {
        String sql = "SELECT od.OrderDetailID, od.VariantID, v.ProductID, od.ProductName, od.VariantName, od.SKU, "
                + "od.Quantity, COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, r.ReviewID, r.Rating, "
                + "r.Comment, r.ReviewStatus "
                + "FROM OrderDetails od "
                + "INNER JOIN Orders o ON o.OrderID = od.OrderID "
                + "INNER JOIN ProductVariants v ON v.VariantID = od.VariantID "
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi WHERE pi.ProductID = v.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder) img "
                + "LEFT JOIN Reviews r ON r.OrderDetailID = od.OrderDetailID AND r.IsDeleted = 0 "
                + "WHERE od.OrderDetailID = ? AND o.AccountID = ? AND o.OrderID = ? AND o.OrderStatus = N'Completed'";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderDetailID);
            statement.setInt(2, accountID);
            statement.setInt(3, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapRow(resultSet) : new LinkedHashMap<>();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được sản phẩm cần đánh giá", ex);
        }
    }

    public int saveReview(int accountID, int orderID, int orderDetailID, int rating, String comment, List<String> imageUrls) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                Map<String, Object> item = findReviewableItem(connection, accountID, orderID, orderDetailID);
                if (item.isEmpty()) {
                    throw new IllegalStateException("Bạn chỉ có thể đánh giá sản phẩm khi đơn hàng đã hoàn thành.");
                }
                int productID = ((Number) item.get("ProductID")).intValue();
                int variantID = ((Number) item.get("VariantID")).intValue();
                Integer reviewID = findReviewID(connection, orderDetailID);
                if (reviewID != null) {
                    throw new IllegalStateException("Sản phẩm này đã được đánh giá.");
                }
                reviewID = insertReview(connection, accountID, productID, variantID, orderDetailID, rating, comment);
                insertImages(connection, reviewID, imageUrls);
                connection.commit();
                return reviewID;
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không lưu được đánh giá", ex);
        }
    }

    public int saveProductReview(int accountID, int productID, Integer variantID, int rating, String comment,
            List<String> imageUrls) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!activeProductExists(connection, productID)) {
                    throw new IllegalStateException("Không tìm thấy sản phẩm cần đánh giá.");
                }
                Integer safeVariantID = null;
                if (variantID != null && variantID > 0) {
                    safeVariantID = activeVariantBelongsToProduct(connection, productID, variantID);
                    if (safeVariantID == null) {
                        throw new IllegalStateException("Phiên bản sản phẩm không hợp lệ.");
                    }
                }
                if (hasDirectProductReview(connection, accountID, productID)) {
                    throw new IllegalStateException("Bạn đã đánh giá sản phẩm này rồi.");
                }
                int reviewID = insertDirectProductReview(connection, accountID, productID, safeVariantID, rating, comment);
                insertImages(connection, reviewID, imageUrls);
                connection.commit();
                return reviewID;
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không lưu được đánh giá", ex);
        }
    }

    public Map<String, Object> findReviewNotificationInfo(int reviewID) {
        String sql = "SELECT r.ReviewID, r.Rating, a.FullName, p.ProductName "
                + "FROM Reviews r "
                + "INNER JOIN Accounts a ON a.AccountID = r.AccountID "
                + "INNER JOIN Products p ON p.ProductID = r.ProductID "
                + "WHERE r.ReviewID = ? AND r.IsDeleted = 0";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reviewID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapRow(resultSet) : new LinkedHashMap<>();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được thông tin thông báo đánh giá", ex);
        }
    }

    private boolean activeProductExists(Connection connection, int productID) throws SQLException {
        String sql = "SELECT 1 FROM Products WHERE ProductID = ? AND IsActive = 1 AND IsDeleted = 0";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private Integer activeVariantBelongsToProduct(Connection connection, int productID, int variantID) throws SQLException {
        String sql = "SELECT VariantID FROM ProductVariants "
                + "WHERE VariantID = ? AND ProductID = ? AND IsActive = 1 AND IsDeleted = 0";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, variantID);
            statement.setInt(2, productID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("VariantID") : null;
            }
        }
    }

    private boolean hasDirectProductReview(Connection connection, int accountID, int productID) throws SQLException {
        String sql = "SELECT TOP 1 ReviewID FROM Reviews "
                + "WHERE AccountID = ? AND ProductID = ? AND OrderDetailID IS NULL AND IsDeleted = 0";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setInt(2, productID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private Map<String, Object> findReviewableItem(Connection connection, int accountID, int orderID, int orderDetailID)
            throws SQLException {
        String sql = "SELECT od.OrderDetailID, od.VariantID, v.ProductID "
                + "FROM OrderDetails od "
                + "INNER JOIN Orders o ON o.OrderID = od.OrderID "
                + "INNER JOIN ProductVariants v ON v.VariantID = od.VariantID "
                + "WHERE od.OrderDetailID = ? AND o.OrderID = ? AND o.AccountID = ? "
                + "AND o.OrderStatus = N'Completed'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderDetailID);
            statement.setInt(2, orderID);
            statement.setInt(3, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapRow(resultSet) : new LinkedHashMap<>();
            }
        }
    }

    private Integer findReviewID(Connection connection, int orderDetailID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT ReviewID FROM Reviews WHERE OrderDetailID = ? AND IsDeleted = 0")) {
            statement.setInt(1, orderDetailID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("ReviewID") : null;
            }
        }
    }

    private int insertReview(Connection connection, int accountID, int productID, int variantID, int orderDetailID,
            int rating, String comment) throws SQLException {
        String sql = "INSERT INTO Reviews (AccountID, ProductID, VariantID, OrderDetailID, Rating, Comment, ReviewStatus) "
                + "VALUES (?, ?, ?, ?, ?, ?, N'Approved')";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, accountID);
            statement.setInt(2, productID);
            statement.setInt(3, variantID);
            statement.setInt(4, orderDetailID);
            statement.setInt(5, rating);
            statement.setString(6, comment);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Cannot get generated ReviewID");
    }

    private int insertDirectProductReview(Connection connection, int accountID, int productID, Integer variantID,
            int rating, String comment) throws SQLException {
        String sql = "INSERT INTO Reviews (AccountID, ProductID, VariantID, OrderDetailID, Rating, Comment, ReviewStatus) "
                + "VALUES (?, ?, ?, NULL, ?, ?, N'Approved')";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, accountID);
            statement.setInt(2, productID);
            if (variantID == null || variantID <= 0) {
                statement.setNull(3, Types.INTEGER);
            } else {
                statement.setInt(3, variantID);
            }
            statement.setInt(4, rating);
            statement.setString(5, comment);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Cannot get generated ReviewID");
    }

    private List<String> findImages(Connection connection, int reviewID) throws SQLException {
        List<String> images = new ArrayList<>();
        String sql = "SELECT ImageUrl FROM ReviewImages WHERE ReviewID = ? AND IsDeleted = 0 ORDER BY DisplayOrder, ReviewImageID";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reviewID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    images.add(resultSet.getString("ImageUrl"));
                }
            }
        }
        return images;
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

    private void insertImages(Connection connection, int reviewID, List<String> imageUrls) throws SQLException {
        if (imageUrls == null || imageUrls.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO ReviewImages (ReviewID, ImageUrl, DisplayOrder) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int displayOrder = 0;
            for (String imageUrl : imageUrls) {
                if (imageUrl == null || imageUrl.trim().isEmpty()) {
                    continue;
                }
                statement.setInt(1, reviewID);
                statement.setString(2, imageUrl);
                statement.setInt(3, displayOrder++);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private Map<String, Object> mapRow(ResultSet resultSet) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        ResultSetMetaData metaData = resultSet.getMetaData();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            row.put(metaData.getColumnLabel(i), resultSet.getObject(i));
        }
        return row;
    }
}
