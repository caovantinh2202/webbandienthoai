package dao;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import model.Account;

public class AccountDAO {

    public Account findByEmail(String email) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(accountSelectSql(connection, "a.Email = ?"))) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapAccount(resultSet);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được tài khoản theo email", ex);
        }

        return null;
    }

    public Account findById(int accountID) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(accountSelectSql(connection, "a.AccountID = ?"))) {
            statement.setInt(1, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapAccount(resultSet);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được tài khoản theo mã", ex);
        }

        return null;
    }

    public Account findOrCreateGoogleCustomer(String googleID, String email, String fullName, String avatarUrl, boolean emailVerified) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                Account account = findByGoogleID(connection, googleID);
                if (account == null) {
                    account = findByEmail(connection, email);
                }

                if (account != null) {
                    linkGoogleAccount(connection, account.getAccountID(), googleID, avatarUrl, emailVerified);
                    if (account.isCustomer()) {
                        ensureCustomerProfile(connection, account.getAccountID());
                        ensureCart(connection, account.getAccountID());
                    }
                    connection.commit();
                    return findById(account.getAccountID());
                }

                int accountID = insertGoogleCustomer(connection, googleID, email, fullName, avatarUrl, emailVerified);
                ensureCustomerProfile(connection, accountID);
                ensureCart(connection, accountID);
                connection.commit();
                return findById(accountID);
            } catch (RuntimeException | SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tạo được tài khoản Google", ex);
        }
    }

    public boolean usernameExistsForOther(String username, int accountID) {
        try (Connection connection = new DBContext().getConnection()) {
            if (!columnExists(connection, "Accounts", "Username")) {
                return false;
            }
            String sql = "SELECT 1 FROM Accounts WHERE Username = ? AND AccountID <> ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, username);
                statement.setInt(2, accountID);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không kiểm tra được tên đăng nhập", ex);
        }
    }

    public String findPasswordHashByEmail(String email) {
        String sql = "SELECT PasswordHash FROM Accounts WHERE Email = ?";

        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("PasswordHash");
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được thông tin mật khẩu", ex);
        }

        return null;
    }

    public boolean emailExists(String email) {
        String sql = "SELECT 1 FROM Accounts WHERE Email = ?";

        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không kiểm tra được email", ex);
        }
    }

    public boolean usernameExists(String username) {
        try (Connection connection = new DBContext().getConnection()) {
            if (!columnExists(connection, "Accounts", "Username")) {
                return false;
            }
            String sql = "SELECT 1 FROM Accounts WHERE Username = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, username);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không kiểm tra được tên đăng nhập", ex);
        }
    }

    public int createCustomer(String email, String passwordHash, String fullName, String phone) {
        return createCustomer(email, passwordHash, fullName, phone, null, null, null);
    }

    public int createCustomer(String email, String passwordHash, String fullName, String phone,
            String username, LocalDate dateOfBirth, String gender) {
        String insertCartSql = "INSERT INTO Carts (AccountID) VALUES (?)";

        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            boolean hasUsernameColumn = columnExists(connection, "Accounts", "Username");
            String insertAccountSql = hasUsernameColumn
                    ? "INSERT INTO Accounts (RoleID, Username, Email, PasswordHash, FullName, Phone, EmailVerified, IsActive) "
                    + "OUTPUT INSERTED.AccountID "
                    + "VALUES ((SELECT RoleID FROM Roles WHERE RoleName = N'Customer'), ?, ?, ?, ?, ?, 1, 1)"
                    : "INSERT INTO Accounts (RoleID, Email, PasswordHash, FullName, Phone, EmailVerified, IsActive) "
                    + "OUTPUT INSERTED.AccountID "
                    + "VALUES ((SELECT RoleID FROM Roles WHERE RoleName = N'Customer'), ?, ?, ?, ?, 1, 1)";
            String insertProfileSql = "INSERT INTO CustomerProfiles (AccountID, DateOfBirth, Gender) VALUES (?, ?, ?)";

            try (PreparedStatement accountStatement = connection.prepareStatement(insertAccountSql)) {
                int parameterIndex = 1;
                if (hasUsernameColumn) {
                    accountStatement.setString(parameterIndex++, emptyToNull(username));
                }
                accountStatement.setString(parameterIndex++, email);
                accountStatement.setString(parameterIndex++, passwordHash);
                accountStatement.setString(parameterIndex++, fullName);
                accountStatement.setString(parameterIndex, phone);
                int accountID;
                try (ResultSet resultSet = accountStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new SQLException("Cannot get created customer id");
                    }
                    accountID = resultSet.getInt(1);
                }

                try (PreparedStatement profileStatement = connection.prepareStatement(insertProfileSql);
                     PreparedStatement cartStatement = connection.prepareStatement(insertCartSql)) {
                    profileStatement.setInt(1, accountID);
                    if (dateOfBirth == null) {
                        profileStatement.setNull(2, Types.DATE);
                    } else {
                        profileStatement.setDate(2, Date.valueOf(dateOfBirth));
                    }
                    profileStatement.setString(3, emptyToNull(gender));
                    profileStatement.executeUpdate();
                    cartStatement.setInt(1, accountID);
                    cartStatement.executeUpdate();
                }

                connection.commit();
                return accountID;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tạo được tài khoản khách hàng", ex);
        }
    }

    private boolean columnExists(Connection connection, String tableName, String columnName) throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();
        try (ResultSet resultSet = metaData.getColumns(null, null, tableName, columnName)) {
            if (resultSet.next()) {
                return true;
            }
        }
        try (ResultSet resultSet = metaData.getColumns(null, "dbo", tableName, columnName)) {
            return resultSet.next();
        }
    }

    private String emptyToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    public void updatePasswordByEmail(String email, String passwordHash) {
        String sql = "UPDATE Accounts SET PasswordHash = ?, UpdatedAt = SYSDATETIME() WHERE Email = ?";

        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordHash);
            statement.setString(2, email);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được mật khẩu", ex);
        }
    }

    public String findPasswordHashById(int accountID) {
        String sql = "SELECT PasswordHash FROM Accounts WHERE AccountID = ?";

        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("PasswordHash");
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được thông tin mật khẩu theo tài khoản", ex);
        }

        return null;
    }

    public void updateLastLogin(int accountID) {
        String sql = "UPDATE Accounts SET LastLoginAt = SYSDATETIME() WHERE AccountID = ?";

        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được thời gian đăng nhập gần nhất", ex);
        }
    }

    private Account mapAccount(ResultSet resultSet) throws SQLException {
        Account account = new Account();
        account.setAccountID(resultSet.getInt("AccountID"));
        account.setRoleID(resultSet.getInt("RoleID"));
        account.setRoleName(resultSet.getString("RoleName"));
        account.setEmail(resultSet.getString("Email"));
        account.setUsername(resultSet.getString("Username"));
        account.setFullName(resultSet.getString("FullName"));
        account.setPhone(resultSet.getString("Phone"));
        Date dateOfBirth = resultSet.getDate("DateOfBirth");
        account.setDateOfBirth(dateOfBirth == null ? null : dateOfBirth.toLocalDate());
        account.setGender(resultSet.getString("Gender"));
        account.setAvatarUrl(resultSet.getString("AvatarUrl"));
        java.sql.Timestamp createdAt = resultSet.getTimestamp("CreatedAt");
        account.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        account.setGoogleID(resultSet.getString("GoogleID"));
        account.setEmailVerified(resultSet.getBoolean("EmailVerified"));
        account.setActive(resultSet.getBoolean("IsActive"));
        account.setLocked(resultSet.getBoolean("IsLocked"));
        account.setDeleted(resultSet.getBoolean("IsDeleted"));
        return account;
    }

    private Account findByEmail(Connection connection, String email) throws SQLException {
        String sql = accountSelectSql(connection, "a.Email = ?");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapAccount(resultSet) : null;
            }
        }
    }

    private Account findByGoogleID(Connection connection, String googleID) throws SQLException {
        String sql = accountSelectSql(connection, "a.GoogleID = ?");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, googleID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapAccount(resultSet) : null;
            }
        }
    }

    private void linkGoogleAccount(Connection connection, int accountID, String googleID, String avatarUrl, boolean emailVerified)
            throws SQLException {
        String sql = "UPDATE Accounts SET GoogleID = COALESCE(GoogleID, ?), "
                + "AvatarUrl = CASE WHEN ? IS NULL OR ? = '' THEN AvatarUrl ELSE ? END, "
                + "EmailVerified = CASE WHEN ? = 1 THEN 1 ELSE EmailVerified END, "
                + "UpdatedAt = SYSDATETIME() WHERE AccountID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, googleID);
            statement.setString(2, avatarUrl);
            statement.setString(3, avatarUrl);
            statement.setString(4, avatarUrl);
            statement.setBoolean(5, emailVerified);
            statement.setInt(6, accountID);
            statement.executeUpdate();
        }
    }

    private int insertGoogleCustomer(Connection connection, String googleID, String email, String fullName,
            String avatarUrl, boolean emailVerified) throws SQLException {
        String sql = "INSERT INTO Accounts (RoleID, Email, PasswordHash, FullName, AvatarUrl, GoogleID, EmailVerified, IsActive) "
                + "OUTPUT INSERTED.AccountID "
                + "VALUES ((SELECT RoleID FROM Roles WHERE RoleName = N'Customer'), ?, NULL, ?, ?, ?, ?, 1)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, fullName == null || fullName.trim().isEmpty() ? email : fullName.trim());
            statement.setString(3, avatarUrl);
            statement.setString(4, googleID);
            statement.setBoolean(5, emailVerified);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }
        throw new SQLException("Cannot get Google account id");
    }

    private void ensureCustomerProfile(Connection connection, int accountID) throws SQLException {
        String sql = "IF NOT EXISTS (SELECT 1 FROM CustomerProfiles WHERE AccountID = ?) "
                + "INSERT INTO CustomerProfiles (AccountID) VALUES (?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setInt(2, accountID);
            statement.executeUpdate();
        }
    }

    private void ensureCart(Connection connection, int accountID) throws SQLException {
        String sql = "IF NOT EXISTS (SELECT 1 FROM Carts WHERE AccountID = ?) "
                + "INSERT INTO Carts (AccountID) VALUES (?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setInt(2, accountID);
            statement.executeUpdate();
        }
    }

    private String accountSelectSql(Connection connection, String whereClause) throws SQLException {
        String usernameSelect = columnExists(connection, "Accounts", "Username")
                ? "a.Username"
                : "CAST(NULL AS NVARCHAR(50))";
        return "SELECT a.AccountID, a.RoleID, r.RoleName, a.Email, " + usernameSelect + " AS Username, "
                + "a.FullName, a.Phone, cp.DateOfBirth, cp.Gender, "
                + "a.AvatarUrl, a.CreatedAt, a.GoogleID, a.EmailVerified, a.IsActive, a.IsLocked, a.IsDeleted, a.PasswordHash "
                + "FROM Accounts a "
                + "INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "LEFT JOIN CustomerProfiles cp ON cp.AccountID = a.AccountID "
                + "WHERE " + whereClause;
    }
}
