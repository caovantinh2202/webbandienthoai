<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp"><jsp:param name="pageTitle" value="Thông số kỹ thuật"/></jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"><jsp:param name="activeMenu" value="specifications"/></jsp:include>
<main class="app-main">
    <div class="app-content-header"><div class="container-fluid"><h3 class="mb-0">Thông số kỹ thuật</h3></div></div>
    <div class="app-content"><div class="container-fluid">
        <jsp:include page="/jsp/admin/components/list-summary.jsp">
            <jsp:param name="title" value="Danh sách thông số"/>
            <jsp:param name="description" value="Bổ sung thông số chi tiết để khách hàng so sánh sản phẩm."/>
            <jsp:param name="hint" value="Nhóm thông số theo Màn hình, Camera, Pin để trang chi tiết dễ đọc."/>
            <jsp:param name="icon" value="bi-card-checklist"/>
            <jsp:param name="addUrl" value="/admin/specifications/new"/>
            <jsp:param name="addLabel" value="Thêm thông số"/>
        </jsp:include>
        <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/specifications">
            <div class="row g-3 align-items-end">
                <div class="col-md-4"><label class="form-label">Tìm kiếm</label><input class="form-control" name="keyword" value="${param.keyword}" placeholder="Tên thông số, giá trị"></div>
                <div class="col-md-3"><label class="form-label">Sản phẩm</label><select class="form-select" name="productID"><option value="">Tất cả</option><c:forEach var="option" items="${productOptions}"><option value="${option.id}" ${param.productID == option.id ? 'selected' : ''}>${option.name}</option></c:forEach></select></div>
                <div class="col-md-2"><label class="form-label">Sắp xếp</label><select class="form-select" name="sort"><option value="product" ${pageData.sort == 'product' ? 'selected' : ''}>Sản phẩm</option><option value="group" ${pageData.sort == 'group' ? 'selected' : ''}>Nhóm</option><option value="name" ${pageData.sort == 'name' ? 'selected' : ''}>Tên</option><option value="display" ${pageData.sort == 'display' ? 'selected' : ''}>Thứ tự</option></select></div>
                <div class="col-md-1"><label class="form-label">Chiều</label><select class="form-select" name="direction"><option value="asc" ${pageData.direction != 'desc' ? 'selected' : ''}>A-Z</option><option value="desc" ${pageData.direction == 'desc' ? 'selected' : ''}>Z-A</option></select></div>
                <div class="col-md-2 d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button></div>
            </div>
        </form>
        <div class="card content-card">
            <div class="card-header"><h3 class="card-title">Danh sách thông số</h3></div>
            <div class="card-body p-0"><div class="table-responsive"><table class="table table-striped align-middle mb-0">
                <thead><tr><th>Sản phẩm</th><th>Nhóm</th><th>Thông số</th><th>Giá trị</th><th>Thứ tự</th><th class="text-end">Thao tác</th></tr></thead>
                <tbody><c:forEach var="item" items="${pageData.items}"><tr>
                    <td>${item.ProductName}</td><td>${item.SpecGroup}</td><td class="fw-semibold">${item.SpecName}</td><td>${item.SpecValue}</td><td>${item.DisplayOrder}</td>
                    <td class="text-end table-actions"><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/specifications/edit?id=${item.SpecificationID}"><i class="bi bi-pencil"></i></a><form class="d-inline" action="${pageContext.request.contextPath}/admin/specifications/delete" method="post" onsubmit="return confirm('Xóa thông số này?')"><input type="hidden" name="id" value="${item.SpecificationID}"><button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-trash"></i></button></form></td>
                </tr></c:forEach></tbody>
            </table></div></div>
            <c:if test="${empty pageData.items}"><div class="card-body text-center text-secondary">Không có thông số phù hợp.</div></c:if>
            <jsp:include page="/jsp/admin/components/pagination.jsp"/>
        </div>
    </div></div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
