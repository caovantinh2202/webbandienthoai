<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/admin/layout/header.jsp"><jsp:param name="pageTitle" value="Hãng sản xuất"/></jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"><jsp:param name="activeMenu" value="brands"/></jsp:include>
<main class="app-main">
    <div class="app-content-header"><div class="container-fluid"><h3 class="mb-0">Hãng sản xuất</h3></div></div>
    <div class="app-content"><div class="container-fluid">
        <jsp:include page="/jsp/admin/components/list-summary.jsp">
            <jsp:param name="title" value="Danh sách hãng"/>
            <jsp:param name="description" value="Quản lý thương hiệu để phân loại và lọc sản phẩm."/>
            <jsp:param name="hint" value="Tắt hãng nếu chưa muốn hiển thị sản phẩm của hãng đó."/>
            <jsp:param name="icon" value="bi-award"/>
            <jsp:param name="addUrl" value="/admin/brands/new"/>
            <jsp:param name="addLabel" value="Thêm hãng"/>
        </jsp:include>
        <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/brands">
            <div class="row g-3 align-items-end">
                <div class="col-md-4"><label class="form-label">Tìm kiếm</label><input class="form-control" name="keyword" value="${param.keyword}" placeholder="Tên hãng, mô tả"></div>
                <div class="col-md-2"><label class="form-label">Trạng thái</label><select class="form-select" name="status"><option value="">Tất cả</option><option value="1" ${param.status == '1' ? 'selected' : ''}>Đang bật</option><option value="0" ${param.status == '0' ? 'selected' : ''}>Đang tắt</option></select></div>
                <div class="col-md-2"><label class="form-label">Sắp xếp</label><select class="form-select" name="sort"><option value="name" ${pageData.sort == 'name' ? 'selected' : ''}>Tên</option><option value="products" ${pageData.sort == 'products' ? 'selected' : ''}>Số sản phẩm</option><option value="status" ${pageData.sort == 'status' ? 'selected' : ''}>Trạng thái</option></select></div>
                <div class="col-md-2"><label class="form-label">Chiều</label><select class="form-select" name="direction"><option value="asc" ${pageData.direction != 'desc' ? 'selected' : ''}>Tăng dần</option><option value="desc" ${pageData.direction == 'desc' ? 'selected' : ''}>Giảm dần</option></select></div>
                <div class="col-md-2 d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button></div>
            </div>
        </form>
        <div class="card content-card">
            <div class="card-header"><h3 class="card-title">Danh sách hãng</h3></div>
            <div class="card-body p-0"><div class="table-responsive"><table class="table table-striped align-middle mb-0">
                <thead><tr><th>Logo</th><th>Hãng</th><th>Mô tả</th><th>Sản phẩm</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
                <tbody><c:forEach var="item" items="${pageData.items}"><tr>
                    <td>
                        <span class="admin-brand-list-logo">
                            <c:choose>
                                <c:when test="${not empty item.LogoUrl && (fn:startsWith(item.LogoUrl, 'http://') || fn:startsWith(item.LogoUrl, 'https://') || fn:startsWith(item.LogoUrl, '/') || fn:startsWith(item.LogoUrl, 'data:'))}">
                                    <img src="${item.LogoUrl}" alt="${item.BrandName}" onerror="this.remove();">
                                </c:when>
                                <c:when test="${not empty item.LogoUrl}">
                                    <img src="${pageContext.request.contextPath}/assets/client/img/${item.LogoUrl}" alt="${item.BrandName}" onerror="this.remove();">
                                </c:when>
                            </c:choose>
                            <em>${fn:substring(item.BrandName, 0, 1)}</em>
                        </span>
                    </td>
                    <td class="fw-semibold">${item.BrandName}</td><td>${item.Description}</td><td>${item.ProductCount}</td>
                    <td><span class="badge ${item.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">${item.IsActive ? 'Đang bật' : 'Đang tắt'}</span></td>
                    <td class="text-end table-actions"><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/brands/edit?id=${item.BrandID}"><i class="bi bi-pencil"></i></a><form class="d-inline" action="${pageContext.request.contextPath}/admin/brands/delete" method="post" onsubmit="return confirm('Xóa hãng này?')"><input type="hidden" name="id" value="${item.BrandID}"><button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-trash"></i></button></form></td>
                </tr></c:forEach></tbody>
            </table></div></div>
            <c:if test="${empty pageData.items}"><div class="card-body text-center text-secondary">Không có hãng phù hợp.</div></c:if>
            <jsp:include page="/jsp/admin/components/pagination.jsp"/>
        </div>
    </div></div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
