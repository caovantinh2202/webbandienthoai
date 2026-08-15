<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty variant ? 'Thêm biến thể' : 'Sửa biến thể'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="products"/>
</jsp:include>
<c:set var="backProductID" value="${empty param.productID ? variant.ProductID : param.productID}"/>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-diagram-3"></i> ${empty variant ? 'Thêm biến thể' : 'Sửa biến thể'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/products/edit?id=${backProductID}&tab=variants">Quay lại sản phẩm</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin biến thể</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/variants/save" method="post">
                            <div class="card-body">
                                <input type="hidden" name="returnTo" value="product">
                                <input type="hidden" name="tab" value="variants">
                                <input type="hidden" name="id" value="${variant.VariantID}">
                                <div class="mb-3">
                                    <label class="form-label required">Sản phẩm</label>
                                    <select class="form-select" name="productID" required>
                                        <c:forEach var="option" items="${productOptions}">
                                            <option value="${option.id}" ${variant.ProductID == option.id || param.productID == option.id ? 'selected' : ''}>${option.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="row g-3">
                                    <div class="col-md-5">
                                        <label class="form-label required">SKU</label>
                                        <input class="form-control" name="sku" value="${variant.SKU}" placeholder="BRAND-MODEL-VARIANT" required>
                                    </div>
                                    <div class="col-md-7">
                                        <label class="form-label required">Tên biến thể</label>
                                        <input class="form-control" name="variantName" value="${variant.VariantName}" placeholder="128GB - Đen" required>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Giá vốn</label>
                                        <input class="form-control" type="number" min="0" step="1000" name="costPrice" value="${empty variant ? 0 : variant.CostPrice}">
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Lãi mục tiêu (%)</label>
                                        <input class="form-control" type="number" min="0" step="0.1" name="profitMarginTarget" value="${empty variant ? 30 : variant.ProfitMarginTarget}">
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Giá bán</label>
                                        <input class="form-control" type="number" min="0" step="1000" name="sellingPrice" value="${empty variant ? 0 : variant.SellingPrice}">
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Mức cảnh báo tồn</label>
                                        <input class="form-control" type="number" min="0" name="reorderLevel" value="${empty variant ? 0 : variant.ReorderLevel}">
                                    </div>
                                </div>
                                <hr>
                                <div class="fw-semibold mb-2"><i class="bi bi-tags"></i> Thuộc tính áp dụng</div>
                                <div class="row g-3">
                                    <c:forEach var="group" items="${attributeGroups}">
                                        <div class="col-md-6">
                                            <label class="form-label">${group.AttributeName}</label>
                                            <select class="form-select" name="attribute_${group.AttributeID}">
                                                <option value="">Không chọn</option>
                                                <c:forEach var="value" items="${group.values}">
                                                    <option value="${value.AttributeValueID}" ${variantAttributeValues[group.AttributeID] == value.AttributeValueID ? 'selected' : ''}>${value.ValueName}</option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                    </c:forEach>
                                </div>
                                <div class="d-flex gap-4 mt-3">
                                    <div class="form-check form-switch">
                                        <input class="form-check-input" type="checkbox" name="priceManual" id="priceManual" ${variant.IsPriceManual ? 'checked' : ''}>
                                        <label class="form-check-label" for="priceManual">Giá chỉnh tay</label>
                                    </div>
                                    <div class="form-check form-switch">
                                        <input class="form-check-input" type="checkbox" name="active" id="variantActive" ${empty variant || variant.IsActive ? 'checked' : ''}>
                                        <label class="form-check-label" for="variantActive">Đang bán</label>
                                    </div>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu biến thể</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/products/edit?id=${backProductID}&tab=variants">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Giá gợi ý = Giá vốn x (1 + lãi mục tiêu).</li>
                                <li>Bật Giá chỉnh tay nếu muốn tự đặt giá bán đẹp hơn.</li>
                                <li>Tồn kho sẽ tăng qua phiếu nhập, không nhập tay ở đây.</li>
                                <li>Chọn thuộc tính để khách phân biệt option khi mua.</li>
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
