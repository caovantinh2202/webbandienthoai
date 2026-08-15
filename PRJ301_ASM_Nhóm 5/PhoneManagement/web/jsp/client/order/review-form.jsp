<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Đánh giá sản phẩm"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="orders"/>
</jsp:include>

<div class="container py-5 client-page-content">
    <c:if test="${not empty orderMessage}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(orderMessage)}" data-client-toast-type="success"></div>
    </c:if>
    <c:if test="${not empty orderError}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(orderError)}" data-client-toast-type="error"></div>
    </c:if>

    <section class="review-form-card">
        <div class="review-flow-hero">
            <h2><i class="fa fa-star me-2"></i>Đánh giá sản phẩm</h2>
            <p>Chia sẻ trải nghiệm của bạn để giúp người mua khác đưa ra quyết định tốt hơn</p>
        </div>
        <div class="review-form-product">
            <img src="${pageContext.request.contextPath}/assets/client/img/${reviewItem.ImageUrl}" alt="${reviewItem.ProductName}">
            <div>
                <small>Phiên bản: ${reviewItem.VariantName}</small>
                <h3>${reviewItem.ProductName}</h3>
                <span>SKU: ${reviewItem.SKU}</span>
            </div>
        </div>

        <form action="${pageContext.request.contextPath}/reviews/save" method="post" enctype="multipart/form-data" class="review-write-form">
            <input type="hidden" name="orderID" value="${order.orderID}">
            <input type="hidden" name="orderDetailID" value="${reviewItem.OrderDetailID}">
            <input type="hidden" id="reviewRating" name="rating" value="${empty reviewItem.Rating ? 5 : reviewItem.Rating}">

            <div class="mb-4">
                <label class="form-label fw-bold">Đánh giá của bạn <span class="text-danger">*</span></label>
                <div class="review-star-picker" data-review-star-picker>
                    <c:forEach begin="1" end="5" var="star">
                        <button type="button" class="review-star-button ${star <= (empty reviewItem.Rating ? 5 : reviewItem.Rating) ? 'active' : ''}" data-rating="${star}" aria-label="${star} sao">
                            <i class="fa fa-star"></i>
                        </button>
                    </c:forEach>
                    <span>Chọn số sao</span>
                </div>
            </div>

            <div class="mb-4">
                <label class="form-label fw-bold">Tiêu đề đánh giá <span class="text-muted">(Không bắt buộc)</span></label>
                <input class="form-control" name="title" maxlength="100" data-review-counter="title" placeholder="Ví dụ: Sản phẩm chất lượng, đóng gói cẩn thận">
                <div class="form-text text-end" data-review-counter-output="title">0/100 ký tự</div>
            </div>

            <div class="mb-4">
                <label class="form-label fw-bold">Nội dung đánh giá <span class="text-muted">(Không bắt buộc)</span></label>
                <textarea class="form-control" name="comment" rows="5" maxlength="1000" data-review-counter="comment" placeholder="Chia sẻ chi tiết trải nghiệm của bạn về sản phẩm: chất lượng, độ bền, cảm giác khi sử dụng...">${reviewItem.Comment}</textarea>
                <div class="form-text text-end" data-review-counter-output="comment">0/1000 ký tự</div>
            </div>

            <div class="mb-4 review-image-field">
                <div class="review-image-label-row">
                    <label class="form-label fw-bold mb-0">Hình ảnh sản phẩm</label>
                    <span class="text-muted">(Tối đa 5 ảnh, mỗi ảnh không quá 2MB)</span>
                </div>
                <div class="review-image-preview-grid" data-review-image-preview>
                    <label class="review-image-upload" data-review-image-upload>
                        <input type="file" name="reviewImages" accept=".jpg,.jpeg,.png,.gif,.webp" multiple>
                        <i class="fa fa-camera"></i>
                        <span>Thêm ảnh</span>
                    </label>
                </div>
                <small class="d-block text-muted mt-2"><i class="fa fa-info-circle me-1"></i>Chấp nhận định dạng: JPG, PNG, GIF, WEBP. Tối đa 5 ảnh.</small>
            </div>

            <div class="review-guide-box">
                <strong><i class="fa fa-lightbulb me-2"></i>Hướng dẫn viết đánh giá</strong>
                <p>✓ Mô tả trải nghiệm thực tế khi sử dụng sản phẩm</p>
                <p>✓ Đề cập đến chất lượng, độ bền và tính năng đáng chú ý</p>
                <p>✓ Thêm hình ảnh thực tế để đánh giá hữu ích hơn</p>
                <p>✓ Tránh sử dụng ngôn ngữ không phù hợp</p>
            </div>

            <div class="review-form-actions">
                <a class="btn btn-outline-secondary rounded-pill px-4" href="${pageContext.request.contextPath}/orders/review?orderID=${order.orderID}">
                    <i class="fa fa-arrow-left me-2"></i>Quay lại
                </a>
                <button class="btn review-submit-button rounded-pill px-5" type="submit">
                    <i class="fa fa-paper-plane me-2"></i>Gửi đánh giá
                </button>
            </div>
        </form>
    </section>
</div>

<script>
document.addEventListener('DOMContentLoaded', function () {
    const picker = document.querySelector('[data-review-star-picker]');
    const input = document.getElementById('reviewRating');
    if (picker && input) {
        picker.querySelectorAll('.review-star-button').forEach(function (button) {
            button.addEventListener('click', function () {
                const rating = Number(button.dataset.rating || 5);
                input.value = rating;
                picker.querySelectorAll('.review-star-button').forEach(function (item) {
                    item.classList.toggle('active', Number(item.dataset.rating || 0) <= rating);
                });
            });
        });
    }

    document.querySelectorAll('[data-review-counter]').forEach(function (field) {
        const key = field.dataset.reviewCounter;
        const output = document.querySelector('[data-review-counter-output="' + key + '"]');
        const max = Number(field.getAttribute('maxlength') || 0);
        const updateCounter = function () {
            if (output && max > 0) {
                output.textContent = field.value.length + '/' + max + ' ký tự';
            }
        };
        field.addEventListener('input', updateCounter);
        updateCounter();
    });

    const form = document.querySelector('.review-write-form');
    const imageInput = document.querySelector('[data-review-image-upload] input[type="file"]');
    const uploadTile = document.querySelector('[data-review-image-upload]');
    const previewGrid = document.querySelector('[data-review-image-preview]');
    const maxReviewImages = 5;
    const maxReviewImageSize = 2 * 1024 * 1024;
    const allowedReviewImageTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
    const allowedReviewImageExtensions = /\.(jpe?g|png|gif|webp)$/i;
    let selectedReviewImages = [];

    function reviewToast(message, error) {
        if (window.showClientToast) {
            window.showClientToast(message, error !== false);
            return;
        }
        alert(message);
    }

    function reviewImageKey(file) {
        return [file.name, file.size, file.lastModified].join(':');
    }

    function isValidReviewImage(file) {
        const fileName = file.name || '';
        const type = (file.type || '').toLowerCase();
        if (!allowedReviewImageExtensions.test(fileName) || (type && allowedReviewImageTypes.indexOf(type) === -1)) {
            return 'Ảnh đánh giá chỉ hỗ trợ JPG, PNG, GIF hoặc WEBP.';
        }
        if (file.size > maxReviewImageSize) {
            return 'Mỗi ảnh đánh giá không được vượt quá 2MB.';
        }
        return '';
    }

    function syncReviewImageInput() {
        if (!imageInput || typeof DataTransfer === 'undefined') {
            return;
        }
        const transfer = new DataTransfer();
        selectedReviewImages.forEach(function (entry) {
            transfer.items.add(entry.file);
        });
        imageInput.files = transfer.files;
    }

    function renderReviewImagePreviews() {
        if (!previewGrid || !uploadTile) {
            return;
        }
        previewGrid.innerHTML = '';
        selectedReviewImages.forEach(function (entry) {
            const item = document.createElement('div');
            item.className = 'review-image-preview-item';

            const previewLink = document.createElement('a');
            previewLink.href = entry.url;
            previewLink.dataset.lightbox = 'selected-review-images';
            previewLink.dataset.title = entry.file.name;
            previewLink.className = 'review-image-preview-link';

            const image = document.createElement('img');
            image.src = entry.url;
            image.alt = 'Ảnh đánh giá đã chọn';
            previewLink.appendChild(image);

            const removeButton = document.createElement('button');
            removeButton.type = 'button';
            removeButton.className = 'review-image-remove';
            removeButton.setAttribute('aria-label', 'Xóa ảnh ' + entry.file.name);
            removeButton.innerHTML = '<i class="fa fa-times"></i>';
            removeButton.addEventListener('click', function () {
                URL.revokeObjectURL(entry.url);
                selectedReviewImages = selectedReviewImages.filter(function (item) {
                    return item.key !== entry.key;
                });
                syncReviewImageInput();
                renderReviewImagePreviews();
            });

            const name = document.createElement('span');
            name.textContent = entry.file.name;

            item.appendChild(previewLink);
            item.appendChild(removeButton);
            item.appendChild(name);
            previewGrid.appendChild(item);
        });
        uploadTile.hidden = selectedReviewImages.length >= maxReviewImages;
        previewGrid.appendChild(uploadTile);
    }

    function discardPendingReviewImages(entries) {
        entries.forEach(function (entry) {
            URL.revokeObjectURL(entry.url);
        });
    }

    if (imageInput && previewGrid && uploadTile) {
        imageInput.addEventListener('change', function () {
            const incomingFiles = Array.from(imageInput.files || []);
            if (incomingFiles.length === 0) {
                syncReviewImageInput();
                return;
            }
            if (selectedReviewImages.length + incomingFiles.length > maxReviewImages) {
                reviewToast('Bạn chỉ có thể tải tối đa 5 ảnh cho mỗi đánh giá.', true);
                syncReviewImageInput();
                return;
            }
            const existingKeys = new Set(selectedReviewImages.map(function (entry) {
                return entry.key;
            }));
            const nextEntries = [];
            for (const file of incomingFiles) {
                const error = isValidReviewImage(file);
                if (error) {
                    discardPendingReviewImages(nextEntries);
                    reviewToast(error, true);
                    syncReviewImageInput();
                    return;
                }
                const key = reviewImageKey(file);
                if (existingKeys.has(key)) {
                    discardPendingReviewImages(nextEntries);
                    reviewToast('Ảnh này đã được chọn rồi.', true);
                    syncReviewImageInput();
                    return;
                }
                existingKeys.add(key);
                nextEntries.push({
                    key: key,
                    file: file,
                    url: URL.createObjectURL(file)
                });
            }
            selectedReviewImages = selectedReviewImages.concat(nextEntries);
            syncReviewImageInput();
            renderReviewImagePreviews();
        });
        renderReviewImagePreviews();
    }

    if (form) {
        form.addEventListener('submit', function (event) {
            const ratingValue = Number((input && input.value) || 0);
            if (!ratingValue || ratingValue < 1 || ratingValue > 5) {
                event.preventDefault();
                reviewToast('Vui lòng chọn số sao đánh giá.', true);
                return;
            }
            if (selectedReviewImages.length > maxReviewImages) {
                event.preventDefault();
                reviewToast('Bạn chỉ có thể tải tối đa 5 ảnh cho mỗi đánh giá.', true);
                return;
            }
            for (const entry of selectedReviewImages) {
                const error = isValidReviewImage(entry.file);
                if (error) {
                    event.preventDefault();
                    reviewToast(error, true);
                    return;
                }
            }
            syncReviewImageInput();
        });
    }

    window.addEventListener('beforeunload', function () {
        selectedReviewImages.forEach(function (entry) {
            URL.revokeObjectURL(entry.url);
        });
    });
});
</script>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
