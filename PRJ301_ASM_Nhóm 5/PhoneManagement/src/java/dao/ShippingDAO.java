package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.json.JSONObject;
import utils.GoshipService;

public class ShippingDAO {

    public void updateManualProgress(int orderID, String statusCode, String statusText, String message) {
        String updateSql = "UPDATE Shipping SET GoshipStatusCode = ?, GoshipStatusText = ?, LastSyncedAt = SYSDATETIME(), "
                + "UpdatedAt = SYSDATETIME() WHERE OrderID = ?";
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
                statement.setString(1, statusCode);
                statement.setString(2, statusText);
                statement.setInt(3, orderID);
                statement.executeUpdate();
                insertTracking(connection, orderID, statusCode, statusText, message, null, null);
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được tiến trình giao hàng", ex);
        }
    }

    public GoshipService.ShipmentDraft loadShipmentDraft(int orderID) {
        String sql = "SELECT o.OrderID, o.OrderCode, o.ReceiverName, o.ReceiverPhone, "
                + "o.ShippingProvinceName, o.ShippingDistrictName, o.ShippingWardName, o.ShippingAddressLine, "
                + "o.PaymentMethod, o.TotalAmount "
                + "FROM Orders o WHERE o.OrderID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                GoshipService.ShipmentDraft draft = new GoshipService.ShipmentDraft();
                draft.orderID = resultSet.getInt("OrderID");
                draft.orderCode = resultSet.getString("OrderCode");
                draft.receiverName = resultSet.getString("ReceiverName");
                draft.receiverPhone = resultSet.getString("ReceiverPhone");
                draft.provinceName = resultSet.getString("ShippingProvinceName");
                draft.districtName = resultSet.getString("ShippingDistrictName");
                draft.wardName = resultSet.getString("ShippingWardName");
                draft.addressLine = resultSet.getString("ShippingAddressLine");
                draft.orderAmount = resultSet.getBigDecimal("TotalAmount");
                draft.codAmount = "COD".equalsIgnoreCase(resultSet.getString("PaymentMethod"))
                        ? draft.orderAmount
                        : BigDecimal.ZERO;
                return draft;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được thông tin giao hàng tạm", ex);
        }
    }

    public void updateShippingRate(int orderID, GoshipService.GoshipRate rate) {
        String sql = "UPDATE Shipping SET Provider = ?, CarrierName = ?, CarrierShortName = ?, ServiceName = ?, "
                + "ShippingFee = ?, GoshipStatusText = ?, UpdatedAt = SYSDATETIME() WHERE OrderID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, rate.isFallback() ? "INTERNAL" : "GOSHIP");
            statement.setString(2, rate.getCarrierName());
            statement.setString(3, rate.getCarrierShortName());
            statement.setString(4, rate.getServiceName());
            statement.setBigDecimal(5, rate.getTotalFee());
            statement.setString(6, rate.isFallback() ? "Waiting for processing" : "Goship rate selected");
            statement.setInt(7, orderID);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được phí giao hàng", ex);
        }
    }

    public void attachShipmentResult(int orderID, GoshipService.ShipmentResult result) {
        String sql = "UPDATE Shipping SET Provider = N'GOSHIP', GoshipShipmentID = ?, GoshipOrderCode = ?, "
                + "CarrierName = COALESCE(NULLIF(?, ''), CarrierName), CarrierShortName = COALESCE(NULLIF(?, ''), CarrierShortName), "
                + "GoshipStatusCode = ?, GoshipStatusText = ?, ShippingFee = CASE WHEN ? > 0 THEN ? ELSE ShippingFee END, "
                + "LastSyncedAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() WHERE OrderID = ?";
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, result.shipmentID);
                statement.setString(2, firstNotEmpty(result.orderCode, result.trackingNumber));
                statement.setString(3, result.carrierName);
                statement.setString(4, result.carrierShortName);
                statement.setString(5, result.statusCode);
                statement.setString(6, result.statusText);
                BigDecimal fee = result.fee == null ? BigDecimal.ZERO : result.fee;
                statement.setBigDecimal(7, fee);
                statement.setBigDecimal(8, fee);
                statement.setInt(9, orderID);
                statement.executeUpdate();
                insertTracking(connection, orderID, result.statusCode, result.statusText,
                        result.success ? "Đã tạo vận đơn Goship" : result.errorMessage, null, result.rawResponse);
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không gắn được vận đơn Goship", ex);
        }
    }

    public boolean updateFromWebhook(String rawPayload) {
        JSONObject payload = new JSONObject(rawPayload);
        JSONObject data = payload.optJSONObject("data");
        if (data == null) {
            data = payload;
        }
        String shipmentID = data.optString("id", data.optString("shipment_id"));
        String orderCode = data.optString("order_code", data.optString("tracking_number"));
        String statusCode = data.optString("shipment_status", data.optString("status"));
        String statusText = data.optString("shipment_status_txt", data.optString("status_text", "Goship updated"));
        String location = data.optString("location", "");

        String selectSql = "SELECT ShippingID, OrderID FROM Shipping WHERE GoshipShipmentID = ? OR GoshipOrderCode = ?";
        String updateShippingSql = "UPDATE Shipping SET GoshipStatusCode = ?, GoshipStatusText = ?, LastSyncedAt = SYSDATETIME(), "
                + "DeliveredAt = CASE WHEN ? = N'Delivered' THEN SYSDATETIME() ELSE DeliveredAt END, UpdatedAt = SYSDATETIME() "
                + "WHERE ShippingID = ?";
        String updateOrderSql = "UPDATE Orders SET OrderStatus = ?, UpdatedAt = SYSDATETIME(), "
                + "CompletedAt = CASE WHEN ? = N'Completed' THEN SYSDATETIME() ELSE CompletedAt END "
                + "WHERE OrderID = ?";

        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement select = connection.prepareStatement(selectSql)) {
                select.setString(1, shipmentID);
                select.setString(2, orderCode);
                try (ResultSet resultSet = select.executeQuery()) {
                    if (!resultSet.next()) {
                        connection.rollback();
                        return false;
                    }
                    int shippingID = resultSet.getInt("ShippingID");
                    int orderID = resultSet.getInt("OrderID");
                    String mappedOrderStatus = mapOrderStatus(statusCode, statusText);

                    try (PreparedStatement updateShipping = connection.prepareStatement(updateShippingSql);
                         PreparedStatement updateOrder = connection.prepareStatement(updateOrderSql)) {
                        updateShipping.setString(1, statusCode);
                        updateShipping.setString(2, statusText);
                        updateShipping.setString(3, mappedOrderStatus);
                        updateShipping.setInt(4, shippingID);
                        updateShipping.executeUpdate();

                        updateOrder.setString(1, mappedOrderStatus);
                        updateOrder.setString(2, mappedOrderStatus);
                        updateOrder.setInt(3, orderID);
                        updateOrder.executeUpdate();
                    }
                    insertTrackingByShippingID(connection, shippingID, statusCode, statusText, "Goship đã cập nhật trạng thái", location, rawPayload);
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
            throw new RuntimeException("Không xử lý được webhook Goship", ex);
        }
    }

    private void insertTracking(Connection connection, int orderID, String statusCode, String statusText,
            String message, String location, String rawPayload) throws SQLException {
        String sql = "INSERT INTO ShippingTracking (ShippingID, StatusCode, StatusText, Message, Location, RawPayload) "
                + "SELECT ShippingID, ?, ?, ?, ?, ? FROM Shipping WHERE OrderID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, statusCode);
            statement.setString(2, statusText == null || statusText.isEmpty() ? "Đã cập nhật vận chuyển" : statusText);
            statement.setString(3, message);
            statement.setString(4, location);
            statement.setString(5, rawPayload);
            statement.setInt(6, orderID);
            statement.executeUpdate();
        }
    }

    private void insertTrackingByShippingID(Connection connection, int shippingID, String statusCode, String statusText,
            String message, String location, String rawPayload) throws SQLException {
        String sql = "INSERT INTO ShippingTracking (ShippingID, StatusCode, StatusText, Message, Location, RawPayload) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, shippingID);
            statement.setString(2, statusCode);
            statement.setString(3, statusText == null || statusText.isEmpty() ? "Đã cập nhật vận chuyển" : statusText);
            statement.setString(4, message);
            statement.setString(5, location);
            statement.setString(6, rawPayload);
            statement.executeUpdate();
        }
    }

    private String mapOrderStatus(String statusCode, String statusText) {
        String normalized = ((statusCode == null ? "" : statusCode) + " " + (statusText == null ? "" : statusText)).toLowerCase();
        if (normalized.contains("cancel") || normalized.contains("huy") || normalized.contains("hủy")) {
            return "Cancelled";
        }
        if (normalized.contains("success") || normalized.contains("delivered") || normalized.contains("hoan thanh")
                || normalized.contains("thanh cong") || normalized.contains("giao thanh cong")
                || normalized.contains("hoàn thành") || normalized.contains("thành công")) {
            return "Delivered";
        }
        return "Shipping";
    }

    private String firstNotEmpty(String first, String second) {
        return first != null && !first.trim().isEmpty() ? first : second;
    }
}
