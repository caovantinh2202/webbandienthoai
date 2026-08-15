<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty attribute ? 'Thêm thuộc tính' : 'Sửa thuộc tính'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="product-config"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex flex-column flex-md-row gap-2 justify-content-between align-items-md-center">
            <h3 class="mb-0">
                <i class="bi bi-ui-checks-grid"></i> ${empty attribute ? 'Thêm thuộc tính mới' : 'Sửa thuộc tính'}
            </h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/product-config">
                <i class="bi bi-arrow-left"></i> Quay lại cấu hình
            </a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3">
                            <h3 class="card-title mb-0">Thông tin thuộc tính</h3>
                        </div>
                        <form action="${pageContext.request.contextPath}/admin/attributes/save" method="post">
                            <input type="hidden" name="returnTo" value="config">
                            <input type="hidden" name="id" value="${attribute.AttributeID}">
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">Tên thuộc tính</label>
                                    <input class="form-control" name="attributeName" value="${attribute.AttributeName}" placeholder="Ví dụ: Màu sắc, Bộ nhớ, RAM" required>
                                    <div class="form-text">Tên này sẽ xuất hiện khi tạo biến thể sản phẩm.</div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Mô tả</label>
                                    <textarea class="form-control" name="description" rows="4" placeholder="Ghi chú nội bộ để nhân viên hiểu thuộc tính này dùng khi nào">${attribute.Description}</textarea>
                                </div>
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" name="active" id="attributeActive" ${empty attribute || attribute.IsActive ? 'checked' : ''}>
                                    <label class="form-check-label" for="attributeActive">Đang dùng</label>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu thuộc tính</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/product-config">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3">
                            <h3 class="card-title mb-0"><i class="bi bi-lightbulb"></i> Luồng thao tác</h3>
                        </div>
                        <div class="card-body">
                            <div class="vstack gap-3 small">
                                <div>
                                    <div class="fw-semibold">1. Tạo thuộc tính</div>
                                    <div class="text-secondary">Ví dụ: Màu sắc, Bộ nhớ, Dung lượng pin.</div>
                                </div>
                                <div>
                                    <div class="fw-semibold">2. Thêm giá trị</div>
                                    <div class="text-secondary">Ví dụ Màu sắc có Đen, Trắng; Bộ nhớ có 128GB, 256GB.</div>
                                </div>
                                <div>
                                    <div class="fw-semibold">3. Gán danh mục</div>
                                    <div class="text-secondary">Chỉ danh mục được gán mới hiện thuộc tính này khi tạo biến thể.</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
