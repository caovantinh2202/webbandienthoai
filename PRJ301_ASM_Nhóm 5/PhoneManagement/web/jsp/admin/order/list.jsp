<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Đơn hàng"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="orders"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid">
            <div class="row">
                <div class="col-sm-6"><h3 class="mb-0">Đơn hàng</h3></div>
                <div class="col-sm-6">
                    <ol class="breadcrumb float-sm-end">
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/dashboard">Bảng điều khiển</a></li>
                        <li class="breadcrumb-item active">Đơn hàng</li>
                    </ol>
                </div>
            </div>
        </div>
    </div>

    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Danh sách đơn hàng"/>
                <jsp:param name="description" value="Theo dõi và xử lý đơn theo đúng luồng xác nhận, xử lý, giao hàng và hoàn tất."/>
                <jsp:param name="hint" value="Staff xử lý đơn đến chờ lấy hàng; Shipper cập nhật tiến trình giao và xác nhận đã giao."/>
                <jsp:param name="icon" value="bi-receipt"/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/orders">
                <div class="row g-3 align-items-end">
                    <div class="col-md-3">
                        <label class="form-label">Tìm kiếm</label>
                        <input class="form-control" name="keyword" value="${param.keyword}" placeholder="Mã đơn, khách hàng, số điện thoại">
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Trạng thái đơn</label>
                        <select class="form-select" name="orderStatus">
                            <option value="">Tất cả</option>
                            <option value="PendingPayment" ${param.orderStatus == 'PendingPayment' ? 'selected' : ''}>Chờ thanh toán</option>
                            <option value="Pending" ${param.orderStatus == 'Pending' ? 'selected' : ''}>Chờ xác nhận</option>
                            <option value="Confirmed" ${param.orderStatus == 'Confirmed' ? 'selected' : ''}>Đã xác nhận</option>
                            <option value="Processing" ${param.orderStatus == 'Processing' ? 'selected' : ''}>Đang xử lý</option>
                            <option value="Shipping" ${param.orderStatus == 'Shipping' ? 'selected' : ''}>Chờ lấy hàng</option>
                            <option value="Delivered" ${param.orderStatus == 'Delivered' ? 'selected' : ''}>Đã giao</option>
                            <option value="Completed" ${param.orderStatus == 'Completed' ? 'selected' : ''}>Hoàn tất</option>
                            <option value="Cancelled" ${param.orderStatus == 'Cancelled' ? 'selected' : ''}>Đã hủy</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Thanh toán</label>
                        <select class="form-select" name="paymentStatus">
                            <option value="">Tất cả</option>
                            <option value="Unpaid" ${param.paymentStatus == 'Unpaid' ? 'selected' : ''}>Chưa thanh toán</option>
                            <option value="Paid" ${param.paymentStatus == 'Paid' ? 'selected' : ''}>Đã thanh toán</option>
                            <option value="Failed" ${param.paymentStatus == 'Failed' ? 'selected' : ''}>Lỗi</option>
                            <option value="Refunded" ${param.paymentStatus == 'Refunded' ? 'selected' : ''}>Hoàn tiền</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Sắp xếp</label>
                        <select class="form-select" name="sort">
                            <option value="created" ${pageData.sort == 'created' ? 'selected' : ''}>Ngày tạo</option>
                            <option value="code" ${pageData.sort == 'code' ? 'selected' : ''}>Mã đơn</option>
                            <option value="customer" ${pageData.sort == 'customer' ? 'selected' : ''}>Khách hàng</option>
                            <option value="status" ${pageData.sort == 'status' ? 'selected' : ''}>Trạng thái</option>
                            <option value="paymentmethod" ${pageData.sort == 'paymentmethod' ? 'selected' : ''}>Phương thức thanh toán</option>
                            <option value="total" ${pageData.sort == 'total' ? 'selected' : ''}>Tổng tiền</option>
                        </select>
                    </div>
                    <div class="col-md-1">
                        <label class="form-label">Chiều</label>
                        <select class="form-select" name="direction">
                            <option value="desc" ${pageData.direction == 'desc' ? 'selected' : ''}>Giảm</option>
                            <option value="asc" ${pageData.direction == 'asc' ? 'selected' : ''}>Tăng</option>
                        </select>
                    </div>
                    <div class="col-md-2 d-grid">
                        <button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button>
                    </div>
                </div>
            </form>

            <div class="card content-card">
                <div class="card-header">
                    <h3 class="card-title">Xử lý đơn hàng</h3>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Đơn hàng</th>
                                    <th>Khách hàng</th>
                                    <th>Sản phẩm</th>
                                    <th>Trạng thái</th>
                                    <th>Phương thức</th>
                                    <th>Thanh toán</th>
                                    <th>Vận chuyển</th>
                                    <th>Phụ trách</th>
                                    <th>Tổng tiền</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="order" items="${pageData.items}">
                                    <tr>
                                        <td>
                                            <div class="fw-semibold">${order.orderCode}</div>
                                            <small class="text-secondary">${order.createdAtDisplay}</small>
                                        </td>
                                        <td>${order.customerName}<br><small>${order.receiverPhone}</small></td>
                                        <td>${order.itemCount}</td>
                                        <td><span class="admin-status-badge ${order.orderStatusClass}"><jsp:include page="/jsp/common/status-label.jsp"><jsp:param name="value" value="${order.orderStatus}"/></jsp:include></span></td>
                                        <td><span class="admin-method-badge">${order.paymentMethodDisplay}</span></td>
                                        <td>
                                            <span class="admin-status-badge ${order.paymentStatusClass}">
                                                <c:choose>
                                                    <c:when test="${order.paymentStatus == 'Pending'}">Chờ thanh toán</c:when>
                                                    <c:otherwise><jsp:include page="/jsp/common/status-label.jsp"><jsp:param name="value" value="${order.paymentStatus}"/></jsp:include></c:otherwise>
                                                </c:choose>
                                            </span>
                                        </td>
                                        <td>${order.carrierName}<br><small>${order.serviceName}</small></td>
                                        <td>
                                            <div><small class="text-secondary">Staff:</small> ${empty order.assignedStaffName ? 'Chưa phân công' : order.assignedStaffName}</div>
                                            <div><small class="text-secondary">Shipper:</small> ${empty order.shipperName ? 'Chưa phân công' : order.shipperName}</div>
                                        </td>
                                        <td><fmt:formatNumber value="${order.totalAmount}" type="number" maxFractionDigits="0"/> ₫</td>
                                        <td class="text-end table-actions">
                                            <a class="btn btn-sm btn-outline-primary admin-eye-button"
                                               href="${pageContext.request.contextPath}/admin/orders/detail?id=${order.orderID}"
                                               title="Xem chi tiết"
                                               aria-label="Xem chi tiết ${order.orderCode}">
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
                    <div class="card-body text-center py-5">
                        <i class="bi bi-receipt fs-1 text-secondary"></i>
                        <p class="mt-2 mb-0">Không có đơn hàng phù hợp.</p>
                    </div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
