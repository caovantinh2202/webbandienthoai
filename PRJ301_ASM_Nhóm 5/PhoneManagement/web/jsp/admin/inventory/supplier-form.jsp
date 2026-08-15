<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty supplier ? 'Thêm nhà cung cấp' : 'Sửa nhà cung cấp'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="suppliers"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-truck"></i> ${empty supplier ? 'Thêm nhà cung cấp' : 'Sửa nhà cung cấp'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/suppliers">Quay lại danh sách</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin nhà cung cấp</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/suppliers/save" method="post">
                            <div class="card-body">
                                <input type="hidden" name="id" value="${supplier.SupplierID}">
                                <div class="mb-3">
                                    <label class="form-label required">Tên nhà cung cấp</label>
                                    <input class="form-control" name="supplierName" value="${supplier.SupplierName}" required>
                                </div>
                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label class="form-label">Người liên hệ</label>
                                        <input class="form-control" name="contactName" value="${supplier.ContactName}">
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Mã số thuế</label>
                                        <input class="form-control" name="taxCode" value="${supplier.TaxCode}">
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Số điện thoại</label>
                                        <input class="form-control" name="phone" value="${supplier.Phone}">
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Email</label>
                                        <input class="form-control" type="email" name="email" value="${supplier.Email}">
                                    </div>
                                    <div class="col-12">
                                        <label class="form-label">Địa chỉ</label>
                                        <textarea class="form-control" name="address" rows="3">${supplier.Address}</textarea>
                                    </div>
                                </div>
                                <div class="form-check form-switch mt-3">
                                    <input class="form-check-input" type="checkbox" name="active" id="supplierActive" ${empty supplier || supplier.IsActive ? 'checked' : ''}>
                                    <label class="form-check-label" for="supplierActive">Đang hợp tác</label>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu nhà cung cấp</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/suppliers">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Lưu đủ thông tin liên hệ để tạo phiếu nhập nhanh.</li>
                                <li>Tạm tắt nhà cung cấp nếu chưa còn hợp tác.</li>
                                <li>Mã số thuế giúp đối chiếu chứng từ nhập hàng.</li>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
