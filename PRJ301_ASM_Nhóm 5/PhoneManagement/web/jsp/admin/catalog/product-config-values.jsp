<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Giá trị thuộc tính"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="product-config"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex flex-column flex-md-row gap-2 justify-content-between align-items-md-center">
            <h3 class="mb-0"><i class="bi bi-list-ul"></i> Giá trị: ${attribute.AttributeName}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/product-config">
                <i class="bi bi-arrow-left"></i> Quay lại cấu hình
            </a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-4">
                    <div class="card admin-form-card mb-3">
                        <div class="card-header border-top border-primary border-3">
                            <h3 class="card-title mb-0">Thêm giá trị mới</h3>
                        </div>
                        <form action="${pageContext.request.contextPath}/admin/attribute-values/save" method="post">
                            <input type="hidden" name="returnTo" value="config">
                            <input type="hidden" name="view" value="values">
                            <input type="hidden" name="attributeID" value="${attribute.AttributeID}">
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">Tên giá trị</label>
                                    <input class="form-control" name="valueName" placeholder="Ví dụ: Đen, 128GB, 8GB" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Thứ tự hiển thị</label>
                                    <input class="form-control" type="number" name="displayOrder" value="0">
                                </div>
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" name="active" id="newValueActive" checked>
                                    <label class="form-check-label" for="newValueActive">Đang dùng</label>
                                </div>
                            </div>
                            <div class="card-footer d-grid">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-plus-circle"></i> Thêm giá trị</button>
                            </div>
                        </form>
                    </div>

                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-info border-3">
                            <h3 class="card-title mb-0"><i class="bi bi-info-circle"></i> Thông tin thuộc tính</h3>
                        </div>
                        <div class="card-body">
                            <dl class="row mb-0 small">
                                <dt class="col-5">Tên</dt>
                                <dd class="col-7 fw-semibold">${attribute.AttributeName}</dd>
                                <dt class="col-5">Giá trị</dt>
                                <dd class="col-7">${attribute.ValueCount}</dd>
                                <dt class="col-5">Danh mục</dt>
                                <dd class="col-7">${attribute.CategoryCount}</dd>
                                <dt class="col-5">Trạng thái</dt>
                                <dd class="col-7">
                                    <span class="badge ${attribute.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">
                                        ${attribute.IsActive ? 'Đang dùng' : 'Tạm tắt'}
                                    </span>
                                </dd>
                            </dl>
                        </div>
                    </div>
                </div>

                <div class="col-lg-8">
                    <div class="card content-card">
                        <div class="card-header d-flex justify-content-between align-items-center">
                            <h3 class="card-title mb-0">Danh sách giá trị</h3>
                            <a class="btn btn-sm btn-outline-success" href="${pageContext.request.contextPath}/admin/product-config/categories?attributeID=${attribute.AttributeID}">
                                <i class="bi bi-link-45deg"></i> Gán danh mục
                            </a>
                        </div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-striped align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>Giá trị</th>
                                            <th style="width: 140px;">Thứ tự</th>
                                            <th style="width: 140px;">Trạng thái</th>
                                            <th class="text-end" style="width: 150px;">Thao tác</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="item" items="${attributeValues}">
                                            <tr>
                                                <td>
                                                    <input class="form-control form-control-sm" form="valueForm${item.AttributeValueID}" name="valueName" value="${item.ValueName}" required>
                                                </td>
                                                <td>
                                                    <input class="form-control form-control-sm" form="valueForm${item.AttributeValueID}" type="number" name="displayOrder" value="${item.DisplayOrder}">
                                                </td>
                                                <td>
                                                    <div class="form-check form-switch mb-0">
                                                        <input class="form-check-input" form="valueForm${item.AttributeValueID}" type="checkbox" name="active" id="valueActive${item.AttributeValueID}" ${item.IsActive ? 'checked' : ''}>
                                                        <label class="form-check-label small" for="valueActive${item.AttributeValueID}">Đang dùng</label>
                                                    </div>
                                                </td>
                                                <td class="text-end table-actions">
                                                    <form id="valueForm${item.AttributeValueID}" class="d-inline" action="${pageContext.request.contextPath}/admin/attribute-values/save" method="post">
                                                        <input type="hidden" name="returnTo" value="config">
                                                        <input type="hidden" name="view" value="values">
                                                        <input type="hidden" name="id" value="${item.AttributeValueID}">
                                                        <input type="hidden" name="attributeID" value="${attribute.AttributeID}">
                                                    </form>
                                                    <button class="btn btn-sm btn-outline-primary" form="valueForm${item.AttributeValueID}" type="submit" title="Lưu giá trị"><i class="bi bi-save"></i></button>
                                                    <form class="d-inline" action="${pageContext.request.contextPath}/admin/attribute-values/delete" method="post" onsubmit="return confirm('Xóa giá trị này?')">
                                                        <input type="hidden" name="returnTo" value="config">
                                                        <input type="hidden" name="view" value="values">
                                                        <input type="hidden" name="attributeID" value="${attribute.AttributeID}">
                                                        <input type="hidden" name="id" value="${item.AttributeValueID}">
                                                        <button class="btn btn-sm btn-outline-danger" type="submit" title="Xóa giá trị"><i class="bi bi-trash"></i></button>
                                                    </form>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <c:if test="${empty attributeValues}">
                            <div class="card-body text-center text-secondary">Thuộc tính này chưa có giá trị.</div>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
