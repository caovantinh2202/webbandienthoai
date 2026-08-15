<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Chi tiết đơn hàng"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="orders"/>
</jsp:include>

<main class="app-main">
    <div class="app-content">
        <div class="container-fluid">
            <div class="admin-order-detail-heading mb-3">
                <div>
                    <h3 class="mb-1"><i class="bi bi-file-earmark-text"></i> Chi tiết đơn hàng ${order.orderCode}</h3>
                    <ol class="breadcrumb mb-0">
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/dashboard">Bảng điều khiển</a></li>
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/orders">Đơn hàng</a></li>
                        <li class="breadcrumb-item active">${order.orderCode}</li>
                    </ol>
                </div>
                <a class="btn btn-outline-secondary admin-back-button" href="${pageContext.request.contextPath}/admin/orders">
                    <i class="bi bi-arrow-left"></i> Quay lại
                </a>
            </div>

            <c:set var="role" value="${sessionScope.account.roleName}"/>
            <div class="row g-3">
                <div class="col-xl-8">
                    <div class="card content-card admin-detail-panel admin-detail-panel-primary">
                        <div class="card-header">
                            <h3 class="card-title mb-0"><i class="bi bi-person-fill me-1"></i> Thông tin khách hàng &amp; giao hàng</h3>
                        </div>
                        <div class="card-body">
                            <div class="admin-order-info-grid">
                                <section class="admin-order-info-block">
                                    <h4><i class="bi bi-info-circle-fill"></i> Thông tin đơn hàng</h4>
                                    <dl>
                                        <dt>Mã đơn:</dt>
                                        <dd class="text-primary fw-bold">${order.orderCode}</dd>
                                        <dt>Ngày đặt:</dt>
                                        <dd>${order.createdAtDisplay}</dd>
                                        <dt>Khách hàng:</dt>
                                        <dd class="fw-bold">${order.customerName}</dd>
                                        <dt>Email:</dt>
                                        <dd>${empty order.receiverEmail ? 'Chưa có email' : order.receiverEmail}</dd>
                                        <dt>Số điện thoại:</dt>
                                        <dd><i class="bi bi-telephone-fill me-1"></i>${order.receiverPhone}</dd>
                                    </dl>
                                </section>
                                <section class="admin-order-info-block">
                                    <h4><i class="bi bi-geo-alt-fill"></i> Địa chỉ giao hàng</h4>
                                    <p class="fw-bold mb-2">${order.receiverName}</p>
                                    <p class="mb-2">${order.shippingAddress}</p>
                                    <p class="mb-0"><i class="bi bi-telephone-fill me-1"></i>${order.receiverPhone}</p>
                                    <c:if test="${not empty order.receiverEmail}">
                                        <p class="mb-0"><i class="bi bi-envelope-fill me-1"></i>${order.receiverEmail}</p>
                                    </c:if>
                                </section>
                            </div>
                        </div>
                    </div>

                    <div class="card content-card admin-detail-panel admin-detail-panel-info mt-3">
                        <div class="card-header">
                            <h3 class="card-title mb-0"><i class="bi bi-bag-fill me-1"></i> Sản phẩm đã đặt</h3>
                        </div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table align-middle mb-0 admin-order-products-table">
                                    <thead>
                                        <tr>
                                            <th>Ảnh</th>
                                            <th>Sản phẩm</th>
                                            <th>Biến thể</th>
                                            <th class="text-end">Giá</th>
                                            <th class="text-center">SL</th>
                                            <th class="text-end">Tổng</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="item" items="${order.items}">
                                            <tr>
                                                <td>
                                                    <img class="admin-order-item-image"
                                                         src="${pageContext.request.contextPath}/assets/client/img/${empty item.imageUrl ? 'product-1.png' : item.imageUrl}"
                                                         alt="${item.productName}"
                                                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                                </td>
                                                <td>
                                                    <div class="fw-bold">${item.productName}</div>
                                                    <div class="admin-order-item-meta">
                                                        <span><i class="bi bi-upc-scan"></i> SP #${item.productID}</span>
                                                    </div>
                                                </td>
                                                <td>
                                                    <div class="admin-order-variant-stack">
                                                        <span class="badge text-bg-secondary">${item.variantName}</span>
                                                    </div>
                                                </td>
                                                <td class="text-end">
                                                    <strong><fmt:formatNumber value="${item.unitPrice}" type="number" maxFractionDigits="0"/> ₫</strong>
                                                </td>
                                                <td class="text-center"><span class="badge bg-primary">${item.quantity}</span></td>
                                                <td class="text-end">
                                                    <strong class="text-success"><fmt:formatNumber value="${item.lineTotal}" type="number" maxFractionDigits="0"/> ₫</strong>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                            <div class="admin-order-breakdown">
                                <div class="admin-order-breakdown-section">
                                    <h4><i class="bi bi-ticket-perforated"></i> Voucher đã dùng</h4>
                                    <c:choose>
                                        <c:when test="${not empty orderVouchers}">
                                            <div class="admin-order-voucher-list">
                                                <c:forEach var="voucher" items="${orderVouchers}">
                                                    <div class="admin-order-voucher-chip">
                                                        <div>
                                                            <strong>${voucher.VoucherCode}</strong>
                                                            <span>${voucher.VoucherName}</span>
                                                        </div>
                                                        <em>
                                                            <c:choose>
                                                                <c:when test="${voucher.Freeship}">Freeship</c:when>
                                                                <c:otherwise>Mã giảm giá</c:otherwise>
                                                            </c:choose>
                                                            · -<fmt:formatNumber value="${voucher.DiscountAmount}" type="number" maxFractionDigits="0"/> ₫
                                                        </em>
                                                    </div>
                                                </c:forEach>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="admin-order-empty-note">Không sử dụng voucher.</div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="admin-order-breakdown-section">
                                    <h4><i class="bi bi-truck"></i> Vận chuyển</h4>
                                    <div class="admin-order-shipping-line">
                                        <div>
                                            <strong>${empty order.carrierName ? 'Đơn vị vận chuyển' : order.carrierName}</strong>
                                            <span>${empty order.serviceName ? 'Dịch vụ tiêu chuẩn' : order.serviceName}</span>
                                            <small><i class="bi bi-clock-fill"></i> ${order.estimatedDeliveryDisplay}</small>
                                        </div>
                                        <b><fmt:formatNumber value="${order.shippingFee}" type="number" maxFractionDigits="0"/> ₫</b>
                                    </div>
                                </div>
                                <div class="admin-order-total-summary">
                                    <div><span>Tổng tiền hàng</span><strong><fmt:formatNumber value="${order.subtotalAmount}" type="number" maxFractionDigits="0"/> ₫</strong></div>
                                    <div><span>Giảm trực tiếp</span><strong class="text-primary">0 ₫</strong></div>
                                    <div><span>Mã giảm giá</span><strong class="text-success">-<fmt:formatNumber value="${productVoucherDiscountAmount}" type="number" maxFractionDigits="0"/> ₫</strong></div>
                                    <div><span>Ưu đãi vận chuyển</span><strong class="text-success">-<fmt:formatNumber value="${shippingVoucherDiscountAmount}" type="number" maxFractionDigits="0"/> ₫</strong></div>
                                    <div><span>Phí vận chuyển</span><strong><fmt:formatNumber value="${order.shippingFee}" type="number" maxFractionDigits="0"/> ₫</strong></div>
                                    <div class="admin-order-total-final"><span>Tổng thanh toán</span><strong><fmt:formatNumber value="${order.totalAmount}" type="number" maxFractionDigits="0"/> ₫</strong></div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-xl-4">
                    <div class="card content-card admin-detail-panel admin-detail-panel-success">
                        <div class="card-header">
                            <h3 class="card-title mb-0"><i class="bi bi-info-circle-fill me-1"></i> Trạng thái đơn hàng</h3>
                        </div>
                        <div class="card-body">
                            <div class="admin-order-status-list">
                                <div>
                                    <span>PT thanh toán:</span>
                                    <strong><span class="admin-method-badge">${order.paymentMethodDisplay}</span></strong>
                                </div>
                                <div>
                                    <span>TT thanh toán:</span>
                                    <span class="admin-status-badge ${order.paymentStatusClass}">
                                        <c:choose>
                                            <c:when test="${order.paymentStatus == 'Pending'}">Chờ thanh toán</c:when>
                                            <c:otherwise><jsp:include page="/jsp/common/status-label.jsp"><jsp:param name="value" value="${order.paymentStatus}"/></jsp:include></c:otherwise>
                                        </c:choose>
                                    </span>
                                </div>
                                <div>
                                    <span>TT đơn hàng:</span>
                                    <span class="admin-status-badge ${order.orderStatusClass}">
                                        <jsp:include page="/jsp/common/status-label.jsp"><jsp:param name="value" value="${order.orderStatus}"/></jsp:include>
                                    </span>
                                </div>
                                <c:if test="${order.orderStatus == 'Shipping'}">
                                    <div>
                                        <span>Tiến trình giao:</span>
                                        <strong>${shippingProgressDisplay}</strong>
                                    </div>
                                </c:if>
                            </div>
                        </div>
                    </div>

                    <div class="card content-card admin-detail-panel admin-detail-panel-info mt-3">
                        <div class="card-header">
                            <h3 class="card-title mb-0"><i class="bi bi-person-check-fill me-1"></i> Phân công xử lý</h3>
                        </div>
                        <div class="card-body">
                            <p class="mb-3">Đang xử lý bởi:
                                <strong>${empty order.assignedStaffName ? 'Chưa phân công' : order.assignedStaffName}</strong>
                            </p>
                            <c:if test="${not empty order.staffAssignedAtDisplay}">
                                <p class="text-secondary mb-3"><i class="bi bi-clock me-1"></i>${order.staffAssignedAtDisplay}</p>
                            </c:if>
                            <c:choose>
                                <c:when test="${canReassignStaff}">
                                    <button class="btn btn-warning w-100" type="button" data-bs-toggle="modal" data-bs-target="#staffReassignModal">
                                        <i class="bi bi-arrow-left-right me-1"></i>Chuyển người khác
                                    </button>
                                </c:when>
                                <c:otherwise>
                                    <small class="text-secondary">Phân công nhân viên được khóa khi đơn đã sang chờ lấy hàng.</small>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <c:if test="${order.orderStatus == 'Shipping' || order.orderStatus == 'Delivered' || order.orderStatus == 'Completed'}">
                        <div class="card content-card admin-detail-panel admin-detail-panel-info mt-3">
                            <div class="card-header">
                                <h3 class="card-title mb-0"><i class="bi bi-truck me-1"></i> Phân công giao hàng</h3>
                            </div>
                            <div class="card-body">
                                <p class="mb-3">Đang giao bởi:
                                    <strong>${empty order.shipperName ? 'Chưa phân công' : order.shipperName}</strong>
                                </p>
                                <c:if test="${not empty order.shipperAssignedAtDisplay}">
                                    <p class="text-secondary mb-3"><i class="bi bi-clock me-1"></i>${order.shipperAssignedAtDisplay}</p>
                                </c:if>
                                <small class="text-secondary">Shipper do hệ thống vận chuyển theo dõi tự động, Admin không cần phân công thủ công.</small>
                            </div>
                        </div>
                    </c:if>

                    <div class="card content-card admin-detail-panel admin-detail-panel-warning mt-3">
                        <div class="card-header">
                            <h3 class="card-title mb-0"><i class="bi bi-pencil-square me-1"></i> Cập nhật trạng thái</h3>
                        </div>
                        <div class="card-body">
                            <c:choose>
                                <c:when test="${role == 'Staff' && order.orderStatus == 'Pending'}">
                                    <form action="${pageContext.request.contextPath}/admin/orders/update" method="post" class="admin-status-update-form">
                                        <input type="hidden" name="orderID" value="${order.orderID}">
                                        <label class="form-label fw-bold" for="orderStatus">Trạng thái đơn hàng *</label>
                                        <select class="form-select" id="orderStatus" name="orderStatus" required>
                                            <option value="" selected disabled>Chọn trạng thái tiếp theo</option>
                                            <option value="Confirmed">Đã xác nhận</option>
                                            <option value="Cancelled">Đã hủy</option>
                                        </select>
                                        <p class="form-text">Chỉ cập nhật trạng thái đơn hàng. Trạng thái thanh toán và mã vận đơn được giữ nguyên.</p>
                                        <button class="btn btn-warning w-100" type="submit"><i class="bi bi-save me-1"></i>Cập nhật đơn hàng</button>
                                    </form>
                                </c:when>
                                <c:when test="${role == 'Staff' && order.orderStatus == 'Confirmed'}">
                                    <form action="${pageContext.request.contextPath}/admin/orders/update" method="post" class="admin-status-update-form">
                                        <input type="hidden" name="orderID" value="${order.orderID}">
                                        <label class="form-label fw-bold" for="orderStatus">Trạng thái đơn hàng *</label>
                                        <select class="form-select" id="orderStatus" name="orderStatus" required>
                                            <option value="" selected disabled>Chọn trạng thái tiếp theo</option>
                                            <option value="Processing">Đang xử lý</option>
                                            <option value="Cancelled">Đã hủy</option>
                                        </select>
                                        <p class="form-text">Chỉ cập nhật trạng thái đơn hàng. Trạng thái thanh toán và mã vận đơn được giữ nguyên.</p>
                                        <button class="btn btn-warning w-100" type="submit"><i class="bi bi-save me-1"></i>Cập nhật đơn hàng</button>
                                    </form>
                                </c:when>
                                <c:when test="${role == 'Staff' && order.orderStatus == 'Processing'}">
                                    <form action="${pageContext.request.contextPath}/admin/orders/update" method="post" class="admin-status-update-form">
                                        <input type="hidden" name="orderID" value="${order.orderID}">
                                        <label class="form-label fw-bold" for="orderStatus">Trạng thái đơn hàng *</label>
                                        <select class="form-select" id="orderStatus" name="orderStatus" required>
                                            <option value="" selected disabled>Chọn trạng thái tiếp theo</option>
                                            <option value="Shipping">Chờ lấy hàng</option>
                                            <option value="Cancelled">Đã hủy</option>
                                        </select>
                                        <p class="form-text">Chỉ cập nhật trạng thái đơn hàng. Trạng thái thanh toán và mã vận đơn được giữ nguyên.</p>
                                        <button class="btn btn-warning w-100" type="submit"><i class="bi bi-save me-1"></i>Cập nhật đơn hàng</button>
                                    </form>
                                </c:when>
                                <c:when test="${role == 'Shipper' && order.orderStatus == 'Shipping'}">
                                    <div class="admin-status-update-form">
                                        <div class="alert alert-info mb-3">
                                            Khách hàng vẫn thấy đơn ở trạng thái <strong>Chờ lấy hàng</strong>. Các bước dưới đây là tiến trình nội bộ của shipper.
                                        </div>

                                        <c:if test="${codCollectionRequired}">
                                            <div class="admin-cod-confirm-box mb-3">
                                                <div>
                                                    <strong>Cần xác nhận thu COD</strong>
                                                    <span>Số tiền cần thu: <b><fmt:formatNumber value="${order.totalAmount}" type="number" maxFractionDigits="0"/> ₫</b></span>
                                                </div>
                                                <form action="${pageContext.request.contextPath}/admin/orders/update" method="post" class="m-0">
                                                    <input type="hidden" name="orderID" value="${order.orderID}">
                                                    <input type="hidden" name="adminAction" value="collectCod">
                                                    <button class="btn btn-success w-100" type="submit">
                                                        <i class="bi bi-cash-coin me-1"></i>Đã thu COD
                                                    </button>
                                                </form>
                                            </div>
                                        </c:if>

                                        <c:if test="${not empty shippingNextCode}">
                                            <form action="${pageContext.request.contextPath}/admin/orders/update" method="post" class="mb-3">
                                                <input type="hidden" name="orderID" value="${order.orderID}">
                                                <input type="hidden" name="adminAction" value="shippingProgress">
                                                <label class="form-label fw-bold" for="shippingStatusCode">Trạng thái giao hàng tiếp theo *</label>
                                                <select class="form-select" id="shippingStatusCode" name="shippingStatusCode" required>
                                                    <option value="" selected disabled>Chọn trạng thái tiếp theo</option>
                                                    <option value="${shippingNextCode}">${shippingNextLabel}</option>
                                                </select>
                                                <button class="btn btn-warning w-100 mt-3" type="submit">
                                                    <i class="bi bi-save me-1"></i>Cập nhật tiến trình
                                                </button>
                                            </form>
                                        </c:if>

                                        <c:choose>
                                            <c:when test="${shippingCanDeliver}">
                                                <form action="${pageContext.request.contextPath}/admin/orders/update" method="post">
                                                    <input type="hidden" name="orderID" value="${order.orderID}">
                                                    <label class="form-label fw-bold" for="orderStatus">Hoàn tất giao hàng *</label>
                                                    <select class="form-select" id="orderStatus" name="orderStatus" required>
                                                        <option value="" selected disabled>Chọn trạng thái tiếp theo</option>
                                                        <option value="Delivered">Đã giao hàng</option>
                                                    </select>
                                                    <button class="btn btn-warning w-100 mt-3" type="submit">
                                                        <i class="bi bi-save me-1"></i>Cập nhật đơn hàng
                                                    </button>
                                                </form>
                                            </c:when>
                                            <c:when test="${codCollectionRequired}">
                                                <div class="alert alert-warning mb-0">Hãy xác nhận đã thu COD để chuyển đơn sang đã giao hàng.</div>
                                            </c:when>
                                            <c:when test="${empty shippingNextCode}">
                                                <div class="alert alert-secondary mb-0">Đơn hàng hiện chưa đủ điều kiện để chuyển sang đã giao hàng.</div>
                                            </c:when>
                                        </c:choose>
                                    </div>
                                </c:when>
                                <c:when test="${role == 'Admin'}">
                                    <div class="alert alert-info mb-0">Admin chỉ điều phối người phụ trách, không cập nhật trạng thái đơn hàng.</div>
                                </c:when>
                                <c:otherwise>
                                    <div class="alert alert-secondary mb-0">Đơn hàng hiện không có trạng thái phù hợp để cập nhật trong vai trò này.</div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="card content-card admin-detail-panel admin-detail-panel-neutral mt-3">
                        <div class="card-header">
                            <h3 class="card-title mb-0"><i class="bi bi-clock-history me-1"></i> Lịch sử đơn hàng</h3>
                        </div>
                        <div class="card-body">
                            <c:choose>
                                <c:when test="${not empty orderHistories}">
                                    <div class="admin-history-timeline">
                                        <c:forEach var="history" items="${orderHistories}">
                                            <div class="admin-history-entry">
                                                <div class="admin-history-date">${history.dateDisplay}</div>
                                                <div class="admin-history-marker"><i class="bi bi-cart-fill"></i></div>
                                                <div class="admin-history-card">
                                                    <div class="d-flex justify-content-between gap-2">
                                                        <strong>${history.transitionLabel}</strong>
                                                        <small><i class="bi bi-clock me-1"></i>${history.timeDisplay}</small>
                                                    </div>
                                                    <c:if test="${not empty history.note}">
                                                        <div class="text-secondary mt-1">${history.note}</div>
                                                    </c:if>
                                                </div>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="text-secondary">Chưa có lịch sử cập nhật.</div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<c:if test="${canReassignStaff}">
    <div class="modal fade" id="staffReassignModal" tabindex="-1" aria-labelledby="staffReassignModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <form action="${pageContext.request.contextPath}/admin/orders/update" method="post">
                    <div class="modal-header">
                        <h5 class="modal-title" id="staffReassignModalLabel">Chuyển đơn hàng cho nhân viên khác</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <input type="hidden" name="orderID" value="${order.orderID}">
                        <input type="hidden" name="adminAction" value="reassignStaff">
                        <p>Đơn hàng đang được xử lý bởi:
                            <strong>${empty order.assignedStaffName ? 'Chưa phân công' : order.assignedStaffName}</strong>
                        </p>
                        <label class="form-label fw-bold" for="staffID">Chọn nhân viên mới *</label>
                        <select class="form-select" id="staffID" name="staffID" required>
                            <option value="" selected disabled>-- Chọn nhân viên --</option>
                            <c:forEach var="staff" items="${staffAssignmentOptions}">
                                <option value="${staff.AccountID}" ${staff.AccountID == order.assignedStaffID ? 'disabled' : ''}>
                                    ${staff.FullName} (${staff.ActiveOrderCount} đơn đang xử lý)${staff.AccountID == order.assignedStaffID ? ' - hiện tại' : ''}
                                </option>
                            </c:forEach>
                        </select>
                        <label class="form-label fw-bold mt-3" for="staffReason">Lý do chuyển</label>
                        <textarea class="form-control" id="staffReason" name="reason" rows="3" maxlength="500" placeholder="Ví dụ: nhân viên đổi ca, bận xử lý đơn khác..."></textarea>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Hủy</button>
                        <button type="submit" class="btn btn-warning">
                            <i class="bi bi-arrow-left-right me-1"></i>Chuyển phân công
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</c:if>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
