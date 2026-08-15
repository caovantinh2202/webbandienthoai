package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import model.CartItem;
import model.CartView;

public class CartDAO {

    private static final String PROMOTIONAL_EFFECTIVE_PRICE =
            PromotionPricingSql.effectivePrice("v", "promo");
    private static final String ACTIVE_PROMOTION_APPLY =
            PromotionPricingSql.activePromotionApply("p", "v", "promo");

    public int getOrCreateCartID(int accountID) {
        Integer cartID = findCartID(accountID);
        if (cartID != null) {
            return cartID;
        }

        String sql = "INSERT INTO Carts (AccountID) VALUES (?)";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, accountID);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException ex) {
            Integer existingCartID = findCartID(accountID);
            if (existingCartID != null) {
                return existingCartID;
            }
            throw new RuntimeException("Không tạo được giỏ hàng", ex);
        }

        throw new IllegalStateException("Cannot create cart for account " + accountID);
    }

    public CartView getCart(int accountID) {
        return getCart(accountID, null);
    }

    public CartView getCart(int accountID, List<Integer> cartItemIDs) {
        int cartID = getOrCreateCartID(accountID);
        String sql = "SELECT ci.CartItemID, ci.VariantID, p.ProductID, p.CategoryID, p.BrandID, p.ProductName, v.VariantName, v.SKU, "
                + "COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, v.SellingPrice AS OriginalPrice, "
                + PROMOTIONAL_EFFECTIVE_PRICE + " AS SellingPrice, ci.Quantity, v.Stock "
                + "FROM CartItems ci "
                + "INNER JOIN ProductVariants v ON v.VariantID = ci.VariantID "
                + "INNER JOIN Products p ON p.ProductID = v.ProductID "
                + ACTIVE_PROMOTION_APPLY
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder) img "
                + "WHERE ci.CartID = ? "
                + cartItemFilterSql(cartItemIDs)
                + "ORDER BY ci.AddedAt DESC";

        CartView cart = new CartView();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartID);
            bindCartItemIDs(statement, cartItemIDs, 2);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    cart.getItems().add(mapCartItem(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được giỏ hàng", ex);
        }
        return cart;
    }

    public int countItems(int accountID) {
        Integer cartID = findCartID(accountID);
        if (cartID == null) {
            return 0;
        }
        String sql = "SELECT COALESCE(SUM(Quantity), 0) AS ItemCount FROM CartItems WHERE CartID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("ItemCount") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không đếm được sản phẩm trong giỏ hàng", ex);
        }
    }

    public void addItem(int accountID, int variantID, int quantity) {
        int cartID = getOrCreateCartID(accountID);
        int safeQuantity = Math.max(1, quantity);
        String sql = "IF EXISTS (SELECT 1 FROM CartItems WHERE CartID = ? AND VariantID = ?) "
                + "BEGIN "
                + "    UPDATE CartItems SET Quantity = Quantity + ?, UpdatedAt = SYSDATETIME() WHERE CartID = ? AND VariantID = ? "
                + "END "
                + "ELSE "
                + "BEGIN "
                + "    INSERT INTO CartItems (CartID, VariantID, Quantity) VALUES (?, ?, ?) "
                + "END";

        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartID);
            statement.setInt(2, variantID);
            statement.setInt(3, safeQuantity);
            statement.setInt(4, cartID);
            statement.setInt(5, variantID);
            statement.setInt(6, cartID);
            statement.setInt(7, variantID);
            statement.setInt(8, safeQuantity);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không thêm được sản phẩm vào giỏ hàng", ex);
        }
    }

    public Integer findCartItemID(int accountID, int variantID) {
        int cartID = getOrCreateCartID(accountID);
        String sql = "SELECT CartItemID FROM CartItems WHERE CartID = ? AND VariantID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartID);
            statement.setInt(2, variantID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("CartItemID") : null;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được sản phẩm trong giỏ hàng", ex);
        }
    }

    public int getVariantQuantity(int accountID, int variantID) {
        int cartID = getOrCreateCartID(accountID);
        String sql = "SELECT Quantity FROM CartItems WHERE CartID = ? AND VariantID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartID);
            statement.setInt(2, variantID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("Quantity") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được số lượng sản phẩm trong giỏ hàng", ex);
        }
    }

    public void updateQuantity(int accountID, int cartItemID, int quantity) {
        int cartID = getOrCreateCartID(accountID);
        if (quantity <= 0) {
            removeItem(accountID, cartItemID);
            return;
        }

        String sql = "UPDATE ci SET ci.Quantity = CASE WHEN v.Stock < 1 THEN 1 WHEN ? > v.Stock THEN v.Stock ELSE ? END, ci.UpdatedAt = SYSDATETIME() "
                + "FROM CartItems ci INNER JOIN ProductVariants v ON v.VariantID = ci.VariantID "
                + "WHERE ci.CartID = ? AND ci.CartItemID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, quantity);
            statement.setInt(3, cartID);
            statement.setInt(4, cartItemID);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được sản phẩm trong giỏ hàng", ex);
        }
    }

    public int getCartItemStock(int accountID, int cartItemID) {
        int cartID = getOrCreateCartID(accountID);
        String sql = "SELECT v.Stock FROM CartItems ci INNER JOIN ProductVariants v ON v.VariantID = ci.VariantID "
                + "WHERE ci.CartID = ? AND ci.CartItemID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartID);
            statement.setInt(2, cartItemID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("Stock") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được tồn kho sản phẩm trong giỏ hàng", ex);
        }
    }

    public boolean hasStockIssues(int accountID) {
        return hasStockIssues(accountID, null);
    }

    public boolean hasStockIssues(int accountID, List<Integer> cartItemIDs) {
        Integer cartID = findCartID(accountID);
        if (cartID == null) {
            return false;
        }
        if (cartItemIDs != null && cartItemIDs.isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM CartItems ci INNER JOIN ProductVariants v ON v.VariantID = ci.VariantID "
                + "WHERE ci.CartID = ? "
                + cartItemFilterSql(cartItemIDs)
                + "AND (v.IsDeleted = 1 OR v.IsActive = 0 OR v.Stock <= 0 OR ci.Quantity > v.Stock)";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartID);
            bindCartItemIDs(statement, cartItemIDs, 2);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không kiểm tra được tồn kho giỏ hàng", ex);
        }
    }

    public void removeItem(int accountID, int cartItemID) {
        int cartID = getOrCreateCartID(accountID);
        String sql = "DELETE FROM CartItems WHERE CartID = ? AND CartItemID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartID);
            statement.setInt(2, cartItemID);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không xóa được sản phẩm khỏi giỏ hàng", ex);
        }
    }

    public void clearCart(Connection connection, int accountID) throws SQLException {
        Integer cartID = findCartID(connection, accountID);
        if (cartID == null) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM CartItems WHERE CartID = ?")) {
            statement.setInt(1, cartID);
            statement.executeUpdate();
        }
    }

    public void clearCartItems(Connection connection, int accountID, List<Integer> cartItemIDs) throws SQLException {
        if (cartItemIDs == null) {
            clearCart(connection, accountID);
            return;
        }
        if (cartItemIDs.isEmpty()) {
            return;
        }
        Integer cartID = findCartID(connection, accountID);
        if (cartID == null) {
            return;
        }
        String sql = "DELETE FROM CartItems WHERE CartID = ? " + cartItemDeleteFilterSql(cartItemIDs);
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartID);
            bindCartItemIDs(statement, cartItemIDs, 2);
            statement.executeUpdate();
        }
    }

    private String cartItemFilterSql(List<Integer> cartItemIDs) {
        if (cartItemIDs == null) {
            return "";
        }
        if (cartItemIDs.isEmpty()) {
            return "AND 1 = 0 ";
        }
        StringBuilder filter = new StringBuilder("AND ci.CartItemID IN (");
        for (int i = 0; i < cartItemIDs.size(); i++) {
            if (i > 0) {
                filter.append(',');
            }
            filter.append('?');
        }
        filter.append(") ");
        return filter.toString();
    }

    private String cartItemDeleteFilterSql(List<Integer> cartItemIDs) {
        if (cartItemIDs == null) {
            return "";
        }
        if (cartItemIDs.isEmpty()) {
            return "AND 1 = 0 ";
        }
        StringBuilder filter = new StringBuilder("AND CartItemID IN (");
        for (int i = 0; i < cartItemIDs.size(); i++) {
            if (i > 0) {
                filter.append(',');
            }
            filter.append('?');
        }
        filter.append(") ");
        return filter.toString();
    }

    private void bindCartItemIDs(PreparedStatement statement, List<Integer> cartItemIDs, int startIndex) throws SQLException {
        if (cartItemIDs == null) {
            return;
        }
        for (int i = 0; i < cartItemIDs.size(); i++) {
            statement.setInt(startIndex + i, cartItemIDs.get(i));
        }
    }

    private Integer findCartID(int accountID) {
        try (Connection connection = new DBContext().getConnection()) {
            return findCartID(connection, accountID);
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được giỏ hàng", ex);
        }
    }

    private Integer findCartID(Connection connection, int accountID) throws SQLException {
        String sql = "SELECT CartID FROM Carts WHERE AccountID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("CartID") : null;
            }
        }
    }

    private CartItem mapCartItem(ResultSet resultSet) throws SQLException {
        CartItem item = new CartItem();
        item.setCartItemID(resultSet.getInt("CartItemID"));
        item.setVariantID(resultSet.getInt("VariantID"));
        item.setProductID(resultSet.getInt("ProductID"));
        item.setCategoryID(resultSet.getInt("CategoryID"));
        item.setBrandID(resultSet.getInt("BrandID"));
        item.setProductName(resultSet.getString("ProductName"));
        item.setVariantName(resultSet.getString("VariantName"));
        item.setSku(resultSet.getString("SKU"));
        item.setImageUrl(resultSet.getString("ImageUrl"));
        item.setOriginalUnitPrice(resultSet.getBigDecimal("OriginalPrice"));
        item.setUnitPrice(resultSet.getBigDecimal("SellingPrice"));
        item.setQuantity(resultSet.getInt("Quantity"));
        item.setStock(resultSet.getInt("Stock"));
        return item;
    }
}
