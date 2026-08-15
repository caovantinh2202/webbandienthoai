package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.AdminPage;
import model.CartItem;
import model.OrderItem;
import model.OrderSummary;
import model.OrderStatusHistory;
import utils.GoshipService;

public class OrderDAO {

    private static final BigDecimal DEFAULT_SHIPPING_FEE = new BigDecimal("30000");
    private static final int ADMIN_PAGE_SIZE = 5;
    private static final String PROMOTIONAL_EFFECTIVE_PRICE =
            PromotionPricingSql.effectivePrice("v", "promo");
    private static final String ACTIVE_PROMOTION_APPLY =
            PromotionPricingSql.activePromotionApply("p", "v", "promo");

    public int createCodOrder(int accountID, String receiverName, String receiverPhone,
            String provinceName, String districtName, String wardName, String addressLine,
            String customerNote) {
        return createOrder(accountID, receiverName, receiverPhone, provinceName, districtName, wardName,
                addressLine, customerNote, "COD");
    }

    public int createOrder(int accountID, String receiverName, String receiverPhone,
            String provinceName, String districtName, String wardName, String addressLine,
            String customerNote, String paymentMethod) {
        return createOrder(accountID, receiverName, receiverPhone, provinceName, districtName, wardName,
                addressLine, customerNote, paymentMethod, null);
    }

    public int createOrder(int accountID, String receiverName, String receiverPhone,
            String provinceName, String districtName, String wardName, String addressLine,
            String customerNote, String paymentMethod, GoshipService.GoshipRate shippingRate) {
        return createOrder(accountID, receiverName, receiverPhone, provinceName, districtName, wardName,
                addressLine, customerNote, paymentMethod, shippingRate, null, BigDecimal.ZERO);
    }

    public int createOrder(int accountID, String receiverName, String receiverPhone,
            String provinceName, String districtName, String wardName, String addressLine,
            String customerNote, String paymentMethod, GoshipService.GoshipRate shippingRate,
            Integer voucherID, BigDecimal discountAmount) {
        return createOrder(accountID, receiverName, receiverPhone, provinceName, districtName, wardName,
                addressLine, customerNote, paymentMethod, shippingRate, voucherID, discountAmount, null);
    }

    public int createOrder(int accountID, String receiverName, String receiverPhone,
            String provinceName, String districtName, String wardName, String addressLine,
            String customerNote, String paymentMethod, GoshipService.GoshipRate shippingRate,
            Integer voucherID, BigDecimal discountAmount, List<Integer> selectedCartItemIDs) {
        return createOrder(accountID, receiverName, receiverPhone, null, provinceName, districtName, wardName,
                addressLine, customerNote, paymentMethod, shippingRate, voucherID, discountAmount, selectedCartItemIDs);
    }

    public int createOrder(int accountID, String receiverName, String receiverPhone, String receiverEmail,
            String provinceName, String districtName, String wardName, String addressLine,
            String customerNote, String paymentMethod, GoshipService.GoshipRate shippingRate,
            Integer voucherID, BigDecimal discountAmount, List<Integer> selectedCartItemIDs) {
        return createOrder(accountID, receiverName, receiverPhone, receiverEmail, provinceName, districtName, wardName,
                addressLine, customerNote, paymentMethod, shippingRate, voucherID, discountAmount,
                null, BigDecimal.ZERO, selectedCartItemIDs);
    }

    public int createOrder(int accountID, String receiverName, String receiverPhone, String receiverEmail,
            String provinceName, String districtName, String wardName, String addressLine,
            String customerNote, String paymentMethod, GoshipService.GoshipRate shippingRate,
            Integer productVoucherID, BigDecimal productDiscountAmount, Integer shippingVoucherID,
            BigDecimal shippingDiscountAmount, List<Integer> selectedCartItemIDs) {
        String safePaymentMethod = "VNPAY".equalsIgnoreCase(paymentMethod) ? "VNPAY" : "COD";
        String paymentStatus = "VNPAY".equals(safePaymentMethod) ? "Pending" : "Unpaid";
        String initialOrderStatus = "VNPAY".equals(safePaymentMethod) ? "PendingPayment" : "Pending";
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                List<CartItem> cartItems = loadCartItems(connection, accountID, selectedCartItemIDs);
                if (cartItems.isEmpty()) {
                    throw new IllegalStateException("Giỏ hàng đang trống.");
                }

                BigDecimal subtotal = calculateSubtotal(cartItems);
                BigDecimal shippingFee = shippingRate == null ? DEFAULT_SHIPPING_FEE : shippingRate.getTotalFee();
                BigDecimal productDiscount = normalizeProductDiscount(productDiscountAmount, subtotal);
                BigDecimal shippingDiscount = normalizeShippingDiscount(shippingDiscountAmount, shippingFee);
                BigDecimal discount = productDiscount.add(shippingDiscount);
                Integer safeProductVoucherID = productDiscount.signum() > 0 ? productVoucherID : null;
                Integer safeShippingVoucherID = shippingDiscount.signum() > 0 ? shippingVoucherID : null;
                Integer orderVoucherID = safeProductVoucherID != null ? safeProductVoucherID : safeShippingVoucherID;
                BigDecimal total = subtotal.subtract(productDiscount).add(shippingFee).subtract(shippingDiscount);
                String orderCode = generateOrderCode(accountID);

                int orderID = insertOrder(connection, accountID, orderCode, receiverName, receiverPhone, receiverEmail,
                        provinceName, districtName, wardName, addressLine, orderVoucherID, subtotal, discount, shippingFee, total,
                        customerNote, safePaymentMethod, initialOrderStatus, paymentStatus);

                for (CartItem item : cartItems) {
                    reserveStock(connection, item.getVariantID(), item.getQuantity());
                    int orderDetailID = insertOrderDetail(connection, orderID, item);
                    insertInventoryTransaction(connection, item.getVariantID(), orderDetailID, "RESERVE",
                            -item.getQuantity());
                }
                if (safeProductVoucherID != null) {
                    insertVoucherUsage(connection, safeProductVoucherID, orderID, accountID, productDiscount);
                }
                if (safeShippingVoucherID != null && !safeShippingVoucherID.equals(safeProductVoucherID)) {
                    insertVoucherUsage(connection, safeShippingVoucherID, orderID, accountID, shippingDiscount);
                }

                insertPayment(connection, orderID, total, safePaymentMethod, paymentStatus);
                insertShipping(connection, orderID, shippingFee, shippingRate);
                insertOrderStatusHistory(connection, orderID, null, initialOrderStatus,
                        "PendingPayment".equals(initialOrderStatus)
                                ? "Khách hàng đã tạo đơn và đang chờ thanh toán VNPay"
                                : "Khách hàng đã đặt đơn " + paymentMethodDisplay(safePaymentMethod),
                        accountID);
                if ("Pending".equals(initialOrderStatus)) {
                    assignStaffAutomatically(connection, orderID);
                }
                new CartDAO().clearCartItems(connection, accountID, selectedCartItemIDs);

                connection.commit();
                return orderID;
            } catch (RuntimeException | SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tạo được đơn hàng", ex);
        }
    }

    public void attachVnpayPayment(int orderID, String txnRef, String paymentUrl) {
        String sql = "UPDATE Payments SET VnpTxnRef = ?, PaymentUrl = ?, UpdatedAt = SYSDATETIME() "
                + "WHERE OrderID = ? AND PaymentMethod = N'VNPAY'";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, txnRef);
            statement.setString(2, paymentUrl);
            statement.setInt(3, orderID);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không lưu được liên kết thanh toán VNPay", ex);
        }
    }

    public int findOrderIDByVnpTxnRef(String txnRef) {
        String sql = "SELECT OrderID FROM Payments WHERE VnpTxnRef = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, txnRef);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("OrderID") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được đơn hàng VNPay", ex);
        }
    }

    public BigDecimal findPaymentAmountByVnpTxnRef(String txnRef) {
        String sql = "SELECT Amount FROM Payments WHERE VnpTxnRef = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, txnRef);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getBigDecimal("Amount") : null;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được số tiền VNPay", ex);
        }
    }

    public String findPaymentStatusByVnpTxnRef(String txnRef) {
        String sql = "SELECT PaymentStatus FROM Payments WHERE VnpTxnRef = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, txnRef);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getString("PaymentStatus") : null;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tìm được trạng thái thanh toán VNPay", ex);
        }
    }

    public void updateVnpayResult(int orderID, String paymentStatus, String transactionNo, String transactionCode,
            String rawResponse) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                String[] currentState = lockOrderPaymentState(connection, orderID);
                if (currentState == null) {
                    connection.rollback();
                    return;
                }
                String oldStatus = currentState[0];
                String oldPaymentStatus = currentState[1];
                if ("Paid".equalsIgnoreCase(oldPaymentStatus) && !"Paid".equalsIgnoreCase(paymentStatus)) {
                    connection.commit();
                    return;
                }

                boolean paid = "Paid".equalsIgnoreCase(paymentStatus);
                if (paid && "Cancelled".equals(oldStatus)) {
                    connection.commit();
                    return;
                }
                boolean paymentActivatedOrder = paid && "PendingPayment".equals(oldStatus);
                String nextOrderStatus = paymentActivatedOrder ? "Pending" : oldStatus;
                String orderSql = "UPDATE Orders SET PaymentStatus = ?, OrderStatus = ?, UpdatedAt = SYSDATETIME() WHERE OrderID = ?";
                try (PreparedStatement statement = connection.prepareStatement(orderSql)) {
                    statement.setString(1, paymentStatus);
                    statement.setString(2, nextOrderStatus);
                    statement.setInt(3, orderID);
                    statement.executeUpdate();
                }

                String paymentSql = "UPDATE Payments SET PaymentStatus = ?, TransactionCode = ?, VnpTransactionNo = ?, "
                        + "RawResponse = ?, PaidAt = CASE WHEN ? = N'Paid' THEN COALESCE(PaidAt, SYSDATETIME()) ELSE PaidAt END, "
                        + "UpdatedAt = SYSDATETIME() WHERE OrderID = ? AND PaymentMethod = N'VNPAY'";
                try (PreparedStatement statement = connection.prepareStatement(paymentSql)) {
                    statement.setString(1, paymentStatus);
                    statement.setString(2, transactionCode);
                    statement.setString(3, transactionNo);
                    statement.setString(4, rawResponse);
                    statement.setString(5, paymentStatus);
                    statement.setInt(6, orderID);
                    statement.executeUpdate();
                }

                if (paymentActivatedOrder) {
                    insertOrderStatusHistory(connection, orderID, oldStatus, "Pending",
                            "Thanh toán VNPay thành công, đơn hàng chuyển sang chờ xác nhận", null);
                    assignStaffAutomatically(connection, orderID);
                } else if ("Failed".equalsIgnoreCase(paymentStatus)
                        && "PendingPayment".equals(oldStatus)) {
                    cancelOrder(connection, orderID);
                    insertOrderStatusHistory(connection, orderID, oldStatus, "Cancelled",
                            "Thanh toán VNPay thất bại hoặc đã bị hủy", null);
                }
                connection.commit();
            } catch (RuntimeException | SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được kết quả VNPay", ex);
        }
    }

    private String paymentMethodDisplay(String paymentMethod) {
        if ("VNPAY".equalsIgnoreCase(paymentMethod)) {
            return "VNPay";
        }
        if ("COD".equalsIgnoreCase(paymentMethod)) {
            return "COD";
        }
        return paymentMethod;
    }

    private String[] lockOrderPaymentState(Connection connection, int orderID) throws SQLException {
        String sql = "SELECT OrderStatus, PaymentStatus FROM Orders WITH (UPDLOCK, HOLDLOCK) WHERE OrderID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new String[]{
                    resultSet.getString("OrderStatus"),
                    resultSet.getString("PaymentStatus")
                };
            }
        }
    }

    public List<OrderSummary> findCustomerOrders(int accountID) {
        String sql = baseOrderSql() + " WHERE o.AccountID = ? ORDER BY o.CreatedAt DESC";
        List<OrderSummary> orders = queryOrders(sql, statement -> statement.setInt(1, accountID));
        for (OrderSummary order : orders) {
            order.getItems().addAll(findOrderItems(order.getOrderID()));
        }
        return orders;
    }

    public List<OrderSummary> findAdminOrders(String roleName) {
        return findAdminOrders(roleName, 0);
    }

    public List<OrderSummary> findAdminOrders(String roleName, int accountID) {
        List<Object> params = new ArrayList<>();
        String where = " WHERE 1 = 1 " + adminOrderScopeWhere(roleName, accountID, params);
        String sql = baseOrderSql() + where + " ORDER BY o.CreatedAt DESC";
        return queryOrders(sql, statement -> bind(statement, params));
    }

    public AdminPage<OrderSummary> findAdminOrdersPage(String roleName, String keyword, String orderStatus,
            String paymentStatus, String sort, String direction, int requestedPage) {
        return findAdminOrdersPage(roleName, 0, keyword, orderStatus, paymentStatus, sort, direction, requestedPage);
    }

    public AdminPage<OrderSummary> findAdminOrdersPage(String roleName, int accountID, String keyword, String orderStatus,
            String paymentStatus, String sort, String direction, int requestedPage) {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("created", "o.CreatedAt");
        sorts.put("code", "o.OrderCode");
        sorts.put("customer", "a.FullName");
        sorts.put("status", "o.OrderStatus");
        sorts.put("payment", "o.PaymentStatus");
        sorts.put("paymentmethod", "o.PaymentMethod");
        sorts.put("total", "o.TotalAmount");
        String sortKey = sort == null || !sorts.containsKey(sort.toLowerCase()) ? "created" : sort.toLowerCase();
        String safeDirection = "asc".equalsIgnoreCase(direction) ? "ASC" : "DESC";
        String displayDirection = "ASC".equals(safeDirection) ? "asc" : "desc";
        int page = Math.max(1, requestedPage);
        int offset = (page - 1) * ADMIN_PAGE_SIZE;

        String where = " WHERE 1 = 1 ";
        List<Object> params = new ArrayList<>();
        where += adminOrderScopeWhere(roleName, accountID, params);
        if (keyword != null && !keyword.trim().isEmpty()) {
            where += "AND (o.OrderCode LIKE ? OR a.FullName LIKE ? OR o.ReceiverName LIKE ? OR o.ReceiverPhone LIKE ?) ";
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (orderStatus != null && !orderStatus.trim().isEmpty()) {
            where += "AND o.OrderStatus = ? ";
            params.add(orderStatus.trim());
        }
        if (paymentStatus != null && !paymentStatus.trim().isEmpty()) {
            where += "AND o.PaymentStatus = ? ";
            params.add(paymentStatus.trim());
        }

        String countSql = "SELECT COUNT(*) AS Total FROM Orders o "
                + "INNER JOIN Accounts a ON a.AccountID = o.AccountID "
                + "LEFT JOIN Shipping s ON s.OrderID = o.OrderID " + where;
        int total = count(countSql, params);

        List<Object> pageParams = new ArrayList<>(params);
        pageParams.add(offset);
        pageParams.add(ADMIN_PAGE_SIZE);
        String sql = baseOrderSql() + where
                + " ORDER BY " + sorts.get(sortKey) + " " + safeDirection + ", o.OrderID DESC "
                + "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        List<OrderSummary> orders = queryOrders(sql, statement -> bind(statement, pageParams));
        return new AdminPage<>(orders, page, ADMIN_PAGE_SIZE, total, keyword, sortKey, displayDirection, "");
    }

    public List<Map<String, Object>> findAdminOrderSummaryCards(String roleName) {
        return findAdminOrderSummaryCards(roleName, 0);
    }

    public List<Map<String, Object>> findAdminOrderSummaryCards(String roleName, int accountID) {
        String where = " WHERE 1 = 1 ";
        List<Object> params = new ArrayList<>();
        where += adminOrderScopeWhere(roleName, accountID, params);
        String sql = "SELECT COUNT(*) AS TotalOrders, "
                + "SUM(CASE WHEN o.OrderStatus = N'Pending' THEN 1 ELSE 0 END) AS PendingOrders, "
                + "SUM(CASE WHEN o.OrderStatus = N'Completed' THEN 1 ELSE 0 END) AS CompletedOrders, "
                + "SUM(CASE WHEN o.OrderStatus = N'Cancelled' THEN 1 ELSE 0 END) AS CancelledOrders "
                + "FROM Orders o LEFT JOIN Shipping s ON s.OrderID = o.OrderID " + where;
        Map<String, Object> counts = querySingle(sql, params);
        List<Map<String, Object>> cards = new ArrayList<>();
        cards.add(summaryCard(counts.get("TotalOrders"), "Tổng đơn hàng", "bg-info", "bi-cart-fill", "/admin/orders", "Xem tất cả"));
        cards.add(summaryCard(counts.get("PendingOrders"), "Chờ xử lý", "bg-warning", "bi-clock-fill", "/admin/orders?orderStatus=Pending", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("CompletedOrders"), "Đơn thành công", "bg-success", "bi-check-circle-fill", "/admin/orders?orderStatus=Completed", "Xem chi tiết"));
        cards.add(summaryCard(counts.get("CancelledOrders"), "Đã hủy", "bg-danger", "bi-x-circle-fill", "/admin/orders?orderStatus=Cancelled", "Xem chi tiết"));
        return cards;
    }

    private String adminOrderScopeWhere(String roleName, int accountID, List<Object> params) {
        if ("Staff".equalsIgnoreCase(roleName)) {
            params.add(accountID);
            return "AND o.AssignedStaffID = ? ";
        }
        if ("Shipper".equalsIgnoreCase(roleName)) {
            params.add(accountID);
            return "AND o.OrderStatus IN (N'Shipping', N'Delivered', N'Completed') AND s.ShipperID = ? ";
        }
        return "";
    }

    public OrderSummary findOrderDetail(int orderID) {
        String sql = baseOrderSql() + " WHERE o.OrderID = ?";
        List<OrderSummary> orders = queryOrders(sql, statement -> statement.setInt(1, orderID));
        if (orders.isEmpty()) {
            return null;
        }
        OrderSummary order = orders.get(0);
        order.getItems().addAll(findOrderItems(orderID));
        return order;
    }

    public List<OrderStatusHistory> findOrderStatusHistory(int orderID) {
        String sql = "SELECT * FROM OrderStatusHistory WHERE OrderID = ? ORDER BY 1 DESC";
        List<OrderStatusHistory> history = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                ResultSetMetaData meta = resultSet.getMetaData();
                while (resultSet.next()) {
                    OrderStatusHistory item = new OrderStatusHistory();
                    item.setOldStatus(readString(resultSet, meta, "OldStatus"));
                    item.setNewStatus(readString(resultSet, meta, "NewStatus"));
                    item.setNote(readString(resultSet, meta, "Note"));
                    item.setChangedAt(readDateTime(resultSet, meta, "ChangedAt", "CreatedAt", "UpdatedAt"));
                    history.add(item);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được lịch sử trạng thái đơn hàng", ex);
        }
        return history;
    }

    public List<Map<String, Object>> findAssignmentCandidates(String roleName) {
        String role = "Shipper".equalsIgnoreCase(roleName) ? "Shipper" : "Staff";
        String sql;
        if ("Shipper".equals(role)) {
            sql = "SELECT a.AccountID, a.FullName, ep.EmployeeID, ep.EmployeeCode, COUNT(o.OrderID) AS ActiveOrderCount "
                    + "FROM Accounts a "
                    + "INNER JOIN Roles r ON r.RoleID = a.RoleID "
                    + "LEFT JOIN EmployeeProfiles ep ON ep.AccountID = a.AccountID "
                    + "LEFT JOIN Shipping s ON s.ShipperID = a.AccountID "
                    + "LEFT JOIN Orders o ON o.OrderID = s.OrderID AND o.OrderStatus = N'Shipping' "
                    + "WHERE r.RoleName = N'Shipper' AND a.IsDeleted = 0 AND a.IsActive = 1 AND a.IsLocked = 0 "
                    + "GROUP BY a.AccountID, a.FullName, ep.EmployeeID, ep.EmployeeCode "
                    + "ORDER BY COUNT(o.OrderID), CASE WHEN ep.EmployeeID IS NULL THEN 1 ELSE 0 END, ep.EmployeeID, a.AccountID";
        } else {
            sql = "SELECT a.AccountID, a.FullName, ep.EmployeeID, ep.EmployeeCode, COUNT(o.OrderID) AS ActiveOrderCount "
                    + "FROM Accounts a "
                    + "INNER JOIN Roles r ON r.RoleID = a.RoleID "
                    + "LEFT JOIN EmployeeProfiles ep ON ep.AccountID = a.AccountID "
                    + "LEFT JOIN Orders o ON o.AssignedStaffID = a.AccountID AND o.OrderStatus IN (N'Pending', N'Confirmed', N'Processing') "
                    + "WHERE r.RoleName = N'Staff' AND a.IsDeleted = 0 AND a.IsActive = 1 AND a.IsLocked = 0 "
                    + "GROUP BY a.AccountID, a.FullName, ep.EmployeeID, ep.EmployeeCode "
                    + "ORDER BY COUNT(o.OrderID), CASE WHEN ep.EmployeeID IS NULL THEN 1 ELSE 0 END, ep.EmployeeID, a.AccountID";
        }
        return queryMaps(sql, new ArrayList<>());
    }

    public boolean reassignStaff(int orderID, int newStaffID, int changedBy, String reason) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                AssignmentSnapshot snapshot = findStaffAssignmentSnapshot(connection, orderID);
                String newStaffName = findEligibleAssigneeName(connection, newStaffID, "Staff");
                if (snapshot == null || newStaffName == null || !isStaffReassignable(snapshot.status)
                        || sameAssignee(snapshot.assigneeID, newStaffID)) {
                    connection.rollback();
                    return false;
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE Orders SET AssignedStaffID = ?, StaffAssignedAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() WHERE OrderID = ?")) {
                    statement.setInt(1, newStaffID);
                    statement.setInt(2, orderID);
                    statement.executeUpdate();
                }
                insertAssignmentHistory(connection, orderID, "Staff", snapshot.assigneeID, newStaffID, reason, changedBy);
                insertOrderStatusHistory(connection, orderID, snapshot.status, snapshot.status,
                        assignmentNote("Admin chuyển nhân viên xử lý", snapshot.assigneeName, newStaffName, reason), changedBy);
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không chuyển được nhân viên xử lý đơn hàng", ex);
        }
    }

    public boolean reassignShipper(int orderID, int newShipperID, int changedBy, String reason) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                AssignmentSnapshot snapshot = findShipperAssignmentSnapshot(connection, orderID);
                String newShipperName = findEligibleAssigneeName(connection, newShipperID, "Shipper");
                if (snapshot == null || newShipperName == null || !"Shipping".equals(snapshot.status)
                        || isLockedShippingProgress(snapshot.shippingStatusCode, snapshot.shippingStatusText, snapshot.deliveredAt != null)
                        || sameAssignee(snapshot.assigneeID, newShipperID)) {
                    connection.rollback();
                    return false;
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE Shipping SET ShipperID = ?, ShipperAssignedAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() WHERE OrderID = ?")) {
                    statement.setInt(1, newShipperID);
                    statement.setInt(2, orderID);
                    statement.executeUpdate();
                }
                insertAssignmentHistory(connection, orderID, "Shipper", snapshot.assigneeID, newShipperID, reason, changedBy);
                insertOrderStatusHistory(connection, orderID, snapshot.status, snapshot.status,
                        assignmentNote("Admin chuyển shipper giao hàng", snapshot.assigneeName, newShipperName, reason), changedBy);
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không chuyển được shipper giao hàng", ex);
        }
    }

    public void updateStatus(int orderID, String newStatus, int changedBy, String note) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                String oldStatus = findOrderStatus(connection, orderID);
                if (oldStatus == null || oldStatus.equals(newStatus)) {
                    connection.rollback();
                    return;
                }

                if ("Completed".equals(newStatus)) {
                    completeOrder(connection, orderID);
                } else if ("Cancelled".equals(newStatus)) {
                    cancelOrder(connection, orderID);
                } else {
                    updateOrderStatusOnly(connection, orderID, newStatus);
                }

                if ("Delivered".equals(newStatus)) {
                    markDelivered(connection, orderID);
                }

                insertOrderStatusHistory(connection, orderID, oldStatus, newStatus, note, changedBy);
                connection.commit();
            } catch (RuntimeException | SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được trạng thái đơn hàng", ex);
        }
    }

    public void updateAdminOrderStatusOnly(int orderID, String newStatus, int changedBy, String note) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                String oldStatus = findOrderStatus(connection, orderID);
                if (oldStatus == null || oldStatus.equals(newStatus)) {
                    connection.rollback();
                    return;
                }
                updateOrderStatusOnly(connection, orderID, newStatus);
                insertOrderStatusHistory(connection, orderID, oldStatus, newStatus, note, changedBy);
                if ("Shipping".equals(newStatus)) {
                    assignShipperAutomatically(connection, orderID);
                }
                connection.commit();
            } catch (RuntimeException | SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không cập nhật được trạng thái đơn hàng", ex);
        }
    }

    public boolean belongsToCustomer(int orderID, int accountID) {
        String sql = "SELECT 1 FROM Orders WHERE OrderID = ? AND AccountID = ?";
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            statement.setInt(2, accountID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không kiểm tra được chủ sở hữu đơn hàng", ex);
        }
    }

    private int insertOrder(Connection connection, int accountID, String orderCode, String receiverName,
            String receiverPhone, String receiverEmail, String provinceName, String districtName, String wardName, String addressLine,
            Integer voucherID, BigDecimal subtotal, BigDecimal discount, BigDecimal shippingFee, BigDecimal total, String customerNote,
            String paymentMethod, String orderStatus, String paymentStatus) throws SQLException {
        String sql = "INSERT INTO Orders (OrderCode, AccountID, VoucherID, OrderStatus, PaymentStatus, PaymentMethod, "
                + "ReceiverName, ReceiverPhone, ReceiverEmail, ShippingProvinceName, ShippingDistrictName, ShippingWardName, "
                + "ShippingAddressLine, SubtotalAmount, DiscountAmount, ShippingFee, TotalAmount, CustomerNote) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, orderCode);
            statement.setInt(2, accountID);
            if (voucherID == null) {
                statement.setNull(3, java.sql.Types.INTEGER);
            } else {
                statement.setInt(3, voucherID);
            }
            statement.setString(4, orderStatus);
            statement.setString(5, paymentStatus);
            statement.setString(6, paymentMethod);
            statement.setString(7, receiverName);
            statement.setString(8, receiverPhone);
            statement.setString(9, emptyToNull(receiverEmail));
            statement.setString(10, provinceName);
            statement.setString(11, districtName);
            statement.setString(12, wardName);
            statement.setString(13, addressLine);
            statement.setBigDecimal(14, subtotal);
            statement.setBigDecimal(15, discount);
            statement.setBigDecimal(16, shippingFee);
            statement.setBigDecimal(17, total);
            statement.setString(18, customerNote);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Cannot get generated OrderID");
    }

    private BigDecimal normalizeProductDiscount(BigDecimal discountAmount, BigDecimal subtotal) {
        if (discountAmount == null || subtotal == null || discountAmount.signum() <= 0 || subtotal.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        return discountAmount.compareTo(subtotal) > 0 ? subtotal : discountAmount;
    }

    private BigDecimal normalizeShippingDiscount(BigDecimal discountAmount, BigDecimal shippingFee) {
        if (discountAmount == null || shippingFee == null || discountAmount.signum() <= 0 || shippingFee.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        return discountAmount.compareTo(shippingFee) > 0 ? shippingFee : discountAmount;
    }

    private void insertVoucherUsage(Connection connection, int voucherID, int orderID, int accountID,
            BigDecimal discountAmount) throws SQLException {
        String usageSql = "INSERT INTO VoucherUsages (VoucherID, OrderID, AccountID, DiscountAmount) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(usageSql)) {
            statement.setInt(1, voucherID);
            statement.setInt(2, orderID);
            statement.setInt(3, accountID);
            statement.setBigDecimal(4, discountAmount);
            statement.executeUpdate();
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE Vouchers SET UsedCount = UsedCount + 1, UpdatedAt = SYSDATETIME() WHERE VoucherID = ?")) {
            statement.setInt(1, voucherID);
            statement.executeUpdate();
        }
    }

    private int insertOrderDetail(Connection connection, int orderID, CartItem item) throws SQLException {
        String sql = "INSERT INTO OrderDetails (OrderID, VariantID, ProductName, VariantName, SKU, Quantity, UnitPrice, DiscountAmount) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 0)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, orderID);
            statement.setInt(2, item.getVariantID());
            statement.setString(3, item.getProductName());
            statement.setString(4, item.getVariantName());
            statement.setString(5, item.getSku());
            statement.setInt(6, item.getQuantity());
            statement.setBigDecimal(7, item.getUnitPrice());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Cannot get generated OrderDetailID");
    }

    private void reserveStock(Connection connection, int variantID, int quantity) throws SQLException {
        String selectSql = "SELECT Stock FROM ProductVariants WITH (UPDLOCK, ROWLOCK) WHERE VariantID = ?";
        try (PreparedStatement select = connection.prepareStatement(selectSql)) {
            select.setInt(1, variantID);
            try (ResultSet resultSet = select.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Variant not found: " + variantID);
                }
                int stock = resultSet.getInt("Stock");
                if (stock < quantity) {
                    throw new IllegalStateException("Số lượng trong kho không đủ.");
                }
            }
        }

        String updateSql = "UPDATE ProductVariants SET Stock = Stock - ?, ReservedStock = ReservedStock + ?, UpdatedAt = SYSDATETIME() WHERE VariantID = ?";
        try (PreparedStatement update = connection.prepareStatement(updateSql)) {
            update.setInt(1, quantity);
            update.setInt(2, quantity);
            update.setInt(3, variantID);
            update.executeUpdate();
        }
    }

    private void insertPayment(Connection connection, int orderID, BigDecimal total, String paymentMethod, String paymentStatus) throws SQLException {
        String sql = "INSERT INTO Payments (OrderID, PaymentMethod, PaymentStatus, Amount) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            statement.setString(2, paymentMethod);
            statement.setString(3, paymentStatus);
            statement.setBigDecimal(4, total);
            statement.executeUpdate();
        }
    }

    private void insertShipping(Connection connection, int orderID, BigDecimal shippingFee, GoshipService.GoshipRate shippingRate)
            throws SQLException {
        boolean goshipRate = shippingRate != null && !shippingRate.isFallback();
        int estimatedDays = estimatedDeliveryDays(shippingRate);
        String sql = "INSERT INTO Shipping (OrderID, Provider, CarrierName, CarrierShortName, ServiceName, ShippingFee, "
                + "GoshipStatusText, EstimatedDeliveryAt) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            statement.setString(2, goshipRate ? "GOSHIP" : "INTERNAL");
            statement.setString(3, shippingRate == null ? "Internal Delivery" : shippingRate.getCarrierName());
            statement.setString(4, shippingRate == null ? "internal" : shippingRate.getCarrierShortName());
            statement.setString(5, shippingRate == null ? "Standard Delivery" : shippingRate.getServiceName());
            statement.setBigDecimal(6, shippingFee);
            statement.setString(7, goshipRate ? "Goship rate selected" : "Waiting for processing");
            statement.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now().plusDays(estimatedDays)));
            statement.executeUpdate();
        }
    }

    private int estimatedDeliveryDays(GoshipService.GoshipRate shippingRate) {
        String expected = shippingRate == null ? "" : shippingRate.getExpected();
        Matcher matcher = Pattern.compile("\\d+").matcher(expected == null ? "" : expected);
        int days = 0;
        while (matcher.find()) {
            days = Math.max(days, Integer.parseInt(matcher.group()));
        }
        if (days > 0) {
            return days;
        }
        String serviceName = shippingRate == null || shippingRate.getServiceName() == null
                ? "" : shippingRate.getServiceName().toLowerCase();
        if (serviceName.contains("nhanh") || serviceName.contains("fast")) {
            return 1;
        }
        if (serviceName.contains("tiết kiệm") || serviceName.contains("economy")) {
            return 5;
        }
        return 3;
    }

    private void insertInventoryTransaction(Connection connection, int variantID, int orderDetailID, String type, int quantityChange)
            throws SQLException {
        String sql = "INSERT INTO InventoryTransactions (VariantID, OrderDetailID, TransactionType, QuantityChange, StockAfter, ReservedStockAfter, Note) "
                + "SELECT VariantID, ?, ?, ?, Stock, ReservedStock, ? FROM ProductVariants WHERE VariantID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderDetailID);
            statement.setString(2, type);
            statement.setInt(3, quantityChange);
            statement.setString(4, inventoryTransactionNote(type));
            statement.setInt(5, variantID);
            statement.executeUpdate();
        }
    }

    private String inventoryTransactionNote(String type) {
        if ("RESERVE".equals(type)) {
            return "Giữ hàng khi khách đặt đơn";
        }
        if ("RELEASE_RESERVE".equals(type)) {
            return "Trả lại số lượng đã giữ";
        }
        if ("SALE".equals(type)) {
            return "Xuất kho khi hoàn tất đơn hàng";
        }
        if ("CANCEL_ORDER".equals(type)) {
            return "Hoàn kho do hủy đơn hàng";
        }
        return "Biến động kho từ đơn hàng";
    }

    private void insertOrderStatusHistory(Connection connection, int orderID, String oldStatus, String newStatus, String note, int changedBy)
            throws SQLException {
        insertOrderStatusHistory(connection, orderID, oldStatus, newStatus, note, Integer.valueOf(changedBy));
    }

    private void insertOrderStatusHistory(Connection connection, int orderID, String oldStatus, String newStatus, String note, Integer changedBy)
            throws SQLException {
        String sql = "INSERT INTO OrderStatusHistory (OrderID, OldStatus, NewStatus, Note, ChangedBy) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            statement.setString(2, oldStatus);
            statement.setString(3, newStatus);
            statement.setString(4, note);
            if (changedBy == null) {
                statement.setNull(5, java.sql.Types.INTEGER);
            } else {
                statement.setInt(5, changedBy);
            }
            statement.executeUpdate();
        }
    }

    private void assignStaffAutomatically(Connection connection, int orderID) throws SQLException {
        AssignmentCandidate candidate = findLeastLoadedAssignee(connection, "Staff");
        if (candidate == null) {
            insertOrderStatusHistory(connection, orderID, "Pending", "Pending",
                    "Hệ thống chưa tìm thấy nhân viên phù hợp để tự động phân công", null);
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE Orders SET AssignedStaffID = ?, StaffAssignedAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() WHERE OrderID = ?")) {
            statement.setInt(1, candidate.accountID);
            statement.setInt(2, orderID);
            statement.executeUpdate();
        }
        insertAssignmentHistory(connection, orderID, "Staff", null, candidate.accountID,
                "Tự động phân công theo số đơn đang xử lý ít nhất", null);
        insertOrderStatusHistory(connection, orderID, "Pending", "Pending",
                "Hệ thống tự động giao đơn cho nhân viên " + candidate.fullName, null);
    }

    private void assignShipperAutomatically(Connection connection, int orderID) throws SQLException {
        if (currentShipperID(connection, orderID) != null) {
            return;
        }
        AssignmentCandidate candidate = findLeastLoadedAssignee(connection, "Shipper");
        if (candidate == null) {
            insertOrderStatusHistory(connection, orderID, "Shipping", "Shipping",
                    "Hệ thống chưa tìm thấy shipper phù hợp để tự động phân công", null);
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE Shipping SET ShipperID = ?, ShipperAssignedAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() WHERE OrderID = ?")) {
            statement.setInt(1, candidate.accountID);
            statement.setInt(2, orderID);
            statement.executeUpdate();
        }
        insertAssignmentHistory(connection, orderID, "Shipper", null, candidate.accountID,
                "Tự động phân công theo số đơn đang giao ít nhất", null);
        insertOrderStatusHistory(connection, orderID, "Shipping", "Shipping",
                "Hệ thống tự động giao đơn cho shipper " + candidate.fullName, null);
    }

    private AssignmentCandidate findLeastLoadedAssignee(Connection connection, String roleName) throws SQLException {
        String sql;
        if ("Shipper".equalsIgnoreCase(roleName)) {
            sql = "SELECT TOP 1 a.AccountID, a.FullName, COUNT(o.OrderID) AS ActiveOrderCount "
                    + "FROM Accounts a WITH (UPDLOCK, HOLDLOCK) "
                    + "INNER JOIN Roles r ON r.RoleID = a.RoleID "
                    + "LEFT JOIN EmployeeProfiles ep ON ep.AccountID = a.AccountID "
                    + "LEFT JOIN Shipping s WITH (UPDLOCK, HOLDLOCK) ON s.ShipperID = a.AccountID "
                    + "LEFT JOIN Orders o WITH (UPDLOCK, HOLDLOCK) ON o.OrderID = s.OrderID AND o.OrderStatus = N'Shipping' "
                    + "WHERE r.RoleName = N'Shipper' AND a.IsDeleted = 0 AND a.IsActive = 1 AND a.IsLocked = 0 "
                    + "GROUP BY a.AccountID, a.FullName, ep.EmployeeID "
                    + "ORDER BY COUNT(o.OrderID), CASE WHEN ep.EmployeeID IS NULL THEN 1 ELSE 0 END, ep.EmployeeID, a.AccountID";
        } else {
            sql = "SELECT TOP 1 a.AccountID, a.FullName, COUNT(o.OrderID) AS ActiveOrderCount "
                    + "FROM Accounts a WITH (UPDLOCK, HOLDLOCK) "
                    + "INNER JOIN Roles r ON r.RoleID = a.RoleID "
                    + "LEFT JOIN EmployeeProfiles ep ON ep.AccountID = a.AccountID "
                    + "LEFT JOIN Orders o WITH (UPDLOCK, HOLDLOCK) ON o.AssignedStaffID = a.AccountID "
                    + "AND o.OrderStatus IN (N'Pending', N'Confirmed', N'Processing') "
                    + "WHERE r.RoleName = N'Staff' AND a.IsDeleted = 0 AND a.IsActive = 1 AND a.IsLocked = 0 "
                    + "GROUP BY a.AccountID, a.FullName, ep.EmployeeID "
                    + "ORDER BY COUNT(o.OrderID), CASE WHEN ep.EmployeeID IS NULL THEN 1 ELSE 0 END, ep.EmployeeID, a.AccountID";
        }
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return null;
            }
            AssignmentCandidate candidate = new AssignmentCandidate();
            candidate.accountID = resultSet.getInt("AccountID");
            candidate.fullName = resultSet.getString("FullName");
            candidate.activeOrderCount = resultSet.getInt("ActiveOrderCount");
            return candidate;
        }
    }

    private Integer currentShipperID(Connection connection, int orderID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT ShipperID FROM Shipping WHERE OrderID = ?")) {
            statement.setInt(1, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                int value = resultSet.getInt("ShipperID");
                return resultSet.wasNull() ? null : value;
            }
        }
    }

    private String findEligibleAssigneeName(Connection connection, int accountID, String roleName) throws SQLException {
        String sql = "SELECT a.FullName FROM Accounts a INNER JOIN Roles r ON r.RoleID = a.RoleID "
                + "WHERE a.AccountID = ? AND r.RoleName = ? AND a.IsDeleted = 0 AND a.IsActive = 1 AND a.IsLocked = 0";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            statement.setString(2, roleName);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getString("FullName") : null;
            }
        }
    }

    private AssignmentSnapshot findStaffAssignmentSnapshot(Connection connection, int orderID) throws SQLException {
        String sql = "SELECT o.OrderStatus, o.AssignedStaffID AS AssigneeID, a.FullName AS AssigneeName "
                + "FROM Orders o WITH (UPDLOCK, HOLDLOCK) "
                + "LEFT JOIN Accounts a ON a.AccountID = o.AssignedStaffID WHERE o.OrderID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                AssignmentSnapshot snapshot = new AssignmentSnapshot();
                snapshot.status = resultSet.getString("OrderStatus");
                int assigneeID = resultSet.getInt("AssigneeID");
                snapshot.assigneeID = resultSet.wasNull() ? null : assigneeID;
                snapshot.assigneeName = resultSet.getString("AssigneeName");
                return snapshot;
            }
        }
    }

    private AssignmentSnapshot findShipperAssignmentSnapshot(Connection connection, int orderID) throws SQLException {
        String sql = "SELECT o.OrderStatus, s.ShipperID AS AssigneeID, a.FullName AS AssigneeName, "
                + "s.GoshipStatusCode, s.GoshipStatusText, s.DeliveredAt "
                + "FROM Orders o WITH (UPDLOCK, HOLDLOCK) "
                + "INNER JOIN Shipping s WITH (UPDLOCK, HOLDLOCK) ON s.OrderID = o.OrderID "
                + "LEFT JOIN Accounts a ON a.AccountID = s.ShipperID WHERE o.OrderID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                AssignmentSnapshot snapshot = new AssignmentSnapshot();
                snapshot.status = resultSet.getString("OrderStatus");
                int assigneeID = resultSet.getInt("AssigneeID");
                snapshot.assigneeID = resultSet.wasNull() ? null : assigneeID;
                snapshot.assigneeName = resultSet.getString("AssigneeName");
                snapshot.shippingStatusCode = resultSet.getString("GoshipStatusCode");
                snapshot.shippingStatusText = resultSet.getString("GoshipStatusText");
                Timestamp deliveredAt = resultSet.getTimestamp("DeliveredAt");
                snapshot.deliveredAt = deliveredAt == null ? null : deliveredAt.toLocalDateTime();
                return snapshot;
            }
        }
    }

    private void insertAssignmentHistory(Connection connection, int orderID, String assignmentType,
            Integer oldAssigneeID, Integer newAssigneeID, String reason, Integer changedBy) throws SQLException {
        String sql = "INSERT INTO OrderAssignmentHistory (OrderID, AssignmentType, OldAssigneeID, NewAssigneeID, Reason, ChangedBy) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            statement.setString(2, assignmentType);
            setNullableInt(statement, 3, oldAssigneeID);
            setNullableInt(statement, 4, newAssigneeID);
            statement.setString(5, emptyToNull(reason));
            setNullableInt(statement, 6, changedBy);
            statement.executeUpdate();
        }
    }

    private boolean isStaffReassignable(String status) {
        return "Pending".equals(status) || "Confirmed".equals(status) || "Processing".equals(status);
    }

    private boolean sameAssignee(Integer currentID, int newID) {
        return currentID != null && currentID == newID;
    }

    private String assignmentNote(String prefix, String oldName, String newName, String reason) {
        StringBuilder note = new StringBuilder(prefix)
                .append(" từ ")
                .append(oldName == null || oldName.trim().isEmpty() ? "chưa phân công" : oldName)
                .append(" sang ")
                .append(newName);
        if (reason != null && !reason.trim().isEmpty()) {
            note.append(". Lý do: ").append(reason.trim());
        }
        return note.toString();
    }

    private boolean isLockedShippingProgress(String statusCode, String statusText, boolean delivered) {
        if (delivered) {
            return true;
        }
        String code = normalizeShippingProgressCode(statusCode);
        if ("OUT_FOR_DELIVERY".equals(code) || "DELIVERING".equals(code) || "SHIPPING".equals(code) || "DELIVERED".equals(code)) {
            return true;
        }
        return statusText != null && statusText.toLowerCase().contains("đang giao");
    }

    private String normalizeShippingProgressCode(String value) {
        return value == null ? "" : value.trim().toUpperCase().replace('-', '_').replace(' ', '_');
    }

    private List<CartItem> loadCartItems(Connection connection, int accountID) throws SQLException {
        return loadCartItems(connection, accountID, null);
    }

    private List<CartItem> loadCartItems(Connection connection, int accountID, List<Integer> selectedCartItemIDs) throws SQLException {
        if (selectedCartItemIDs != null && selectedCartItemIDs.isEmpty()) {
            return new ArrayList<>();
        }
        String sql = "SELECT ci.CartItemID, ci.VariantID, p.ProductID, p.ProductName, v.VariantName, v.SKU, "
                + "COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, " + PROMOTIONAL_EFFECTIVE_PRICE + " AS SellingPrice, ci.Quantity, v.Stock "
                + "FROM Carts c "
                + "INNER JOIN CartItems ci ON ci.CartID = c.CartID "
                + "INNER JOIN ProductVariants v ON v.VariantID = ci.VariantID "
                + "INNER JOIN Products p ON p.ProductID = v.ProductID "
                + ACTIVE_PROMOTION_APPLY
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi WHERE pi.ProductID = p.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder) img "
                + "WHERE c.AccountID = ? "
                + selectedCartItemFilterSql(selectedCartItemIDs)
                + "ORDER BY ci.AddedAt";
        List<CartItem> items = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountID);
            bindSelectedCartItemIDs(statement, selectedCartItemIDs, 2);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    CartItem item = new CartItem();
                    item.setCartItemID(resultSet.getInt("CartItemID"));
                    item.setVariantID(resultSet.getInt("VariantID"));
                    item.setProductID(resultSet.getInt("ProductID"));
                    item.setProductName(resultSet.getString("ProductName"));
                    item.setVariantName(resultSet.getString("VariantName"));
                    item.setSku(resultSet.getString("SKU"));
                    item.setImageUrl(resultSet.getString("ImageUrl"));
                    item.setUnitPrice(resultSet.getBigDecimal("SellingPrice"));
                    item.setQuantity(resultSet.getInt("Quantity"));
                    item.setStock(resultSet.getInt("Stock"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private String selectedCartItemFilterSql(List<Integer> selectedCartItemIDs) {
        if (selectedCartItemIDs == null) {
            return "";
        }
        if (selectedCartItemIDs.isEmpty()) {
            return "AND 1 = 0 ";
        }
        StringBuilder filter = new StringBuilder("AND ci.CartItemID IN (");
        for (int i = 0; i < selectedCartItemIDs.size(); i++) {
            if (i > 0) {
                filter.append(',');
            }
            filter.append('?');
        }
        filter.append(") ");
        return filter.toString();
    }

    private void bindSelectedCartItemIDs(PreparedStatement statement, List<Integer> selectedCartItemIDs, int startIndex)
            throws SQLException {
        if (selectedCartItemIDs == null) {
            return;
        }
        for (int i = 0; i < selectedCartItemIDs.size(); i++) {
            statement.setInt(startIndex + i, selectedCartItemIDs.get(i));
        }
    }

    private BigDecimal calculateSubtotal(List<CartItem> items) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : items) {
            subtotal = subtotal.add(item.getLineTotal());
        }
        return subtotal;
    }

    private String generateOrderCode(int accountID) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100, 999);
        return "ORD" + time + accountID + random;
    }

    private String baseOrderSql() {
        return "SELECT o.OrderID, o.OrderCode, o.AccountID, a.FullName AS CustomerName, o.OrderStatus, o.PaymentStatus, "
                + "o.PaymentMethod, o.ReceiverName, o.ReceiverPhone, COALESCE(NULLIF(o.ReceiverEmail, ''), a.Email) AS ReceiverEmail, "
                + "CONCAT(o.ShippingAddressLine, ', ', o.ShippingWardName, ', ', o.ShippingDistrictName, ', ', o.ShippingProvinceName) AS ShippingAddress, "
                + "o.SubtotalAmount, o.DiscountAmount, o.ShippingFee, o.TotalAmount, o.CreatedAt, o.CompletedAt, "
                + "s.CarrierName, s.CarrierShortName, s.ServiceName, s.GoshipStatusCode, s.GoshipStatusText, s.EstimatedDeliveryAt, "
                + "o.AssignedStaffID, staff.FullName AS AssignedStaffName, o.StaffAssignedAt, "
                + "s.ShipperID, shipper.FullName AS ShipperName, s.ShipperAssignedAt, "
                + "(SELECT COUNT(*) FROM OrderDetails odc WHERE odc.OrderID = o.OrderID) AS ItemCount, "
                + "(SELECT COUNT(*) FROM Reviews r INNER JOIN OrderDetails odr ON odr.OrderDetailID = r.OrderDetailID "
                + "WHERE odr.OrderID = o.OrderID AND r.IsDeleted = 0) AS ReviewedItemCount "
                + "FROM Orders o "
                + "INNER JOIN Accounts a ON a.AccountID = o.AccountID "
                + "LEFT JOIN Shipping s ON s.OrderID = o.OrderID "
                + "LEFT JOIN Accounts staff ON staff.AccountID = o.AssignedStaffID "
                + "LEFT JOIN Accounts shipper ON shipper.AccountID = s.ShipperID";
    }

    private List<OrderSummary> queryOrders(String sql, StatementBinder binder) {
        List<OrderSummary> orders = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = prepareOrderStatement(connection, sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(mapOrder(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được danh sách đơn hàng", ex);
        }
        return orders;
    }

    private int count(String sql, List<Object> params) {
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = prepareOrderStatement(connection, sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt("Total") : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không đếm được đơn hàng", ex);
        }
    }

    private Map<String, Object> querySingle(String sql, List<Object> params) {
        Map<String, Object> row = new LinkedHashMap<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = prepareOrderStatement(connection, sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return row;
                }
                ResultSetMetaData metaData = resultSet.getMetaData();
                for (int i = 1; i <= metaData.getColumnCount(); i++) {
                    row.put(metaData.getColumnLabel(i), resultSet.getObject(i));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được tóm tắt đơn hàng", ex);
        }
        return row;
    }

    private List<Map<String, Object>> queryMaps(String sql, List<Object> params) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = prepareOrderStatement(connection, sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                ResultSetMetaData metaData = resultSet.getMetaData();
                while (resultSet.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= metaData.getColumnCount(); i++) {
                        row.put(metaData.getColumnLabel(i), resultSet.getObject(i));
                    }
                    rows.add(row);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được danh sách phân công", ex);
        }
        return rows;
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
            } else {
                statement.setString(index, value == null ? null : value.toString());
            }
        }
    }

    private void setNullableInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null) {
            statement.setNull(index, java.sql.Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }

    private PreparedStatement prepareOrderStatement(Connection connection, String sql) throws SQLException {
        return connection.prepareStatement(sql);
    }

    private String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private Integer nullableInt(ResultSet resultSet, String columnName) throws SQLException {
        int value = resultSet.getInt(columnName);
        return resultSet.wasNull() ? null : value;
    }

    private String readString(ResultSet resultSet, ResultSetMetaData metaData, String columnName) throws SQLException {
        String label = findColumnLabel(metaData, columnName);
        return label == null ? null : resultSet.getString(label);
    }

    private LocalDateTime readDateTime(ResultSet resultSet, ResultSetMetaData metaData, String... columnNames) throws SQLException {
        for (String columnName : columnNames) {
            String label = findColumnLabel(metaData, columnName);
            if (label == null) {
                continue;
            }
            Timestamp timestamp = resultSet.getTimestamp(label);
            if (timestamp != null) {
                return timestamp.toLocalDateTime();
            }
        }
        return null;
    }

    private String findColumnLabel(ResultSetMetaData metaData, String columnName) throws SQLException {
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            String label = metaData.getColumnLabel(i);
            if (label != null && label.equalsIgnoreCase(columnName)) {
                return label;
            }
            String name = metaData.getColumnName(i);
            if (name != null && name.equalsIgnoreCase(columnName)) {
                return label == null ? name : label;
            }
        }
        return null;
    }

    private OrderSummary mapOrder(ResultSet resultSet) throws SQLException {
        OrderSummary order = new OrderSummary();
        order.setOrderID(resultSet.getInt("OrderID"));
        order.setOrderCode(resultSet.getString("OrderCode"));
        order.setAccountID(resultSet.getInt("AccountID"));
        order.setCustomerName(resultSet.getString("CustomerName"));
        order.setOrderStatus(resultSet.getString("OrderStatus"));
        order.setPaymentStatus(resultSet.getString("PaymentStatus"));
        order.setPaymentMethod(resultSet.getString("PaymentMethod"));
        order.setReceiverName(resultSet.getString("ReceiverName"));
        order.setReceiverPhone(resultSet.getString("ReceiverPhone"));
        order.setReceiverEmail(resultSet.getString("ReceiverEmail"));
        order.setShippingAddress(resultSet.getString("ShippingAddress"));
        order.setSubtotalAmount(resultSet.getBigDecimal("SubtotalAmount"));
        order.setDiscountAmount(resultSet.getBigDecimal("DiscountAmount"));
        order.setShippingFee(resultSet.getBigDecimal("ShippingFee"));
        order.setTotalAmount(resultSet.getBigDecimal("TotalAmount"));
        Timestamp createdAt = resultSet.getTimestamp("CreatedAt");
        Timestamp completedAt = resultSet.getTimestamp("CompletedAt");
        order.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        order.setCompletedAt(completedAt == null ? null : completedAt.toLocalDateTime());
        order.setCarrierName(resultSet.getString("CarrierName"));
        order.setCarrierShortName(resultSet.getString("CarrierShortName"));
        order.setServiceName(resultSet.getString("ServiceName"));
        order.setShippingStatusCode(resultSet.getString("GoshipStatusCode"));
        order.setShippingStatusText(resultSet.getString("GoshipStatusText"));
        Timestamp estimatedDeliveryAt = resultSet.getTimestamp("EstimatedDeliveryAt");
        order.setEstimatedDeliveryAt(estimatedDeliveryAt == null ? null : estimatedDeliveryAt.toLocalDateTime());
        order.setAssignedStaffID(nullableInt(resultSet, "AssignedStaffID"));
        order.setAssignedStaffName(resultSet.getString("AssignedStaffName"));
        Timestamp staffAssignedAt = resultSet.getTimestamp("StaffAssignedAt");
        order.setStaffAssignedAt(staffAssignedAt == null ? null : staffAssignedAt.toLocalDateTime());
        order.setShipperID(nullableInt(resultSet, "ShipperID"));
        order.setShipperName(resultSet.getString("ShipperName"));
        Timestamp shipperAssignedAt = resultSet.getTimestamp("ShipperAssignedAt");
        order.setShipperAssignedAt(shipperAssignedAt == null ? null : shipperAssignedAt.toLocalDateTime());
        order.setItemCount(resultSet.getInt("ItemCount"));
        order.setReviewedItemCount(resultSet.getInt("ReviewedItemCount"));
        return order;
    }

    public void markCodCollected(int orderID, int changedBy, String note) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                String currentStatus = findOrderStatus(connection, orderID);
                if (!"Shipping".equals(currentStatus)) {
                    connection.rollback();
                    return;
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE Orders SET PaymentStatus = N'Paid', UpdatedAt = SYSDATETIME() "
                        + "WHERE OrderID = ? AND PaymentMethod = N'COD' AND PaymentStatus <> N'Paid'")) {
                    statement.setInt(1, orderID);
                    if (statement.executeUpdate() == 0) {
                        connection.rollback();
                        return;
                    }
                }
                markPaymentPaid(connection, orderID);
                insertOrderStatusHistory(connection, orderID, currentStatus, currentStatus, note, changedBy);
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không xác nhận được tiền COD", ex);
        }
    }

    public void markCodCollectedAndDelivered(int orderID, int changedBy, String note) {
        try (Connection connection = new DBContext().getConnection()) {
            connection.setAutoCommit(false);
            try {
                String currentStatus = findOrderStatus(connection, orderID);
                if (!"Shipping".equals(currentStatus)) {
                    connection.rollback();
                    return;
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE Orders SET PaymentStatus = N'Paid', OrderStatus = N'Delivered', UpdatedAt = SYSDATETIME() "
                        + "WHERE OrderID = ? AND PaymentMethod = N'COD' AND PaymentStatus <> N'Paid'")) {
                    statement.setInt(1, orderID);
                    if (statement.executeUpdate() == 0) {
                        connection.rollback();
                        return;
                    }
                }
                markPaymentPaid(connection, orderID);
                markDelivered(connection, orderID);
                insertOrderStatusHistory(connection, orderID, currentStatus, "Delivered", note, changedBy);
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không xác nhận được tiền COD", ex);
        }
    }

    private List<OrderItem> findOrderItems(int orderID) {
        String sql = "SELECT od.OrderDetailID, od.VariantID, v.ProductID, od.ProductName, od.VariantName, od.SKU, "
                + "COALESCE(img.ImageUrl, 'product-1.png') AS ImageUrl, od.Quantity, od.UnitPrice, od.LineTotal "
                + "FROM OrderDetails od "
                + "INNER JOIN ProductVariants v ON v.VariantID = od.VariantID "
                + "OUTER APPLY (SELECT TOP 1 ImageUrl FROM ProductImages pi WHERE pi.ProductID = v.ProductID AND pi.IsDeleted = 0 ORDER BY pi.IsMain DESC, pi.DisplayOrder) img "
                + "WHERE od.OrderID = ? ORDER BY od.OrderDetailID";
        List<OrderItem> items = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    OrderItem item = new OrderItem();
                    item.setOrderDetailID(resultSet.getInt("OrderDetailID"));
                    item.setProductID(resultSet.getInt("ProductID"));
                    item.setVariantID(resultSet.getInt("VariantID"));
                    item.setProductName(resultSet.getString("ProductName"));
                    item.setVariantName(resultSet.getString("VariantName"));
                    item.setSku(resultSet.getString("SKU"));
                    item.setImageUrl(resultSet.getString("ImageUrl"));
                    item.setQuantity(resultSet.getInt("Quantity"));
                    item.setUnitPrice(resultSet.getBigDecimal("UnitPrice"));
                    item.setLineTotal(resultSet.getBigDecimal("LineTotal"));
                    items.add(item);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được sản phẩm trong đơn hàng", ex);
        }
        return items;
    }

    public List<Map<String, Object>> findOrderVouchers(int orderID) {
        String sql = "SELECT v.VoucherCode, v.VoucherName, v.DiscountType, vu.DiscountAmount "
                + "FROM VoucherUsages vu "
                + "INNER JOIN Vouchers v ON v.VoucherID = vu.VoucherID "
                + "WHERE vu.OrderID = ? "
                + "UNION ALL "
                + "SELECT v.VoucherCode, v.VoucherName, v.DiscountType, o.DiscountAmount "
                + "FROM Orders o "
                + "INNER JOIN Vouchers v ON v.VoucherID = o.VoucherID "
                + "WHERE o.OrderID = ? AND o.VoucherID IS NOT NULL "
                + "AND NOT EXISTS (SELECT 1 FROM VoucherUsages vu WHERE vu.OrderID = o.OrderID AND vu.VoucherID = o.VoucherID)";
        List<Map<String, Object>> vouchers = new ArrayList<>();
        try (Connection connection = new DBContext().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderID);
            statement.setInt(2, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Map<String, Object> voucher = new LinkedHashMap<>();
                    voucher.put("VoucherCode", resultSet.getString("VoucherCode"));
                    voucher.put("VoucherName", resultSet.getString("VoucherName"));
                    voucher.put("DiscountType", resultSet.getString("DiscountType"));
                    voucher.put("DiscountAmount", resultSet.getBigDecimal("DiscountAmount"));
                    voucher.put("Freeship", "FREESHIP".equalsIgnoreCase(resultSet.getString("DiscountType")));
                    vouchers.add(voucher);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không tải được voucher đã dùng trong đơn hàng", ex);
        }
        return vouchers;
    }

    private String findOrderStatus(Connection connection, int orderID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT OrderStatus FROM Orders WHERE OrderID = ?")) {
            statement.setInt(1, orderID);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getString("OrderStatus") : null;
            }
        }
    }

    private void updateOrderStatusOnly(Connection connection, int orderID, String newStatus) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("UPDATE Orders SET OrderStatus = ?, UpdatedAt = SYSDATETIME() WHERE OrderID = ?")) {
            statement.setString(1, newStatus);
            statement.setInt(2, orderID);
            statement.executeUpdate();
        }
    }

    private void markDelivered(Connection connection, int orderID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE Shipping SET DeliveredAt = SYSDATETIME(), GoshipStatusCode = N'DELIVERED', GoshipStatusText = N'Đã giao hàng', UpdatedAt = SYSDATETIME() WHERE OrderID = ?")) {
            statement.setInt(1, orderID);
            statement.executeUpdate();
        }
    }

    private void completeOrder(Connection connection, int orderID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE Orders SET OrderStatus = N'Completed', PaymentStatus = N'Paid', CompletedAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() WHERE OrderID = ?")) {
            statement.setInt(1, orderID);
            statement.executeUpdate();
        }
        markPaymentPaid(connection, orderID);
        releaseReservedStock(connection, orderID, false);
    }

    private void markPaymentPaid(Connection connection, int orderID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE Payments SET PaymentStatus = N'Paid', PaidAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() WHERE OrderID = ?")) {
            statement.setInt(1, orderID);
            statement.executeUpdate();
        }
    }

    private void cancelOrder(Connection connection, int orderID) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE Orders SET OrderStatus = N'Cancelled', CancelledAt = SYSDATETIME(), UpdatedAt = SYSDATETIME() WHERE OrderID = ?")) {
            statement.setInt(1, orderID);
            statement.executeUpdate();
        }
        releaseReservedStock(connection, orderID, true);
    }

    private void releaseReservedStock(Connection connection, int orderID, boolean restoreStock) throws SQLException {
        String itemSql = "SELECT OrderDetailID, VariantID, Quantity FROM OrderDetails WHERE OrderID = ?";
        try (PreparedStatement itemStatement = connection.prepareStatement(itemSql)) {
            itemStatement.setInt(1, orderID);
            try (ResultSet resultSet = itemStatement.executeQuery()) {
                while (resultSet.next()) {
                    int orderDetailID = resultSet.getInt("OrderDetailID");
                    int variantID = resultSet.getInt("VariantID");
                    int quantity = resultSet.getInt("Quantity");
                    String updateSql = restoreStock
                            ? "UPDATE ProductVariants SET Stock = Stock + ?, ReservedStock = ReservedStock - ?, UpdatedAt = SYSDATETIME() WHERE VariantID = ?"
                            : "UPDATE ProductVariants SET ReservedStock = ReservedStock - ?, UpdatedAt = SYSDATETIME() WHERE VariantID = ?";
                    try (PreparedStatement update = connection.prepareStatement(updateSql)) {
                        update.setInt(1, quantity);
                        if (restoreStock) {
                            update.setInt(2, quantity);
                            update.setInt(3, variantID);
                        } else {
                            update.setInt(2, variantID);
                        }
                        update.executeUpdate();
                    }
                    insertInventoryTransaction(connection, variantID, orderDetailID,
                            restoreStock ? "CANCEL_ORDER" : "SALE", restoreStock ? quantity : -quantity);
                }
            }
        }
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    private static class AssignmentCandidate {
        private int accountID;
        private String fullName;
        private int activeOrderCount;
    }

    private static class AssignmentSnapshot {
        private String status;
        private Integer assigneeID;
        private String assigneeName;
        private String shippingStatusCode;
        private String shippingStatusText;
        private LocalDateTime deliveredAt;
    }
}
