<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Gán thuộc tính danh mục"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="category-attributes"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-link-45deg"></i> Gán thuộc tính cho danh mục</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/category-attributes">Quay lại danh sách</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin gán thuộc tính</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/category-attributes/save" method="post">
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">Danh mục</label>
                                    <select class="form-select" name="categoryID" required>
                                        <c:forEach var="option" items="${categoryOptions}">
                                            <option value="${option.id}" ${param.categoryID == option.id ? 'selected' : ''}>${option.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label required">Thuộc tính</label>
                                    <select class="form-select" name="attributeID" required>
                                        <c:forEach var="option" items="${attributeOptions}">
                                            <option value="${option.id}">${option.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Thứ tự</label>
                                    <input class="form-control" type="number" name="displayOrder" value="0">
                                </div>
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" name="required" id="required">
                                    <label class="form-check-label" for="required">Bắt buộc khi tạo biến thể</label>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-link-45deg"></i> Gán thuộc tính</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/category-attributes">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Gán thuộc tính theo từng danh mục sản phẩm.</li>
                                <li>Điện thoại có thể cần Bộ nhớ, Màu sắc; phụ kiện có thể cần Chuẩn sạc.</li>
                                <li>Nếu gán trùng, hệ thống sẽ cập nhật lại cấu hình cũ.</li>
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
