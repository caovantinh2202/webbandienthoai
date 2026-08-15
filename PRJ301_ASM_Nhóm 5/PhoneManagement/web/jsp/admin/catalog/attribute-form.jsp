<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty attribute ? 'Thêm thuộc tính' : 'Sửa thuộc tính'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="attributes"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-ui-checks-grid"></i> ${empty attribute ? 'Thêm thuộc tính' : 'Sửa thuộc tính'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/attributes">Quay lại danh sách</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin thuộc tính</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/attributes/save" method="post">
                            <div class="card-body">
                                <input type="hidden" name="id" value="${attribute.AttributeID}">
                                <div class="mb-3">
                                    <label class="form-label required">Tên thuộc tính</label>
                                    <input class="form-control" name="attributeName" value="${attribute.AttributeName}" placeholder="Màu sắc, Bộ nhớ, Kích thước" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Mô tả</label>
                                    <textarea class="form-control" name="description" rows="4">${attribute.Description}</textarea>
                                </div>
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" name="active" id="attributeActive" ${empty attribute || attribute.IsActive ? 'checked' : ''}>
                                    <label class="form-check-label" for="attributeActive">Đang dùng</label>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu thuộc tính</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/attributes">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Tạo thuộc tính chung như Màu sắc, Bộ nhớ.</li>
                                <li>Không hard-code RAM/màu trong biến thể.</li>
                                <li>Sau đó thêm các giá trị tương ứng ở màn Giá trị thuộc tính.</li>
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
