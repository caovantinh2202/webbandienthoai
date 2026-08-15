<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty attributeValue ? 'Thêm giá trị thuộc tính' : 'Sửa giá trị thuộc tính'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="attribute-values"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-list-ul"></i> ${empty attributeValue ? 'Thêm giá trị thuộc tính' : 'Sửa giá trị thuộc tính'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/attribute-values">Quay lại danh sách</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin giá trị</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/attribute-values/save" method="post">
                            <div class="card-body">
                                <input type="hidden" name="id" value="${attributeValue.AttributeValueID}">
                                <div class="mb-3">
                                    <label class="form-label required">Thuộc tính</label>
                                    <select class="form-select" name="attributeID" required>
                                        <c:forEach var="option" items="${attributeOptions}">
                                            <option value="${option.id}" ${attributeValue.AttributeID == option.id || param.attributeID == option.id ? 'selected' : ''}>${option.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label required">Giá trị</label>
                                    <input class="form-control" name="valueName" value="${attributeValue.ValueName}" placeholder="128GB, Đen, 45mm" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Thứ tự</label>
                                    <input class="form-control" type="number" name="displayOrder" value="${empty attributeValue ? 0 : attributeValue.DisplayOrder}">
                                </div>
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" name="active" id="valueActive" ${empty attributeValue || attributeValue.IsActive ? 'checked' : ''}>
                                    <label class="form-check-label" for="valueActive">Đang dùng</label>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu giá trị</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/attribute-values">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Mỗi giá trị thuộc về đúng một thuộc tính.</li>
                                <li>Ví dụ Bộ nhớ: 128GB, 256GB; Màu sắc: Đen, Trắng.</li>
                                <li>Thứ tự giúp hiển thị option đẹp hơn.</li>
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
