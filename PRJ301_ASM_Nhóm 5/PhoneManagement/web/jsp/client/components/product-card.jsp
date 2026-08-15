<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ratingValue" value="${empty param.averageRating ? 0 : param.averageRating}" />
<c:set var="roundedRating" value="${empty param.roundedRating ? 0 : param.roundedRating}" />
<c:set var="priceValue" value="${empty param.price ? 0.0 : param.price + 0.0}" />
<c:set var="oldPriceValue" value="${empty param.oldPrice ? 0.0 : param.oldPrice + 0.0}" />
<div class="product-item rounded wow fadeInUp" data-wow-delay="${empty param.delay ? '0.1s' : param.delay}" data-product-id="${param.productID}">
    <div class="product-item-inner border rounded">
        <div class="product-item-inner-item">
            <img src="${pageContext.request.contextPath}/assets/client/img/${param.image}" class="img-fluid w-100 rounded-top product-thumb" alt="${param.name}">
            <c:if test="${not empty param.badgeLabel}">
                <div class="product-tag-badge ${empty param.badgeClass ? 'product-tag-new' : param.badgeClass}">${param.badgeLabel}</div>
            </c:if>
            <div class="product-details">
                <a href="${empty param.detailUrl ? '#' : param.detailUrl}"><i class="fa fa-eye fa-1x"></i></a>
            </div>
        </div>
        <div class="text-center rounded-bottom p-4">
            <a href="#" class="d-block mb-2">${empty param.category ? 'Điện thoại' : param.category}</a>
            <a href="${empty param.detailUrl ? '#' : param.detailUrl}" class="d-block h5 product-card-title">${param.name}</a>
            <div class="product-card-price-row">
                <c:if test="${oldPriceValue gt 0 and oldPriceValue gt priceValue}">
                    <del><fmt:formatNumber value="${oldPriceValue}" type="number" maxFractionDigits="0"/> ₫</del>
                </c:if>
                <span class="text-primary fs-5 fw-bold"><fmt:formatNumber value="${priceValue}" type="number" maxFractionDigits="0"/> ₫</span>
            </div>
            <c:if test="${not empty param.sold}">
                <small class="d-block text-muted mt-2">Đã bán ${param.sold}</small>
            </c:if>
        </div>
    </div>
    <div class="product-item-add border border-top-0 rounded-bottom text-center p-3">
        <div class="product-card-meta">
            <div class="product-card-rating">
                <span class="product-card-rating-stars">
                    <c:forEach begin="1" end="5" var="star">
                        <i class="${star <= roundedRating ? 'fas' : 'far'} fa-star"></i>
                    </c:forEach>
                </span>
                <strong class="product-card-rating-score"><fmt:formatNumber value="${ratingValue}" type="number" minFractionDigits="1" maxFractionDigits="1"/></strong>
            </div>
            <div class="product-card-actions">
                <form action="${pageContext.request.contextPath}/wishlist/toggle" method="post" class="m-0 wishlist-toggle-form" data-product-id="${param.productID}">
                    <input type="hidden" name="productID" value="${param.productID}">
                    <input type="hidden" name="id" value="${param.productID}">
                    <input type="hidden" name="returnUrl" value="${pageContext.request.requestURI}${empty pageContext.request.queryString ? '' : '?'}${pageContext.request.queryString}">
                    <button type="submit" class="wishlist-card-button ${param.wishlisted == 'true' ? 'active' : ''}" data-wishlist-card="true" data-product-id="${param.productID}" title="${param.wishlisted == 'true' ? 'Bỏ yêu thích' : 'Thêm yêu thích'}">
                        <span class="rounded-circle btn-sm-square border"><i class="${param.wishlisted == 'true' ? 'fas' : 'far'} fa-heart"></i></span>
                    </button>
                </form>
            </div>
        </div>
    </div>
</div>
