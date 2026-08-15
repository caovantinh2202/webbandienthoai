<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty specification ? 'Thêm thông số' : 'Sửa thông số'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="specifications"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-card-checklist"></i> ${empty specification ? 'Thêm thông số' : 'Sửa thông số'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/specifications">Quay lại danh sách</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin thông số</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/specifications/save" method="post">
                            <div class="card-body">
                                <input type="hidden" name="id" value="${specification.SpecificationID}">
                                <div class="mb-3">
                                    <label class="form-label required">Sản phẩm</label>
                                    <select class="form-select" name="productID" required>
                                        <c:forEach var="option" items="${productOptions}">
                                            <option value="${option.id}" ${specification.ProductID == option.id || param.productID == option.id ? 'selected' : ''}>${option.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label class="form-label">Nhóm thông số</label>
                                        <input class="form-control" name="specGroup" value="${specification.SpecGroup}" placeholder="Màn hình, Camera, Pin">
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label required">Tên thông số</label>
                                        <input class="form-control" name="specName" value="${specification.SpecName}" required>
                                    </div>
                                    <div class="col-md-9">
                                        <label class="form-label required">Giá trị</label>
                                        <textarea class="form-control" name="specValue" rows="4" required>${specification.SpecValue}</textarea>
                                    </div>
                                    <div class="col-md-3">
                                        <label class="form-label">Thứ tự</label>
                                        <input class="form-control" type="number" name="displayOrder" value="${empty specification ? 0 : specification.DisplayOrder}">
                                    </div>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu thông số</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/specifications">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Nhóm thông số giúp trang chi tiết dễ đọc.</li>
                                <li>Ví dụ: Màn hình, Hiệu năng, Camera, Pin.</li>
                                <li>Thông số càng rõ thì khách càng dễ so sánh sản phẩm.</li>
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
