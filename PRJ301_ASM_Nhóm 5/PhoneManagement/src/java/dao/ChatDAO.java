package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Account;

public class ChatDAO {

    private static final int WAITING_TEXT_MESSAGE_LIMIT = 5;

    public Map<String, Object> getOrCreateSupportConversation(Account customer) {
        if (customer == null || !customer.isCustomer()) {
            throw new IllegalArgumentException("Khách hàng cần đăng nhập để chat hỗ trợ.");
        }
        Map<String, Object> existing = findOpenSupportConversation(customer.getAccountID());
        if (!existing.isEmpty()) {
            return existing;
        }

        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                Integer staffID = findAvailableStaff(connection);
                String status = staffID == null ? "Waiting" : "Assigned";
                int conversationID = insertConversation(connection, "Support", "Hỗ trợ khách hàng",
                        customer.getAccountID(), staffID, status);
                insertParticipant(connection, conversationID, customer.getAccountID(), "Customer");
                if (staffID != null) {
                    insertParticipant(connection, conversationID, staffID, "Staff");
                }
                connection.commit();
                Map<String, Object> conversation = findConversation(conversationID, customer.getAccountID());
                conversation.put("CreatedNow", true);
                return conversation;
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tạo được cuộc trò chuyện hỗ trợ", ex);
        }
    }

    public Map<String, Object> assignWaitingSupportToStaff(int staffID) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!isStaff(connection, staffID) || staffHasActiveSupport(connection, staffID)) {
                    connection.commit();
                    return new LinkedHashMap<>();
                }
                Integer conversationID = findOldestWaitingSupport(connection);
                if (conversationID == null) {
                    connection.commit();
                    return new LinkedHashMap<>();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE ChatConversations SET AssignedStaffID = ?, Status = N'Assigned', "
                        + "AssignedAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() "
                        + "WHERE ConversationID = ? AND ConversationType = N'Support' AND Status = N'Waiting'")) {
                    statement.setInt(1, staffID);
                    statement.setInt(2, conversationID);
                    statement.executeUpdate();
                }
                insertParticipant(connection, conversationID, staffID, "Staff");
                insertMissingReceiptsForParticipant(connection, conversationID, staffID);
                connection.commit();
                return findConversation(conversationID, staffID);
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không gán được cuộc hỗ trợ đang chờ", ex);
        }
    }

    public Map<String, Object> createOrOpenInternalConversation(int accountID, int targetID) {
        if (accountID == targetID) {
            throw new IllegalArgumentException("Không thể tự tạo hội thoại với chính mình.");
        }
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!isInternalChatMember(connection, accountID) || !isInternalChatMember(connection, targetID)) {
                    throw new IllegalArgumentException("Tài khoản không có quyền chat nội bộ.");
                }
                Integer existingID = findExistingInternalConversation(connection, accountID, targetID);
                if (existingID != null) {
                    connection.commit();
                    return findConversation(existingID, accountID);
                }
                int conversationID = insertConversation(connection, "Internal", null, null, null, "Active");
                insertParticipant(connection, conversationID, accountID, "Member");
                insertParticipant(connection, conversationID, targetID, "Member");
                connection.commit();
                return findConversation(conversationID, accountID);
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tạo được chat nội bộ", ex);
        }
    }

    public List<Map<String, Object>> findThreads(Account account, String mode) {
        if (account == null) {
            return new ArrayList<>();
        }
        if ("support".equalsIgnoreCase(mode)) {
            return findSupportThreads(account);
        }
        return findInternalThreads(account.getAccountID());
    }

    public List<Map<String, Object>> findInternalContacts(int accountID) {
        String sql = "SELECT a.AccountID, a.FullName, a.Email, a.Phone, a.AvatarUrl, r.RoleName, "
                + "COALESCE(st.IsOnline, 0) AS IsOnline, st.LastSeenAt "
                + "FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "LEFT JOIN ChatAgentStatus st ON st.AccountID = a.AccountID "
                + "WHERE a.IsDeleted = 0 AND a.IsActive = 1 AND a.IsLocked = 0 "
                + "AND r.RoleName IN (N'Admin', N'Staff', N'Marketer') AND a.AccountID <> ? "
                + "ORDER BY CASE r.RoleName WHEN N'Admin' THEN 1 WHEN N'Staff' THEN 2 ELSE 3 END, a.FullName";
        return query(sql, ps -> ps.setInt(1, accountID));
    }

    public Map<String, Object> findConversation(int conversationID, int viewerID) {
        String sql = "SELECT c.ConversationID, c.ConversationType, c.Title, c.CustomerID, c.AssignedStaffID, c.Status, "
                + "c.LastMessageAt, c.AssignedAt, c.ClosedAt, c.CloseNote, c.CreatedAt, "
                + "cust.FullName AS CustomerName, cust.Email AS CustomerEmail, cust.Phone AS CustomerPhone, cust.AvatarUrl AS CustomerAvatarUrl, "
                + "staff.FullName AS StaffName, staff.Email AS StaffEmail, staff.AvatarUrl AS StaffAvatarUrl, "
                + "COALESCE(staffStatus.IsOnline, 0) AS StaffIsOnline, staffStatus.LastSeenAt AS StaffLastSeenAt, "
                + "otherUser.AccountID AS OtherAccountID, otherUser.FullName AS OtherName, otherUser.Email AS OtherEmail, "
                + "otherUser.AvatarUrl AS OtherAvatarUrl, otherRole.RoleName AS OtherRoleName, "
                + "COALESCE(otherStatus.IsOnline, 0) AS OtherIsOnline, otherStatus.LastSeenAt AS OtherLastSeenAt, "
                + "COALESCE(unread.UnreadCount, 0) AS UnreadCount, lastMsg.SenderID AS LastSenderID, lastMsg.MessageBody AS LastMessage, "
                + "COALESCE(lastMsg.MessageType, N'Text') AS LastMessageType, lastMsg.CreatedAt AS LastMessageCreatedAt "
                + "FROM ChatConversations c "
                + "LEFT JOIN Accounts cust ON cust.AccountID = c.CustomerID "
                + "LEFT JOIN Accounts staff ON staff.AccountID = c.AssignedStaffID "
                + "LEFT JOIN ChatAgentStatus staffStatus ON staffStatus.AccountID = staff.AccountID "
                + "OUTER APPLY (SELECT TOP 1 p2.AccountID FROM ChatParticipants p2 "
                + "WHERE p2.ConversationID = c.ConversationID AND p2.AccountID <> ? ORDER BY p2.JoinedAt) otherP "
                + "LEFT JOIN Accounts otherUser ON otherUser.AccountID = otherP.AccountID "
                + "LEFT JOIN Roles otherRole ON otherRole.RoleID = otherUser.RoleID "
                + "LEFT JOIN ChatAgentStatus otherStatus ON otherStatus.AccountID = otherUser.AccountID "
                + "OUTER APPLY (SELECT TOP 1 m.SenderID, m.MessageBody, m.MessageType, m.CreatedAt FROM ChatMessages m "
                + "WHERE m.ConversationID = c.ConversationID AND m.DeletedAt IS NULL ORDER BY m.MessageID DESC) lastMsg "
                + "OUTER APPLY (SELECT COUNT(*) AS UnreadCount FROM ChatMessageReceipts r "
                + "INNER JOIN ChatMessages m ON m.MessageID = r.MessageID "
                + "WHERE m.ConversationID = c.ConversationID AND r.AccountID = ? AND r.DeliveryStatus <> N'Read') unread "
                + "WHERE c.ConversationID = ? AND EXISTS (SELECT 1 FROM ChatParticipants p WHERE p.ConversationID = c.ConversationID AND p.AccountID = ?)";
        List<Map<String, Object>> rows = query(sql, ps -> {
            ps.setInt(1, viewerID);
            ps.setInt(2, viewerID);
            ps.setInt(3, conversationID);
            ps.setInt(4, viewerID);
        });
        return rows.isEmpty() ? new LinkedHashMap<>() : rows.get(0);
    }

    public List<Map<String, Object>> findMessages(int conversationID, int viewerID) {
        if (!canAccessConversation(conversationID, viewerID)) {
            return new ArrayList<>();
        }
        String sql = "SELECT m.MessageID, m.ConversationID, m.SenderID, a.FullName AS SenderName, a.AvatarUrl AS SenderAvatarUrl, "
                + "m.MessageBody, COALESCE(m.MessageType, N'Text') AS MessageType, m.CreatedAt, "
                + "CASE WHEN EXISTS (SELECT 1 FROM ChatMessageReceipts rr WHERE rr.MessageID = m.MessageID AND rr.DeliveryStatus = N'Read') THEN N'Read' "
                + "WHEN EXISTS (SELECT 1 FROM ChatMessageReceipts rr WHERE rr.MessageID = m.MessageID AND rr.DeliveryStatus = N'Delivered') THEN N'Delivered' "
                + "ELSE N'Sent' END AS MessageStatus "
                + "FROM ChatMessages m INNER JOIN Accounts a ON a.AccountID = m.SenderID "
                + "WHERE m.ConversationID = ? AND m.DeletedAt IS NULL ORDER BY m.MessageID ASC";
        List<Map<String, Object>> messages = query(sql, ps -> ps.setInt(1, conversationID));
        attachProductPayloads(messages);
        return messages;
    }

    public Map<String, Object> sendMessage(int conversationID, int senderID, String body) {
        String message = body == null ? "" : body.trim();
        if (message.isEmpty()) {
            throw new IllegalArgumentException("Tin nhắn không được để trống.");
        }
        if (message.length() > 1000) {
            message = message.substring(0, 1000);
        }
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!canAccessConversation(connection, conversationID, senderID)) {
                    throw new IllegalArgumentException("Bạn không có quyền gửi tin nhắn trong hội thoại này.");
                }
                String status = findConversationStatus(connection, conversationID);
                if ("Closed".equalsIgnoreCase(status)) {
                    throw new IllegalArgumentException("Cuộc trò chuyện đã được đóng.");
                }
                if ("Waiting".equalsIgnoreCase(status)
                        && isCustomer(connection, senderID)
                        && countCustomerTextMessages(connection, conversationID, senderID) >= WAITING_TEXT_MESSAGE_LIMIT) {
                    throw new IllegalArgumentException("Bạn đã gửi tối đa 5 tin nhắn trong lúc chờ Staff. Vui lòng chờ nhân viên phản hồi.");
                }
                boolean staffSender = isStaff(connection, senderID);
                int messageID;
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO ChatMessages (ConversationID, SenderID, MessageBody, MessageType) OUTPUT INSERTED.MessageID VALUES (?, ?, ?, N'Text')")) {
                    statement.setInt(1, conversationID);
                    statement.setInt(2, senderID);
                    statement.setString(3, message);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("Cannot get created message id");
                        }
                        messageID = resultSet.getInt(1);
                    }
                }
                insertReceipts(connection, conversationID, messageID, senderID);
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE ChatConversations SET LastMessageAt = SYSDATETIME(), "
                        + "Status = CASE WHEN Status = N'Assigned' AND ? = 1 THEN N'Active' ELSE Status END, UpdatedAt = SYSDATETIME() "
                        + "WHERE ConversationID = ?")) {
                    statement.setBoolean(1, staffSender);
                    statement.setInt(2, conversationID);
                    statement.executeUpdate();
                }
                connection.commit();
                return findMessage(messageID);
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không gửi được tin nhắn", ex);
        }
    }

    public Map<String, Object> sendProductMessage(int conversationID, int senderID, List<Integer> productIDs) {
        List<Integer> cleanProductIDs = sanitizeProductIDs(productIDs);
        if (cleanProductIDs.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất 1 sản phẩm.");
        }
        if (cleanProductIDs.size() > 4) {
            throw new IllegalArgumentException("Chỉ được gửi tối đa 4 sản phẩm cùng lúc.");
        }

        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!canAccessConversation(connection, conversationID, senderID)) {
                    throw new IllegalArgumentException("Bạn không có quyền gửi tin nhắn trong hội thoại này.");
                }
                String status = findConversationStatus(connection, conversationID);
                if ("Closed".equalsIgnoreCase(status)) {
                    throw new IllegalArgumentException("Cuộc trò chuyện đã được đóng.");
                }
                if ("Waiting".equalsIgnoreCase(status)
                        && isCustomer(connection, senderID)
                        && countMessages(connection, conversationID) > 0) {
                    throw new IllegalArgumentException("Bạn đang ở hàng chờ. Vui lòng chờ Staff nhận hỗ trợ trước khi gửi thêm sản phẩm.");
                }
                boolean staffSender = isStaff(connection, senderID);

                List<Map<String, Object>> products = findChatProducts(connection, cleanProductIDs);
                if (products.isEmpty()) {
                    throw new IllegalArgumentException("Không tìm thấy sản phẩm phù hợp để gửi.");
                }
                String body = products.size() == 1
                        ? "Đã gửi sản phẩm: " + stringValue(products.get(0).get("ProductName"))
                        : "Đã gửi " + products.size() + " sản phẩm";

                int messageID;
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO ChatMessages (ConversationID, SenderID, MessageBody, MessageType) "
                        + "OUTPUT INSERTED.MessageID VALUES (?, ?, ?, N'Product')")) {
                    statement.setInt(1, conversationID);
                    statement.setInt(2, senderID);
                    statement.setString(3, body);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("Cannot get created product message id");
                        }
                        messageID = resultSet.getInt(1);
                    }
                }

                insertProductSnapshots(connection, messageID, products);
                insertReceipts(connection, conversationID, messageID, senderID);
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE ChatConversations SET LastMessageAt = SYSDATETIME(), "
                        + "Status = CASE WHEN Status = N'Assigned' AND ? = 1 THEN N'Active' ELSE Status END, UpdatedAt = SYSDATETIME() "
                        + "WHERE ConversationID = ?")) {
                    statement.setBoolean(1, staffSender);
                    statement.setInt(2, conversationID);
                    statement.executeUpdate();
                }
                connection.commit();
                return findMessage(messageID);
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không gửi được sản phẩm vào chat", ex);
        }
    }

    public void markDelivered(int conversationID, int accountID) {
        update("UPDATE r SET DeliveryStatus = N'Delivered', DeliveredAt = COALESCE(DeliveredAt, SYSDATETIME()) "
                + "FROM ChatMessageReceipts r INNER JOIN ChatMessages m ON m.MessageID = r.MessageID "
                + "WHERE m.ConversationID = ? AND r.AccountID = ? AND r.DeliveryStatus = N'Sent'",
                ps -> {
                    ps.setInt(1, conversationID);
                    ps.setInt(2, accountID);
                });
    }

    public void markRead(int conversationID, int accountID) {
        update("UPDATE r SET DeliveryStatus = N'Read', DeliveredAt = COALESCE(DeliveredAt, SYSDATETIME()), ReadAt = COALESCE(ReadAt, SYSDATETIME()) "
                + "FROM ChatMessageReceipts r INNER JOIN ChatMessages m ON m.MessageID = r.MessageID "
                + "WHERE m.ConversationID = ? AND r.AccountID = ? AND r.DeliveryStatus <> N'Read'",
                ps -> {
                    ps.setInt(1, conversationID);
                    ps.setInt(2, accountID);
                });
        update("UPDATE ChatParticipants SET LastReadMessageID = (SELECT MAX(MessageID) FROM ChatMessages WHERE ConversationID = ?), "
                + "LastReadAt = SYSDATETIME() WHERE ConversationID = ? AND AccountID = ?",
                ps -> {
                    ps.setInt(1, conversationID);
                    ps.setInt(2, conversationID);
                    ps.setInt(3, accountID);
                });
    }

    public boolean closeSupportConversation(int conversationID, int staffID, String note) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE ChatConversations SET Status = N'Closed', ClosedAt = SYSDATETIME(), ClosedBy = ?, "
                     + "CloseNote = ?, UpdatedAt = SYSDATETIME() "
                     + "WHERE ConversationID = ? AND ConversationType = N'Support' AND AssignedStaffID = ? "
                     + "AND Status IN (N'Assigned', N'Active')")) {
            statement.setInt(1, staffID);
            statement.setString(2, note == null || note.trim().isEmpty() ? "Nhân viên đã đóng cuộc hỗ trợ." : note.trim());
            statement.setInt(3, conversationID);
            statement.setInt(4, staffID);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new RuntimeException("Không đóng được cuộc hỗ trợ", ex);
        }
    }

    public List<Map<String, Object>> closeIdleSupportConversations(int idleMinutes) {
        int timeoutMinutes = Math.max(1, idleMinutes);
        List<int[]> closedRows = new ArrayList<>();
        String sql = "UPDATE ChatConversations "
                + "SET Status = N'Closed', ClosedAt = SYSDATETIME(), ClosedBy = AssignedStaffID, "
                + "CloseNote = N'Tự đóng sau " + timeoutMinutes + " phút không hoạt động.', UpdatedAt = SYSDATETIME() "
                + "OUTPUT INSERTED.ConversationID, INSERTED.CustomerID, INSERTED.AssignedStaffID "
                + "WHERE ConversationType = N'Support' "
                + "AND Status = N'Active' "
                + "AND COALESCE(LastMessageAt, AssignedAt, CreatedAt) <= DATEADD(MINUTE, ?, SYSDATETIME())";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, -timeoutMinutes);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    closedRows.add(new int[]{
                        resultSet.getInt("ConversationID"),
                        resultSet.getInt("CustomerID"),
                        resultSet.getInt("AssignedStaffID")
                    });
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tự đóng được cuộc hỗ trợ quá hạn", ex);
        }

        List<Map<String, Object>> closedConversations = new ArrayList<>();
        for (int[] row : closedRows) {
            int viewerID = row[2] > 0 ? row[2] : row[1];
            Map<String, Object> conversation = findConversation(row[0], viewerID);
            if (conversation.isEmpty()) {
                conversation.put("ConversationID", row[0]);
                conversation.put("CustomerID", row[1]);
                conversation.put("AssignedStaffID", row[2]);
                conversation.put("Status", "Closed");
                conversation.put("CloseNote", "Tự đóng sau " + timeoutMinutes + " phút không hoạt động.");
            }
            closedConversations.add(conversation);
        }
        return closedConversations;
    }

    public boolean takeWaitingSupportConversation(int conversationID, int staffID) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!isStaff(connection, staffID) || staffHasActiveSupport(connection, staffID)) {
                    connection.commit();
                    return false;
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE ChatConversations SET AssignedStaffID = ?, Status = N'Assigned', AssignedAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() "
                        + "WHERE ConversationID = ? AND ConversationType = N'Support' AND Status = N'Waiting'")) {
                    statement.setInt(1, staffID);
                    statement.setInt(2, conversationID);
                    if (statement.executeUpdate() == 0) {
                        connection.commit();
                        return false;
                    }
                }
                insertParticipant(connection, conversationID, staffID, "Staff");
                insertMissingReceiptsForParticipant(connection, conversationID, staffID);
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không nhận được cuộc hỗ trợ", ex);
        }
    }

    public void setStaffOnline(int accountID, boolean online) {
        update("IF EXISTS (SELECT 1 FROM ChatAgentStatus WHERE AccountID = ?) "
                + "BEGIN UPDATE ChatAgentStatus SET IsOnline = ?, LastSeenAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() WHERE AccountID = ? END "
                + "ELSE BEGIN INSERT INTO ChatAgentStatus (AccountID, IsOnline, IsAcceptingSupport, LastSeenAt) VALUES (?, ?, 1, SYSDATETIME()) END",
                ps -> {
                    ps.setInt(1, accountID);
                    ps.setBoolean(2, online);
                    ps.setInt(3, accountID);
                    ps.setInt(4, accountID);
                    ps.setBoolean(5, online);
                });
    }

    public List<Integer> findParticipantIDs(int conversationID) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT AccountID FROM ChatParticipants WHERE ConversationID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, conversationID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    ids.add(resultSet.getInt("AccountID"));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được người tham gia chat", ex);
        }
        return ids;
    }

    public int countUnreadMessages(int accountID) {
        String sql = "SELECT COUNT(*) AS Total FROM ChatMessageReceipts WHERE AccountID = ? AND DeliveryStatus <> N'Read'";
        return count(sql, ps -> ps.setInt(1, accountID));
    }

    public int countUnreadInternalMessages(int accountID) {
        String sql = "SELECT COUNT(*) AS Total "
                + "FROM ChatMessageReceipts r "
                + "INNER JOIN ChatMessages m ON m.MessageID = r.MessageID "
                + "INNER JOIN ChatConversations c ON c.ConversationID = m.ConversationID "
                + "WHERE r.AccountID = ? AND r.DeliveryStatus <> N'Read' AND c.ConversationType = N'Internal'";
        return count(sql, ps -> ps.setInt(1, accountID));
    }

    public List<Map<String, Object>> findHeaderChatItems(int accountID) {
        String sql = "SELECT TOP 5 c.ConversationID, c.ConversationType, c.Status, "
                + "COALESCE(cust.FullName, otherUser.FullName, N'Cuộc trò chuyện') AS DisplayName, "
                + "COALESCE(cust.AvatarUrl, otherUser.AvatarUrl) AS AvatarUrl, lastMsg.SenderID AS LastSenderID, lastMsg.MessageBody AS LastMessage, "
                + "COALESCE(lastMsg.MessageType, N'Text') AS LastMessageType, "
                + "lastMsg.CreatedAt AS LastMessageCreatedAt, COALESCE(unread.UnreadCount, 0) AS UnreadCount "
                + "FROM ChatParticipants me INNER JOIN ChatConversations c ON c.ConversationID = me.ConversationID "
                + "LEFT JOIN Accounts cust ON cust.AccountID = c.CustomerID "
                + "OUTER APPLY (SELECT TOP 1 p2.AccountID FROM ChatParticipants p2 WHERE p2.ConversationID = c.ConversationID AND p2.AccountID <> ? ORDER BY p2.JoinedAt) otherP "
                + "LEFT JOIN Accounts otherUser ON otherUser.AccountID = otherP.AccountID "
                + "OUTER APPLY (SELECT TOP 1 m.SenderID, m.MessageBody, m.MessageType, m.CreatedAt FROM ChatMessages m WHERE m.ConversationID = c.ConversationID ORDER BY m.MessageID DESC) lastMsg "
                + "OUTER APPLY (SELECT COUNT(*) AS UnreadCount FROM ChatMessageReceipts r INNER JOIN ChatMessages m ON m.MessageID = r.MessageID "
                + "WHERE m.ConversationID = c.ConversationID AND r.AccountID = ? AND r.DeliveryStatus <> N'Read') unread "
                + "WHERE me.AccountID = ? AND c.ConversationType = N'Internal' "
                + "ORDER BY CASE WHEN COALESCE(unread.UnreadCount, 0) > 0 THEN 0 ELSE 1 END, "
                + "COALESCE(lastMsg.CreatedAt, c.UpdatedAt, c.CreatedAt) DESC";
        return query(sql, ps -> {
            ps.setInt(1, accountID);
            ps.setInt(2, accountID);
            ps.setInt(3, accountID);
        });
    }

    public Map<String, Object> findOpenSupportConversation(int customerID) {
        String sql = "SELECT TOP 1 ConversationID FROM ChatConversations "
                + "WHERE ConversationType = N'Support' AND CustomerID = ? AND Status IN (N'Waiting', N'Assigned', N'Active') "
                + "ORDER BY CreatedAt DESC";
        Integer conversationID = scalarInt(sql, ps -> ps.setInt(1, customerID));
        return conversationID == null ? new LinkedHashMap<>() : findConversation(conversationID, customerID);
    }

    private List<Map<String, Object>> findSupportThreads(Account account) {
        String sql = "SELECT c.ConversationID, c.ConversationType, c.Title, c.CustomerID, c.AssignedStaffID, c.Status, "
                + "c.LastMessageAt, c.AssignedAt, c.ClosedAt, c.CreatedAt, "
                + "cust.FullName AS CustomerName, cust.Email AS CustomerEmail, cust.Phone AS CustomerPhone, cust.AvatarUrl AS CustomerAvatarUrl, "
                + "staff.FullName AS StaffName, lastMsg.SenderID AS LastSenderID, lastMsg.MessageBody AS LastMessage, "
                + "COALESCE(lastMsg.MessageType, N'Text') AS LastMessageType, lastMsg.CreatedAt AS LastMessageCreatedAt, "
                + "COALESCE(staffStatus.IsOnline, 0) AS StaffIsOnline, staffStatus.LastSeenAt AS StaffLastSeenAt, "
                + "COALESCE(unread.UnreadCount, 0) AS UnreadCount "
                + "FROM ChatConversations c INNER JOIN Accounts cust ON cust.AccountID = c.CustomerID "
                + "LEFT JOIN Accounts staff ON staff.AccountID = c.AssignedStaffID "
                + "LEFT JOIN ChatAgentStatus staffStatus ON staffStatus.AccountID = staff.AccountID "
                + "OUTER APPLY (SELECT TOP 1 m.SenderID, m.MessageBody, m.MessageType, m.CreatedAt FROM ChatMessages m WHERE m.ConversationID = c.ConversationID ORDER BY m.MessageID DESC) lastMsg "
                + "OUTER APPLY (SELECT COUNT(*) AS UnreadCount FROM ChatMessageReceipts r INNER JOIN ChatMessages m ON m.MessageID = r.MessageID "
                + "WHERE m.ConversationID = c.ConversationID AND r.AccountID = ? AND r.DeliveryStatus <> N'Read') unread "
                + "WHERE c.ConversationType = N'Support' AND c.Status IN (N'Waiting', N'Assigned', N'Active') "
                + "AND (c.AssignedStaffID = ? OR c.Status = N'Waiting') "
                + "ORDER BY CASE WHEN c.AssignedStaffID = ? AND c.Status IN (N'Assigned', N'Active') THEN 0 "
                + "WHEN c.Status = N'Waiting' THEN 1 ELSE 2 END, COALESCE(c.LastMessageAt, c.CreatedAt) DESC";
        return query(sql, ps -> {
            ps.setInt(1, account.getAccountID());
            ps.setInt(2, account.getAccountID());
            ps.setInt(3, account.getAccountID());
        });
    }

    private List<Map<String, Object>> findInternalThreads(int accountID) {
        String sql = "SELECT c.ConversationID, c.ConversationType, c.Status, c.LastMessageAt, c.CreatedAt, "
                + "otherUser.AccountID AS OtherAccountID, otherUser.FullName AS OtherName, otherUser.Email AS OtherEmail, "
                + "otherUser.AvatarUrl AS OtherAvatarUrl, otherRole.RoleName AS OtherRoleName, "
                + "COALESCE(otherStatus.IsOnline, 0) AS OtherIsOnline, otherStatus.LastSeenAt AS OtherLastSeenAt, "
                + "lastMsg.SenderID AS LastSenderID, lastMsg.MessageBody AS LastMessage, COALESCE(lastMsg.MessageType, N'Text') AS LastMessageType, "
                + "lastMsg.CreatedAt AS LastMessageCreatedAt, COALESCE(unread.UnreadCount, 0) AS UnreadCount "
                + "FROM ChatParticipants me INNER JOIN ChatConversations c ON c.ConversationID = me.ConversationID "
                + "OUTER APPLY (SELECT TOP 1 p2.AccountID FROM ChatParticipants p2 WHERE p2.ConversationID = c.ConversationID AND p2.AccountID <> ? ORDER BY p2.JoinedAt) otherP "
                + "LEFT JOIN Accounts otherUser ON otherUser.AccountID = otherP.AccountID "
                + "LEFT JOIN Roles otherRole ON otherRole.RoleID = otherUser.RoleID "
                + "LEFT JOIN ChatAgentStatus otherStatus ON otherStatus.AccountID = otherUser.AccountID "
                + "OUTER APPLY (SELECT TOP 1 m.SenderID, m.MessageBody, m.MessageType, m.CreatedAt FROM ChatMessages m WHERE m.ConversationID = c.ConversationID ORDER BY m.MessageID DESC) lastMsg "
                + "OUTER APPLY (SELECT COUNT(*) AS UnreadCount FROM ChatMessageReceipts r INNER JOIN ChatMessages m ON m.MessageID = r.MessageID "
                + "WHERE m.ConversationID = c.ConversationID AND r.AccountID = ? AND r.DeliveryStatus <> N'Read') unread "
                + "WHERE me.AccountID = ? AND c.ConversationType = N'Internal' "
                + "ORDER BY COALESCE(c.LastMessageAt, c.CreatedAt) DESC";
        return query(sql, ps -> {
            ps.setInt(1, accountID);
            ps.setInt(2, accountID);
            ps.setInt(3, accountID);
        });
    }

    private Integer findAvailableStaff(Connection connection) throws SQLException {
        String sql = "SELECT TOP 1 a.AccountID "
                + "FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "INNER JOIN ChatAgentStatus s ON s.AccountID = a.AccountID "
                + "WHERE r.RoleName = N'Staff' AND a.IsDeleted = 0 AND a.IsActive = 1 AND a.IsLocked = 0 "
                + "AND s.IsOnline = 1 AND s.IsAcceptingSupport = 1 "
                + "AND NOT EXISTS (SELECT 1 FROM ChatConversations c WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE c.ConversationType = N'Support' AND c.AssignedStaffID = a.AccountID AND c.Status IN (N'Assigned', N'Active')) "
                + "ORDER BY s.LastSeenAt DESC, a.AccountID";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getInt("AccountID") : null;
        }
    }

    private Integer findOldestWaitingSupport(Connection connection) throws SQLException {
        String sql = "SELECT TOP 1 ConversationID FROM ChatConversations WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE ConversationType = N'Support' AND Status = N'Waiting' ORDER BY CreatedAt ASC";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getInt("ConversationID") : null;
        }
    }

    private boolean staffHasActiveSupport(Connection connection, int staffID) throws SQLException {
        String sql = "SELECT 1 FROM ChatConversations WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE ConversationType = N'Support' AND AssignedStaffID = ? AND Status IN (N'Assigned', N'Active')";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, staffID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private int insertConversation(Connection connection, String type, String title, Integer customerID,
            Integer staffID, String status) throws SQLException {
        String sql = "INSERT INTO ChatConversations (ConversationType, Title, CustomerID, AssignedStaffID, Status, AssignedAt) "
                + "OUTPUT INSERTED.ConversationID VALUES (?, ?, ?, ?, ?, CASE WHEN ? IS NULL THEN NULL ELSE SYSDATETIME() END)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, type);
            statement.setString(2, title);
            setNullableInt(statement, 3, customerID);
            setNullableInt(statement, 4, staffID);
            statement.setString(5, status);
            setNullableInt(statement, 6, staffID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }
        throw new SQLException("Cannot get conversation id");
    }

    private void insertParticipant(Connection connection, int conversationID, int accountID, String role)
            throws SQLException {
        String sql = "IF NOT EXISTS (SELECT 1 FROM ChatParticipants WHERE ConversationID = ? AND AccountID = ?) "
                + "INSERT INTO ChatParticipants (ConversationID, AccountID, ParticipantRole) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, conversationID);
            statement.setInt(2, accountID);
            statement.setInt(3, conversationID);
            statement.setInt(4, accountID);
            statement.setString(5, role);
            statement.executeUpdate();
        }
    }

    private void insertReceipts(Connection connection, int conversationID, int messageID, int senderID)
            throws SQLException {
        String sql = "INSERT INTO ChatMessageReceipts (MessageID, AccountID, DeliveryStatus) "
                + "SELECT ?, AccountID, N'Sent' FROM ChatParticipants WHERE ConversationID = ? AND AccountID <> ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, messageID);
            statement.setInt(2, conversationID);
            statement.setInt(3, senderID);
            statement.executeUpdate();
        }
    }

    private void insertMissingReceiptsForParticipant(Connection connection, int conversationID, int accountID)
            throws SQLException {
        String sql = "INSERT INTO ChatMessageReceipts (MessageID, AccountID, DeliveryStatus) "
                + "SELECT m.MessageID, ?, N'Sent' FROM ChatMessages m "
                + "WHERE m.ConversationID = ? AND m.SenderID <> ? "
                + "AND NOT EXISTS (SELECT 1 FROM ChatMessageReceipts r WHERE r.MessageID = m.MessageID AND r.AccountID = ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setInt(2, conversationID);
            statement.setInt(3, accountID);
            statement.setInt(4, accountID);
            statement.executeUpdate();
        }
    }

    private Map<String, Object> findMessage(int messageID) {
        String sql = "SELECT m.MessageID, m.ConversationID, m.SenderID, a.FullName AS SenderName, a.AvatarUrl AS SenderAvatarUrl, "
                + "m.MessageBody, COALESCE(m.MessageType, N'Text') AS MessageType, m.CreatedAt, N'Sent' AS MessageStatus "
                + "FROM ChatMessages m INNER JOIN Accounts a ON a.AccountID = m.SenderID WHERE m.MessageID = ?";
        List<Map<String, Object>> rows = query(sql, ps -> ps.setInt(1, messageID));
        attachProductPayloads(rows);
        return rows.isEmpty() ? new LinkedHashMap<>() : rows.get(0);
    }

    private List<Integer> sanitizeProductIDs(List<Integer> productIDs) {
        List<Integer> cleanIDs = new ArrayList<>();
        if (productIDs == null) {
            return cleanIDs;
        }
        for (Integer productID : productIDs) {
            if (productID == null || productID <= 0 || cleanIDs.contains(productID)) {
                continue;
            }
            cleanIDs.add(productID);
            if (cleanIDs.size() >= 4) {
                break;
            }
        }
        return cleanIDs;
    }

    private List<Map<String, Object>> findChatProducts(Connection connection, List<Integer> productIDs)
            throws SQLException {
        String placeholders = placeholders(productIDs.size());
        String sql = "SELECT p.ProductID, p.ProductName, c.CategoryName, "
                + "COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, "
                + "defaultVariant.VariantID, defaultVariant.Price AS Price, "
                + "defaultVariant.OldPrice AS OldPrice, "
                + "CONCAT('/product-detail?id=', p.ProductID, '&variantID=', defaultVariant.VariantID) AS DetailUrl "
                + "FROM Products p "
                + "INNER JOIN Categories c ON c.CategoryID = p.CategoryID "
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi "
                + "    WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder, pi.ImageID) img "
                + PromotionPricingSql.cheapestVariantApply("p", "defaultVariant")
                + "WHERE p.IsDeleted = 0 AND p.IsActive = 1 AND defaultVariant.VariantID IS NOT NULL "
                + "AND p.ProductID IN (" + placeholders + ")";
        Map<Integer, Map<String, Object>> byID = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < productIDs.size(); i++) {
                statement.setInt(i + 1, productIDs.get(i));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Map<String, Object> product = mapRow(resultSet);
                    byID.put(resultSet.getInt("ProductID"), product);
                }
            }
        }
        List<Map<String, Object>> orderedProducts = new ArrayList<>();
        for (Integer productID : productIDs) {
            Map<String, Object> product = byID.get(productID);
            if (product != null) {
                orderedProducts.add(product);
            }
        }
        return orderedProducts;
    }

    private void insertProductSnapshots(Connection connection, int messageID, List<Map<String, Object>> products)
            throws SQLException {
        String sql = "INSERT INTO ChatMessageProducts "
                + "(MessageID, ProductID, VariantID, ProductName, ImageUrl, Price, OldPrice, DetailUrl, DisplayOrder) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < products.size(); i++) {
                Map<String, Object> product = products.get(i);
                statement.setInt(1, messageID);
                statement.setInt(2, intValue(product.get("ProductID")));
                statement.setInt(3, intValue(product.get("VariantID")));
                statement.setString(4, stringValue(product.get("ProductName")));
                statement.setString(5, stringValue(product.get("ImageUrl")));
                statement.setBigDecimal(6, decimalValue(product.get("Price")));
                statement.setBigDecimal(7, decimalValue(product.get("OldPrice")));
                statement.setString(8, stringValue(product.get("DetailUrl")));
                statement.setInt(9, i + 1);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void attachProductPayloads(List<Map<String, Object>> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }
        List<Integer> productMessageIDs = new ArrayList<>();
        for (Map<String, Object> message : messages) {
            if ("Product".equalsIgnoreCase(stringValue(message.get("MessageType")))) {
                productMessageIDs.add(intValue(message.get("MessageID")));
            }
        }
        if (productMessageIDs.isEmpty()) {
            return;
        }
        String sql = "SELECT MessageID, ProductID, VariantID, ProductName, ImageUrl, Price, OldPrice, DetailUrl, DisplayOrder "
                + "FROM ChatMessageProducts WHERE MessageID IN (" + placeholders(productMessageIDs.size()) + ") "
                + "ORDER BY MessageID, DisplayOrder";
        Map<Integer, List<Map<String, Object>>> productsByMessage = new HashMap<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < productMessageIDs.size(); i++) {
                statement.setInt(i + 1, productMessageIDs.get(i));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int messageID = resultSet.getInt("MessageID");
                    productsByMessage.computeIfAbsent(messageID, ignored -> new ArrayList<>()).add(mapRow(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được sản phẩm trong tin nhắn", ex);
        }
        for (Map<String, Object> message : messages) {
            int messageID = intValue(message.get("MessageID"));
            List<Map<String, Object>> products = productsByMessage.get(messageID);
            if (products != null) {
                message.put("Products", products);
            }
        }
    }

    private String placeholders(int count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append("?");
        }
        return builder.toString();
    }

    private int intValue(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value == null ? "0" : value.toString());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private BigDecimal decimalValue(Object value) {
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        try {
            return new BigDecimal(value == null ? "0" : value.toString());
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }

    private boolean canAccessConversation(int conversationID, int accountID) {
        try (Connection connection = new DBContext().getConnection()) {
            return canAccessConversation(connection, conversationID, accountID);
        } catch (SQLException ex) {
            throw new RuntimeException("Không kiểm tra được quyền chat", ex);
        }
    }

    private boolean canAccessConversation(Connection connection, int conversationID, int accountID)
            throws SQLException {
        String sql = "SELECT 1 FROM ChatParticipants WHERE ConversationID = ? AND AccountID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, conversationID);
            statement.setInt(2, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private String findConversationStatus(Connection connection, int conversationID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT Status FROM ChatConversations WHERE ConversationID = ?")) {
            statement.setInt(1, conversationID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getString("Status") : "";
            }
        }
    }

    private int countCustomerTextMessages(Connection connection, int conversationID, int senderID) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ChatMessages "
                + "WHERE ConversationID = ? AND SenderID = ? AND COALESCE(MessageType, N'Text') = N'Text' AND DeletedAt IS NULL";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, conversationID);
            statement.setInt(2, senderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        }
    }

    private int countMessages(Connection connection, int conversationID) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ChatMessages WHERE ConversationID = ? AND DeletedAt IS NULL";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, conversationID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        }
    }

    private boolean isStaff(Connection connection, int accountID) throws SQLException {
        return hasRole(connection, accountID, "Staff");
    }

    private boolean isCustomer(Connection connection, int accountID) throws SQLException {
        return hasRole(connection, accountID, "Customer");
    }

    private boolean isInternalChatMember(Connection connection, int accountID) throws SQLException {
        String sql = "SELECT 1 FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "WHERE a.AccountID = ? AND a.IsDeleted = 0 AND a.IsActive = 1 AND a.IsLocked = 0 "
                + "AND r.RoleName IN (N'Admin', N'Staff', N'Marketer')";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private boolean hasRole(Connection connection, int accountID, String roleName) throws SQLException {
        String sql = "SELECT 1 FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "WHERE a.AccountID = ? AND a.IsDeleted = 0 AND a.IsActive = 1 AND a.IsLocked = 0 AND r.RoleName = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setString(2, roleName);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private Integer findExistingInternalConversation(Connection connection, int accountID, int targetID)
            throws SQLException {
        String sql = "SELECT TOP 1 c.ConversationID FROM ChatConversations c "
                + "INNER JOIN ChatParticipants p1 ON p1.ConversationID = c.ConversationID AND p1.AccountID = ? "
                + "INNER JOIN ChatParticipants p2 ON p2.ConversationID = c.ConversationID AND p2.AccountID = ? "
                + "WHERE c.ConversationType = N'Internal' ORDER BY c.ConversationID DESC";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setInt(2, targetID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("ConversationID") : null;
            }
        }
    }

    private List<Map<String, Object>> query(String sql, StatementBinder binder) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(statement);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(mapRow(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không truy vấn được dữ liệu chat", ex);
        }
        return rows;
    }

    private void update(String sql, StatementBinder binder) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được dữ liệu chat", ex);
        }
    }

    private int count(String sql, StatementBinder binder) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("Total") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không đếm được dữ liệu chat", ex);
        }
    }

    private Integer scalarInt(String sql, StatementBinder binder) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : null;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không truy vấn được dữ liệu chat", ex);
        }
    }

    private Map<String, Object> mapRow(ResultSet resultSet) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        for (int i = 1; i <= resultSet.getMetaData().getColumnCount(); i++) {
            row.put(resultSet.getMetaData().getColumnLabel(i), resultSet.getObject(i));
        }
        return row;
    }

    private void setNullableInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null) {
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
