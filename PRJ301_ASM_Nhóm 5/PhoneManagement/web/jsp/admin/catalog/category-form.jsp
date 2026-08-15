<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty category ? 'Thêm danh mục' : 'Sửa danh mục'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="categories"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-plus-circle"></i> ${empty category ? 'Thêm danh mục' : 'Sửa danh mục'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/categories">Quay lại danh sách</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin danh mục</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/categories/save" method="post">
                            <div class="card-body">
                                <input type="hidden" name="id" value="${category.CategoryID}">
                                <div class="row g-3">
                                    <div class="col-md-8">
                                        <label class="form-label required">Tên danh mục</label>
                                        <input class="form-control" name="categoryName" value="${category.CategoryName}" required>
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label">Danh mục cha</label>
                                        <select class="form-select" name="parentCategoryID">
                                            <option value="">Không có</option>
                                            <c:forEach var="option" items="${categoryOptions}">
                                                <option value="${option.id}" ${category.ParentCategoryID == option.id ? 'selected' : ''}>${option.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-8">
                                        <label class="form-label">Slug</label>
                                        <input class="form-control" name="slug" value="${category.Slug}" placeholder="Để trống để hệ thống tự tạo">
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label">Thứ tự hiển thị</label>
                                        <input class="form-control" type="number" name="displayOrder" value="${empty category ? 0 : category.DisplayOrder}">
                                    </div>
                                    <div class="col-12">
                                        <label class="form-label">Ảnh đại diện</label>
                                        <input class="form-control" name="imageUrl" value="${category.ImageUrl}" placeholder="Ví dụ: category-phone.png">
                                    </div>
                                    <div class="col-12">
                                        <label class="form-label">Mô tả</label>
                                        <textarea class="form-control" name="description" rows="4">${category.Description}</textarea>
                                    </div>
                                    <div class="col-12">
                                        <div class="form-check form-switch">
                                            <input class="form-check-input" type="checkbox" name="active" id="categoryActive" ${empty category || category.IsActive ? 'checked' : ''}>
                                            <label class="form-check-label" for="categoryActive">Cho phép hiển thị/bán hàng</label>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu danh mục</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/categories">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Tên danh mục nên ngắn, rõ nghĩa.</li>
                                <li>Dùng danh mục cha để nhóm phụ kiện, điện thoại, tablet.</li>
                                <li>Thứ tự nhỏ hơn sẽ được ưu tiên hiển thị trước.</li>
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
