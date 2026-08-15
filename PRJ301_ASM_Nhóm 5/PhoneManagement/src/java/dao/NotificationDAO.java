package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NotificationDAO {

    public int countUnread(int accountID) {
        String sql = "SELECT COUNT(*) AS Total FROM Notifications WHERE RecipientID = ? AND IsRead = 0";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("Total") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không đếm được thông báo", ex);
        }
    }

    public List<Map<String, Object>> findHeaderNotifications(int accountID) {
        String sql = "SELECT TOP 8 NotificationID, NotificationType, Title, Message, LinkUrl, "
                + "ReferenceType, ReferenceID, IsRead, CreatedAt, ReadAt "
                + "FROM Notifications WHERE RecipientID = ? ORDER BY IsRead ASC, CreatedAt DESC";
        return query(sql, ps -> ps.setInt(1, accountID));
    }

    public List<Map<String, Object>> findNotifications(int accountID, String type, String status,
            int page, int pageSize) {
        StringBuilder sql = new StringBuilder("SELECT NotificationID, NotificationType, Title, Message, LinkUrl, "
                + "ReferenceType, ReferenceID, IsRead, CreatedAt, ReadAt FROM Notifications WHERE RecipientID = ?");
        List<Object> params = new ArrayList<>();
        params.add(accountID);
        appendFilters(sql, params, type, status);
        sql.append(" ORDER BY IsRead ASC, CreatedAt DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, pageSize);
        params.add((safePage - 1) * safeSize);
        params.add(safeSize);
        return query(sql.toString(), ps -> bindAll(ps, params));
    }

    public int countNotifications(int accountID, String type, String status) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) AS Total FROM Notifications WHERE RecipientID = ?");
        List<Object> params = new ArrayList<>();
        params.add(accountID);
        appendFilters(sql, params, type, status);
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindAll(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("Total") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không đếm được thông báo", ex);
        }
    }

    public void markAllRead(int accountID) {
        update("UPDATE Notifications SET IsRead = 1, ReadAt = COALESCE(ReadAt, SYSDATETIME()) WHERE RecipientID = ? AND IsRead = 0",
                ps -> ps.setInt(1, accountID));
    }

    public void markRead(int notificationID, int accountID) {
        update("UPDATE Notifications SET IsRead = 1, ReadAt = COALESCE(ReadAt, SYSDATETIME()) "
                + "WHERE NotificationID = ? AND RecipientID = ?",
                ps -> {
                    ps.setInt(1, notificationID);
                    ps.setInt(2, accountID);
                });
    }

    public void markSupportConversationRead(int accountID, int conversationID) {
        if (conversationID <= 0) {
            return;
        }
        update("UPDATE Notifications SET IsRead = 1, ReadAt = COALESCE(ReadAt, SYSDATETIME()) "
                + "WHERE RecipientID = ? AND ReferenceType = N'SUPPORT_CONVERSATION' AND ReferenceID = ? "
                + "AND NotificationType IN (N'SUPPORT_WAITING', N'SUPPORT_ASSIGNED', N'SUPPORT_MESSAGE')",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, conversationID);
                });
        deleteDuplicateSupportNotifications(accountID, conversationID);
    }

    public String markReadAndGetLink(int notificationID, int accountID) {
        String linkUrl = null;
        String sql = "SELECT LinkUrl FROM Notifications WHERE NotificationID = ? AND RecipientID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, notificationID);
            statement.setInt(2, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    linkUrl = resultSet.getString("LinkUrl");
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không mở được thông báo", ex);
        }
        if (linkUrl != null) {
            markRead(notificationID, accountID);
        }
        return linkUrl == null || linkUrl.trim().isEmpty() ? "/admin/dashboard" : linkUrl.trim();
    }

    public void createForAccount(int accountID, String type, String title, String message, String linkUrl) {
        createForAccount(accountID, type, title, message, linkUrl, null, null);
    }

    public void createForAccount(int accountID, String type, String title, String message, String linkUrl,
            String referenceType, Integer referenceID) {
        update("INSERT INTO Notifications (RecipientID, NotificationType, Title, Message, LinkUrl, ReferenceType, ReferenceID) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setString(2, type);
                    ps.setString(3, title);
                    ps.setString(4, message);
                    ps.setString(5, linkUrl);
                    ps.setString(6, referenceType);
                    setNullableInt(ps, 7, referenceID);
                });
    }

    public void upsertForAccount(int accountID, String type, String title, String message, String linkUrl,
            String referenceType, Integer referenceID) {
        if (referenceType == null || referenceType.trim().isEmpty() || referenceID == null || referenceID <= 0) {
            createForAccount(accountID, type, title, message, linkUrl, referenceType, referenceID);
            return;
        }
        Integer notificationID = findReferencedNotificationID(accountID, type, referenceType, referenceID);
        if (notificationID == null) {
            createForAccount(accountID, type, title, message, linkUrl, referenceType, referenceID);
            deleteDuplicateReferencedNotifications(accountID, type, referenceType, referenceID);
            return;
        }
        update("UPDATE Notifications SET Title = ?, Message = ?, LinkUrl = ?, "
                + "IsRead = 0, ReadAt = NULL, CreatedAt = SYSDATETIME() "
                + "WHERE NotificationID = ? AND RecipientID = ?",
                ps -> {
                    ps.setString(1, title);
                    ps.setString(2, message);
                    ps.setString(3, linkUrl);
                    ps.setInt(4, notificationID);
                    ps.setInt(5, accountID);
                });
        deleteDuplicateReferencedNotifications(accountID, type, referenceType, referenceID);
    }

    public List<Integer> notifyRoles(String[] roleNames, String type, String title, String message, String linkUrl) {
        return notifyRoles(roleNames, type, title, message, linkUrl, null, null);
    }

    public List<Integer> notifyRoles(String[] roleNames, String type, String title, String message, String linkUrl,
            String referenceType, Integer referenceID) {
        List<Integer> recipients = findRecipientsByRoles(roleNames);
        for (Integer recipientID : recipients) {
            createForAccount(recipientID, type, title, message, linkUrl, referenceType, referenceID);
        }
        return recipients;
    }

    public List<Integer> upsertRoles(String[] roleNames, String type, String title, String message, String linkUrl,
            String referenceType, Integer referenceID) {
        List<Integer> recipients = findRecipientsByRoles(roleNames);
        for (Integer recipientID : recipients) {
            upsertForAccount(recipientID, type, title, message, linkUrl, referenceType, referenceID);
        }
        return recipients;
    }

    public List<Integer> notifyNewOrder(int orderID, String orderCode) {
        String safeCode = orderCode == null || orderCode.trim().isEmpty() ? ("#" + orderID) : orderCode.trim();
        return notifyRoles(new String[]{"Admin", "Staff"}, "ORDER_NEW",
                "Đơn hàng mới " + safeCode,
                "Khách hàng vừa đặt đơn hàng cần được xử lý.",
                "/admin/orders/detail?id=" + orderID,
                "ORDER", orderID);
    }

    public List<Integer> notifyNewReview(int reviewID, String customerName, String productName, int rating) {
        String safeCustomer = customerName == null || customerName.trim().isEmpty() ? "Khách hàng" : customerName.trim();
        String safeProduct = productName == null || productName.trim().isEmpty() ? "sản phẩm" : productName.trim();
        int safeRating = Math.max(1, Math.min(5, rating));
        return upsertRoles(new String[]{"Marketer"}, "REVIEW_NEW",
                "Đánh giá mới",
                safeCustomer + " vừa đánh giá " + safeRating + " sao cho " + safeProduct + ".",
                "/admin/reviews/detail?id=" + reviewID,
                "REVIEW", reviewID);
    }

    public void notifyOrderReadyForPickup(int shipperID, int orderID, String orderCode) {
        String safeCode = orderCode == null || orderCode.trim().isEmpty() ? ("#" + orderID) : orderCode.trim();
        upsertForAccount(shipperID, "ORDER_READY_PICKUP",
                "Đơn hàng sẵn sàng lấy",
                "Đơn " + safeCode + " đã đóng gói xong, cần theo dõi lấy hàng.",
                "/admin/orders/detail?id=" + orderID,
                "ORDER", orderID);
    }

    public List<Integer> notifyOrderReadyWithoutShipper(int orderID, String orderCode) {
        String safeCode = orderCode == null || orderCode.trim().isEmpty() ? ("#" + orderID) : orderCode.trim();
        return upsertRoles(new String[]{"Admin", "Staff"}, "ORDER_READY_PICKUP",
                "Đơn chờ lấy hàng chưa có shipper",
                "Đơn " + safeCode + " đã sang chờ lấy hàng nhưng chưa có shipper theo dõi.",
                "/admin/orders/detail?id=" + orderID,
                "ORDER", orderID);
    }

    private List<Integer> findRecipientsByRoles(String[] roleNames) {
        List<Integer> recipients = new ArrayList<>();
        if (roleNames == null || roleNames.length == 0) {
            return recipients;
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < roleNames.length; i++) {
            if (i > 0) {
                placeholders.append(',');
            }
            placeholders.append('?');
        }
        String sql = "SELECT a.AccountID FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "WHERE a.IsDeleted = 0 AND a.IsActive = 1 AND a.IsLocked = 0 AND r.RoleName IN ("
                + placeholders + ")";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < roleNames.length; i++) {
                statement.setString(i + 1, roleNames[i]);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    recipients.add(resultSet.getInt("AccountID"));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được người nhận thông báo", ex);
        }
        return recipients;
    }

    private Integer findReferencedNotificationID(int accountID, String type, String referenceType, int referenceID) {
        String sql = "SELECT TOP 1 NotificationID FROM Notifications "
                + "WHERE RecipientID = ? AND NotificationType = ? AND ReferenceType = ? AND ReferenceID = ? "
                + "ORDER BY IsRead ASC, CreatedAt DESC, NotificationID DESC";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setString(2, type);
            statement.setString(3, referenceType);
            statement.setInt(4, referenceID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("NotificationID") : null;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được thông báo cần cập nhật", ex);
        }
    }

    private List<Map<String, Object>> query(String sql, StatementBinder binder) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(mapRow(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không truy vấn được thông báo", ex);
        }
        return rows;
    }

    private int update(String sql, StatementBinder binder) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            return statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được thông báo", ex);
        }
    }

    private void deleteDuplicateReferencedNotifications(int accountID, String type, String referenceType, int referenceID) {
        update("DELETE n FROM Notifications n INNER JOIN ("
                + "SELECT NotificationID, ROW_NUMBER() OVER (ORDER BY IsRead ASC, CreatedAt DESC, NotificationID DESC) AS RowNumber "
                + "FROM Notifications WHERE RecipientID = ? AND NotificationType = ? AND ReferenceType = ? AND ReferenceID = ?"
                + ") ranked ON ranked.NotificationID = n.NotificationID WHERE ranked.RowNumber > 1",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setString(2, type);
                    ps.setString(3, referenceType);
                    ps.setInt(4, referenceID);
                });
    }

    private void deleteDuplicateSupportNotifications(int accountID, int conversationID) {
        update("DELETE n FROM Notifications n INNER JOIN ("
                + "SELECT NotificationID, ROW_NUMBER() OVER ("
                + "PARTITION BY NotificationType ORDER BY IsRead ASC, CreatedAt DESC, NotificationID DESC"
                + ") AS RowNumber FROM Notifications "
                + "WHERE RecipientID = ? AND ReferenceType = N'SUPPORT_CONVERSATION' AND ReferenceID = ? "
                + "AND NotificationType IN (N'SUPPORT_WAITING', N'SUPPORT_ASSIGNED', N'SUPPORT_MESSAGE')"
                + ") ranked ON ranked.NotificationID = n.NotificationID WHERE ranked.RowNumber > 1",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setInt(2, conversationID);
                });
    }

    private void appendFilters(StringBuilder sql, List<Object> params, String type, String status) {
        if (type != null && !type.trim().isEmpty() && !"all".equalsIgnoreCase(type.trim())) {
            sql.append(" AND NotificationType = ?");
            params.add(type.trim());
        }
        if ("unread".equalsIgnoreCase(status)) {
            sql.append(" AND IsRead = 0");
        } else if ("read".equalsIgnoreCase(status)) {
            sql.append(" AND IsRead = 1");
        }
    }

    private void bindAll(PreparedStatement statement, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object value = params.get(i);
            if (value instanceof Integer) {
                statement.setInt(i + 1, (Integer) value);
            } else {
                statement.setString(i + 1, value == null ? null : value.toString());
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

    private Map<String, Object> mapRow(ResultSet resultSet) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        for (int i = 1; i <= resultSet.getMetaData().getColumnCount(); i++) {
            row.put(resultSet.getMetaData().getColumnLabel(i), resultSet.getObject(i));
        }
        return row;
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }
}
