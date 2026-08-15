package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.CustomerAddress;
import utils.PasswordUtil;

public class ProfileDAO {

    public void updateBasicInfo(int accountID, String fullName, String phone) {
        String sql = "UPDATE Accounts SET FullName = ?, Phone = ?, UpdatedAt = SYSDATETIME() WHERE AccountID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setString(2, emptyToNull(phone));
            statement.setInt(3, accountID);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được hồ sơ", ex);
        }
    }

    public void updateBasicInfo(int accountID, String fullName, String phone, String avatarUrl) {
        String sql = "UPDATE Accounts SET FullName = ?, Phone = ?, AvatarUrl = COALESCE(?, AvatarUrl), "
                + "UpdatedAt = SYSDATETIME() WHERE AccountID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setString(2, emptyToNull(phone));
            statement.setString(3, emptyToNull(avatarUrl));
            statement.setInt(4, accountID);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được hồ sơ", ex);
        }
    }

    public void updateBasicInfo(int accountID, String fullName, String phone, String username,
            LocalDate dateOfBirth, String gender) {
        updateBasicInfo(accountID, fullName, phone, username, dateOfBirth, gender, null);
    }

    public void updateBasicInfo(int accountID, String fullName, String phone, String username,
            LocalDate dateOfBirth, String gender, String avatarUrl) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                boolean hasUsername = columnExists(connection, "Accounts", "Username");
                String accountSql = hasUsername
                        ? "UPDATE Accounts SET Username = ?, FullName = ?, Phone = ?, AvatarUrl = COALESCE(?, AvatarUrl), UpdatedAt = SYSDATETIME() WHERE AccountID = ?"
                        : "UPDATE Accounts SET FullName = ?, Phone = ?, AvatarUrl = COALESCE(?, AvatarUrl), UpdatedAt = SYSDATETIME() WHERE AccountID = ?";
                try (PreparedStatement statement = connection.prepareStatement(accountSql)) {
                    int index = 1;
                    if (hasUsername) {
                        statement.setString(index++, emptyToNull(username));
                    }
                    statement.setString(index++, fullName);
                    statement.setString(index++, emptyToNull(phone));
                    statement.setString(index++, emptyToNull(avatarUrl));
                    statement.setInt(index, accountID);
                    statement.executeUpdate();
                }

                String profileSql = "IF EXISTS (SELECT 1 FROM CustomerProfiles WHERE AccountID = ?) "
                        + "UPDATE CustomerProfiles SET DateOfBirth = ?, Gender = ?, UpdatedAt = SYSDATETIME() WHERE AccountID = ? "
                        + "ELSE INSERT INTO CustomerProfiles (AccountID, DateOfBirth, Gender) VALUES (?, ?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(profileSql)) {
                    statement.setInt(1, accountID);
                    bindDate(statement, 2, dateOfBirth);
                    statement.setString(3, emptyToNull(gender));
                    statement.setInt(4, accountID);
                    statement.setInt(5, accountID);
                    bindDate(statement, 6, dateOfBirth);
                    statement.setString(7, emptyToNull(gender));
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được hồ sơ", ex);
        }
    }

    public boolean changePassword(int accountID, String currentPassword, String newPassword) {
        String selectSql = "SELECT PasswordHash FROM Accounts WHERE AccountID = ?";
        String updateSql = "UPDATE Accounts SET PasswordHash = ?, UpdatedAt = SYSDATETIME() WHERE AccountID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement select = connection.prepareStatement(selectSql)) {
            select.setInt(1, accountID);
            String currentHash = null;
            try (ResultSet resultSet = select.executeQuery()) {
                if (resultSet.next()) {
                    currentHash = resultSet.getString("PasswordHash");
                }
            }
            if (currentHash != null && !currentHash.trim().isEmpty()
                    && !currentHash.equalsIgnoreCase(PasswordUtil.sha256(currentPassword))) {
                return false;
            }
            try (PreparedStatement update = connection.prepareStatement(updateSql)) {
                update.setString(1, PasswordUtil.sha256(newPassword));
                update.setInt(2, accountID);
                update.executeUpdate();
                return true;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không đổi được mật khẩu", ex);
        }
    }

    public List<CustomerAddress> findAddresses(int accountID) {
        String sql = "SELECT AddressID, AccountID, ReceiverName, ReceiverPhone, ReceiverEmail, ProvinceCode, ProvinceName, "
                + "DistrictCode, DistrictName, WardCode, WardName, AddressLine, IsDefault "
                + "FROM CustomerAddresses WHERE AccountID = ? AND IsDeleted = 0 ORDER BY IsDefault DESC, UpdatedAt DESC, CreatedAt DESC";
        List<CustomerAddress> addresses = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    addresses.add(mapAddress(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được địa chỉ", ex);
        }
        return addresses;
    }

    public CustomerAddress findDefaultAddress(int accountID) {
        String sql = "SELECT TOP 1 AddressID, AccountID, ReceiverName, ReceiverPhone, ReceiverEmail, ProvinceCode, ProvinceName, "
                + "DistrictCode, DistrictName, WardCode, WardName, AddressLine, IsDefault "
                + "FROM CustomerAddresses WHERE AccountID = ? AND IsDeleted = 0 ORDER BY IsDefault DESC, UpdatedAt DESC, CreatedAt DESC";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapAddress(resultSet) : null;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được địa chỉ mặc định", ex);
        }
    }

    public void saveAddress(CustomerAddress address) {
        String insertSql = "INSERT INTO CustomerAddresses (AccountID, ReceiverName, ReceiverPhone, ReceiverEmail, ProvinceCode, ProvinceName, "
                + "DistrictCode, DistrictName, WardCode, WardName, AddressLine, IsDefault) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String updateSql = "UPDATE CustomerAddresses SET ReceiverName = ?, ReceiverPhone = ?, ReceiverEmail = ?, ProvinceCode = ?, ProvinceName = ?, "
                + "DistrictCode = ?, DistrictName = ?, WardCode = ?, WardName = ?, AddressLine = ?, IsDefault = ?, UpdatedAt = SYSDATETIME() "
                + "WHERE AddressID = ? AND AccountID = ? AND IsDeleted = 0";
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                boolean makeDefault = address.isDefaultAddress() || countAddresses(connection, address.getAccountID()) == 0;
                if (makeDefault) {
                    clearDefault(connection, address.getAccountID());
                }
                if (address.getAddressID() > 0) {
                    try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
                        bindAddressFields(statement, address, makeDefault);
                        statement.setInt(12, address.getAddressID());
                        statement.setInt(13, address.getAccountID());
                        statement.executeUpdate();
                    }
                } else {
                    try (PreparedStatement statement = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                        statement.setInt(1, address.getAccountID());
                        statement.setString(2, address.getReceiverName());
                        statement.setString(3, address.getReceiverPhone());
                        statement.setString(4, emptyToNull(address.getReceiverEmail()));
                        statement.setString(5, emptyToNull(address.getProvinceCode()));
                        statement.setString(6, address.getProvinceName());
                        statement.setString(7, emptyToNull(address.getDistrictCode()));
                        statement.setString(8, address.getDistrictName());
                        statement.setString(9, emptyToNull(address.getWardCode()));
                        statement.setString(10, address.getWardName());
                        statement.setString(11, address.getAddressLine());
                        statement.setBoolean(12, makeDefault);
                        statement.executeUpdate();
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
            throw new RuntimeException("Không lưu được địa chỉ", ex);
        }
    }

    public void setDefaultAddress(int accountID, int addressID) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                clearDefault(connection, accountID);
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE CustomerAddresses SET IsDefault = 1, UpdatedAt = SYSDATETIME() WHERE AccountID = ? AND AddressID = ? AND IsDeleted = 0")) {
                    statement.setInt(1, accountID);
                    statement.setInt(2, addressID);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không đặt được địa chỉ mặc định", ex);
        }
    }

    public void deleteAddress(int accountID, int addressID) {
        String sql = "UPDATE CustomerAddresses SET IsDeleted = 1, IsDefault = 0, DeletedAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() "
                + "WHERE AccountID = ? AND AddressID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setInt(2, addressID);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không xóa được địa chỉ", ex);
        }
    }

    public List<Map<String, Object>> findReviewHistory(int accountID) {
        String sql = "SELECT r.ReviewID, r.Rating, r.Comment, r.ReviewStatus, r.CreatedAt, "
                + "p.ProductID, p.ProductName, v.VariantName, COALESCE(od.SKU, v.SKU) AS SKU, "
                + "COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, o.OrderCode "
                + "FROM Reviews r "
                + "INNER JOIN Products p ON p.ProductID = r.ProductID "
                + "LEFT JOIN ProductVariants v ON v.VariantID = r.VariantID "
                + "LEFT JOIN OrderDetails od ON od.OrderDetailID = r.OrderDetailID "
                + "LEFT JOIN Orders o ON o.OrderID = od.OrderID "
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder) img "
                + "WHERE r.AccountID = ? AND r.IsDeleted = 0 "
                + "ORDER BY r.CreatedAt DESC";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Map<String, Object> row = mapRow(resultSet);
                    row.put("Images", findReviewImages(connection, ((Number) row.get("ReviewID")).intValue()));
                    rows.add(row);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được lịch sử đánh giá", ex);
        }
        return rows;
    }

    private List<String> findReviewImages(Connection connection, int reviewID) throws SQLException {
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

    private void bindAddressFields(PreparedStatement statement, CustomerAddress address, boolean makeDefault) throws SQLException {
        statement.setString(1, address.getReceiverName());
        statement.setString(2, address.getReceiverPhone());
        statement.setString(3, emptyToNull(address.getReceiverEmail()));
        statement.setString(4, emptyToNull(address.getProvinceCode()));
        statement.setString(5, address.getProvinceName());
        statement.setString(6, emptyToNull(address.getDistrictCode()));
        statement.setString(7, address.getDistrictName());
        statement.setString(8, emptyToNull(address.getWardCode()));
        statement.setString(9, address.getWardName());
        statement.setString(10, address.getAddressLine());
        statement.setBoolean(11, makeDefault);
    }

    private int countAddresses(Connection connection, int accountID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM CustomerAddresses WHERE AccountID = ? AND IsDeleted = 0")) {
            statement.setInt(1, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        }
    }

    private void clearDefault(Connection connection, int accountID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("UPDATE CustomerAddresses SET IsDefault = 0 WHERE AccountID = ?")) {
            statement.setInt(1, accountID);
            statement.executeUpdate();
        }
    }

    private CustomerAddress mapAddress(ResultSet resultSet) throws SQLException {
        CustomerAddress address = new CustomerAddress();
        address.setAddressID(resultSet.getInt("AddressID"));
        address.setAccountID(resultSet.getInt("AccountID"));
        address.setReceiverName(resultSet.getString("ReceiverName"));
        address.setReceiverPhone(resultSet.getString("ReceiverPhone"));
        address.setReceiverEmail(resultSet.getString("ReceiverEmail"));
        address.setProvinceCode(resultSet.getString("ProvinceCode"));
        address.setProvinceName(resultSet.getString("ProvinceName"));
        address.setDistrictCode(resultSet.getString("DistrictCode"));
        address.setDistrictName(resultSet.getString("DistrictName"));
        address.setWardCode(resultSet.getString("WardCode"));
        address.setWardName(resultSet.getString("WardName"));
        address.setAddressLine(resultSet.getString("AddressLine"));
        address.setDefaultAddress(resultSet.getBoolean("IsDefault"));
        return address;
    }

    private void bindDate(PreparedStatement statement, int index, LocalDate value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.DATE);
        } else {
            statement.setDate(index, Date.valueOf(value));
        }
    }

    private String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private boolean columnExists(Connection connection, String tableName, String columnName) throws SQLException {
        try (ResultSet resultSet = connection.getMetaData().getColumns(null, "dbo", tableName, columnName)) {
            if (resultSet.next()) {
                return true;
            }
        }
        try (ResultSet resultSet = connection.getMetaData().getColumns(null, null, tableName, columnName)) {
            return resultSet.next();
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
