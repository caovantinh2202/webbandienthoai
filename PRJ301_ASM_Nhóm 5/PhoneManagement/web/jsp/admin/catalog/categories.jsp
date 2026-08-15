<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Danh mục sản phẩm"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="categories"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header"><div class="container-fluid"><h3 class="mb-0">Danh mục sản phẩm</h3></div></div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Danh sách danh mục"/>
                <jsp:param name="description" value="Tổ chức sản phẩm theo nhóm để khách lọc và tìm nhanh hơn."/>
                <jsp:param name="hint" value="Dùng danh mục cha cho nhóm lớn như Điện thoại, Phụ kiện, Tablet."/>
                <jsp:param name="icon" value="bi-tags"/>
                <jsp:param name="addUrl" value="/admin/categories/new"/>
                <jsp:param name="addLabel" value="Thêm danh mục"/>
            </jsp:include>
            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/categories">
                <div class="row g-3 align-items-end">
                    <div class="col-md-4"><label class="form-label">Tìm kiếm</label><input class="form-control" name="keyword" value="${param.keyword}" placeholder="Tên, slug, mô tả"></div>
                    <div class="col-md-2"><label class="form-label">Trạng thái</label><select class="form-select" name="status"><option value="">Tất cả</option><option value="1" ${param.status == '1' ? 'selected' : ''}>Đang bật</option><option value="0" ${param.status == '0' ? 'selected' : ''}>Đang tắt</option></select></div>
                    <div class="col-md-2"><label class="form-label">Sắp xếp</label><select class="form-select" name="sort"><option value="display" ${pageData.sort == 'display' ? 'selected' : ''}>Thứ tự</option><option value="name" ${pageData.sort == 'name' ? 'selected' : ''}>Tên</option><option value="products" ${pageData.sort == 'products' ? 'selected' : ''}>Số sản phẩm</option><option value="status" ${pageData.sort == 'status' ? 'selected' : ''}>Trạng thái</option></select></div>
                    <div class="col-md-2"><label class="form-label">Chiều</label><select class="form-select" name="direction"><option value="asc" ${pageData.direction != 'desc' ? 'selected' : ''}>Tăng dần</option><option value="desc" ${pageData.direction == 'desc' ? 'selected' : ''}>Giảm dần</option></select></div>
                    <div class="col-md-2 d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button></div>
                </div>
            </form>
            <div class="card content-card">
                <div class="card-header"><h3 class="card-title">Danh sách danh mục</h3></div>
                <div class="card-body p-0"><div class="table-responsive"><table class="table table-striped align-middle mb-0">
                    <thead><tr><th>Tên</th><th>Danh mục cha</th><th>Sản phẩm</th><th>Thứ tự</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
                    <tbody>
                        <c:forEach var="item" items="${pageData.items}">
                            <tr>
                                <td><div class="fw-semibold">${item.CategoryName}</div><small class="text-secondary">${item.Slug}</small></td>
                                <td>${empty item.ParentCategoryName ? '-' : item.ParentCategoryName}</td>
                                <td>${item.ProductCount}</td>
                                <td>${item.DisplayOrder}</td>
                                <td><span class="badge ${item.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">${item.IsActive ? 'Đang bật' : 'Đang tắt'}</span></td>
                                <td class="text-end table-actions">
                                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/categories/edit?id=${item.CategoryID}"><i class="bi bi-pencil"></i></a>
                                    <form class="d-inline" action="${pageContext.request.contextPath}/admin/categories/delete" method="post" onsubmit="return confirm('Xóa danh mục này?')"><input type="hidden" name="id" value="${item.CategoryID}"><button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-trash"></i></button></form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table></div></div>
                <c:if test="${empty pageData.items}"><div class="card-body text-center text-secondary">Không có danh mục phù hợp.</div></c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
