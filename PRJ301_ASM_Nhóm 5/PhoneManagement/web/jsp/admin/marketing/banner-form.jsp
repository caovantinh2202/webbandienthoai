<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="hasBannerForm" value="${not empty banner}"/>
<c:set var="isEditBanner" value="${not empty banner.BannerID and banner.BannerID gt 0}"/>
<c:set var="bannerScopeValue" value="${empty banner.BannerScope ? 'ALL' : banner.BannerScope}"/>
<jsp:include page="/jsp/admin/layout/header.jsp"><jsp:param name="pageTitle" value="${isEditBanner ? 'Sửa banner' : 'Thêm banner'}"/></jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"><jsp:param name="activeMenu" value="banners"/></jsp:include>
<main class="app-main">
    <div class="app-content-header"><div class="container-fluid d-flex justify-content-between align-items-center"><h3 class="mb-0"><i class="bi bi-images"></i> ${isEditBanner ? 'Sửa banner' : 'Thêm banner'}</h3><a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/banners">Quay lại</a></div></div>
    <div class="app-content"><div class="container-fluid">
        <div class="row g-3">
            <div class="col-lg-8">
                <div class="card admin-form-card">
                    <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin banner</h3></div>
                    <form action="${pageContext.request.contextPath}/admin/banners/save" method="post" enctype="multipart/form-data">
                        <div class="card-body">
                            <input type="hidden" name="id" value="${banner.BannerID}">
                            <input type="hidden" name="currentImageUrl" value="${banner.ImageUrl}">
                            <div class="mb-3"><label class="form-label required">Tiêu đề</label><input class="form-control" name="title" value="${banner.Title}" required></div>
                            <div class="mb-3"><label class="form-label">Phụ đề</label><input class="form-control" name="subtitle" value="${banner.Subtitle}"></div>
                            <div class="mb-3">
                                <label class="form-label">Phạm vi điều hướng</label>
                                <div class="banner-target-builder" data-context-path="${pageContext.request.contextPath}" data-submitted-scope="${not empty banner.BannerScope}">
                                    <input type="hidden" id="bannerLinkUrl" name="linkUrl" value="${banner.LinkUrl}">
                                    <input type="hidden" id="bannerTargetVariantProduct" name="targetVariantProductID" value="${banner.TargetVariantProductID}">
                                    <div class="row g-2">
                                        <div class="col-md-4">
                                            <label class="form-label small text-muted" for="bannerScope">Áp dụng cho</label>
                                            <select class="form-select" id="bannerScope" name="bannerScope">
                                                <option value="ALL" ${bannerScopeValue == 'ALL' ? 'selected' : ''}>Tất cả sản phẩm</option>
                                                <option value="CATEGORY" ${bannerScopeValue == 'CATEGORY' ? 'selected' : ''}>Danh mục cụ thể</option>
                                                <option value="PRODUCT" ${bannerScopeValue == 'PRODUCT' ? 'selected' : ''}>Sản phẩm cụ thể</option>
                                                <option value="BRAND" ${bannerScopeValue == 'BRAND' ? 'selected' : ''}>Thương hiệu cụ thể</option>
                                                <option value="VARIANT" ${bannerScopeValue == 'VARIANT' ? 'selected' : ''}>Biến thể cụ thể</option>
                                            </select>
                                        </div>
                                        <div class="col-md-8 banner-scope-target" data-scope-target="CATEGORY">
                                            <label class="form-label small text-muted" for="bannerTargetCategory">Chọn danh mục</label>
                                            <select class="form-select" id="bannerTargetCategory" name="targetCategoryID">
                                                <option value="">-- Chọn danh mục --</option>
                                                <c:forEach var="option" items="${categoryOptions}">
                                                    <option value="${option.id}" data-url="/products?categoryID=${option.id}" ${option.id == banner.TargetCategoryID ? 'selected' : ''}>${option.name}</option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                        <div class="col-md-8 banner-scope-target" data-scope-target="BRAND">
                                            <label class="form-label small text-muted" for="bannerTargetBrand">Chọn thương hiệu</label>
                                            <select class="form-select" id="bannerTargetBrand" name="targetBrandID">
                                                <option value="">-- Chọn thương hiệu --</option>
                                                <c:forEach var="option" items="${brandOptions}">
                                                    <option value="${option.id}" data-url="/products?brandID=${option.id}" ${option.id == banner.TargetBrandID ? 'selected' : ''}>${option.name}</option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                        <div class="col-md-8 banner-scope-target" data-scope-target="PRODUCT">
                                            <label class="form-label small text-muted" for="bannerTargetProduct">Chọn sản phẩm</label>
                                            <select class="form-select" id="bannerTargetProduct" name="targetProductID">
                                                <option value="">-- Chọn sản phẩm --</option>
                                                <c:forEach var="option" items="${productOptions}">
                                                    <option value="${option.id}" data-category="${option.categoryID}" data-brand="${option.brandID}" data-url="/product-detail?id=${option.id}" ${option.id == banner.TargetProductID ? 'selected' : ''}>${option.name}</option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                        <div class="col-md-8 banner-scope-target" data-scope-target="VARIANT">
                                            <label class="form-label small text-muted" for="bannerTargetVariant">Chọn biến thể</label>
                                            <select class="form-select" id="bannerTargetVariant" name="targetVariantID">
                                                <option value="">-- Chọn biến thể --</option>
                                                <c:forEach var="option" items="${variantOptions}">
                                                    <option value="${option.id}" data-category="${option.categoryID}" data-brand="${option.brandID}" data-product="${option.productID}" data-url="/product-detail?id=${option.productID}&amp;variantID=${option.id}" ${option.id == banner.TargetVariantID ? 'selected' : ''}>${option.name}</option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                    </div>
                                    <div class="input-group mt-2">
                                        <span class="input-group-text"><i class="bi bi-link-45deg"></i></span>
                                        <input class="form-control banner-target-preview" id="bannerLinkPreview" value="${banner.LinkUrl}" placeholder="Chọn một cấp để tự tạo link" readonly>
                                        <button class="btn btn-outline-primary" type="button" id="bannerTargetOpen">Mở</button>
                                        <button class="btn btn-outline-secondary" type="button" id="bannerTargetReset">Đặt lại</button>
                                    </div>
                                </div>
                            </div>
                            <div class="row g-3">
                                <div class="col-md-4"><label class="form-label">Vị trí</label><select class="form-select" name="position"><option value="HOME_TOP" ${empty banner.Position || banner.Position == 'HOME_TOP' ? 'selected' : ''}>Đầu trang chủ</option><option value="HOME_OFFER" ${banner.Position == 'HOME_OFFER' ? 'selected' : ''}>Ưu đãi trang chủ</option><option value="HOME_MIDDLE" ${banner.Position == 'HOME_MIDDLE' ? 'selected' : ''}>Giữa trang chủ</option><option value="SHOP_TOP" ${banner.Position == 'SHOP_TOP' ? 'selected' : ''}>Đầu trang cửa hàng</option></select></div>
                                <div class="col-md-4"><label class="form-label">Thứ tự</label><input class="form-control" type="number" name="displayOrder" value="${empty banner.DisplayOrder ? 0 : banner.DisplayOrder}"></div>
                                <div class="col-md-4 d-flex align-items-end"><div class="form-check form-switch mb-2"><input class="form-check-input" type="checkbox" name="active" id="bannerActive" ${!hasBannerForm || banner.IsActive ? 'checked' : ''}><label class="form-check-label" for="bannerActive">Đang bật</label></div></div>
                            </div>
                            <div class="row g-3 mt-1">
                                <div class="col-md-6"><label class="form-label">Bắt đầu</label><input class="form-control" type="datetime-local" name="startAt" value="${fn:replace(banner.StartAt, ' ', 'T')}"></div>
                                <div class="col-md-6"><label class="form-label">Kết thúc</label><input class="form-control" type="datetime-local" name="endAt" value="${fn:replace(banner.EndAt, ' ', 'T')}"></div>
                            </div>
                            <div class="mt-3">
                                <label class="form-label ${!isEditBanner ? 'required' : ''}">Ảnh banner</label>
                                <input class="form-control" type="file" name="imageFile" accept=".jpg,.jpeg,.png,.gif,.webp,image/jpeg,image/png,image/gif,image/webp" data-admin-image-input>
                                <small class="form-text">JPG, PNG, GIF, WEBP. Tối đa 2MB. Đầu trang chủ: 1920x640. Banner 2 ô: 1200x420. Đầu trang cửa hàng: 1920x420. Nên chừa lề an toàn 120px cho chữ và logo.</small>
                                <div class="admin-image-preview ${empty banner.ImageUrl ? 'd-none' : ''}" data-admin-image-preview>
                                    <button class="admin-image-preview-thumb admin-image-preview-thumb-banner" type="button" data-admin-image-preview-open title="Xem ảnh lớn">
                                        <img src="${pageContext.request.contextPath}/assets/client/img/${banner.ImageUrl}" alt="${empty banner.Title ? 'Xem trước ảnh banner' : banner.Title}" data-admin-image-preview-img>
                                    </button>
                                    <div>
                                        <strong>Xem trước ảnh banner</strong>
                                        <span>Bấm vào ảnh để xem kích thước lớn.</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="card-footer d-flex gap-2"><button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu banner</button><a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/banners">Hủy</a></div>
                    </form>
                </div>
            </div>
            <div class="col-lg-4"><div class="card admin-guide-card"><div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div><div class="card-body"><ul class="mb-0"><li>Ảnh banner nên có chữ/thiết kế sẵn vì website chỉ hiển thị ảnh.</li><li>Đầu trang chủ dùng 1920x640, banner 2 ô dùng 1200x420, đầu trang cửa hàng dùng 1920x420.</li><li>Đặt nội dung quan trọng cách mép ảnh ít nhất 120px để đẹp trên nhiều màn hình.</li><li>Đầu trang chủ tối đa 5 banner, ưu đãi và giữa trang chủ tối đa 2 banner trùng lịch, đầu cửa hàng tối đa 3 banner trùng lịch.</li><li>Link nên dẫn đến danh mục, sản phẩm hoặc khuyến mãi đang chạy.</li><li>Dùng lịch bắt đầu/kết thúc khi chuẩn bị chiến dịch trước.</li></ul></div></div></div>
        </div>
    </div></div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
