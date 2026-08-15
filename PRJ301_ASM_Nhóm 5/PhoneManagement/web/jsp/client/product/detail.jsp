<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:if test="${empty product || product.productID <= 0}">
    <c:redirect url="/products"/>
</c:if>
<c:url var="productDetailReturnUrl" value="/product-detail">
    <c:param name="id" value="${product.productID}"/>
    <c:if test="${selectedVariantID > 0}">
        <c:param name="variantID" value="${selectedVariantID}"/>
    </c:if>
</c:url>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="${product.productName}"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="shop"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Chi tiết sản phẩm</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/products">Cửa hàng</a></li>
        <li class="breadcrumb-item active text-white">${product.productName}</li>
    </ol>
</div>

<div class="container-fluid py-5 client-page-content" data-product-detail-page>
    <c:if test="${not empty productReviewMessage}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(productReviewMessage)}" data-client-toast-type="success"></div>
    </c:if>
    <c:if test="${not empty productReviewError}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(productReviewError)}" data-client-toast-type="error"></div>
    </c:if>
    <div class="container py-5">
        <c:set var="detailImage" value="${empty product.imageUrl ? 'product-1.png' : product.imageUrl}"/>
        <div class="row g-5">
            <div class="col-lg-5 wow fadeInLeft" data-wow-delay="0.1s">
                <div class="product-gallery" data-product-gallery>
                    <div class="product-gallery-stage">
                        <button type="button" class="product-gallery-nav product-gallery-prev" data-gallery-prev aria-label="Ảnh trước">
                            <i class="fa fa-angle-left"></i>
                        </button>
                        <div class="product-gallery-carousel owl-carousel" data-gallery-carousel>
                            <c:forEach var="image" items="${product.images}" varStatus="loop">
                                <a class="product-gallery-main-link" href="${pageContext.request.contextPath}/assets/client/img/${image}" data-lightbox="product">
                                    <img class="product-gallery-main product-thumb"
                                         src="${pageContext.request.contextPath}/assets/client/img/${image}"
                                         alt="${product.productName} ${loop.count}"
                                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                </a>
                            </c:forEach>
                        </div>
                        <button type="button" class="product-gallery-nav product-gallery-next" data-gallery-next aria-label="Ảnh tiếp theo">
                            <i class="fa fa-angle-right"></i>
                        </button>
                    </div>
                    <div class="product-gallery-thumbs">
                        <c:forEach var="image" items="${product.images}" varStatus="loop">
                            <button type="button" class="product-gallery-thumb ${loop.first ? 'active' : ''}" data-gallery-index="${loop.index}" data-gallery-image="${image}" aria-label="Xem ảnh ${loop.count}">
                                <img src="${pageContext.request.contextPath}/assets/client/img/${image}" alt="${product.productName} ${loop.count}" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                            </button>
                        </c:forEach>
                    </div>
                </div>
            </div>
            <div class="col-lg-7 wow fadeInRight" data-wow-delay="0.2s">
                <span class="text-primary">${product.categoryName}</span>
                <h2 class="mb-3">${product.productName}</h2>
                <a class="d-flex align-items-center flex-wrap gap-2 mb-2 product-detail-rating" href="#reviews" aria-label="Xem đánh giá sản phẩm">
                    <div class="d-flex">
                        <c:forEach begin="1" end="5" var="star">
                            <i class="${star <= roundedRating ? 'fas' : 'far'} fa-star"></i>
                        </c:forEach>
                    </div>
                    <span class="text-muted">
                        <fmt:formatNumber value="${averageRating}" type="number" maxFractionDigits="1"/> (${fn:length(reviews)} đánh giá) · Đã bán ${product.soldQuantity}
                    </span>
                </a>
                <c:if test="${not empty product.shortDescription}">
                    <p class="product-detail-short-description">${fn:escapeXml(product.shortDescription)}</p>
                </c:if>
                <div class="product-detail-quick-actions mb-3">
                    <form action="${pageContext.request.contextPath}/wishlist/toggle" method="post" class="wishlist-toggle-form product-detail-inline-wishlist" data-product-id="${product.productID}">
                        <input type="hidden" name="productID" value="${product.productID}">
                        <input type="hidden" name="id" value="${product.productID}">
                        <input type="hidden" name="returnUrl" value="${productDetailReturnUrl}">
                        <button type="submit" class="product-detail-action-link ${product.wishlisted ? 'active' : ''}" data-wishlist-card="true" data-product-id="${product.productID}">
                            <i class="${product.wishlisted ? 'fas' : 'far'} fa-heart"></i><span>${product.wishlisted ? 'Đã yêu thích' : 'Yêu thích'}</span>
                        </button>
                    </form>
                    <a class="product-detail-action-link" href="#specificationPane" data-open-spec-tab="true"><i class="fa fa-microchip"></i><span>Thông số</span></a>
                    <button type="button"
                            class="product-detail-action-link compare-toggle-button"
                            data-compare-id="${product.productID}"
                            data-compare-name="${product.productName}"
                            data-compare-image="${detailImage}"
                            data-compare-price="${product.price}"
                            data-compare-old-price="${product.oldPrice}"
                            data-compare-url="${pageContext.request.contextPath}/product-detail?id=${product.productID}">
                        <i class="fa fa-plus-circle"></i><span>So sánh</span>
                    </button>
                    <button type="button"
                            class="product-detail-action-link product-detail-chat-link"
                            data-support-product-button
                            data-product-id="${product.productID}">
                        <i class="fa fa-comments"></i><span>Chat nhanh</span>
                    </button>
                </div>
                <div class="product-detail-price-wrap mb-4">
                    <del id="selectedVariantOldPrice" class="product-detail-old-price ${product.oldPrice > product.price ? '' : 'd-none'}">
                        <fmt:formatNumber value="${product.oldPrice}" type="number" maxFractionDigits="0"/> ₫
                    </del>
                    <h3 id="selectedVariantPrice" class="product-detail-price mb-0"><fmt:formatNumber value="${product.price}" type="number" maxFractionDigits="0"/> ₫</h3>
                </div>

                <form action="${pageContext.request.contextPath}/cart" method="post" class="client-add-cart-form">
                    <input type="hidden" name="action" value="add">

                    <div class="mb-4">
                        <h5>Phiên bản</h5>
                        <div id="variantAttributePicker" class="variant-attribute-picker"></div>
                        <div id="variantSourceList" class="variant-source-list">
                        <c:forEach var="variant" items="${product.variants}" varStatus="loop">
                            <label class="variant-option border rounded p-3 mb-2 d-block ${variant.stock <= 0 ? 'opacity-75' : ''}"
                                   data-price="${variant.sellingPrice}"
                                   data-old-price="${variant.oldPrice}"
                                   data-stock="${variant.stock}"
                                   data-sku="${variant.sku}"
                                   data-name="${fn:escapeXml(variant.variantName)}"
                                   data-attributes="${fn:escapeXml(variant.attributes)}">
                                <input class="form-check-input me-2" type="radio" name="variantID" value="${variant.variantID}" ${variant.variantID == selectedVariantID ? 'checked' : ''}>
                                <span class="fw-semibold">${variant.variantName}</span>
                                <span class="text-muted ms-2">${variant.attributes}</span>
                                <span class="float-end text-primary">
                                    <c:if test="${variant.oldPrice > variant.sellingPrice}">
                                        <del class="variant-old-price"><fmt:formatNumber value="${variant.oldPrice}" type="number" maxFractionDigits="0"/> ₫</del>
                                    </c:if>
                                    <span><fmt:formatNumber value="${variant.sellingPrice}" type="number" maxFractionDigits="0"/> ₫</span>
                                </span>
                                <small class="d-block text-muted mt-1">SKU: ${variant.sku} · Còn hàng: ${variant.stock}</small>
                            </label>
                        </c:forEach>
                        </div>
                        <div class="small text-muted mt-2 selected-variant-summary">
                            <span>Đang chọn: <span id="selectedVariantName" class="fw-semibold"></span></span>
                            <span>SKU: <span id="selectedVariantSku"></span></span>
                            <span class="selected-variant-stock-line">Còn lại: <span id="selectedVariantStock" class="detail-stock-status"></span></span>
                        </div>
                    </div>

                    <div class="product-detail-purchase-row">
                        <div class="input-group detail-quantity-control quantity">
                            <button type="button" class="btn btn-minus"><i class="fa fa-minus"></i></button>
                            <input id="detailQuantity" name="quantity" type="number" min="1" class="form-control text-center" value="1">
                            <button type="button" class="btn btn-plus"><i class="fa fa-plus"></i></button>
                        </div>
                        <button id="addCartButton" type="submit" class="btn detail-cart-button">
                            <i class="fa fa-shopping-cart me-2"></i>Bỏ vào giỏ hàng
                        </button>
                    </div>
                    <button id="buyNowButton" type="submit" name="buyNow" value="true" class="btn detail-buy-now-button">
                        Mua ngay
                    </button>
                </form>
            </div>
        </div>

        <div class="product-detail-tabs mt-5 wow fadeInUp" data-wow-delay="0.1s">
            <ul class="nav product-detail-tab-nav" id="productDetailTabs" role="tablist">
                <li class="nav-item" role="presentation">
                    <button class="nav-link active" id="description-tab" data-bs-toggle="tab" data-bs-target="#descriptionPane" type="button" role="tab" aria-controls="descriptionPane" aria-selected="true">
                        Mô tả sản phẩm
                    </button>
                </li>
                <li class="nav-item" role="presentation">
                    <button class="nav-link" id="specification-tab" data-bs-toggle="tab" data-bs-target="#specificationPane" type="button" role="tab" aria-controls="specificationPane" aria-selected="false">
                        Thông số kỹ thuật
                    </button>
                </li>
                <li class="nav-item" role="presentation">
                    <button class="nav-link" id="commitment-tab" data-bs-toggle="tab" data-bs-target="#commitmentPane" type="button" role="tab" aria-controls="commitmentPane" aria-selected="false">
                        Cam kết sản phẩm
                    </button>
                </li>
            </ul>
            <div class="tab-content product-detail-tab-content" id="productDetailTabContent">
                <div class="tab-pane fade show active" id="descriptionPane" role="tabpanel" aria-labelledby="description-tab">
                    <p class="mb-0">${product.description}</p>
                </div>
                <div class="tab-pane fade" id="specificationPane" role="tabpanel" aria-labelledby="specification-tab">
                    <div class="product-spec-heading">
                        <h4>Thông số kỹ thuật</h4>
                        <a href="#specificationPane">Xem tất cả <i class="fa fa-angle-right ms-1"></i></a>
                    </div>
                    <div class="table-responsive">
                        <table class="table product-spec-table mb-0">
                            <tbody>
                            <tr>
                                <th>Thương hiệu</th>
                                <td>${product.brandName}</td>
                            </tr>
                            <c:forEach var="spec" items="${product.specifications}">
                                <tr>
                                    <th>${spec.specName}</th>
                                    <td>${spec.specValue}</td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <div class="tab-pane fade" id="commitmentPane" role="tabpanel" aria-labelledby="commitment-tab">
                    <div class="product-commitment-grid">
                        <article class="product-commitment-card">
                            <span><i class="fa fa-box-open"></i></span>
                            <strong>Đầy đủ phụ kiện</strong>
                            <p>Sản phẩm mới, nguyên trạng, đi kèm phụ kiện theo tiêu chuẩn từ nhà sản xuất.</p>
                        </article>
                        <article class="product-commitment-card">
                            <span><i class="fa fa-shield-alt"></i></span>
                            <strong>Bảo hành chính hãng</strong>
                            <p>Bảo hành theo thời hạn công bố. Hỗ trợ 1 đổi 1 trong 30 ngày nếu có lỗi phần cứng từ nhà sản xuất.</p>
                        </article>
                        <article class="product-commitment-card">
                            <span><i class="fa fa-clipboard-check"></i></span>
                            <strong>Kiểm tra trước khi giao</strong>
                            <p>Đội ngũ Aura Mobile kiểm tra ngoại hình, phụ kiện, số seri và tình trạng kích hoạt trước khi bàn giao.</p>
                        </article>
                        <article class="product-commitment-card">
                            <span><i class="fa fa-tags"></i></span>
                            <strong>Giá rõ ràng</strong>
                            <p>Giá sản phẩm đã bao gồm thuế VAT. Không phát sinh chi phí ngoài các khoản được xác nhận ở bước thanh toán.</p>
                        </article>
                    </div>
                </div>
            </div>
        </div>

        <c:if test="${not empty relatedProducts}">
            <section class="product related-products-section mt-5 wow fadeInUp" data-wow-delay="0.1s" data-related-carousel>
                <div class="related-products-heading">
                    <h3>Có thể bạn cũng thích</h3>
                </div>
                <button type="button" class="related-products-nav related-products-prev" data-related-prev aria-label="Sản phẩm trước">
                    <i class="fa fa-angle-left"></i>
                </button>
                <button type="button" class="related-products-nav related-products-next" data-related-next aria-label="Sản phẩm tiếp theo">
                    <i class="fa fa-angle-right"></i>
                </button>
                <div class="related-products-viewport">
                    <div class="related-products-track" data-related-track>
                        <c:forEach var="related" items="${relatedProducts}" varStatus="loop">
                            <div class="related-product-slide">
                                <jsp:include page="/jsp/client/components/product-card.jsp">
                                    <jsp:param name="image" value="${related.imageUrl}"/>
                                    <jsp:param name="name" value="${related.productName}"/>
                                    <jsp:param name="productID" value="${related.productID}"/>
                                    <jsp:param name="category" value="${related.categoryName}"/>
                                    <jsp:param name="price" value="${related.price}"/>
                                    <jsp:param name="oldPrice" value="${related.oldPrice}"/>
                                    <jsp:param name="badgeLabel" value="${related.badgeLabel}"/>
                                    <jsp:param name="badgeClass" value="${related.badgeClass}"/>
                                    <jsp:param name="sold" value="${related.soldQuantity}"/>
                                    <jsp:param name="wishlisted" value="${related.wishlisted}"/>
                                    <jsp:param name="averageRating" value="${related.averageRating}"/>
                                    <jsp:param name="roundedRating" value="${related.roundedRating}"/>
                                    <jsp:param name="detailUrl" value="${pageContext.request.contextPath}/product-detail?id=${related.productID}&amp;variantID=${related.defaultVariantID}"/>
                                    <jsp:param name="delay" value="0.${(loop.index % 4) + 1}s"/>
                                </jsp:include>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </section>
        </c:if>

        <div class="row mt-5" id="reviews">
            <div class="col-12 wow fadeInUp" data-wow-delay="0.1s">
                <div class="product-review-shell">
                    <h3 class="product-review-heading"><i class="fa fa-star"></i>Đánh giá sản phẩm</h3>
                    <c:set var="reviewCount" value="${fn:length(reviews)}"/>
                    <c:set var="star5" value="0"/>
                    <c:set var="star4" value="0"/>
                    <c:set var="star3" value="0"/>
                    <c:set var="star2" value="0"/>
                    <c:set var="star1" value="0"/>
                    <c:forEach var="review" items="${reviews}">
                        <c:choose>
                            <c:when test="${review.Rating == 5}"><c:set var="star5" value="${star5 + 1}"/></c:when>
                            <c:when test="${review.Rating == 4}"><c:set var="star4" value="${star4 + 1}"/></c:when>
                            <c:when test="${review.Rating == 3}"><c:set var="star3" value="${star3 + 1}"/></c:when>
                            <c:when test="${review.Rating == 2}"><c:set var="star2" value="${star2 + 1}"/></c:when>
                            <c:otherwise><c:set var="star1" value="${star1 + 1}"/></c:otherwise>
                        </c:choose>
                    </c:forEach>
                    <div class="product-review-summary-box">
                        <div class="product-review-score">
                            <fmt:formatNumber var="averageRatingText" value="${averageRating}" type="number" minFractionDigits="1" maxFractionDigits="1"/>
                            <strong>${fn:replace(averageRatingText, '.', ',')}<span>/5</span></strong>
                            <div class="product-review-score-stars">
                                <c:forEach begin="1" end="5" var="star">
                                    <i class="${star <= roundedRating ? 'fas' : 'far'} fa-star"></i>
                                </c:forEach>
                            </div>
                            <p>${reviewCount} lượt đánh giá</p>
                            <button class="btn product-review-write-button" type="button" data-bs-toggle="modal" data-bs-target="#productReviewModal">
                                Viết đánh giá
                            </button>
                        </div>
                        <div class="product-review-bars">
                            <c:forEach begin="0" end="4" var="offset">
                                <c:set var="rating" value="${5 - offset}"/>
                                <c:set var="count" value="${rating == 5 ? star5 : (rating == 4 ? star4 : (rating == 3 ? star3 : (rating == 2 ? star2 : star1)))}"/>
                                <div class="product-review-bar-row">
                                    <span>${rating}<i class="fa fa-star"></i></span>
                                    <div><em style="width: ${reviewCount == 0 ? 0 : (count * 100 / reviewCount)}%"></em></div>
                                    <small>${count} đánh giá</small>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                    <div class="product-review-filter" data-review-filter>
                        <button class="active" type="button" data-rating="all">Tất cả</button>
                        <button type="button" data-rating="5">5<i class="fa fa-star"></i></button>
                        <button type="button" data-rating="4">4<i class="fa fa-star"></i></button>
                        <button type="button" data-rating="3">3<i class="fa fa-star"></i></button>
                        <button type="button" data-rating="2">2<i class="fa fa-star"></i></button>
                        <button type="button" data-rating="1">1<i class="fa fa-star"></i></button>
                    </div>
                </div>
                <c:choose>
                    <c:when test="${empty reviews}">
                        <div class="bg-light rounded p-4 text-center">
                            <i class="far fa-comment-dots fa-3x text-primary mb-3"></i>
                            <h5>Chưa có đánh giá nào</h5>
                            <p class="mb-0 text-muted">Hãy mua hàng và chia sẻ trải nghiệm của bạn sau khi nhận sản phẩm.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="product-review-list">
                            <c:forEach var="review" items="${reviews}">
                                <article class="product-review-entry" data-review-entry data-rating="${review.Rating}">
                                    <div class="product-review-avatar">
                                        <c:choose>
                                            <c:when test="${not empty review.AvatarUrl}">
                                                <c:choose>
                                                    <c:when test="${fn:startsWith(review.AvatarUrl, 'http')}">
                                                        <img src="${review.AvatarUrl}" alt="${review.FullName}">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <img src="${pageContext.request.contextPath}/assets/client/img/${review.AvatarUrl}" alt="${review.FullName}">
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:when>
                                            <c:otherwise>
                                                <span>${empty review.FullName ? 'K' : fn:substring(review.FullName, 0, 1)}</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div class="product-review-content">
                                        <div class="product-review-entry-head">
                                            <div>
                                                <h5>${review.FullName}</h5>
                                                <div class="product-review-entry-stars">
                                                    <c:forEach begin="1" end="5" var="star">
                                                        <i class="${star <= review.Rating ? 'fas' : 'far'} fa-star"></i>
                                                    </c:forEach>
                                                </div>
                                                <c:if test="${not empty review.VariantName}">
                                                    <small><i class="fa fa-tag"></i>Phiên bản: ${review.VariantName}</small>
                                                </c:if>
                                            </div>
                                            <c:if test="${not empty review.ReviewDate}">
                                                <time><i class="far fa-clock"></i>${review.ReviewDate}</time>
                                            </c:if>
                                        </div>
                                        <c:if test="${not empty review.ReviewTitle}">
                                            <h6 class="product-review-title">${review.ReviewTitle}</h6>
                                        </c:if>
                                        <c:if test="${not empty review.ReviewBody}">
                                            <p class="product-review-body">${review.ReviewBody}</p>
                                        </c:if>
                                        <c:if test="${not empty review.Images}">
                                            <div class="product-review-images">
                                                <c:forEach var="image" items="${review.Images}">
                                                    <a href="${pageContext.request.contextPath}/assets/client/img/${image}" data-lightbox="review-${review.ReviewID}">
                                                        <img class="review-thumb" src="${pageContext.request.contextPath}/assets/client/img/${image}" alt="Ảnh đánh giá"
                                                             onerror="this.closest('a').remove();">
                                                    </a>
                                                </c:forEach>
                                            </div>
                                        </c:if>
                                    </div>
                                </article>
                            </c:forEach>
                        </div>
                        <div class="bg-light rounded p-4 text-center d-none" data-review-empty-filter>
                            <i class="far fa-comment-dots fa-3x text-primary mb-3"></i>
                            <h5>Chưa có đánh giá phù hợp</h5>
                            <p class="mb-0 text-muted">Hãy chọn mức sao khác để xem thêm đánh giá.</p>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<div class="modal fade product-review-modal" id="productReviewModal" tabindex="-1" aria-labelledby="productReviewModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <form action="${pageContext.request.contextPath}/reviews/product/save" method="post" enctype="multipart/form-data" data-product-review-form>
                <div class="modal-header">
                    <h5 class="modal-title" id="productReviewModalLabel">Viết đánh giá</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="productID" value="${product.productID}">
                    <input type="hidden" id="productReviewVariantID" name="variantID" value="${selectedVariantID}">
                    <input type="hidden" id="productReviewRating" name="rating" value="5">
                    <div class="product-review-modal-product">
                        <img src="${pageContext.request.contextPath}/assets/client/img/${detailImage}" alt="${product.productName}" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                        <div>
                            <strong>${product.productName}</strong>
                            <small>Phiên bản: <span data-product-review-variant-name></span></small>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-bold">Đánh giá của bạn <span class="text-danger">*</span></label>
                        <div class="review-star-picker product-review-modal-stars" data-product-review-star-picker>
                            <c:forEach begin="1" end="5" var="star">
                                <button type="button" class="review-star-button active" data-rating="${star}" aria-label="${star} sao">
                                    <i class="fa fa-star"></i>
                                </button>
                            </c:forEach>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-bold" for="productReviewTitle">Tiêu đề <span class="text-muted">(Không bắt buộc)</span></label>
                        <input class="form-control" id="productReviewTitle" name="title" maxlength="100" placeholder="Ví dụ: Sản phẩm rất đáng mua">
                    </div>
                    <div class="mb-0">
                        <label class="form-label fw-bold" for="productReviewComment">Nội dung đánh giá <span class="text-danger">*</span></label>
                        <textarea class="form-control" id="productReviewComment" name="comment" rows="5" maxlength="1000" required placeholder="Chia sẻ cảm nhận của bạn về sản phẩm..."></textarea>
                    </div>
                    <div class="mt-3 review-image-field product-review-modal-image-field">
                        <div class="review-image-label-row">
                            <label class="form-label fw-bold mb-0">Hình ảnh sản phẩm</label>
                            <span class="text-muted">(Tối đa 5 ảnh, mỗi ảnh không quá 2MB)</span>
                        </div>
                        <div class="review-image-preview-grid" data-product-review-image-preview>
                            <label class="review-image-upload" data-product-review-image-upload>
                                <input type="file" name="reviewImages" accept=".jpg,.jpeg,.png,.gif,.webp" multiple>
                                <i class="fa fa-camera"></i>
                                <span>Thêm ảnh</span>
                            </label>
                        </div>
                        <small class="d-block text-muted mt-2"><i class="fa fa-info-circle me-1"></i>Chấp nhận định dạng: JPG, PNG, GIF, WEBP.</small>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary rounded-pill px-4" data-bs-dismiss="modal">Hủy</button>
                    <button type="submit" class="btn review-submit-button rounded-pill px-4">Gửi đánh giá</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
document.addEventListener('DOMContentLoaded', function () {
    const formatter = new Intl.NumberFormat('vi-VN');
    const options = document.querySelectorAll('.variant-option input[name="variantID"]');
    const variantCards = Array.from(document.querySelectorAll('.variant-option'));
    const variantPicker = document.getElementById('variantAttributePicker');
    const variantSourceList = document.getElementById('variantSourceList');
    const price = document.getElementById('selectedVariantPrice');
    const oldPrice = document.getElementById('selectedVariantOldPrice');
    const name = document.getElementById('selectedVariantName');
    const sku = document.getElementById('selectedVariantSku');
    const stock = document.getElementById('selectedVariantStock');
    const quantity = document.getElementById('detailQuantity');
    const quantityButtons = Array.from(document.querySelectorAll('.detail-quantity-control .btn-minus, .detail-quantity-control .btn-plus'));
    const addButton = document.getElementById('addCartButton');
    const buyNowButton = document.getElementById('buyNowButton');
    const reviewVariantInput = document.getElementById('productReviewVariantID');
    const reviewVariantName = document.querySelector('[data-product-review-variant-name]');
    const selectedAttributes = {};
    let hasAttributePicker = false;
    function initProductGallery() {
        const gallery = document.querySelector('[data-product-gallery]');
        if (!gallery) {
            return;
        }
        const carouselElement = gallery.querySelector('[data-gallery-carousel]');
        const thumbs = Array.from(gallery.querySelectorAll('.product-gallery-thumb'));
        const prev = gallery.querySelector('[data-gallery-prev]');
        const next = gallery.querySelector('[data-gallery-next]');
        if (!carouselElement || !thumbs.length) {
            return;
        }

        function syncThumbs(index) {
            thumbs.forEach(function (item, itemIndex) {
                item.classList.toggle('active', itemIndex === index);
            });
        }

        if (!window.jQuery || !window.jQuery.fn || !window.jQuery.fn.owlCarousel) {
            const slides = Array.from(carouselElement.querySelectorAll('.product-gallery-main-link'));
            let fallbackIndex = 0;
            function showFallback(index) {
                fallbackIndex = (index + slides.length) % slides.length;
                slides.forEach(function (slide, slideIndex) {
                    slide.hidden = slideIndex !== fallbackIndex;
                });
                syncThumbs(fallbackIndex);
            }
            thumbs.forEach(function (thumb, index) {
                thumb.addEventListener('click', function () {
                    showFallback(index);
                });
            });
            prev?.addEventListener('click', function () {
                showFallback(fallbackIndex - 1);
            });
            next?.addEventListener('click', function () {
                showFallback(fallbackIndex + 1);
            });
            showFallback(0);
            return;
        }

        const $carousel = window.jQuery(carouselElement);
        $carousel.on('initialized.owl.carousel changed.owl.carousel', function (event) {
            if (!event.item || !event.relatedTarget) {
                return;
            }
            syncThumbs(event.relatedTarget.relative(event.item.index));
        });
        $carousel.owlCarousel({
            items: 1,
            loop: thumbs.length > 1,
            margin: 0,
            dots: false,
            nav: false,
            autoplay: thumbs.length > 1,
            autoplayTimeout: 4200,
            autoplaySpeed: 1100,
            autoplayHoverPause: true,
            smartSpeed: 1100,
            mouseDrag: thumbs.length > 1,
            touchDrag: thumbs.length > 1,
            pullDrag: thumbs.length > 1
        });

        thumbs.forEach(function (thumb, thumbIndex) {
            thumb.addEventListener('click', function () {
                $carousel.trigger('to.owl.carousel', [thumbIndex, 1100, true]);
                $carousel.trigger('play.owl.autoplay', [4200, 1100]);
            });
        });
        prev?.addEventListener('click', function () {
            $carousel.trigger('prev.owl.carousel', [1100]);
            $carousel.trigger('play.owl.autoplay', [4200, 1100]);
        });
        next?.addEventListener('click', function () {
            $carousel.trigger('next.owl.carousel', [1100]);
            $carousel.trigger('play.owl.autoplay', [4200, 1100]);
        });
        syncThumbs(0);
    }

    function initRelatedCarousel() {
        const carousel = document.querySelector('[data-related-carousel]');
        if (!carousel) {
            return;
        }
        const track = carousel.querySelector('[data-related-track]');
        let slides = Array.from(carousel.querySelectorAll('.related-product-slide'));
        const prev = carousel.querySelector('[data-related-prev]');
        const next = carousel.querySelector('[data-related-next]');
        if (!track || slides.length <= 1) {
            return;
        }
        const sourceCount = slides.length;
        while (slides.length < 6) {
            slides.slice(0, sourceCount).forEach(function (slide) {
                if (slides.length < 6) {
                    track.appendChild(slide.cloneNode(true));
                }
            });
            slides = Array.from(carousel.querySelectorAll('.related-product-slide'));
        }
        let index = 0;
        let timer = null;

        function visibleCount() {
            if (window.innerWidth < 576) {
                return 1;
            }
            if (window.innerWidth < 992) {
                return 2;
            }
            return 4;
        }

        function goTo(nextIndex) {
            const maxIndex = Math.max(0, slides.length - visibleCount());
            index = nextIndex > maxIndex ? 0 : (nextIndex < 0 ? maxIndex : nextIndex);
            const slideWidth = slides[0].getBoundingClientRect().width;
            const gap = parseFloat(window.getComputedStyle(track).columnGap || window.getComputedStyle(track).gap || 0) || 0;
            track.style.transform = 'translateX(-' + ((slideWidth + gap) * index) + 'px)';
        }

        function startAuto() {
            stopAuto();
            timer = window.setInterval(function () {
                goTo(index + 1);
            }, 4500);
        }

        function stopAuto() {
            if (timer) {
                window.clearInterval(timer);
                timer = null;
            }
        }

        prev?.addEventListener('click', function () {
            goTo(index - 1);
            startAuto();
        });
        next?.addEventListener('click', function () {
            goTo(index + 1);
            startAuto();
        });
        carousel.addEventListener('mouseenter', stopAuto);
        carousel.addEventListener('mouseleave', startAuto);
        window.addEventListener('resize', function () {
            goTo(index);
        });
        goTo(0);
        startAuto();
    }

    initProductGallery();
    initRelatedCarousel();
    initReviewFilter();
    initProductReviewModal();

    document.querySelectorAll('[data-open-spec-tab]').forEach(function (trigger) {
        trigger.addEventListener('click', function (event) {
            event.preventDefault();
            const specTab = document.getElementById('specification-tab');
            if (specTab && window.bootstrap && window.bootstrap.Tab) {
                const tab = typeof window.bootstrap.Tab.getInstance === 'function'
                    ? window.bootstrap.Tab.getInstance(specTab) || new window.bootstrap.Tab(specTab)
                    : new window.bootstrap.Tab(specTab);
                tab.show();
            }
            const tabs = document.querySelector('.product-detail-tabs');
            if (tabs) {
                tabs.scrollIntoView({behavior: 'smooth', block: 'start'});
            }
        });
    });

    document.querySelector('.product-detail-rating')?.addEventListener('click', function (event) {
        const reviews = document.getElementById('reviews');
        if (!reviews) {
            return;
        }
        event.preventDefault();
        reviews.scrollIntoView({behavior: 'smooth', block: 'start'});
    });

    function initReviewFilter() {
        const filter = document.querySelector('[data-review-filter]');
        const entries = Array.from(document.querySelectorAll('[data-review-entry]'));
        const emptyState = document.querySelector('[data-review-empty-filter]');
        if (!filter || !entries.length) {
            return;
        }

        filter.querySelectorAll('button[data-rating]').forEach(function (button) {
            button.addEventListener('click', function () {
                const rating = button.dataset.rating || 'all';
                let visibleCount = 0;
                filter.querySelectorAll('button[data-rating]').forEach(function (item) {
                    item.classList.toggle('active', item === button);
                });
                entries.forEach(function (entry) {
                    const visible = rating === 'all' || entry.dataset.rating === rating;
                    entry.classList.toggle('d-none', !visible);
                    if (visible) {
                        visibleCount++;
                    }
                });
                if (emptyState) {
                    emptyState.classList.toggle('d-none', visibleCount > 0);
                }
            });
        });
    }

    function initProductReviewModal() {
        const picker = document.querySelector('[data-product-review-star-picker]');
        const ratingInput = document.getElementById('productReviewRating');
        if (picker && ratingInput) {
            picker.querySelectorAll('.review-star-button').forEach(function (button) {
                button.addEventListener('click', function () {
                    const rating = Number(button.dataset.rating || 5);
                    ratingInput.value = rating;
                    picker.querySelectorAll('.review-star-button').forEach(function (item) {
                        item.classList.toggle('active', Number(item.dataset.rating || 0) <= rating);
                    });
                });
            });
        }
        initProductReviewImages();
    }

    function initProductReviewImages() {
        const form = document.querySelector('[data-product-review-form]');
        const imageInput = document.querySelector('[data-product-review-image-upload] input[type="file"]');
        const uploadTile = document.querySelector('[data-product-review-image-upload]');
        const previewGrid = document.querySelector('[data-product-review-image-preview]');
        const maxReviewImages = 5;
        const maxReviewImageSize = 2 * 1024 * 1024;
        const allowedReviewImageTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
        const allowedReviewImageExtensions = /\.(jpe?g|png|gif|webp)$/i;
        let selectedReviewImages = [];

        if (!form || !imageInput || !previewGrid || !uploadTile) {
            return;
        }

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
            if (typeof DataTransfer === 'undefined') {
                return;
            }
            const transfer = new DataTransfer();
            selectedReviewImages.forEach(function (entry) {
                transfer.items.add(entry.file);
            });
            imageInput.files = transfer.files;
        }

        function renderReviewImagePreviews() {
            previewGrid.innerHTML = '';
            selectedReviewImages.forEach(function (entry) {
                const item = document.createElement('div');
                item.className = 'review-image-preview-item';

                const previewLink = document.createElement('a');
                previewLink.href = entry.url;
                previewLink.dataset.lightbox = 'product-review-selected-images';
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

        form.addEventListener('submit', function (event) {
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

        window.addEventListener('beforeunload', function () {
            selectedReviewImages.forEach(function (entry) {
                URL.revokeObjectURL(entry.url);
            });
        });

        renderReviewImagePreviews();
    }

    function parseAttributes(text) {
        return (text || '')
            .split(',')
            .map(function (item) {
                const index = item.indexOf(':');
                if (index < 0) {
                    return null;
                }
                const name = item.slice(0, index).trim();
                const value = item.slice(index + 1).trim();
                return name && value ? {name, value} : null;
            })
            .filter(Boolean);
    }

    const variants = variantCards.map(function (card) {
        const input = card.querySelector('input[name="variantID"]');
        return {
            card,
            input,
            attrs: parseAttributes(card.dataset.attributes),
            price: Number(card.dataset.price || 0),
            oldPrice: Number(card.dataset.oldPrice || 0),
            stock: Number(card.dataset.stock || 0),
            sku: card.dataset.sku || '',
            name: card.dataset.name || ''
        };
    });

    function attributesMatch(variant, attrs) {
        return Object.keys(attrs).every(function (key) {
            return variant.attrs.some(function (attr) {
                return attr.name === key && attr.value === attrs[key];
            });
        });
    }

    function getCheckedVariant() {
        const checked = document.querySelector('.variant-option input[name="variantID"]:checked');
        return variants.find(function (variant) {
            return variant.input === checked;
        });
    }

    function renderAttributePicker(groups) {
        if (!variantPicker) {
            return;
        }
        variantPicker.innerHTML = '';
        groups.forEach(function (group) {
            const wrapper = document.createElement('div');
            wrapper.className = 'variant-attribute-group';
            const selectedLabel = selectedAttributes[group.name] || 'Chọn ' + group.name;
            wrapper.innerHTML =
                '<div class="variant-attribute-title"><span>' + group.name + ':</span> <strong></strong></div>' +
                '<div class="variant-choice-row"></div>';
            wrapper.querySelector('strong').textContent = selectedLabel;
            const row = wrapper.querySelector('.variant-choice-row');
            group.values.forEach(function (value) {
                const button = document.createElement('button');
                button.type = 'button';
                button.className = 'variant-choice-button' + (selectedAttributes[group.name] === value ? ' active' : '');
                button.textContent = value;
                button.addEventListener('click', function () {
                    selectedAttributes[group.name] = value;
                    const matched = variants.find(function (variant) {
                        return attributesMatch(variant, selectedAttributes);
                    });
                    if (matched) {
                        matched.input.checked = true;
                        matched.input.dispatchEvent(new Event('change', {bubbles: true}));
                    } else {
                        renderAttributePicker(groups);
                    }
                });
                row.appendChild(button);
            });
            variantPicker.appendChild(wrapper);
        });
    }

    function buildAttributePicker() {
        const groupMap = new Map();
        variants.forEach(function (variant) {
            variant.attrs.forEach(function (attr) {
                if (!groupMap.has(attr.name)) {
                    groupMap.set(attr.name, []);
                }
                if (!groupMap.get(attr.name).includes(attr.value)) {
                    groupMap.get(attr.name).push(attr.value);
                }
            });
        });
        const groups = Array.from(groupMap, function ([groupName, values]) {
            return {name: groupName, values};
        }).filter(function (group) {
            return group.values.length > 0;
        });
        if (!groups.length) {
            return;
        }
        hasAttributePicker = true;
        if (variantSourceList) {
            variantSourceList.classList.add('is-generated');
        }
        const checkedVariant = getCheckedVariant() || variants[0];
        if (checkedVariant) {
            checkedVariant.attrs.forEach(function (attr) {
                selectedAttributes[attr.name] = attr.value;
            });
        }
        renderAttributePicker(groups);
    }

    function syncVariant() {
        const currentVariant = getCheckedVariant();
        if (!currentVariant) {
            return;
        }
        const card = currentVariant.card;
        variants.forEach(function (variant) {
            variant.card.classList.toggle('active', variant === currentVariant);
        });
        if (hasAttributePicker) {
            currentVariant.attrs.forEach(function (attr) {
                selectedAttributes[attr.name] = attr.value;
            });
            const groupMap = new Map();
            variants.forEach(function (variant) {
                variant.attrs.forEach(function (attr) {
                    if (!groupMap.has(attr.name)) {
                        groupMap.set(attr.name, []);
                    }
                    if (!groupMap.get(attr.name).includes(attr.value)) {
                        groupMap.get(attr.name).push(attr.value);
                    }
                });
            });
            renderAttributePicker(Array.from(groupMap, function ([groupName, values]) {
                return {name: groupName, values};
            }));
        }
        const currentStock = currentVariant.stock;
        if (reviewVariantInput) {
            reviewVariantInput.value = currentVariant.input ? currentVariant.input.value : '';
        }
        if (reviewVariantName) {
            reviewVariantName.textContent = currentVariant.name || '';
        }
        if (oldPrice) {
            if (currentVariant.oldPrice > currentVariant.price) {
                oldPrice.textContent = formatter.format(currentVariant.oldPrice) + ' ₫';
                oldPrice.classList.remove('d-none');
            } else {
                oldPrice.textContent = '';
                oldPrice.classList.add('d-none');
            }
        }
        price.textContent = formatter.format(currentVariant.price) + ' ₫';
        name.textContent = currentVariant.name || '';
        sku.textContent = currentVariant.sku || '';
        stock.textContent = currentStock + ' sản phẩm';
        stock.classList.remove('stock-good', 'stock-warning', 'stock-danger');
        stock.classList.add(currentStock >= 20 ? 'stock-good' : (currentStock >= 10 ? 'stock-warning' : 'stock-danger'));
        const outOfStock = currentStock <= 0;
        quantity.max = currentStock;
        if (Number(quantity.value || 1) > currentStock) {
            quantity.value = currentStock > 0 ? currentStock : 1;
        }
        quantity.disabled = outOfStock;
        quantityButtons.forEach(function (button) {
            button.disabled = outOfStock;
        });
        addButton.disabled = outOfStock;
        addButton.innerHTML = outOfStock
            ? '<i class="fa fa-ban me-2"></i>Hết hàng'
            : '<i class="fa fa-shopping-cart me-2"></i>Bỏ vào giỏ hàng';
        if (buyNowButton) {
            buyNowButton.disabled = outOfStock;
            buyNowButton.textContent = outOfStock ? 'Hết hàng' : 'Mua ngay';
        }
    }

    options.forEach(function (option) {
        option.addEventListener('change', syncVariant);
    });
    buildAttributePicker();
    syncVariant();
});
</script>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
