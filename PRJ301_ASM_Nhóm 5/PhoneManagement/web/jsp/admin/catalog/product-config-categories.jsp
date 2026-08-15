<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Gán danh mục"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="product-config"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex flex-column flex-md-row gap-2 justify-content-between align-items-md-center">
            <h3 class="mb-0"><i class="bi bi-link-45deg"></i> Gán danh mục: ${attribute.AttributeName}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/product-config">
                <i class="bi bi-arrow-left"></i> Quay lại cấu hình
            </a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-7">
                    <div class="card content-card">
                        <div class="card-header d-flex justify-content-between align-items-center">
                            <h3 class="card-title mb-0">Danh mục đã gán</h3>
                            <a class="btn btn-sm btn-outline-info" href="${pageContext.request.contextPath}/admin/product-config/values?attributeID=${attribute.AttributeID}">
                                <i class="bi bi-list-ul"></i> Giá trị
                            </a>
                        </div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-striped align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>Danh mục</th>
                                            <th>Bắt buộc</th>
                                            <th>Thứ tự</th>
                                            <th class="text-end">Thao tác</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="item" items="${categoryAssignments}">
                                            <tr>
                                                <td class="fw-semibold">${item.CategoryName}</td>
                                                <td>
                                                    <span class="badge ${item.IsRequired ? 'text-bg-warning' : 'text-bg-secondary'}">
                                                        ${item.IsRequired ? 'Bắt buộc' : 'Tùy chọn'}
                                                    </span>
                                                </td>
                                                <td>${item.DisplayOrder}</td>
                                                <td class="text-end table-actions">
                                                    <form class="d-inline" action="${pageContext.request.contextPath}/admin/category-attributes/delete" method="post" onsubmit="return confirm('Gỡ thuộc tính khỏi danh mục này?')">
                                                        <input type="hidden" name="returnTo" value="config">
                                                        <input type="hidden" name="view" value="categories">
                                                        <input type="hidden" name="attributeID" value="${attribute.AttributeID}">
                                                        <input type="hidden" name="id" value="${item.CategoryAttributeID}">
                                                        <button class="btn btn-sm btn-outline-danger" type="submit" title="Gỡ danh mục"><i class="bi bi-trash"></i></button>
                                                    </form>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <c:if test="${empty categoryAssignments}">
                            <div class="card-body text-center text-secondary">Thuộc tính này chưa được gán cho danh mục nào.</div>
                        </c:if>
                    </div>
                </div>

                <div class="col-lg-5">
                    <div class="card admin-form-card mb-3">
                        <div class="card-header border-top border-primary border-3">
                            <h3 class="card-title mb-0">Gán hoặc cập nhật danh mục</h3>
                        </div>
                        <form action="${pageContext.request.contextPath}/admin/category-attributes/save" method="post">
                            <input type="hidden" name="returnTo" value="config">
                            <input type="hidden" name="view" value="categories">
                            <input type="hidden" name="attributeID" value="${attribute.AttributeID}">
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">Chọn danh mục</label>
                                    <select class="form-select" name="categoryID" required>
                                        <option value="">-- Chọn danh mục --</option>
                                        <c:forEach var="option" items="${categoryOptions}">
                                            <option value="${option.id}">${option.name}</option>
                                        </c:forEach>
                                    </select>
                                    <div class="form-text">Nếu danh mục đã được gán, lưu lại sẽ cập nhật bắt buộc và thứ tự.</div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Thứ tự hiển thị</label>
                                    <input class="form-control" type="number" name="displayOrder" value="0">
                                </div>
                                <div class="form-check">
                                    <input class="form-check-input" type="checkbox" name="required" id="requiredAttribute">
                                    <label class="form-check-label fw-semibold" for="requiredAttribute">Thuộc tính bắt buộc</label>
                                </div>
                            </div>
                            <div class="card-footer d-grid">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-link-45deg"></i> Gán danh mục</button>
                            </div>
                        </form>
                    </div>

                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3">
                            <h3 class="card-title mb-0"><i class="bi bi-lightbulb"></i> Giải thích bắt buộc</h3>
                        </div>
                        <div class="card-body small">
                            <div class="mb-3">
                                <div class="fw-semibold text-success"><i class="bi bi-check-circle"></i> Bắt buộc</div>
                                <div class="text-secondary">Khi tạo biến thể cho danh mục này, nhân viên phải chọn giá trị của thuộc tính.</div>
                            </div>
                            <div class="mb-3">
                                <div class="fw-semibold text-secondary"><i class="bi bi-circle-fill"></i> Tùy chọn</div>
                                <div class="text-secondary">Có thể chọn hoặc bỏ qua nếu thuộc tính chỉ là thông tin phụ.</div>
                            </div>
                            <div class="border-top pt-3">
                                <div class="fw-semibold">Ví dụ</div>
                                <div class="text-secondary">Điện thoại có thể bắt buộc chọn màu và bộ nhớ, nhưng phụ kiện đi kèm có thể là tùy chọn.</div>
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
