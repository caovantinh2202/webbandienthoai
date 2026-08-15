package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Category;

public class CategoryDAO {

    public List<Category> findActiveWithProductCount() {
        String sql = "SELECT c.CategoryID, c.CategoryName, c.Slug, COUNT(p.ProductID) AS ProductCount "
                + "FROM Categories c "
                + "LEFT JOIN Products p ON p.CategoryID = c.CategoryID AND p.IsDeleted = 0 AND p.IsActive = 1 "
                + "WHERE c.IsDeleted = 0 AND c.IsActive = 1 "
                + "GROUP BY c.CategoryID, c.CategoryName, c.Slug, c.DisplayOrder "
                + "ORDER BY c.DisplayOrder, c.CategoryName";

        List<Category> categories = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Category category = new Category();
                category.setCategoryID(resultSet.getInt("CategoryID"));
                category.setCategoryName(resultSet.getString("CategoryName"));
                category.setSlug(resultSet.getString("Slug"));
                category.setProductCount(resultSet.getInt("ProductCount"));
                categories.add(category);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được danh mục", ex);
        }
        return categories;
    }
}
