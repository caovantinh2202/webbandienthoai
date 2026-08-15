<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ratingValue" value="${empty param.averageRating ? 0 : param.averageRating}" />
<c:set var="roundedRating" value="${empty param.roundedRating ? 0 : param.roundedRating}" />
<c:set var="priceValue" value="${empty param.price ? 0.0 : param.price + 0.0}" />
<c:set var="oldPriceValue" value="${empty param.oldPrice ? 0.0 : param.oldPrice + 0.0}" />
<div class="home-mini-product" data-product-id="${param.productID}">
    <a class="home-mini-product-main" href="${empty param.detailUrl ? '#' : param.detailUrl}">
        <div class="row g-0 align-items-stretch">
            <div class="col-5">
                <div class="home-mini-product-image">
                    <img src="${pageContext.request.contextPath}/assets/client/img/${empty param.image ? 'product-1.png' : param.image}" alt="${param.name}">
                    <span class="home-mini-product-view"><i class="fa fa-eye"></i></span>
                </div>
            </div>
            <div class="col-7">
                <div class="home-mini-product-content">
                    <span class="home-mini-product-category">${empty param.category ? 'Sản phẩm' : param.category}</span>
                    <strong>${param.name}</strong>
                    <span class="home-mini-product-price">
                        <del class="${oldPriceValue gt priceValue ? '' : 'invisible'}">
                            <fmt:formatNumber value="${oldPriceValue gt priceValue ? oldPriceValue : priceValue}" type="number" maxFractionDigits="0"/> ₫
                        </del>
                        <b><fmt:formatNumber value="${priceValue}" type="number" maxFractionDigits="0"/> ₫</b>
                    </span>
                </div>
            </div>
        </div>
    </a>
    <div class="home-mini-product-actions">
        <div class="home-mini-product-rating">
            <span>
                <c:forEach begin="1" end="5" var="star">
                    <i class="${star <= roundedRating ? 'fas' : 'far'} fa-star"></i>
                </c:forEach>
            </span>
            <strong><fmt:formatNumber value="${ratingValue}" type="number" minFractionDigits="1" maxFractionDigits="1"/></strong>
        </div>
        <div class="home-mini-product-action-icons">
            <form action="${pageContext.request.contextPath}/wishlist/toggle" method="post" class="m-0 wishlist-toggle-form" data-product-id="${param.productID}">
                <input type="hidden" name="productID" value="${param.productID}">
                <input type="hidden" name="id" value="${param.productID}">
                <input type="hidden" name="returnUrl" value="${pageContext.request.requestURI}${empty pageContext.request.queryString ? '' : '?'}${pageContext.request.queryString}">
                <button type="submit" class="home-mini-action-circle wishlist-card-button ${param.wishlisted == 'true' ? 'active' : ''}" data-wishlist-card="true" data-product-id="${param.productID}" title="${param.wishlisted == 'true' ? 'Bỏ yêu thích' : 'Thêm yêu thích'}">
                    <i class="${param.wishlisted == 'true' ? 'fas' : 'far'} fa-heart"></i>
                </button>
            </form>
        </div>
    </div>
</div>
