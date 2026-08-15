<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/admin/layout/header.jsp"><jsp:param name="pageTitle" value="Banner"/></jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"><jsp:param name="activeMenu" value="banners"/></jsp:include>
<main class="app-main">
    <div class="app-content-header"><div class="container-fluid"><h3 class="mb-0">Banner</h3></div></div>
    <div class="app-content"><div class="container-fluid">
        <jsp:include page="/jsp/admin/components/list-summary.jsp">
            <jsp:param name="title" value="Quản lý banner"/>
            <jsp:param name="description" value="Thiết lập hình ảnh quảng bá, link điều hướng và lịch hiển thị trên web khách hàng."/>
            <jsp:param name="addUrl" value="/admin/banners/new"/>
            <jsp:param name="addLabel" value="Thêm banner"/>
        </jsp:include>
        <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/banners">
            <div class="row g-3 align-items-end">
                <div class="col-md-4"><label class="form-label">Tìm kiếm</label><input class="form-control" name="keyword" value="${param.keyword}" placeholder="Tiêu đề, mô tả, link"></div>
                <div class="col-md-2"><label class="form-label">Vị trí</label><select class="form-select" name="position"><option value="">Tất cả</option><option value="HOME_TOP" ${param.position == 'HOME_TOP' ? 'selected' : ''}>Đầu trang chủ</option><option value="HOME_OFFER" ${param.position == 'HOME_OFFER' ? 'selected' : ''}>Ưu đãi trang chủ</option><option value="HOME_MIDDLE" ${param.position == 'HOME_MIDDLE' ? 'selected' : ''}>Giữa trang chủ</option><option value="SHOP_TOP" ${param.position == 'SHOP_TOP' ? 'selected' : ''}>Đầu trang cửa hàng</option></select></div>
                <div class="col-md-2"><label class="form-label">Trạng thái</label><select class="form-select" name="status"><option value="">Tất cả</option><option value="live" ${param.status == 'live' ? 'selected' : ''}>Đang hiển thị</option><option value="upcoming" ${param.status == 'upcoming' ? 'selected' : ''}>Sắp chạy</option><option value="expired" ${param.status == 'expired' ? 'selected' : ''}>Hết lịch</option><option value="1" ${param.status == '1' ? 'selected' : ''}>Đang bật</option><option value="0" ${param.status == '0' ? 'selected' : ''}>Đang tắt</option></select></div>
                <div class="col-md-2"><label class="form-label">Sắp xếp</label><select class="form-select" name="sort"><option value="display" ${pageData.sort == 'display' ? 'selected' : ''}>Thứ tự</option><option value="title" ${pageData.sort == 'title' ? 'selected' : ''}>Tiêu đề</option><option value="created" ${pageData.sort == 'created' ? 'selected' : ''}>Mới nhất</option></select></div>
                <div class="col-md-2 d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button></div>
            </div>
        </form>
        <div class="card content-card">
            <div class="card-header"><h3 class="card-title">Danh sách banner</h3></div>
            <div class="card-body p-0"><div class="table-responsive"><table class="table table-striped align-middle mb-0">
                <thead><tr><th>Ảnh</th><th>Nội dung</th><th>Áp dụng</th><th>Vị trí</th><th>Thứ tự</th><th>Lịch</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
                <tbody><c:forEach var="item" items="${pageData.items}"><tr>
                    <td><img class="admin-thumb" src="${pageContext.request.contextPath}/assets/client/img/${item.ImageUrl}" alt="${item.Title}"></td>
                    <td><div class="fw-semibold">${item.Title}</div><small class="text-secondary">${item.Subtitle}</small><c:if test="${not empty item.LinkUrl}"><div><small>${item.LinkUrl}</small></div></c:if></td>
                    <td>
                        <c:choose>
                            <c:when test="${empty item.LinkUrl or item.LinkUrl == '/products'}"><span class="badge text-bg-light">Tất cả sản phẩm</span></c:when>
                            <c:when test="${fn:contains(item.LinkUrl, 'variantID=')}"><span class="badge text-bg-info">Biến thể</span></c:when>
                            <c:when test="${fn:contains(item.LinkUrl, '/product-detail')}"><span class="badge text-bg-primary">Sản phẩm</span></c:when>
                            <c:when test="${fn:contains(item.LinkUrl, 'categoryID=')}"><span class="badge text-bg-success">Danh mục</span></c:when>
                            <c:when test="${fn:contains(item.LinkUrl, 'brandID=')}"><span class="badge text-bg-warning">Thương hiệu</span></c:when>
                            <c:otherwise><span class="badge text-bg-secondary">Liên kết</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${item.Position == 'HOME_TOP'}">Đầu trang chủ</c:when>
                            <c:when test="${item.Position == 'HOME_OFFER'}">Ưu đãi trang chủ</c:when>
                            <c:when test="${item.Position == 'HOME_MIDDLE'}">Giữa trang chủ</c:when>
                            <c:when test="${item.Position == 'SHOP_TOP'}">Đầu trang cửa hàng</c:when>
                            <c:otherwise>${item.Position}</c:otherwise>
                        </c:choose>
                    </td>
                    <td><span class="admin-order-pill">${item.DisplayOrder}</span></td>
                    <td>
                        <div class="admin-time-range">
                            <div><i class="bi bi-calendar-check-fill text-success"></i><span><fmt:formatDate value="${item.StartAt}" pattern="HH:mm dd/MM/yyyy"/></span></div>
                            <div><i class="bi bi-calendar-x-fill text-danger"></i><span><fmt:formatDate value="${item.EndAt}" pattern="HH:mm dd/MM/yyyy"/></span></div>
                        </div>
                    </td>
                    <td><span class="badge ${empty item.RuntimeStatusClass ? (item.IsActive ? 'text-bg-success' : 'text-bg-secondary') : item.RuntimeStatusClass}">${empty item.RuntimeStatus ? (item.IsActive ? 'Đang bật' : 'Đang tắt') : item.RuntimeStatus}</span></td>
                    <td class="text-end table-actions">
                        <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/banners/edit?id=${item.BannerID}"><i class="bi bi-pencil"></i></a>
                        <form class="d-inline" action="${pageContext.request.contextPath}/admin/banners/delete" method="post" onsubmit="return confirm('Xóa banner này?')"><input type="hidden" name="id" value="${item.BannerID}"><button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-trash"></i></button></form>
                    </td>
                </tr></c:forEach></tbody>
            </table></div></div>
            <c:if test="${empty pageData.items}"><div class="card-body text-center text-secondary">Không có banner phù hợp.</div></c:if>
            <jsp:include page="/jsp/admin/components/pagination.jsp"/>
        </div>
    </div></div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
