package dao;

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

public class AdminAccountDAO extends AdminBaseDAO {

    private static final int DEFAULT_PAGE_SIZE = 5;
    private static final String CUSTOMER_TOTAL_SPENT_EXPR = "COALESCE(os.TotalSpent, 0)";
    private static final String CUSTOMER_POINTS_EXPR = "CAST(FLOOR(COALESCE(os.TotalSpent, 0) / 1000000) AS INT)";
    private static final String CUSTOMER_RANK_EXPR = "CASE WHEN COALESCE(os.TotalSpent, 0) >= 100000000 THEN N'VIP' ELSE N'Thường' END";

    public AdminPage<Map<String, Object>> listCustomers(String keyword, String status, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("name", "a.FullName");
        sorts.put("email", "a.Email");
        sorts.put("status", "a.IsLocked");
        sorts.put("points", CUSTOMER_POINTS_EXPR);
        sorts.put("created", "a.CreatedAt");
        String sortKey = sortKey(sort, sorts, "created");
        String orderBy = resolveSort(sort, sorts, "created") + " " + safeDirection(direction) + ", a.AccountID DESC";
        String from = " FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "OUTER APPLY (SELECT COUNT(*) AS CompletedOrders, COALESCE(SUM(o.TotalAmount), 0) AS TotalSpent "
                + "FROM Orders o WHERE o.AccountID = a.AccountID AND o.OrderStatus = N'Completed') os "
                + "WHERE a.IsDeleted = 0 AND r.RoleName = N'Customer' ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (a.FullName LIKE ? OR a.Email LIKE ? OR a.Phone LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        from += accountStatusWhere(status, params);
        String select = "SELECT a.AccountID, a.Email, a.FullName, a.Phone, a.EmailVerified, a.IsActive, a.IsLocked, "
                + "a.LockedReason, a.LastLoginAt, a.CreatedAt, COALESCE(os.CompletedOrders, 0) AS CompletedOrders, "
                + CUSTOMER_TOTAL_SPENT_EXPR + " AS TotalSpent, " + CUSTOMER_POINTS_EXPR + " AS LoyaltyPoint, "
                + CUSTOMER_RANK_EXPR + " AS CustomerRank " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public AdminPage<Map<String, Object>> listEmployees(String keyword, String roleName, String status,
            String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("name", "a.FullName");
        sorts.put("email", "a.Email");
        sorts.put("role", "r.RoleName");
        sorts.put("code", "ep.EmployeeCode");
        sorts.put("created", "a.CreatedAt");
        String sortKey = sortKey(sort, sorts, "created");
        String orderBy = resolveSort(sort, sorts, "created") + " " + safeDirection(direction) + ", a.AccountID DESC";
        String from = employeeFrom();
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (a.FullName LIKE ? OR a.Email LIKE ? OR a.Phone LIKE ? OR ep.EmployeeCode LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (roleName != null && !roleName.trim().isEmpty()) {
            from += "AND r.RoleName = ? ";
            params.add(roleName.trim());
        }
        from += accountStatusWhere(status, params);
        String select = "SELECT a.AccountID, a.RoleID, r.RoleName, a.Email, a.FullName, a.Phone, a.EmailVerified, a.IsActive, "
                + "a.IsLocked, a.LockedReason, a.LastLoginAt, a.CreatedAt, ep.EmployeeID, ep.EmployeeCode, ep.Department, ep.Position, ep.HiredAt " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, direction, page);
    }

    public Map<String, Object> findEmployee(int accountID) {
        return findOne("SELECT a.AccountID, a.RoleID, r.RoleName, a.Email, a.FullName, a.Phone, a.IsActive, a.IsLocked, "
                + "ep.EmployeeID, ep.EmployeeCode, ep.Department, ep.Position, ep.HiredAt "
                + employeeFrom() + "AND a.AccountID = ?", accountID);
    }

    public boolean employeeRoleExists(int roleID) {
        List<Object> params = new ArrayList<>();
        params.add(roleID);
        return count("SELECT COUNT(*) AS Total FROM Roles WHERE RoleID = ? AND IsActive = 1 "
                + "AND RoleName IN (N'Staff', N'Marketer', N'Shipper')", params) > 0;
    }

    public boolean emailExistsForOther(String email, int excludedAccountID) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        List<Object> params = new ArrayList<>();
        params.add(email.trim());
        String sql = "SELECT COUNT(*) AS Total FROM Accounts WHERE Email = ?";
        if (excludedAccountID > 0) {
            sql += " AND AccountID <> ?";
            params.add(excludedAccountID);
        }
        return count(sql, params) > 0;
    }

    public boolean employeeCodeExistsForOther(String employeeCode, int excludedAccountID) {
        if (employeeCode == null || employeeCode.trim().isEmpty()) {
            return false;
        }
        List<Object> params = new ArrayList<>();
        params.add(employeeCode.trim());
        String sql = "SELECT COUNT(*) AS Total FROM EmployeeProfiles WHERE EmployeeCode = ?";
        if (excludedAccountID > 0) {
            sql += " AND AccountID <> ?";
            params.add(excludedAccountID);
        }
        return count(sql, params) > 0;
    }

    public String findAccountRoleName(int accountID) {
        Map<String, Object> row = findOne("SELECT r.RoleName FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "WHERE a.AccountID = ? AND a.IsDeleted = 0", accountID);
        Object roleName = row.get("RoleName");
        return roleName == null ? "" : roleName.toString();
    }

    public Map<String, Object> findCustomerDetail(int accountID) {
        return findOne("SELECT a.AccountID, a.Email, a.FullName, a.Phone, a.EmailVerified, a.IsActive, a.IsLocked, "
                + "a.LockedReason, a.LastLoginAt, a.CreatedAt, cp.DateOfBirth, cp.Gender, "
                + "COALESCE(os.CompletedOrders, 0) AS CompletedOrders, " + CUSTOMER_TOTAL_SPENT_EXPR + " AS TotalSpent, "
                + CUSTOMER_POINTS_EXPR + " AS LoyaltyPoint, " + CUSTOMER_RANK_EXPR + " AS CustomerRank "
                + "FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "LEFT JOIN CustomerProfiles cp ON cp.AccountID = a.AccountID "
                + "OUTER APPLY (SELECT COUNT(*) AS CompletedOrders, COALESCE(SUM(o.TotalAmount), 0) AS TotalSpent "
                + "FROM Orders o WHERE o.AccountID = a.AccountID AND o.OrderStatus = N'Completed') os "
                + "WHERE a.IsDeleted = 0 AND r.RoleName = N'Customer' AND a.AccountID = ?", accountID);
    }

    public Map<String, Object> customerDetailStats(int accountID) {
        String sql = "SELECT COUNT(o.OrderID) AS TotalOrders, "
                + "COALESCE(SUM(CASE WHEN o.OrderStatus = N'Completed' THEN o.TotalAmount ELSE 0 END), 0) AS TotalSpent, "
                + "COALESCE(SUM(CASE WHEN o.OrderStatus = N'Completed' THEN 1 ELSE 0 END), 0) AS SuccessfulOrders, "
                + "COALESCE(SUM(CASE WHEN o.OrderStatus = N'Cancelled' THEN 1 ELSE 0 END), 0) AS CancelledOrders, "
                + "(SELECT COUNT(*) FROM CustomerAddresses ca WHERE ca.AccountID = ? AND ca.IsDeleted = 0) AS AddressCount, "
                + "(SELECT COUNT(*) FROM Wishlists w WHERE w.AccountID = ? AND w.IsDeleted = 0) AS WishlistCount, "
                + "(SELECT COUNT(*) FROM Reviews r WHERE r.AccountID = ? AND r.IsDeleted = 0) AS ReviewCount "
                + "FROM Orders o WHERE o.AccountID = ?";
        List<Object> params = new ArrayList<>();
        params.add(accountID);
        params.add(accountID);
        params.add(accountID);
        params.add(accountID);
        List<Map<String, Object>> rows = query(sql, params);
        return rows.isEmpty() ? new LinkedHashMap<>() : rows.get(0);
    }

    public List<Map<String, Object>> findCustomerAddresses(int accountID) {
        String receiverEmailSelect = columnExists("CustomerAddresses", "ReceiverEmail")
                ? "ReceiverEmail"
                : "CAST(NULL AS NVARCHAR(255)) AS ReceiverEmail";
        String sql = "SELECT AddressID, ReceiverName, ReceiverPhone, " + receiverEmailSelect + ", ProvinceName, DistrictName, WardName, "
                + "AddressLine, IsDefault, UpdatedAt "
                + "FROM CustomerAddresses WHERE AccountID = ? AND IsDeleted = 0 "
                + "ORDER BY IsDefault DESC, UpdatedAt DESC, CreatedAt DESC";
        List<Object> params = new ArrayList<>();
        params.add(accountID);
        return query(sql, params);
    }

    public List<Map<String, Object>> findCustomerRecentOrders(int accountID) {
        String sql = "SELECT TOP 5 o.OrderID, o.OrderCode, o.OrderStatus, o.PaymentStatus, o.PaymentMethod, o.TotalAmount, o.CreatedAt, "
                + "CONVERT(VARCHAR(10), o.CreatedAt, 103) + ' ' + CONVERT(VARCHAR(5), o.CreatedAt, 108) AS CreatedAtDisplay, "
                + "COUNT(od.OrderDetailID) AS ItemCount "
                + "FROM Orders o LEFT JOIN OrderDetails od ON od.OrderID = o.OrderID "
                + "WHERE o.AccountID = ? "
                + "GROUP BY o.OrderID, o.OrderCode, o.OrderStatus, o.PaymentStatus, o.PaymentMethod, o.TotalAmount, o.CreatedAt "
                + "ORDER BY o.CreatedAt DESC";
        List<Object> params = new ArrayList<>();
        params.add(accountID);
        return query(sql, params);
    }

    public AdminPage<Map<String, Object>> findCustomerOrdersPage(int accountID, int page) {
        String from = " FROM Orders o LEFT JOIN OrderDetails od ON od.OrderID = o.OrderID WHERE o.AccountID = ? ";
        List<Object> params = new ArrayList<>();
        params.add(accountID);
        String select = "SELECT o.OrderID, o.OrderCode, o.OrderStatus, o.PaymentStatus, o.PaymentMethod, o.TotalAmount, o.CreatedAt, "
                + "CONVERT(VARCHAR(10), o.CreatedAt, 103) + ' ' + CONVERT(VARCHAR(5), o.CreatedAt, 108) AS CreatedAtDisplay, "
                + "COUNT(od.OrderDetailID) AS ItemCount " + from
                + "GROUP BY o.OrderID, o.OrderCode, o.OrderStatus, o.PaymentStatus, o.PaymentMethod, o.TotalAmount, o.CreatedAt ";
        String count = "SELECT COUNT(*) AS Total FROM Orders o WHERE o.AccountID = ? ";
        return page(select, count, params, new ArrayList<>(params), "o.CreatedAt DESC, o.OrderID DESC", "", "created", "desc", page);
    }

    public List<Map<String, Object>> employeeRoleOptions() {
        return query("SELECT RoleID AS id, RoleName AS name FROM Roles WHERE IsActive = 1 AND RoleName IN (N'Staff', N'Marketer', N'Shipper') ORDER BY RoleName", new ArrayList<>());
    }

    public void saveEmployee(int accountID, int roleID, String email, String passwordHash, String fullName, String phone,
            String employeeCode, String department, String position, String hiredAt, boolean active, int actorID) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                int savedAccountID = accountID;
                if (accountID > 0) {
                    updateEmployeeAccount(connection, accountID, roleID, email, passwordHash, fullName, phone, active, actorID);
                } else {
                    savedAccountID = insertEmployeeAccount(connection, roleID, email, passwordHash, fullName, phone, active, actorID);
                }
                upsertEmployeeProfile(connection, savedAccountID, employeeCode, department, position, hiredAt);
                insertLog(connection, actorID, accountID > 0 ? "UPDATE_EMPLOYEE" : "CREATE_EMPLOYEE",
                        "Accounts", savedAccountID, (accountID > 0 ? "Cập nhật" : "Tạo") + " tài khoản nhân viên " + email);
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không lưu được tài khoản nhân viên", ex);
        }
    }

    public void lockAccount(int accountID, String reason, int actorID) {
        update("UPDATE Accounts SET IsLocked = 1, LockedAt = SYSDATETIME(), LockedReason = ?, LockedBy = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() "
                + "WHERE AccountID = ? AND IsDeleted = 0",
                ps -> {
                    ps.setString(1, reason);
                    ps.setInt(2, actorID);
                    ps.setInt(3, actorID);
                    ps.setInt(4, accountID);
                });
        log(actorID, "LOCK_ACCOUNT", "Accounts", accountID, "Khóa tài khoản: " + reason);
    }

    public void unlockAccount(int accountID, int actorID) {
        update("UPDATE Accounts SET IsLocked = 0, LockedAt = NULL, LockedReason = NULL, LockedBy = NULL, UpdatedBy = ?, UpdatedAt = SYSDATETIME() "
                + "WHERE AccountID = ? AND IsDeleted = 0",
                ps -> {
                    ps.setInt(1, actorID);
                    ps.setInt(2, accountID);
                });
        log(actorID, "UNLOCK_ACCOUNT", "Accounts", accountID, "Mở khóa tài khoản");
    }

    public void softDeleteAccount(int accountID, int actorID) {
        update("UPDATE Accounts SET IsDeleted = 1, IsActive = 0, DeletedAt = SYSDATETIME(), DeletedBy = ? WHERE AccountID = ?",
                ps -> {
                    ps.setInt(1, actorID);
                    ps.setInt(2, accountID);
                });
        log(actorID, "DELETE_ACCOUNT", "Accounts", accountID, "Xóa mềm tài khoản");
    }

    public AdminPage<Map<String, Object>> listActivityLogs(String keyword, String sort, String direction, int page) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("date", "al.CreatedAt");
        sorts.put("action", "al.ActionName");
        sorts.put("user", "a.FullName");
        String sortKey = sortKey(sort, sorts, "date");
        String resolvedDirection = (direction == null || direction.trim().isEmpty()) ? "desc" : direction;
        String orderBy = resolveSort(sort, sorts, "date") + " " + safeDirection(resolvedDirection) + ", al.ActivityLogID DESC";
        String from = " FROM ActivityLogs al LEFT JOIN Accounts a ON a.AccountID = al.AccountID WHERE 1 = 1 ";
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            from += "AND (al.ActionName LIKE ? OR al.TargetTable LIKE ? OR al.Description LIKE ? OR a.FullName LIKE ?) ";
            String like = like(keyword);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        String select = "SELECT al.ActivityLogID, al.AccountID, a.FullName, al.ActionName, al.TargetTable, al.TargetID, al.Description, al.CreatedAt " + from;
        String count = "SELECT COUNT(*) AS Total " + from;
        return page(select, count, params, new ArrayList<>(params), orderBy, keyword, sortKey, resolvedDirection, page);
    }

    public List<Map<String, Object>> activityLogSummaryCards() {
        String sql = "SELECT COUNT(*) AS TotalLogs, "
                + "SUM(CASE WHEN CONVERT(date, CreatedAt) = CONVERT(date, SYSDATETIME()) THEN 1 ELSE 0 END) AS TodayLogs, "
                + "COUNT(DISTINCT AccountID) AS ActorCount, "
                + "SUM(CASE WHEN ActionName LIKE N'%LOCK%' OR ActionName LIKE N'%DELETE%' THEN 1 ELSE 0 END) AS SensitiveLogs "
                + "FROM ActivityLogs";
        Map<String, Object> counts = querySingle(sql);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalLogs"), "Tổng log", "bg-info", "bi-journal-text", "/admin/activity-logs", "Xem tất cả"));
        cards.add(summaryCard(counts.get("TodayLogs"), "Log hôm nay", "bg-success", "bi-calendar-check-fill", "/admin/activity-logs?sort=date&direction=desc", "Mới nhất"));
        cards.add(summaryCard(counts.get("ActorCount"), "Người thao tác", "bg-primary", "bi-people-fill", "/admin/activity-logs?sort=user&direction=asc", "Theo người dùng"));
        cards.add(summaryCard(counts.get("SensitiveLogs"), "Khóa / xóa", "bg-danger", "bi-shield-exclamation", "/admin/activity-logs?keyword=DELETE", "Kiểm tra"));
        return cards;
    }

    public List<Map<String, Object>> customerSummaryCards() {
        Map<String, Object> counts = querySingle("SELECT COUNT(*) AS Total, SUM(CASE WHEN a.IsLocked = 1 THEN 1 ELSE 0 END) AS Locked, "
                + "SUM(CASE WHEN a.IsActive = 1 AND a.IsLocked = 0 THEN 1 ELSE 0 END) AS Active, SUM(CASE WHEN a.EmailVerified = 1 THEN 1 ELSE 0 END) AS Verified "
                + "FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID WHERE a.IsDeleted = 0 AND r.RoleName = N'Customer'");
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("Total"), "Tổng khách hàng", "bg-info", "bi-people-fill", "/admin/customers", "Xem tất cả"));
        cards.add(summaryCard(counts.get("Active"), "Đang hoạt động", "bg-success", "bi-person-check-fill", "/admin/customers?status=active", "Đang mở"));
        cards.add(summaryCard(counts.get("Locked"), "Bị khóa", "bg-danger", "bi-person-lock", "/admin/customers?status=locked", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("Verified"), "Đã xác thực email", "bg-primary", "bi-envelope-check-fill", "/admin/customers", "Theo dõi"));
        return cards;
    }

    public List<Map<String, Object>> employeeSummaryCards() {
        Map<String, Object> counts = querySingle("SELECT COUNT(*) AS Total, SUM(CASE WHEN r.RoleName = N'Staff' THEN 1 ELSE 0 END) AS StaffCount, "
                + "SUM(CASE WHEN r.RoleName = N'Marketer' THEN 1 ELSE 0 END) AS MarketerCount, SUM(CASE WHEN r.RoleName = N'Shipper' THEN 1 ELSE 0 END) AS ShipperCount "
                + "FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID WHERE a.IsDeleted = 0 AND r.RoleName IN (N'Staff', N'Marketer', N'Shipper')");
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("Total"), "Tổng nhân viên", "bg-info", "bi-person-badge-fill", "/admin/employees", "Xem tất cả"));
        cards.add(summaryCard(counts.get("StaffCount"), "Staff", "bg-success", "bi-headset", "/admin/employees?roleName=Staff", "Bán hàng"));
        cards.add(summaryCard(counts.get("MarketerCount"), "Marketer", "bg-warning", "bi-megaphone-fill", "/admin/employees?roleName=Marketer", "Marketing"));
        cards.add(summaryCard(counts.get("ShipperCount"), "Shipper", "bg-primary", "bi-truck", "/admin/employees?roleName=Shipper", "Giao hàng"));
        return cards;
    }

    private String employeeFrom() {
        return " FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "LEFT JOIN EmployeeProfiles ep ON ep.AccountID = a.AccountID "
                + "WHERE a.IsDeleted = 0 AND r.RoleName IN (N'Staff', N'Marketer', N'Shipper') ";
    }

    private String accountStatusWhere(String status, List<Object> params) {
        if ("active".equalsIgnoreCase(status)) {
            return "AND a.IsActive = 1 AND a.IsLocked = 0 ";
        }
        if ("locked".equalsIgnoreCase(status)) {
            return "AND a.IsLocked = 1 ";
        }
        if ("inactive".equalsIgnoreCase(status)) {
            return "AND a.IsActive = 0 ";
        }
        return "";
    }

    private void updateEmployeeAccount(Connection connection, int accountID, int roleID, String email, String passwordHash,
            String fullName, String phone, boolean active, int actorID) throws SQLException {
        String sql = passwordHash == null || passwordHash.isEmpty()
                ? "UPDATE Accounts SET RoleID = ?, Email = ?, FullName = ?, Phone = ?, IsActive = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE AccountID = ?"
                : "UPDATE Accounts SET RoleID = ?, Email = ?, PasswordHash = ?, FullName = ?, Phone = ?, IsActive = ?, UpdatedBy = ?, UpdatedAt = SYSDATETIME() WHERE AccountID = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, roleID);
            ps.setString(2, email);
            if (passwordHash == null || passwordHash.isEmpty()) {
                ps.setString(3, fullName);
                ps.setString(4, phone);
                ps.setBoolean(5, active);
                ps.setInt(6, actorID);
                ps.setInt(7, accountID);
            } else {
                ps.setString(3, passwordHash);
                ps.setString(4, fullName);
                ps.setString(5, phone);
                ps.setBoolean(6, active);
                ps.setInt(7, actorID);
                ps.setInt(8, accountID);
            }
            ps.executeUpdate();
        }
    }

    private int insertEmployeeAccount(Connection connection, int roleID, String email, String passwordHash,
            String fullName, String phone, boolean active, int actorID) throws SQLException {
        String sql = "INSERT INTO Accounts (RoleID, Email, PasswordHash, FullName, Phone, EmailVerified, IsActive, CreatedBy) "
                + "VALUES (?, ?, ?, ?, ?, 1, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, roleID);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.setString(4, fullName);
            ps.setString(5, phone);
            ps.setBoolean(6, active);
            ps.setInt(7, actorID);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Cannot get generated AccountID");
    }

    private void upsertEmployeeProfile(Connection connection, int accountID, String employeeCode,
            String department, String position, String hiredAt) throws SQLException {
        String sql = "IF EXISTS (SELECT 1 FROM EmployeeProfiles WHERE AccountID = ?) "
                + "BEGIN UPDATE EmployeeProfiles SET EmployeeCode = ?, Department = ?, Position = ?, HiredAt = ?, UpdatedAt = SYSDATETIME() WHERE AccountID = ? END "
                + "ELSE BEGIN INSERT INTO EmployeeProfiles (AccountID, EmployeeCode, Department, Position, HiredAt) VALUES (?, ?, ?, ?, ?) END";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, accountID);
            ps.setString(2, employeeCode);
            ps.setString(3, department);
            ps.setString(4, position);
            setNullableDate(ps, 5, hiredAt);
            ps.setInt(6, accountID);
            ps.setInt(7, accountID);
            ps.setString(8, employeeCode);
            ps.setString(9, department);
            ps.setString(10, position);
            setNullableDate(ps, 11, hiredAt);
            ps.executeUpdate();
        }
    }

    private AdminPage<Map<String, Object>> page(String selectSql, String countSql, List<Object> params, List<Object> countParams,
            String orderBy, String keyword, String sort, String direction, int requestedPage) {
        int page = safePage(requestedPage);
        int total = count(countSql, countParams);
        int offset = (page - 1) * DEFAULT_PAGE_SIZE;
        List<Object> pageParams = new ArrayList<>(params);
        pageParams.add(offset);
        pageParams.add(DEFAULT_PAGE_SIZE);
        String sql = selectSql + " ORDER BY " + orderBy + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        return new AdminPage<>(query(sql, pageParams), page, DEFAULT_PAGE_SIZE, total, keyword, sort, direction, "");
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
            throw new RuntimeException("Không truy vấn được dữ liệu tài khoản", ex);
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
            throw new RuntimeException("Không đếm được dữ liệu tài khoản", ex);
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
            throw new RuntimeException("Không tải được thông tin tài khoản", ex);
        }
    }

    private Map<String, Object> querySingle(String sql) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? mapRow(resultSet) : new LinkedHashMap<>();
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được tổng quan tài khoản", ex);
        }
    }

    private boolean columnExists(String tableName, String columnName) {
        try (Connection connection = new DBContext().getConnection()) {
            try (ResultSet resultSet = connection.getMetaData().getColumns(null, "dbo", tableName, columnName)) {
                if (resultSet.next()) {
                    return true;
                }
            }
            try (ResultSet resultSet = connection.getMetaData().getColumns(null, null, tableName, columnName)) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            return false;
        }
    }

    private void update(String sql, StatementBinder binder) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được dữ liệu tài khoản", ex);
        }
    }

    private void log(int accountID, String action, String table, int targetID, String description) {
        update("INSERT INTO ActivityLogs (AccountID, ActionName, TargetTable, TargetID, Description) VALUES (?, ?, ?, ?, ?)",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setString(2, action);
                    ps.setString(3, table);
                    ps.setString(4, String.valueOf(targetID));
                    ps.setString(5, description);
                });
    }

    private void insertLog(Connection connection, int accountID, String action, String table, int targetID, String description)
            throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("INSERT INTO ActivityLogs (AccountID, ActionName, TargetTable, TargetID, Description) VALUES (?, ?, ?, ?, ?)")) {
            ps.setInt(1, accountID);
            ps.setString(2, action);
            ps.setString(3, table);
            ps.setString(4, String.valueOf(targetID));
            ps.setString(5, description);
            ps.executeUpdate();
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

    private void bind(PreparedStatement statement, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object value = params.get(i);
            int index = i + 1;
            if (value instanceof Integer) {
                statement.setInt(index, (Integer) value);
            } else if (value instanceof Boolean) {
                statement.setBoolean(index, (Boolean) value);
            } else {
                statement.setString(index, value == null ? null : value.toString());
            }
        }
    }

    private void setNullableDate(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            statement.setNull(index, Types.DATE);
        } else {
            statement.setString(index, value.trim());
        }
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }
}
