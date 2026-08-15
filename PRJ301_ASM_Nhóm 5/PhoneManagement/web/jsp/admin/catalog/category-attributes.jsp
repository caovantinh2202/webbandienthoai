<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp"><jsp:param name="pageTitle" value="Gán thuộc tính danh mục"/></jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"><jsp:param name="activeMenu" value="category-attributes"/></jsp:include>
<main class="app-main">
    <div class="app-content-header"><div class="container-fluid"><h3 class="mb-0">Gán thuộc tính cho danh mục</h3></div></div>
    <div class="app-content"><div class="container-fluid">
        <jsp:include page="/jsp/admin/components/list-summary.jsp">
            <jsp:param name="title" value="Danh sách gán thuộc tính"/>
            <jsp:param name="description" value="Quy định danh mục nào dùng các thuộc tính nào khi tạo biến thể."/>
            <jsp:param name="hint" value="Gán đúng danh mục giúp form biến thể gọn và tránh chọn nhầm option."/>
            <jsp:param name="icon" value="bi-link-45deg"/>
            <jsp:param name="addUrl" value="/admin/category-attributes/new"/>
            <jsp:param name="addLabel" value="Gán thuộc tính"/>
        </jsp:include>
        <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/category-attributes">
            <div class="row g-3 align-items-end">
                <div class="col-md-4"><label class="form-label">Tìm kiếm</label><input class="form-control" name="keyword" value="${param.keyword}" placeholder="Danh mục hoặc thuộc tính"></div>
                <div class="col-md-3"><label class="form-label">Danh mục</label><select class="form-select" name="categoryID"><option value="">Tất cả</option><c:forEach var="option" items="${categoryOptions}"><option value="${option.id}" ${param.categoryID == option.id ? 'selected' : ''}>${option.name}</option></c:forEach></select></div>
                <div class="col-md-2"><label class="form-label">Sắp xếp</label><select class="form-select" name="sort"><option value="category" ${pageData.sort == 'category' ? 'selected' : ''}>Danh mục</option><option value="attribute" ${pageData.sort == 'attribute' ? 'selected' : ''}>Thuộc tính</option><option value="display" ${pageData.sort == 'display' ? 'selected' : ''}>Thứ tự</option></select></div>
                <div class="col-md-1"><label class="form-label">Chiều</label><select class="form-select" name="direction"><option value="asc" ${pageData.direction != 'desc' ? 'selected' : ''}>A-Z</option><option value="desc" ${pageData.direction == 'desc' ? 'selected' : ''}>Z-A</option></select></div>
                <div class="col-md-2 d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button></div>
            </div>
        </form>
        <div class="card content-card">
            <div class="card-header"><h3 class="card-title">Danh sách gán thuộc tính</h3></div>
            <div class="card-body p-0"><div class="table-responsive"><table class="table table-striped align-middle mb-0">
                <thead><tr><th>Danh mục</th><th>Thuộc tính</th><th>Bắt buộc</th><th>Thứ tự</th><th class="text-end">Thao tác</th></tr></thead>
                <tbody><c:forEach var="item" items="${pageData.items}"><tr>
                    <td>${item.CategoryName}</td><td class="fw-semibold">${item.AttributeName}</td><td><span class="badge ${item.IsRequired ? 'text-bg-warning' : 'text-bg-secondary'}">${item.IsRequired ? 'Có' : 'Không'}</span></td><td>${item.DisplayOrder}</td>
                    <td class="text-end table-actions"><form class="d-inline" action="${pageContext.request.contextPath}/admin/category-attributes/delete" method="post" onsubmit="return confirm('Gỡ thuộc tính khỏi danh mục?')"><input type="hidden" name="id" value="${item.CategoryAttributeID}"><button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-trash"></i></button></form></td>
                </tr></c:forEach></tbody>
            </table></div></div>
            <c:if test="${empty pageData.items}"><div class="card-body text-center text-secondary">Chưa có gán thuộc tính phù hợp.</div></c:if>
            <jsp:include page="/jsp/admin/components/pagination.jsp"/>
        </div>
    </div></div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
