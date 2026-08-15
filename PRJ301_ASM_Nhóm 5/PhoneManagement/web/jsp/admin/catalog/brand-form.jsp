<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty brand ? 'Thêm hãng' : 'Sửa hãng'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="brands"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-award"></i> ${empty brand ? 'Thêm hãng' : 'Sửa hãng'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/brands">Quay lại danh sách</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin hãng</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/brands/save" method="post">
                            <div class="card-body">
                                <input type="hidden" name="id" value="${brand.BrandID}">
                                <div class="mb-3">
                                    <label class="form-label required">Tên hãng</label>
                                    <input class="form-control" name="brandName" value="${brand.BrandName}" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Logo</label>
                                    <input class="form-control" id="brandLogoUrl" name="logoUrl" value="${brand.LogoUrl}" placeholder="brand.png hoặc URL">
                                    <div class="form-text">Có thể nhập URL thủ công hoặc lấy nhanh từ Brandfetch bên dưới.</div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Tự động lấy logo từ Brandfetch</label>
                                    <div class="input-group">
                                        <span class="input-group-text"><i class="bi bi-globe2"></i></span>
                                        <input class="form-control" id="brandfetchDomain" type="text" placeholder="VD: apple.com, samsung.com"
                                               value="${empty brand.BrandName ? '' : brand.BrandName}">
                                        <button class="btn btn-info" type="button" id="brandfetchLogoButton">
                                            <i class="bi bi-magic"></i> Lấy logo
                                        </button>
                                    </div>
                                    <div class="form-text">Nhập domain thương hiệu để tạo URL logo từ Brandfetch CDN.</div>
                                </div>
                                <div class="admin-brand-logo-preview mb-3" id="brandLogoPreview" ${empty brand.LogoUrl ? 'hidden' : ''}>
                                    <button type="button" class="admin-brand-logo-preview-frame" id="brandLogoPreviewButton">
                                        <img id="brandLogoPreviewImage" src="${brand.LogoUrl}" alt="Logo thương hiệu"
                                             onerror="this.closest('.admin-brand-logo-preview').classList.add('is-error');">
                                    </button>
                                    <div>
                                        <strong>Preview logo</strong>
                                        <span id="brandLogoPreviewText">${empty brand.LogoUrl ? 'Chưa có logo' : brand.LogoUrl}</span>
                                        <small>Nhấn vào ảnh để mở logo ở tab mới.</small>
                                    </div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Mô tả</label>
                                    <textarea class="form-control" name="description" rows="4">${brand.Description}</textarea>
                                </div>
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" name="active" id="brandActive" ${empty brand || brand.IsActive ? 'checked' : ''}>
                                    <label class="form-check-label" for="brandActive">Đang kinh doanh</label>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu hãng</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/brands">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Hãng giúp khách lọc nhanh sản phẩm.</li>
                                <li>Logo nên dùng ảnh nền trong suốt.</li>
                                <li>Tắt trạng thái nếu tạm thời chưa bán sản phẩm hãng đó.</li>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>
<script>
(() => {
    const logoInput = document.getElementById('brandLogoUrl');
    const domainInput = document.getElementById('brandfetchDomain');
    const fetchButton = document.getElementById('brandfetchLogoButton');
    const preview = document.getElementById('brandLogoPreview');
    const previewButton = document.getElementById('brandLogoPreviewButton');
    const previewImage = document.getElementById('brandLogoPreviewImage');
    const previewText = document.getElementById('brandLogoPreviewText');

    if (!logoInput || !domainInput || !fetchButton || !preview || !previewImage) {
        return;
    }

    const normalizeDomain = (value) => {
        let domain = String(value || '').trim().toLowerCase()
                .replace(/^https?:\/\//, '')
                .replace(/^www\./, '')
                .split('/')[0]
                .replace(/[^a-z0-9.-]/g, '');
        if (domain && !domain.includes('.')) {
            domain += '.com';
        }
        return domain;
    };

    const showPreview = (url) => {
        const safeUrl = String(url || '').trim();
        preview.hidden = !safeUrl;
        preview.classList.remove('is-error');
        previewImage.src = safeUrl || '';
        previewText.textContent = safeUrl || 'Chưa có logo';
    };

    fetchButton.addEventListener('click', () => {
        const domain = normalizeDomain(domainInput.value || logoInput.value);
        if (!domain) {
            domainInput.focus();
            domainInput.setCustomValidity('Vui lòng nhập domain thương hiệu.');
            domainInput.reportValidity();
            return;
        }
        domainInput.setCustomValidity('');
        const logoUrl = 'https://cdn.brandfetch.io/' + encodeURIComponent(domain) + '/w/400/h/400/logo';
        logoInput.value = logoUrl;
        showPreview(logoUrl);
    });

    logoInput.addEventListener('input', () => showPreview(logoInput.value));
    previewButton?.addEventListener('click', () => {
        const url = logoInput.value.trim();
        if (url) {
            window.open(url, '_blank', 'noopener');
        }
    });

    showPreview(logoInput.value);
})();
</script>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
