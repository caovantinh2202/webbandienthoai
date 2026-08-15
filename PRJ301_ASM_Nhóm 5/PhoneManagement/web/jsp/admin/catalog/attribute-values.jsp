<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp"><jsp:param name="pageTitle" value="Giá trị thuộc tính"/></jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"><jsp:param name="activeMenu" value="attribute-values"/></jsp:include>
<main class="app-main">
    <div class="app-content-header"><div class="container-fluid"><h3 class="mb-0">Giá trị thuộc tính</h3></div></div>
    <div class="app-content"><div class="container-fluid">
        <jsp:include page="/jsp/admin/components/list-summary.jsp">
            <jsp:param name="title" value="Danh sách giá trị thuộc tính"/>
            <jsp:param name="description" value="Quản lý các option như 128GB, Đen, 45mm để gắn vào biến thể."/>
            <jsp:param name="hint" value="Giá trị nên ngắn và nhất quán để tên biến thể dễ đọc."/>
            <jsp:param name="icon" value="bi-list-ul"/>
            <jsp:param name="addUrl" value="/admin/attribute-values/new"/>
            <jsp:param name="addLabel" value="Thêm giá trị"/>
        </jsp:include>
        <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/attribute-values">
            <div class="row g-3 align-items-end">
                <div class="col-md-3"><label class="form-label">Tìm kiếm</label><input class="form-control" name="keyword" value="${param.keyword}" placeholder="Giá trị hoặc thuộc tính"></div>
                <div class="col-md-3"><label class="form-label">Thuộc tính</label><select class="form-select" name="attributeID"><option value="">Tất cả</option><c:forEach var="option" items="${attributeOptions}"><option value="${option.id}" ${param.attributeID == option.id ? 'selected' : ''}>${option.name}</option></c:forEach></select></div>
                <div class="col-md-2"><label class="form-label">Trạng thái</label><select class="form-select" name="status"><option value="">Tất cả</option><option value="1" ${param.status == '1' ? 'selected' : ''}>Đang dùng</option><option value="0" ${param.status == '0' ? 'selected' : ''}>Tạm tắt</option></select></div>
                <div class="col-md-2"><label class="form-label">Sắp xếp</label><select class="form-select" name="sort"><option value="attribute" ${pageData.sort == 'attribute' ? 'selected' : ''}>Thuộc tính</option><option value="value" ${pageData.sort == 'value' ? 'selected' : ''}>Giá trị</option><option value="display" ${pageData.sort == 'display' ? 'selected' : ''}>Thứ tự</option></select></div>
                <div class="col-md-2 d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button></div>
            </div>
        </form>
        <div class="card content-card">
            <div class="card-header"><h3 class="card-title">Danh sách giá trị</h3></div>
            <div class="card-body p-0"><div class="table-responsive"><table class="table table-striped align-middle mb-0">
                <thead><tr><th>Thuộc tính</th><th>Giá trị</th><th>Thứ tự</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
                <tbody><c:forEach var="item" items="${pageData.items}"><tr>
                    <td>${item.AttributeName}</td><td class="fw-semibold">${item.ValueName}</td><td>${item.DisplayOrder}</td>
                    <td><span class="badge ${item.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">${item.IsActive ? 'Đang dùng' : 'Tạm tắt'}</span></td>
                    <td class="text-end table-actions"><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/attribute-values/edit?id=${item.AttributeValueID}"><i class="bi bi-pencil"></i></a><form class="d-inline" action="${pageContext.request.contextPath}/admin/attribute-values/delete" method="post" onsubmit="return confirm('Xóa giá trị này?')"><input type="hidden" name="id" value="${item.AttributeValueID}"><button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-trash"></i></button></form></td>
                </tr></c:forEach></tbody>
            </table></div></div>
            <c:if test="${empty pageData.items}"><div class="card-body text-center text-secondary">Không có giá trị phù hợp.</div></c:if>
            <jsp:include page="/jsp/admin/components/pagination.jsp"/>
        </div>
    </div></div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
