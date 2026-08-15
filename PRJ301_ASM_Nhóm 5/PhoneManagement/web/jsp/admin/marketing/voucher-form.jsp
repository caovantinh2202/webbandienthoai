<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="hasVoucherForm" value="${not empty voucher}"/>
<c:set var="isEditVoucher" value="${not empty voucher.VoucherID and voucher.VoucherID gt 0}"/>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${isEditVoucher ? 'Sửa voucher' : 'Thêm voucher'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="vouchers"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-ticket-perforated"></i> ${isEditVoucher ? 'Sửa voucher' : 'Thêm voucher'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/vouchers">Quay lại</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <form action="${pageContext.request.contextPath}/admin/vouchers/save" method="post" data-marketing-discount-form data-scope-form data-voucher-form>
                <input type="hidden" name="id" value="${voucher.VoucherID}">
                <div class="row g-3">
                    <div class="col-lg-6">
                        <div class="card admin-form-card mb-3">
                            <div class="card-header bg-primary text-white"><h3 class="card-title mb-0">Thông tin cơ bản</h3></div>
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">Mã Voucher</label>
                                    <input class="form-control text-uppercase" name="voucherCode" value="${voucher.VoucherCode}"
                                           placeholder="WELCOME2026" maxlength="50" required data-voucher-code>
                                    <div class="form-text">Mã voucher sẽ tự động chuyển thành chữ IN HOA.</div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label required">Tên Voucher</label>
                                    <input class="form-control" name="voucherName" value="${voucher.VoucherName}"
                                           placeholder="Chào mừng thành viên mới" maxlength="150" required>
                                </div>
                                <div class="mb-0">
                                    <label class="form-label">Mô tả</label>
                                    <textarea class="form-control" name="description" rows="4" maxlength="1000"
                                              placeholder="Mô tả chi tiết về voucher...">${voucher.Description}</textarea>
                                </div>
                            </div>
                        </div>

                        <div class="card admin-form-card mb-3">
                            <div class="card-header bg-info text-white"><h3 class="card-title mb-0">Cài đặt giảm giá</h3></div>
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">Loại giảm giá</label>
                                    <select class="form-select" name="discountType" data-discount-type>
                                        <option value="PERCENT" ${empty voucher.DiscountType || voucher.DiscountType == 'PERCENT' ? 'selected' : ''}>Phần trăm (%)</option>
                                        <option value="AMOUNT" ${voucher.DiscountType == 'AMOUNT' ? 'selected' : ''}>Số tiền cố định (đ)</option>
                                        <option value="FREESHIP" ${voucher.DiscountType == 'FREESHIP' ? 'selected' : ''}>Miễn phí vận chuyển</option>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label required">Giá trị giảm</label>
                                    <input class="form-control" type="number" min="1" max="100" step="0.01" name="discountValue"
                                           value="${!hasVoucherForm ? 10 : voucher.DiscountValue}" placeholder="VD: 10" required data-discount-value>
                                    <div class="form-text">Nếu chọn phần trăm: nhập 10 = giảm 10%. Nếu chọn cố định: nhập 50000 = giảm 50.000đ.</div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label required">Giá trị đơn hàng tối thiểu</label>
                                    <div class="input-group">
                                        <input class="form-control" type="number" min="0" step="1000" name="minOrderAmount"
                                               value="${!hasVoucherForm ? 0 : voucher.MinOrderAmount}" required>
                                        <span class="input-group-text">đ</span>
                                    </div>
                                    <div class="form-text">Đơn hàng phải đạt giá trị này mới áp dụng được voucher.</div>
                                </div>
                                <div class="mb-0">
                                    <label class="form-label">Giảm tối đa (chỉ cho loại %)</label>
                                    <div class="input-group">
                                        <input class="form-control" type="number" min="0" step="1000" name="maxDiscountAmount"
                                               value="${voucher.MaxDiscountAmount}" placeholder="VD: 100000" data-max-discount>
                                        <span class="input-group-text">đ</span>
                                    </div>
                                    <div class="form-text">Để trống nếu không giới hạn.</div>
                                </div>
                            </div>
                        </div>

                        <div class="card admin-form-card">
                            <div class="card-header bg-info text-white"><h3 class="card-title mb-0">Phạm vi áp dụng</h3></div>
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">Áp dụng cho</label>
                                    <select class="form-select" name="applyScope" data-scope-select>
                                        <option value="ALL" ${empty voucher.ApplyScope || voucher.ApplyScope == 'ALL' ? 'selected' : ''}>Tất cả sản phẩm</option>
                                        <option value="CATEGORY" ${voucher.ApplyScope == 'CATEGORY' ? 'selected' : ''}>Danh mục cụ thể</option>
                                        <option value="PRODUCT" ${voucher.ApplyScope == 'PRODUCT' ? 'selected' : ''}>Sản phẩm cụ thể</option>
                                        <option value="BRAND" ${voucher.ApplyScope == 'BRAND' ? 'selected' : ''}>Thương hiệu cụ thể</option>
                                        <option value="VARIANT" ${voucher.ApplyScope == 'VARIANT' ? 'selected' : ''}>Biến thể cụ thể</option>
                                    </select>
                                </div>
                                <div data-scope-target="CATEGORY">
                                    <label class="form-label">Chọn danh mục</label>
                                    <select class="form-select" name="categoryID">
                                        <option value="">-- Chọn danh mục --</option>
                                        <c:forEach var="option" items="${categoryOptions}">
                                            <option value="${option.id}" ${option.id == voucher.CategoryID ? 'selected' : ''}>${option.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div data-scope-target="PRODUCT">
                                    <label class="form-label">Chọn sản phẩm</label>
                                    <select class="form-select" name="productID">
                                        <option value="">-- Chọn sản phẩm --</option>
                                        <c:forEach var="option" items="${productOptions}">
                                            <option value="${option.id}" ${option.id == voucher.ProductID ? 'selected' : ''}>${option.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div data-scope-target="BRAND">
                                    <label class="form-label">Chọn thương hiệu</label>
                                    <select class="form-select" name="brandID">
                                        <option value="">-- Chọn thương hiệu --</option>
                                        <c:forEach var="option" items="${brandOptions}">
                                            <option value="${option.id}" ${option.id == voucher.BrandID ? 'selected' : ''}>${option.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div data-scope-target="VARIANT">
                                    <label class="form-label">Chọn biến thể</label>
                                    <select class="form-select" name="variantID">
                                        <option value="">-- Chọn biến thể --</option>
                                        <c:forEach var="option" items="${variantOptions}">
                                            <option value="${option.id}" ${option.id == voucher.VariantID ? 'selected' : ''}>${option.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="col-lg-6">
                        <div class="card admin-form-card mb-3">
                            <div class="card-header bg-warning"><h3 class="card-title mb-0">Cài đặt sử dụng</h3></div>
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label">Số lần sử dụng tối đa (tổng)</label>
                                    <input class="form-control" type="number" min="0" name="usageLimit" value="${voucher.UsageLimit}" placeholder="Trống = không giới hạn">
                                    <div class="form-text">Tổng số lần voucher có thể được sử dụng bởi tất cả khách hàng.</div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label required">Số lần sử dụng tối đa / khách hàng</label>
                                    <input class="form-control" type="number" min="1" name="usageLimitPerCustomer"
                                           value="${!hasVoucherForm ? 1 : voucher.UsageLimitPerCustomer}" required>
                                    <div class="form-text">Mặc định mỗi khách chỉ được dùng voucher này 1 lần.</div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Đã sử dụng (tổng)</label>
                                    <input class="form-control" type="number" value="${!hasVoucherForm ? 0 : voucher.UsedCount}" disabled>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label required">Ngày bắt đầu</label>
                                    <input class="form-control" type="datetime-local" name="startAt" value="${fn:replace(voucher.StartAt, ' ', 'T')}" required>
                                </div>
                                <div class="mb-0">
                                    <label class="form-label required">Ngày kết thúc</label>
                                    <input class="form-control" type="datetime-local" name="endAt" value="${fn:replace(voucher.EndAt, ' ', 'T')}" required>
                                </div>
                            </div>
                        </div>

                        <div class="card admin-form-card mb-3">
                            <div class="card-header bg-success text-white"><h3 class="card-title mb-0">Trạng thái</h3></div>
                            <div class="card-body">
                                <div class="form-check form-switch mb-3">
                                    <input class="form-check-input" type="checkbox" name="active" id="voucherActive" ${!hasVoucherForm || voucher.IsActive ? 'checked' : ''}>
                                    <label class="form-check-label fw-semibold" for="voucherActive">Kích hoạt voucher</label>
                                    <div class="form-text">Chỉ voucher được kích hoạt mới có thể sử dụng.</div>
                                </div>
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" name="privateVoucher" id="voucherPrivate"
                                           ${voucher.IsPrivate ? 'checked' : ''} data-private-toggle>
                                    <label class="form-check-label fw-semibold" for="voucherPrivate">Voucher riêng tư</label>
                                    <div class="form-text">Voucher riêng tư chỉ dành cho khách hàng được chỉ định.</div>
                                </div>
                            </div>
                        </div>

                        <div class="card admin-form-card mb-3" data-private-customers>
                            <div class="card-header"><h3 class="card-title mb-0">Khách hàng được áp dụng</h3></div>
                            <div class="card-body">
                                <div class="admin-voucher-customer-list">
                                    <c:forEach var="customer" items="${customerOptions}">
                                        <c:set var="customerNeedle" value=",${customer.id},"/>
                                        <label class="admin-voucher-customer-option">
                                            <input class="form-check-input" type="checkbox" name="customerIDs" value="${customer.id}"
                                                   ${fn:contains(voucherCustomerIDCsv, customerNeedle) ? 'checked' : ''}>
                                            <span>
                                                <strong>${customer.name}</strong>
                                                <small>${customer.email}${empty customer.phone ? '' : ' · '}${customer.phone}</small>
                                            </span>
                                        </label>
                                    </c:forEach>
                                    <c:if test="${empty customerOptions}">
                                        <div class="text-secondary">Chưa có khách hàng khả dụng.</div>
                                    </c:if>
                                </div>
                            </div>
                        </div>

                        <div class="card admin-form-card">
                            <div class="card-body d-grid gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> ${isEditVoucher ? 'Cập nhật' : 'Lưu voucher'}</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/vouchers"><i class="bi bi-x-lg"></i> Hủy</a>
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
    document.querySelectorAll('[data-voucher-form]').forEach(function (form) {
        const codeInput = form.querySelector('[data-voucher-code]');
        const scopeSelect = form.querySelector('[data-scope-select]');
        const targets = form.querySelectorAll('[data-scope-target]');
        const privateToggle = form.querySelector('[data-private-toggle]');
        const privateCustomers = form.querySelector('[data-private-customers]');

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

        function syncPrivateCustomers() {
            const active = privateToggle && privateToggle.checked;
            if (privateCustomers) {
                privateCustomers.classList.toggle('d-none', !active);
                privateCustomers.querySelectorAll('input').forEach(function (input) {
                    input.disabled = !active;
                });
            }
        }

        codeInput?.addEventListener('input', function () {
            codeInput.value = codeInput.value.toUpperCase().replace(/[^A-Z0-9_-]/g, '');
        });
        scopeSelect?.addEventListener('change', syncScope);
        privateToggle?.addEventListener('change', syncPrivateCustomers);
        syncScope();
        syncPrivateCustomers();
    });
});
</script>
