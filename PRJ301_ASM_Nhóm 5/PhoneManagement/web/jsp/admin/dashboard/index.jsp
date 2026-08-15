<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Bảng điều khiển"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="dashboard"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid">
            <div class="row">
                <div class="col-sm-6">
                    <h3 class="mb-0">Bảng điều khiển - <jsp:include page="/jsp/common/role-label.jsp"><jsp:param name="value" value="${sessionScope.account.roleName}"/></jsp:include></h3>
                </div>
                <div class="col-sm-6">
                    <ol class="breadcrumb float-sm-end">
                        <li class="breadcrumb-item active" aria-current="page">Bảng điều khiển</li>
                    </ol>
                </div>
            </div>
        </div>
    </div>

    <div class="app-content">
        <div class="container-fluid">
            <div class="row">
                <c:choose>
                    <c:when test="${sessionScope.account.roleName == 'Staff'}">
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-primary">
                                <div class="inner"><h3>${stats.totalOrders}</h3><p>Tổng đơn hàng</p></div>
                                <i class="small-box-icon bi bi-receipt"></i>
                            </div>
                        </div>
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-warning">
                                <div class="inner"><h3>${stats.pendingOrders}</h3><p>Đơn cần xử lý</p></div>
                                <i class="small-box-icon bi bi-hourglass-split"></i>
                            </div>
                        </div>
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-success">
                                <div class="inner"><h3>${stats.totalCustomers}</h3><p>Khách hàng</p></div>
                                <i class="small-box-icon bi bi-people"></i>
                            </div>
                        </div>
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-info">
                                <div class="inner"><h3>${stats.completedOrders}</h3><p>Đơn hoàn tất</p></div>
                                <i class="small-box-icon bi bi-check2-circle"></i>
                            </div>
                        </div>
                    </c:when>
                    <c:when test="${sessionScope.account.roleName == 'Shipper'}">
                        <div class="col-lg-4 col-6">
                            <div class="small-box text-bg-primary">
                                <div class="inner"><h3>${stats.shippingOrders}</h3><p>Đơn cần giao</p></div>
                                <i class="small-box-icon bi bi-truck"></i>
                            </div>
                        </div>
                        <div class="col-lg-4 col-6">
                            <div class="small-box text-bg-success">
                                <div class="inner"><h3>${stats.deliveredOrders}</h3><p>Chờ khách xác nhận</p></div>
                                <i class="small-box-icon bi bi-check2-circle"></i>
                            </div>
                        </div>
                        <div class="col-lg-4 col-12">
                            <div class="small-box text-bg-warning">
                                <div class="inner"><h3>${stats.completedOrders}</h3><p>Đơn hoàn tất</p></div>
                                <i class="small-box-icon bi bi-stars"></i>
                            </div>
                        </div>
                    </c:when>
                    <c:when test="${sessionScope.account.roleName == 'Marketer'}">
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-primary">
                                <div class="inner"><h3>${stats.activeBanners}</h3><p>Banner đang bật</p></div>
                                <i class="small-box-icon bi bi-images"></i>
                            </div>
                        </div>
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-success">
                                <div class="inner"><h3>${stats.activePromotions}</h3><p>Khuyến mãi đang chạy</p></div>
                                <i class="small-box-icon bi bi-percent"></i>
                            </div>
                        </div>
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-info">
                                <div class="inner"><h3>${stats.activeVouchers}</h3><p>Voucher đang dùng</p></div>
                                <i class="small-box-icon bi bi-ticket-perforated"></i>
                            </div>
                        </div>
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-warning">
                                <div class="inner"><h3>${stats.pendingReviews}</h3><p>Đánh giá đang hiển thị</p></div>
                                <i class="small-box-icon bi bi-chat-square-heart"></i>
                            </div>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-primary">
                                <div class="inner"><h3><fmt:formatNumber value="${stats.revenue}" type="number" maxFractionDigits="0"/> ₫</h3><p>Doanh thu hoàn tất</p></div>
                                <i class="small-box-icon bi bi-cash-stack"></i>
                            </div>
                        </div>
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-success">
                                <div class="inner"><h3>${stats.totalCustomers}</h3><p>Khách hàng</p></div>
                                <i class="small-box-icon bi bi-people"></i>
                            </div>
                        </div>
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-warning">
                                <div class="inner"><h3>${stats.totalEmployees}</h3><p>Nhân sự vận hành</p></div>
                                <i class="small-box-icon bi bi-person-badge"></i>
                            </div>
                        </div>
                        <div class="col-lg-3 col-6">
                            <div class="small-box text-bg-danger">
                                <div class="inner"><h3>${stats.lowStockVariants}</h3><p>Cảnh báo kho</p></div>
                                <i class="small-box-icon bi bi-box-seam"></i>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="row g-3 mb-3">
                <c:choose>
                    <c:when test="${sessionScope.account.roleName == 'Marketer'}">
                    <div class="col-xl-5">
                        <div class="card content-card report-chart-card h-100">
                            <div class="card-header">
                                <h3 class="card-title mb-0"><i class="bi bi-megaphone me-1"></i> Tài sản marketing đang hoạt động</h3>
                            </div>
                            <div class="card-body">
                                <div class="report-chart-wrap report-chart-wrap-sm">
                                    <canvas id="dashboardMarketingChart" class="report-chart-canvas"></canvas>
                                </div>
                                <div id="dashboardMarketingData" class="report-data">
                                    <c:forEach var="item" items="${marketingOverviewData}">
                                        <span data-value="${item.Total}"><c:out value="${item.Label}"/></span>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-xl-7">
                        <div class="card content-card h-100">
                            <div class="card-header">
                                <h3 class="card-title mb-0"><i class="bi bi-list-check me-1"></i> Việc marketing cần theo dõi</h3>
                            </div>
                            <div class="card-body p-0">
                                <div class="table-responsive">
                                    <table class="table table-striped align-middle mb-0 admin-dashboard-work-table">
                                        <thead>
                                            <tr>
                                                <th>Hạng mục</th>
                                                <th>Trạng thái</th>
                                                <th class="text-end">Chỉ số</th>
                                                <th>Ghi chú</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="item" items="${marketingTaskItems}">
                                                <tr>
                                                    <td>
                                                        <div class="fw-semibold"><c:out value="${item.Title}"/></div>
                                                        <small class="text-secondary"><c:out value="${item.Area}"/></small>
                                                    </td>
                                                    <td><span class="admin-status-badge admin-status-neutral"><c:out value="${item.Status}"/></span></td>
                                                    <td class="text-end fw-bold"><fmt:formatNumber value="${item.Value}" type="number" maxFractionDigits="0"/></td>
                                                    <td class="text-secondary"><c:out value="${item.Note}"/></td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                                <c:if test="${empty marketingTaskItems}">
                                    <div class="p-4 text-center text-secondary">Chưa có chiến dịch cần theo dõi.</div>
                                </c:if>
                            </div>
                        </div>
                    </div>
                    </c:when>
                    <c:when test="${sessionScope.account.roleName == 'Admin'}">
                    <div class="col-xl-8">
                        <div class="card content-card report-chart-card">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <h3 class="card-title mb-0"><i class="bi bi-graph-up-arrow me-1"></i> Doanh thu và đơn 7 ngày</h3>
                                <span class="badge text-bg-primary">Theo ngày</span>
                            </div>
                            <div class="card-body">
                                <div class="report-chart-wrap">
                                    <canvas id="dashboardTrendChart" class="report-chart-canvas"></canvas>
                                </div>
                                <div id="dashboardTrendData" class="report-data">
                                    <c:forEach var="item" items="${dashboardTrendData}">
                                        <span data-value="${item.Revenue}" data-subvalue="${item.Orders}"><c:out value="${item.Label}"/></span>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-xl-4">
                        <div class="card content-card report-chart-card">
                            <div class="card-header">
                                <h3 class="card-title mb-0"><i class="bi bi-speedometer2 me-1"></i> Sức khỏe hệ thống</h3>
                            </div>
                            <div class="card-body">
                                <div class="report-chart-wrap report-chart-wrap-sm">
                                    <canvas id="dashboardAdminHealthChart" class="report-chart-canvas"></canvas>
                                </div>
                                <div id="dashboardAdminHealthData" class="report-data">
                                    <c:forEach var="item" items="${adminHealthData}">
                                        <span data-value="${item.Total}"><c:out value="${item.Label}"/></span>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-xl-12">
                        <div class="card content-card h-100">
                            <div class="card-header">
                                <h3 class="card-title mb-0"><i class="bi bi-exclamation-triangle me-1"></i> Cảnh báo vận hành</h3>
                            </div>
                            <div class="card-body p-0">
                                <div class="table-responsive">
                                    <table class="table table-striped align-middle mb-0 admin-dashboard-work-table">
                                        <thead>
                                            <tr>
                                                <th>Khu vực</th>
                                                <th>Trạng thái</th>
                                                <th class="text-end">Chỉ số</th>
                                                <th>Ghi chú</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="item" items="${adminAlertItems}">
                                                <tr>
                                                    <td>
                                                        <div class="fw-semibold"><c:out value="${item.Title}"/></div>
                                                        <small class="text-secondary"><c:out value="${item.Area}"/></small>
                                                    </td>
                                                    <td><span class="admin-status-badge admin-status-neutral"><c:out value="${item.Status}"/></span></td>
                                                    <td class="text-end fw-bold">
                                                        <c:choose>
                                                            <c:when test="${item.Area == 'Thanh toán'}">
                                                                <fmt:formatNumber value="${item.Value}" type="number" maxFractionDigits="0"/> ₫
                                                            </c:when>
                                                            <c:otherwise>
                                                                <fmt:formatNumber value="${item.Value}" type="number" maxFractionDigits="0"/>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td class="text-secondary"><c:out value="${item.Note}"/></td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                                <c:if test="${empty adminAlertItems}">
                                    <div class="p-4 text-center text-secondary">Hệ thống chưa có cảnh báo cần xử lý.</div>
                                </c:if>
                            </div>
                        </div>
                    </div>
                    </c:when>
                    <c:otherwise>
                    <div class="col-xl-8">
                        <div class="card content-card report-chart-card">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <h3 class="card-title mb-0"><i class="bi bi-graph-up-arrow me-1"></i> Xu hướng 7 ngày gần đây</h3>
                                <span class="badge text-bg-primary">Theo ngày</span>
                            </div>
                            <div class="card-body">
                                <div class="report-chart-wrap">
                                    <canvas id="dashboardTrendChart" class="report-chart-canvas"></canvas>
                                </div>
                                <div id="dashboardTrendData" class="report-data">
                                    <c:forEach var="item" items="${dashboardTrendData}">
                                        <span data-value="${item.Revenue}" data-subvalue="${item.Orders}"><c:out value="${item.Label}"/></span>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-xl-4">
                        <div class="card content-card report-chart-card">
                            <div class="card-header">
                                <h3 class="card-title mb-0"><i class="bi bi-pie-chart me-1"></i> Trạng thái đơn hàng</h3>
                            </div>
                            <div class="card-body">
                                <div class="report-chart-wrap report-chart-wrap-sm">
                                    <canvas id="dashboardStatusChart" class="report-chart-canvas"></canvas>
                                </div>
                                <div id="dashboardStatusData" class="report-data">
                                    <c:forEach var="item" items="${dashboardStatusData}">
                                        <span data-value="${item.Total}" data-subvalue="${item.Amount}"><c:out value="${item.Label}"/></span>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-xl-12">
                    <div class="card content-card h-100">
                        <div class="card-header">
                            <h3 class="card-title mb-0">
                                <i class="bi bi-list-check me-1"></i>
                                <c:choose>
                                    <c:when test="${sessionScope.account.roleName == 'Shipper'}">Đơn giao cần theo dõi</c:when>
                                    <c:when test="${sessionScope.account.roleName == 'Staff'}">Đơn cần xử lý</c:when>
                                    <c:otherwise>Hoạt động cần theo dõi</c:otherwise>
                                </c:choose>
                            </h3>
                        </div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-striped align-middle mb-0 admin-dashboard-work-table">
                                    <thead>
                                        <tr>
                                            <th>Mã / Tên</th>
                                            <th>Trạng thái</th>
                                            <th class="text-end">Giá trị</th>
                                            <th>Ghi chú</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="item" items="${dashboardWorkItems}">
                                            <tr>
                                                <td class="fw-semibold">${item.OrderCode}</td>
                                                <td><span class="admin-status-badge admin-status-neutral">${item.OrderStatus}</span></td>
                                                <td class="text-end fw-bold">
                                                    <fmt:formatNumber value="${item.TotalAmount}" type="number" maxFractionDigits="0"/> ₫
                                                </td>
                                                <td class="text-secondary">${empty item.CarrierName ? item.CreatedAt : item.CarrierName}</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                            <c:if test="${empty dashboardWorkItems}">
                                <div class="p-4 text-center text-secondary">Chưa có dữ liệu cần theo dõi.</div>
                            </c:if>
                        </div>
                    </div>
                </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="card content-card">
                <div class="card-header">
                    <h3 class="card-title">Trạng thái luồng chính</h3>
                </div>
                <div class="card-body">
                    <p class="mb-3">Tài khoản hiện tại: <b>${sessionScope.account.fullName}</b> (<jsp:include page="/jsp/common/role-label.jsp"><jsp:param name="value" value="${sessionScope.account.roleName}"/></jsp:include>)</p>
                    <div class="d-flex flex-wrap gap-2">
                        <c:if test="${sessionScope.account.roleName == 'Admin'}">
                            <a href="${pageContext.request.contextPath}/admin/products" class="btn btn-primary">
                                <i class="bi bi-phone me-1"></i> Cửa hàng
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/imports" class="btn btn-outline-primary">
                                <i class="bi bi-box-arrow-in-down me-1"></i> Kho hàng
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/reports" class="btn btn-outline-success">
                                <i class="bi bi-graph-up-arrow me-1"></i> Báo cáo tổng quan
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-outline-warning">
                                <i class="bi bi-receipt me-1"></i> Điều phối đơn hàng
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/customers" class="btn btn-outline-primary">
                                <i class="bi bi-people me-1"></i> Quản lý khách hàng
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/employees" class="btn btn-outline-dark">
                                <i class="bi bi-person-badge me-1"></i> Nhân viên
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/activity-logs" class="btn btn-outline-secondary">
                                <i class="bi bi-clipboard-data me-1"></i> Nhật ký hệ thống
                            </a>
                        </c:if>
                        <c:if test="${sessionScope.account.roleName == 'Staff'}">
                            <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-primary">
                                <i class="bi bi-receipt me-1"></i> Quản lý đơn hàng
                            </a>
                        </c:if>
                        <c:if test="${sessionScope.account.roleName == 'Shipper'}">
                            <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-primary">
                                <i class="bi bi-truck me-1"></i> Đơn cần giao
                            </a>
                        </c:if>
                        <c:if test="${sessionScope.account.roleName == 'Marketer'}">
                            <a href="${pageContext.request.contextPath}/admin/banners" class="btn btn-primary">
                                <i class="bi bi-images me-1"></i> Banner
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/promotions" class="btn btn-outline-primary">
                                <i class="bi bi-percent me-1"></i> Khuyến mãi
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/vouchers" class="btn btn-outline-success">
                                <i class="bi bi-ticket-perforated me-1"></i> Voucher
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/reviews" class="btn btn-outline-warning">
                                <i class="bi bi-chat-square-heart me-1"></i> Quản lý đánh giá
                            </a>
                        </c:if>
                        <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-secondary">
                            <i class="bi bi-shop me-1"></i> Xem trang bán hàng
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<script src="${pageContext.request.contextPath}/assets/vendor/chartjs/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/app/js/admin-dashboard.js?v=20260711-role-dashboard-2"></script>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
