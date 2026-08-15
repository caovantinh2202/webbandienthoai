<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Chi tiết khách hàng"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="customers"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid"><h3 class="mb-0">Chi tiết khách hàng</h3></div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="d-flex flex-column flex-md-row gap-2 justify-content-between align-items-md-center mb-3">
                <div>
                    <h4 class="mb-1">${customer.FullName}</h4>
                    <div class="text-secondary small">Theo dõi thông tin, địa chỉ và lịch sử mua hàng của khách.</div>
                </div>
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/customers">
                    <i class="bi bi-arrow-left"></i> Quay lại
                </a>
            </div>

            <div class="row g-3 mb-3">
                <div class="col-sm-6 col-xl-3">
                    <div class="admin-summary-card">
                        <span class="summary-icon text-bg-primary"><i class="bi bi-bag-check"></i></span>
                        <div>
                            <div class="summary-label">Tổng đơn</div>
                            <div class="summary-value">${empty customerStats.TotalOrders ? 0 : customerStats.TotalOrders}</div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="admin-summary-card">
                        <span class="summary-icon text-bg-success"><i class="bi bi-cash-coin"></i></span>
                        <div>
                            <div class="summary-label">Đã chi tiêu</div>
                            <div class="summary-value"><fmt:formatNumber value="${customerStats.TotalSpent}" type="number" maxFractionDigits="0"/> ₫</div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="admin-summary-card">
                        <span class="summary-icon text-bg-warning"><i class="bi bi-clock-history"></i></span>
                        <div>
                            <div class="summary-label">Đơn thành công</div>
                            <div class="summary-value">${empty customerStats.SuccessfulOrders ? 0 : customerStats.SuccessfulOrders}</div>
                        </div>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="admin-summary-card">
                        <span class="summary-icon text-bg-info"><i class="bi bi-geo-alt"></i></span>
                        <div>
                            <div class="summary-label">Địa chỉ</div>
                            <div class="summary-value">${empty customerStats.AddressCount ? 0 : customerStats.AddressCount}</div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="row g-3">
                <div class="col-lg-5">
                    <div class="card content-card admin-customer-detail-card">
                        <div class="card-header"><h3 class="card-title"><i class="bi bi-person-vcard me-1"></i> Thông tin cá nhân</h3></div>
                        <div class="card-body">
                            <dl class="row mb-0 admin-detail-list">
                                <dt class="col-sm-4">Họ tên</dt>
                                <dd class="col-sm-8">${customer.FullName}</dd>
                                <dt class="col-sm-4">Email</dt>
                                <dd class="col-sm-8">${customer.Email}</dd>
                                <dt class="col-sm-4">Số điện thoại</dt>
                                <dd class="col-sm-8">${empty customer.Phone ? 'Chưa cập nhật' : customer.Phone}</dd>
                                <dt class="col-sm-4">Giới tính</dt>
                                <dd class="col-sm-8">${empty customer.Gender ? 'Chưa cập nhật' : customer.Gender}</dd>
                                <dt class="col-sm-4">Ngày sinh</dt>
                                <dd class="col-sm-8">
                                    <c:choose>
                                        <c:when test="${empty customer.DateOfBirth}">Chưa cập nhật</c:when>
                                        <c:otherwise><fmt:formatDate value="${customer.DateOfBirth}" pattern="dd/MM/yyyy"/></c:otherwise>
                                    </c:choose>
                                </dd>
                                <dt class="col-sm-4">Điểm tích lũy</dt>
                                <dd class="col-sm-8">${customer.LoyaltyPoint}</dd>
                                <dt class="col-sm-4">Hạng khách</dt>
                                <dd class="col-sm-8">
                                    <span class="badge ${customer.CustomerRank == 'VIP' ? 'text-bg-warning' : 'text-bg-secondary'}">
                                        ${customer.CustomerRank}
                                    </span>
                                </dd>
                                <dt class="col-sm-4">Xác thực</dt>
                                <dd class="col-sm-8">
                                    <span class="badge ${customer.EmailVerified ? 'text-bg-success' : 'text-bg-secondary'}">${customer.EmailVerified ? 'Đã xác thực' : 'Chưa xác thực'}</span>
                                </dd>
                                <dt class="col-sm-4">Trạng thái</dt>
                                <dd class="col-sm-8">
                                    <c:choose>
                                        <c:when test="${customer.IsLocked}"><span class="badge text-bg-danger">Bị khóa</span></c:when>
                                        <c:when test="${customer.IsActive}"><span class="badge text-bg-success">Đang hoạt động</span></c:when>
                                        <c:otherwise><span class="badge text-bg-secondary">Tạm tắt</span></c:otherwise>
                                    </c:choose>
                                </dd>
                                <dt class="col-sm-4">Tạo lúc</dt>
                                <dd class="col-sm-8"><fmt:formatDate value="${customer.CreatedAt}" pattern="dd/MM/yyyy HH:mm"/></dd>
                                <dt class="col-sm-4">Đăng nhập cuối</dt>
                                <dd class="col-sm-8">
                                    <c:choose>
                                        <c:when test="${empty customer.LastLoginAt}">Chưa đăng nhập</c:when>
                                        <c:otherwise><fmt:formatDate value="${customer.LastLoginAt}" pattern="dd/MM/yyyy HH:mm"/></c:otherwise>
                                    </c:choose>
                                </dd>
                            </dl>
                        </div>
                    </div>
                </div>

                <div class="col-lg-7">
                    <div class="card content-card admin-customer-detail-card">
                        <div class="card-header d-flex justify-content-between align-items-center">
                            <h3 class="card-title mb-0"><i class="bi bi-house-door me-1"></i> Địa chỉ giao hàng</h3>
                            <span class="badge text-bg-light">${empty customerStats.AddressCount ? 0 : customerStats.AddressCount} địa chỉ</span>
                        </div>
                        <div class="card-body">
                            <c:choose>
                                <c:when test="${empty customerAddresses}">
                                    <div class="text-center text-secondary py-4">Khách hàng chưa lưu địa chỉ.</div>
                                </c:when>
                                <c:otherwise>
                                    <div class="vstack gap-2">
                                        <c:forEach var="address" items="${customerAddresses}">
                                            <div class="admin-address-item">
                                                <div class="d-flex justify-content-between gap-2">
                                                    <div class="fw-semibold">${address.ReceiverName}</div>
                                                    <c:if test="${address.IsDefault}">
                                                        <span class="badge text-bg-warning">Mặc định</span>
                                                    </c:if>
                                                </div>
                                                <div class="small"><i class="bi bi-telephone me-1"></i>${address.ReceiverPhone}</div>
                                                <div class="small"><i class="bi bi-envelope me-1"></i>${empty address.ReceiverEmail ? customer.Email : address.ReceiverEmail}</div>
                                                <div class="small text-secondary"><i class="bi bi-house-door me-1"></i>${address.AddressLine}, ${address.WardName}, ${address.DistrictName}, ${address.ProvinceName}</div>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>

            <div class="card content-card mt-3">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <h3 class="card-title mb-0"><i class="bi bi-clock-history me-1"></i> Lịch sử đơn hàng</h3>
                    <span class="badge text-bg-light">${empty customerStats.TotalOrders ? 0 : customerStats.TotalOrders} đơn</span>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Mã đơn</th>
                                    <th>Ngày đặt</th>
                                    <th>Sản phẩm</th>
                                    <th>Trạng thái</th>
                                    <th>Thanh toán</th>
                                    <th class="text-end">Tổng tiền</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="order" items="${pageData.items}">
                                    <tr>
                                        <td class="fw-semibold">${order.OrderCode}</td>
                                        <td><small>${order.CreatedAtDisplay}</small></td>
                                        <td>${order.ItemCount}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${order.OrderStatus == 'Pending'}"><c:set var="orderBadgeClass" value="admin-status-pending"/></c:when>
                                                <c:when test="${order.OrderStatus == 'Confirmed' || order.OrderStatus == 'Processing'}"><c:set var="orderBadgeClass" value="admin-status-processing"/></c:when>
                                                <c:when test="${order.OrderStatus == 'Shipping'}"><c:set var="orderBadgeClass" value="admin-status-shipping"/></c:when>
                                                <c:when test="${order.OrderStatus == 'Delivered'}"><c:set var="orderBadgeClass" value="admin-status-delivered"/></c:when>
                                                <c:when test="${order.OrderStatus == 'Completed'}"><c:set var="orderBadgeClass" value="admin-status-completed"/></c:when>
                                                <c:when test="${order.OrderStatus == 'Cancelled'}"><c:set var="orderBadgeClass" value="admin-status-cancelled"/></c:when>
                                                <c:otherwise><c:set var="orderBadgeClass" value="admin-status-neutral"/></c:otherwise>
                                            </c:choose>
                                            <span class="admin-status-badge ${orderBadgeClass}"><jsp:include page="/jsp/common/status-label.jsp"><jsp:param name="value" value="${order.OrderStatus}"/></jsp:include></span>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${order.PaymentStatus == 'Paid'}"><c:set var="paymentBadgeClass" value="admin-status-completed"/></c:when>
                                                <c:when test="${order.PaymentStatus == 'Pending'}"><c:set var="paymentBadgeClass" value="admin-status-pending"/></c:when>
                                                <c:when test="${order.PaymentStatus == 'Failed'}"><c:set var="paymentBadgeClass" value="admin-status-cancelled"/></c:when>
                                                <c:otherwise><c:set var="paymentBadgeClass" value="admin-status-neutral"/></c:otherwise>
                                            </c:choose>
                                            <span class="admin-status-badge ${paymentBadgeClass}">
                                                <c:choose>
                                                    <c:when test="${order.PaymentStatus == 'Pending'}">Chờ thanh toán</c:when>
                                                    <c:otherwise><jsp:include page="/jsp/common/status-label.jsp"><jsp:param name="value" value="${order.PaymentStatus}"/></jsp:include></c:otherwise>
                                                </c:choose>
                                            </span>
                                            <div><small class="text-secondary">${order.PaymentMethod}</small></div>
                                        </td>
                                        <td class="text-end"><fmt:formatNumber value="${order.TotalAmount}" type="number" maxFractionDigits="0"/> ₫</td>
                                        <td class="text-end">
                                            <a class="btn btn-sm btn-outline-primary admin-eye-button"
                                               href="${pageContext.request.contextPath}/admin/orders/detail?id=${order.OrderID}"
                                               title="Xem chi tiết"
                                               aria-label="Xem chi tiết ${order.OrderCode}">
                                                <i class="bi bi-eye"></i>
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <c:if test="${empty pageData.items}">
                    <div class="card-body text-center text-secondary">Khách hàng chưa có đơn hàng.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
