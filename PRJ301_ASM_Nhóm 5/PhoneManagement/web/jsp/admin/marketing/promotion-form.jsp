<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="hasPromotionForm" value="${not empty promotion}"/>
<c:set var="isEditPromotion" value="${not empty promotion.PromotionID and promotion.PromotionID gt 0}"/>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${isEditPromotion ? 'Sửa khuyến mãi' : 'Thêm khuyến mãi'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="promotions"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-percent"></i> ${isEditPromotion ? 'Sửa khuyến mãi' : 'Thêm khuyến mãi'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/promotions">Quay lại</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <form action="${pageContext.request.contextPath}/admin/promotions/save" method="post" data-marketing-discount-form data-scope-form>
                <input type="hidden" name="id" value="${promotion.PromotionID}">
                <div class="row g-3">
                    <div class="col-lg-8">
                        <div class="card admin-form-card mb-3">
                            <div class="card-header bg-primary text-white"><h3 class="card-title mb-0">Thông tin chiến dịch</h3></div>
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">Tên chiến dịch</label>
                                    <input class="form-control" name="promotionName" value="${promotion.PromotionName}" placeholder="VD: Flash Sale Cuối Tuần" required maxlength="150">
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Mô tả</label>
                                    <textarea class="form-control" name="description" rows="3" maxlength="1000" placeholder="Mô tả ngắn về chương trình...">${promotion.Description}</textarea>
                                </div>
                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label class="form-label required">Loại giảm giá</label>
                                        <select class="form-select" name="discountType" data-discount-type>
                                            <option value="PERCENT" ${empty promotion.DiscountType || promotion.DiscountType == 'PERCENT' ? 'selected' : ''}>Phần trăm (%)</option>
                                            <option value="AMOUNT" ${promotion.DiscountType == 'AMOUNT' ? 'selected' : ''}>Số tiền cố định (đ)</option>
                                        </select>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label required">Giá trị giảm</label>
                                        <input class="form-control" type="number" min="1" max="100" step="0.01" name="discountValue"
                                               value="${!hasPromotionForm ? 10 : promotion.DiscountValue}" placeholder="VD: 20" required data-discount-value>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="card admin-form-card">
                            <div class="card-header bg-info text-white"><h3 class="card-title mb-0">Phạm vi áp dụng</h3></div>
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">Áp dụng cho</label>
                                    <select class="form-select" name="promotionType" data-scope-select>
                                        <option value="ALL" ${empty promotion.PromotionType || promotion.PromotionType == 'ALL' ? 'selected' : ''}>Tất cả sản phẩm</option>
                                        <option value="CATEGORY" ${promotion.PromotionType == 'CATEGORY' ? 'selected' : ''}>Danh mục cụ thể</option>
                                        <option value="PRODUCT" ${promotion.PromotionType == 'PRODUCT' ? 'selected' : ''}>Sản phẩm cụ thể</option>
                                        <option value="BRAND" ${promotion.PromotionType == 'BRAND' ? 'selected' : ''}>Thương hiệu cụ thể</option>
                                        <option value="VARIANT" ${promotion.PromotionType == 'VARIANT' ? 'selected' : ''}>Biến thể cụ thể</option>
                                    </select>
                                </div>
                                <div class="row g-3">
                                    <div class="col-md-6" data-scope-target="CATEGORY">
                                        <label class="form-label">Chọn danh mục</label>
                                        <select class="form-select" name="categoryID">
                                            <option value="">-- Chọn danh mục --</option>
                                            <c:forEach var="option" items="${categoryOptions}">
                                                <option value="${option.id}" ${option.id == promotion.CategoryID ? 'selected' : ''}>${option.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-6" data-scope-target="PRODUCT">
                                        <label class="form-label">Chọn sản phẩm</label>
                                        <select class="form-select" name="productID">
                                            <option value="">-- Chọn sản phẩm --</option>
                                            <c:forEach var="option" items="${productOptions}">
                                                <option value="${option.id}" ${option.id == promotion.ProductID ? 'selected' : ''}>${option.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-6" data-scope-target="BRAND">
                                        <label class="form-label">Chọn thương hiệu</label>
                                        <select class="form-select" name="brandID">
                                            <option value="">-- Chọn thương hiệu --</option>
                                            <c:forEach var="option" items="${brandOptions}">
                                                <option value="${option.id}" ${option.id == promotion.BrandID ? 'selected' : ''}>${option.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-6" data-scope-target="VARIANT">
                                        <label class="form-label">Chọn biến thể</label>
                                        <select class="form-select" name="variantID">
                                            <option value="">-- Chọn biến thể --</option>
                                            <c:forEach var="option" items="${variantOptions}">
                                                <option value="${option.id}" ${option.id == promotion.VariantID ? 'selected' : ''}>${option.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="col-lg-4">
                        <div class="card admin-form-card mb-3">
                            <div class="card-header bg-warning"><h3 class="card-title mb-0">Thời gian áp dụng</h3></div>
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">Ngày bắt đầu</label>
                                    <input class="form-control" type="datetime-local" name="startAt" value="${fn:replace(promotion.StartAt, ' ', 'T')}" required>
                                </div>
                                <div class="mb-0">
                                    <label class="form-label required">Ngày kết thúc</label>
                                    <input class="form-control" type="datetime-local" name="endAt" value="${fn:replace(promotion.EndAt, ' ', 'T')}" required>
                                </div>
                            </div>
                        </div>

                        <div class="card admin-form-card mb-3">
                            <div class="card-header bg-success text-white"><h3 class="card-title mb-0">Trạng thái</h3></div>
                            <div class="card-body">
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" name="active" id="promotionActive" ${!hasPromotionForm || promotion.IsActive ? 'checked' : ''}>
                                    <label class="form-check-label fw-semibold" for="promotionActive">Kích hoạt chiến dịch</label>
                                </div>
                                <div class="form-text">Chiến dịch chỉ áp dụng khi được kích hoạt và trong khoảng thời gian đã đặt.</div>
                            </div>
                        </div>

                        <div class="card admin-form-card">
                            <div class="card-body d-grid gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/promotions"><i class="bi bi-x-lg"></i> Hủy</a>
                            </div>
                        </div>
                    </div>
                </div>
            </form>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
<script>
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('[data-scope-form]').forEach(function (form) {
        const scopeSelect = form.querySelector('[data-scope-select]');
        const targets = form.querySelectorAll('[data-scope-target]');

        function syncScope() {
            const scope = scopeSelect ? scopeSelect.value : 'ALL';
            targets.forEach(function (target) {
                const active = target.dataset.scopeTarget === scope;
                target.classList.toggle('d-none', !active);
                target.querySelectorAll('select').forEach(function (select) {
                    select.disabled = !active;
                    if (!active) {
                        select.value = '';
                    }
                });
            });
        }

        scopeSelect?.addEventListener('change', syncScope);
        syncScope();
    });
});
</script>
