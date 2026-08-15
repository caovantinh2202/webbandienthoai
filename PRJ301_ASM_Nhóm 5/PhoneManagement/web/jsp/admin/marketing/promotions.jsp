<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp"><jsp:param name="pageTitle" value="Khuyến mãi"/></jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"><jsp:param name="activeMenu" value="promotions"/></jsp:include>
<main class="app-main">
    <div class="app-content-header"><div class="container-fluid"><h3 class="mb-0">Khuyến mãi</h3></div></div>
    <div class="app-content"><div class="container-fluid">
        <jsp:include page="/jsp/admin/components/list-summary.jsp">
            <jsp:param name="title" value="Danh sách khuyến mãi"/>
            <jsp:param name="description" value="Gắn giảm giá theo toàn shop, danh mục, thương hiệu, sản phẩm hoặc biến thể."/>
            <jsp:param name="addUrl" value="/admin/promotions/new"/>
            <jsp:param name="addLabel" value="Thêm khuyến mãi"/>
        </jsp:include>
        <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/promotions">
            <div class="row g-3 align-items-end">
                <div class="col-md-4"><label class="form-label">Tìm kiếm</label><input class="form-control" name="keyword" value="${param.keyword}" placeholder="Tên khuyến mãi, sản phẩm, danh mục"></div>
                <div class="col-md-2"><label class="form-label">Loại áp dụng</label><select class="form-select" name="type"><option value="">Tất cả</option><option value="ALL" ${param.type == 'ALL' ? 'selected' : ''}>Toàn shop</option><option value="CATEGORY" ${param.type == 'CATEGORY' ? 'selected' : ''}>Danh mục</option><option value="BRAND" ${param.type == 'BRAND' ? 'selected' : ''}>Thương hiệu</option><option value="PRODUCT" ${param.type == 'PRODUCT' ? 'selected' : ''}>Sản phẩm</option><option value="VARIANT" ${param.type == 'VARIANT' ? 'selected' : ''}>Biến thể</option></select></div>
                <div class="col-md-2"><label class="form-label">Trạng thái</label><select class="form-select" name="status"><option value="">Tất cả</option><option value="active" ${param.status == 'active' ? 'selected' : ''}>Hoạt động</option><option value="expired" ${param.status == 'expired' ? 'selected' : ''}>Hết hạn</option><option value="paused" ${param.status == 'paused' ? 'selected' : ''}>Tạm ngưng</option></select></div>
                <div class="col-md-2"><label class="form-label">Sắp xếp</label><select class="form-select" name="sort"><option value="created" ${pageData.sort == 'created' ? 'selected' : ''}>Mới nhất</option><option value="name" ${pageData.sort == 'name' ? 'selected' : ''}>Tên</option><option value="value" ${pageData.sort == 'value' ? 'selected' : ''}>Giá trị</option></select></div>
                <div class="col-md-2 d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button></div>
            </div>
        </form>
        <div class="card content-card">
            <div class="card-header"><h3 class="card-title">Danh sách khuyến mãi</h3></div>
            <div class="card-body p-0"><div class="table-responsive"><table class="table table-striped align-middle mb-0">
                <thead><tr><th>Khuyến mãi</th><th>Áp dụng</th><th>Giảm giá</th><th>Thời gian</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
                <tbody><c:forEach var="item" items="${pageData.items}"><tr>
                    <td><div class="fw-semibold">${item.PromotionName}</div><small class="text-secondary">${item.Description}</small></td>
                    <td><span class="badge text-bg-info">${item.PromotionType}</span><br><small>${item.ProductName}${item.VariantName}${item.CategoryName}${item.BrandName}</small></td>
                    <td class="admin-marketing-discount"><c:choose><c:when test="${item.DiscountType == 'PERCENT'}"><i class="bi bi-percent"></i><fmt:formatNumber value="${item.DiscountValue}" maxFractionDigits="2"/>%</c:when><c:otherwise><i class="bi bi-cash-coin"></i><fmt:formatNumber value="${item.DiscountValue}" type="number" maxFractionDigits="0"/> ₫</c:otherwise></c:choose></td>
                    <td><div class="admin-time-range"><div><i class="bi bi-calendar-check-fill text-success"></i><span><fmt:formatDate value="${item.StartAt}" pattern="HH:mm dd/MM/yyyy"/></span></div><div><i class="bi bi-calendar-x-fill text-danger"></i><span><fmt:formatDate value="${item.EndAt}" pattern="HH:mm dd/MM/yyyy"/></span></div></div></td>
                    <td><c:choose><c:when test="${item.MarketingStatus == 'Expired'}"><span class="badge text-bg-danger">Hết hạn</span></c:when><c:when test="${item.MarketingStatus == 'Paused'}"><span class="badge text-bg-secondary">Tạm ngưng</span></c:when><c:otherwise><span class="badge text-bg-success">Hoạt động</span></c:otherwise></c:choose></td>
                    <td class="text-end table-actions"><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/promotions/edit?id=${item.PromotionID}"><i class="bi bi-pencil"></i></a><form class="d-inline" action="${pageContext.request.contextPath}/admin/promotions/delete" method="post" onsubmit="return confirm('Xóa khuyến mãi này?')"><input type="hidden" name="id" value="${item.PromotionID}"><button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-trash"></i></button></form></td>
                </tr></c:forEach></tbody>
            </table></div></div>
            <c:if test="${empty pageData.items}"><div class="card-body text-center text-secondary">Không có khuyến mãi phù hợp.</div></c:if>
            <jsp:include page="/jsp/admin/components/pagination.jsp"/>
        </div>
    </div></div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
