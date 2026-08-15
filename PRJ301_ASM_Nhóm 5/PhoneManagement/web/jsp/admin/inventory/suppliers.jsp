<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp"><jsp:param name="pageTitle" value="Nhà cung cấp"/></jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"><jsp:param name="activeMenu" value="suppliers"/></jsp:include>
<main class="app-main">
    <div class="app-content-header"><div class="container-fluid"><h3 class="mb-0">Nhà cung cấp</h3></div></div>
    <div class="app-content"><div class="container-fluid">
        <jsp:include page="/jsp/admin/components/list-summary.jsp">
            <jsp:param name="title" value="Danh sách nhà cung cấp"/>
            <jsp:param name="description" value="Quản lý nguồn nhập hàng, thông tin liên hệ và trạng thái hợp tác."/>
            <jsp:param name="hint" value="Tạo nhà cung cấp trước khi lập phiếu nhập kho."/>
            <jsp:param name="icon" value="bi-truck"/>
            <jsp:param name="addUrl" value="/admin/suppliers/new"/>
            <jsp:param name="addLabel" value="Thêm nhà cung cấp"/>
        </jsp:include>
        <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/suppliers">
            <div class="row g-3 align-items-end">
                <div class="col-md-4"><label class="form-label">Tìm kiếm</label><input class="form-control" name="keyword" value="${param.keyword}" placeholder="Tên, người liên hệ, SĐT, email, MST"></div>
                <div class="col-md-2"><label class="form-label">Trạng thái</label><select class="form-select" name="status"><option value="">Tất cả</option><option value="1" ${param.status == '1' ? 'selected' : ''}>Đang hợp tác</option><option value="0" ${param.status == '0' ? 'selected' : ''}>Tạm dừng</option></select></div>
                <div class="col-md-2"><label class="form-label">Sắp xếp</label><select class="form-select" name="sort"><option value="name" ${pageData.sort == 'name' ? 'selected' : ''}>Tên</option><option value="contact" ${pageData.sort == 'contact' ? 'selected' : ''}>Liên hệ</option><option value="status" ${pageData.sort == 'status' ? 'selected' : ''}>Trạng thái</option><option value="created" ${pageData.sort == 'created' ? 'selected' : ''}>Mới tạo</option></select></div>
                <div class="col-md-2"><label class="form-label">Chiều</label><select class="form-select" name="direction"><option value="asc" ${pageData.direction != 'desc' ? 'selected' : ''}>Tăng dần</option><option value="desc" ${pageData.direction == 'desc' ? 'selected' : ''}>Giảm dần</option></select></div>
                <div class="col-md-2 d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button></div>
            </div>
        </form>
        <div class="card content-card">
            <div class="card-header"><h3 class="card-title">Danh sách nhà cung cấp</h3></div>
            <div class="card-body p-0"><div class="table-responsive"><table class="table table-striped align-middle mb-0">
                <thead><tr><th>Nhà cung cấp</th><th>Liên hệ</th><th>MST</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
                <tbody><c:forEach var="item" items="${pageData.items}"><tr>
                    <td><div class="fw-semibold">${item.SupplierName}</div><small class="text-secondary">${item.Address}</small></td>
                    <td>${item.ContactName}<br><small>${item.Phone} ${item.Email}</small></td><td>${item.TaxCode}</td>
                    <td><span class="badge ${item.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">${item.IsActive ? 'Đang hợp tác' : 'Tạm dừng'}</span></td>
                    <td class="text-end table-actions"><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/suppliers/edit?id=${item.SupplierID}"><i class="bi bi-pencil"></i></a><form class="d-inline" action="${pageContext.request.contextPath}/admin/suppliers/delete" method="post" onsubmit="return confirm('Xóa nhà cung cấp này?')"><input type="hidden" name="id" value="${item.SupplierID}"><button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-trash"></i></button></form></td>
                </tr></c:forEach></tbody>
            </table></div></div>
            <c:if test="${empty pageData.items}"><div class="card-body text-center text-secondary">Không có nhà cung cấp phù hợp.</div></c:if>
            <jsp:include page="/jsp/admin/components/pagination.jsp"/>
        </div>
    </div></div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
