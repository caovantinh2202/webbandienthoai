package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OtpDAO {

    public void createOtp(Integer accountID, String email, String purpose, String otpCode, int validMinutes) {
        String closeOldSql = "UPDATE OtpTokens SET UsedAt = SYSDATETIME() "
                + "WHERE Email = ? AND Purpose = ? AND UsedAt IS NULL";
        String insertSql = "INSERT INTO OtpTokens (AccountID, Email, OtpCode, Purpose, ExpiresAt) "
                + "VALUES (?, ?, ?, ?, DATEADD(MINUTE, ?, SYSDATETIME()))";
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement closeOld = connection.prepareStatement(closeOldSql);
                 PreparedStatement insert = connection.prepareStatement(insertSql)) {
                closeOld.setString(1, email);
                closeOld.setString(2, purpose);
                closeOld.executeUpdate();

                if (accountID == null) {
                    insert.setNull(1, java.sql.Types.INTEGER);
                } else {
                    insert.setInt(1, accountID);
                }
                insert.setString(2, email);
                insert.setString(3, otpCode);
                insert.setString(4, purpose);
                insert.setInt(5, validMinutes);
                insert.executeUpdate();
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tạo được mã OTP", ex);
        }
    }

    public boolean verifyOtp(String email, String purpose, String otpCode) {
        String selectSql = "SELECT TOP 1 OtpTokenID FROM OtpTokens "
                + "WHERE Email = ? AND Purpose = ? AND OtpCode = ? "
                + "AND UsedAt IS NULL AND ExpiresAt >= SYSDATETIME() "
                + "ORDER BY CreatedAt DESC";
        String updateSql = "UPDATE OtpTokens SET UsedAt = SYSDATETIME() WHERE OtpTokenID = ?";
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement select = connection.prepareStatement(selectSql)) {
                select.setString(1, email);
                select.setString(2, purpose);
                select.setString(3, otpCode);
                try (ResultSet resultSet = select.executeQuery()) {
                    if (!resultSet.next()) {
                        connection.rollback();
                        return false;
                    }
                    int otpTokenID = resultSet.getInt("OtpTokenID");
                    try (PreparedStatement update = connection.prepareStatement(updateSql)) {
                        update.setInt(1, otpTokenID);
                        update.executeUpdate();
                    }
                    connection.commit();
                    return true;
                }
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không xác thực được mã OTP", ex);
        }
    }
}
