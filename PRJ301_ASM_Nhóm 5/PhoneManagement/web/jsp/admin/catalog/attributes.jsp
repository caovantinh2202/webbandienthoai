<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp"><jsp:param name="pageTitle" value="Thuộc tính sản phẩm"/></jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"><jsp:param name="activeMenu" value="attributes"/></jsp:include>
<main class="app-main">
    <div class="app-content-header"><div class="container-fluid"><h3 class="mb-0">Thuộc tính sản phẩm</h3></div></div>
    <div class="app-content"><div class="container-fluid">
        <jsp:include page="/jsp/admin/components/list-summary.jsp">
            <jsp:param name="title" value="Danh sách thuộc tính"/>
            <jsp:param name="description" value="Tạo thuộc tính động để biến thể linh hoạt theo từng ngành hàng."/>
            <jsp:param name="hint" value="Tạo thuộc tính trước, thêm giá trị sau, rồi gán cho danh mục."/>
            <jsp:param name="icon" value="bi-ui-checks-grid"/>
            <jsp:param name="addUrl" value="/admin/attributes/new"/>
            <jsp:param name="addLabel" value="Thêm thuộc tính"/>
        </jsp:include>
        <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/attributes">
            <div class="row g-3 align-items-end">
                <div class="col-md-4"><label class="form-label">Tìm kiếm</label><input class="form-control" name="keyword" value="${param.keyword}" placeholder="Tên thuộc tính, mô tả"></div>
                <div class="col-md-2"><label class="form-label">Trạng thái</label><select class="form-select" name="status"><option value="">Tất cả</option><option value="1" ${param.status == '1' ? 'selected' : ''}>Đang dùng</option><option value="0" ${param.status == '0' ? 'selected' : ''}>Tạm tắt</option></select></div>
                <div class="col-md-2"><label class="form-label">Sắp xếp</label><select class="form-select" name="sort"><option value="name" ${pageData.sort == 'name' ? 'selected' : ''}>Tên</option><option value="values" ${pageData.sort == 'values' ? 'selected' : ''}>Số giá trị</option><option value="status" ${pageData.sort == 'status' ? 'selected' : ''}>Trạng thái</option></select></div>
                <div class="col-md-2"><label class="form-label">Chiều</label><select class="form-select" name="direction"><option value="asc" ${pageData.direction != 'desc' ? 'selected' : ''}>Tăng dần</option><option value="desc" ${pageData.direction == 'desc' ? 'selected' : ''}>Giảm dần</option></select></div>
                <div class="col-md-2 d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button></div>
            </div>
        </form>
        <div class="card content-card">
            <div class="card-header d-flex justify-content-between align-items-center"><h3 class="card-title">Danh sách thuộc tính</h3><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/attribute-values">Quản lý giá trị</a></div>
            <div class="card-body p-0"><div class="table-responsive"><table class="table table-striped align-middle mb-0">
                <thead><tr><th>Tên thuộc tính</th><th>Mô tả</th><th>Số giá trị</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
                <tbody><c:forEach var="item" items="${pageData.items}"><tr>
                    <td class="fw-semibold">${item.AttributeName}</td><td>${item.Description}</td><td>${item.ValueCount}</td>
                    <td><span class="badge ${item.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">${item.IsActive ? 'Đang dùng' : 'Tạm tắt'}</span></td>
                    <td class="text-end table-actions"><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/attributes/edit?id=${item.AttributeID}"><i class="bi bi-pencil"></i></a><a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/admin/attribute-values?attributeID=${item.AttributeID}"><i class="bi bi-list-ul"></i></a><form class="d-inline" action="${pageContext.request.contextPath}/admin/attributes/delete" method="post" onsubmit="return confirm('Xóa thuộc tính này?')"><input type="hidden" name="id" value="${item.AttributeID}"><button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-trash"></i></button></form></td>
                </tr></c:forEach></tbody>
            </table></div></div>
            <c:if test="${empty pageData.items}"><div class="card-body text-center text-secondary">Không có thuộc tính phù hợp.</div></c:if>
            <jsp:include page="/jsp/admin/components/pagination.jsp"/>
        </div>
    </div></div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
