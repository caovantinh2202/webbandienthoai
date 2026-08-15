<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<div class="container-fluid px-5 d-none border-bottom d-lg-block client-top-strip">
    <div class="row gx-0 align-items-center">
        <div class="col-12">
            <div class="client-slogan-marquee" aria-label="Ưu đãi và cam kết của Aura Mobile">
                <div class="client-slogan-track">
                    <span><i class="fa fa-certificate"></i> Chính hãng - Xuất VAT đầy đủ</span>
                    <span><i class="fa fa-shipping-fast"></i> Giao nhanh - Miễn phí cho đơn 300k</span>
                    <span><i class="fa fa-sync-alt"></i> Thu cũ giá ngon - Lên đời tiết kiệm</span>
                    <span><i class="fa fa-shield-alt"></i> Sản phẩm chính hãng</span>
                    <span><i class="fa fa-headset"></i> Hỗ trợ tận tâm</span>
                    <span><i class="fa fa-tags"></i> Giá tốt mỗi ngày</span>
                    <span><i class="fa fa-tools"></i> Bảo hành rõ ràng</span>
                    <span><i class="fa fa-comments"></i> Tư vấn chọn máy chuẩn nhu cầu</span>
                    <span><i class="fa fa-medal"></i> Bảo hành chính hãng</span>
                    <span><i class="fa fa-exchange-alt"></i> Đổi trả nhanh</span>
                    <span><i class="fa fa-certificate"></i> Chính hãng - Xuất VAT đầy đủ</span>
                    <span><i class="fa fa-shipping-fast"></i> Giao nhanh - Miễn phí cho đơn 300k</span>
                    <span><i class="fa fa-sync-alt"></i> Thu cũ giá ngon - Lên đời tiết kiệm</span>
                    <span><i class="fa fa-shield-alt"></i> Sản phẩm chính hãng</span>
                    <span><i class="fa fa-headset"></i> Hỗ trợ tận tâm</span>
                    <span><i class="fa fa-tags"></i> Giá tốt mỗi ngày</span>
                    <span><i class="fa fa-tools"></i> Bảo hành rõ ràng</span>
                    <span><i class="fa fa-comments"></i> Tư vấn chọn máy chuẩn nhu cầu</span>
                    <span><i class="fa fa-medal"></i> Bảo hành chính hãng</span>
                    <span><i class="fa fa-exchange-alt"></i> Đổi trả nhanh</span>
                </div>
            </div>
        </div>
    </div>
</div>

<div class="container-fluid px-5 py-4 d-none d-lg-block">
    <div class="row gx-0 align-items-center text-center">
        <div class="col-md-4 col-lg-3 text-center text-lg-start">
            <a href="${pageContext.request.contextPath}/home" class="navbar-brand p-0 client-brand-logo">
                <img src="${pageContext.request.contextPath}/assets/client/img/aura-mobile-logo.png" alt="Aura Mobile">
            </a>
        </div>
        <div class="col-md-4 col-lg-6 text-center">
            <c:set var="selectedNavCategoryName" value="Tất cả danh mục" />
            <c:forEach var="category" items="${navCategories}">
                <c:if test="${param.categoryID == category.categoryID}">
                    <c:set var="selectedNavCategoryName" value="${category.categoryName}" />
                </c:if>
            </c:forEach>
            <form action="${pageContext.request.contextPath}/products" method="get" class="client-search-form">
                <div class="client-search-shell">
                    <input class="form-control client-search-input" name="keyword" type="text" placeholder="Tìm điện thoại, thương hiệu, phụ kiện">
                    <div class="client-search-category dropdown">
                        <input type="hidden" name="categoryID" value="${param.categoryID}" class="client-search-category-input">
                        <button class="client-search-category-toggle" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                            <span class="client-search-selected-icon"><i class="fa fa-layer-group"></i></span>
                            <span class="client-search-selected-label">${selectedNavCategoryName}</span>
                            <i class="fa fa-chevron-down client-search-arrow"></i>
                        </button>
                        <div class="dropdown-menu client-search-category-menu">
                            <button type="button" class="client-search-category-option" data-category-id="" data-category-name="Tất cả danh mục">
                                <span><i class="fa fa-layer-group"></i></span>
                                <strong>Tất cả danh mục</strong>
                            </button>
                            <c:forEach var="category" items="${navCategories}" varStatus="status">
                                <button type="button" class="client-search-category-option" data-category-id="${category.categoryID}" data-category-name="${category.categoryName}">
                                    <span>
                                        <c:choose>
                                            <c:when test="${status.index == 0}"><i class="fa fa-mobile-alt"></i></c:when>
                                            <c:when test="${status.index == 1}"><i class="fa fa-tablet-alt"></i></c:when>
                                            <c:when test="${status.index == 2}"><i class="fa fa-headphones-alt"></i></c:when>
                                            <c:when test="${status.index == 3}"><i class="fa fa-clock"></i></c:when>
                                            <c:when test="${status.index == 4}"><i class="fa fa-charging-station"></i></c:when>
                                            <c:when test="${status.index == 5}"><i class="fa fa-plug"></i></c:when>
                                            <c:when test="${status.index == 6}"><i class="fa fa-battery-full"></i></c:when>
                                            <c:otherwise><i class="fa fa-box-open"></i></c:otherwise>
                                        </c:choose>
                                    </span>
                                    <strong>${category.categoryName}</strong>
                                </button>
                            </c:forEach>
                        </div>
                    </div>
                    <button type="submit" class="btn client-search-button">
                        <i class="fas fa-search"></i>
                    </button>
                </div>
            </form>
        </div>
        <div class="col-md-4 col-lg-3 text-center text-lg-end">
            <div class="d-inline-flex align-items-center client-header-tools">
                <a href="${pageContext.request.contextPath}/wishlist" class="text-muted d-flex align-items-center justify-content-center position-relative">
                    <span class="rounded-circle btn-md-square border"><i class="fas fa-heart"></i></span>
                </a>
                <a href="${pageContext.request.contextPath}/cart" class="text-muted d-flex align-items-center justify-content-center position-relative">
                    <span class="rounded-circle btn-md-square border"><i class="fas fa-shopping-cart"></i></span>
                    <c:if test="${cartItemCount > 0}">
                        <span class="client-nav-badge client-nav-badge-cart" data-cart-count>${cartItemCount}</span>
                    </c:if>
                    <span class="text-dark ms-2 client-cart-total" data-cart-total>
                        <fmt:formatNumber value="${empty cartTotalAmount ? 0 : cartTotalAmount}" type="number" maxFractionDigits="0"/> ₫
                    </span>
                </a>
            </div>
        </div>
    </div>
</div>

<div class="container-fluid nav-bar p-0">
    <div class="row gx-0 bg-primary px-5 align-items-center">
        <div class="col-lg-3 d-none d-lg-block">
            <nav class="navbar navbar-light position-relative client-category-nav">
                <button class="navbar-toggler border-0 fs-4 w-100 px-0 text-start" type="button" data-bs-toggle="collapse" data-bs-target="#allCat">
                    <h4 class="m-0"><i class="fa fa-bars me-2"></i>Tất cả danh mục</h4>
                </button>
                <div class="collapse navbar-collapse client-category-panel" id="allCat">
                    <div class="navbar-nav ms-auto py-0">
                        <ul class="list-unstyled categories-bars client-category-menu">
                            <c:forEach var="category" items="${navCategories}" varStatus="status">
                                <c:set var="categoryBrands" value="${navCategoryBrandMap[category.categoryID]}" />
                                <li class="client-category-item">
                                    <a class="categories-bars-item client-category-link" href="${pageContext.request.contextPath}/products?categoryID=${category.categoryID}">
                                        <span class="client-cat-icon">
                                            <c:choose>
                                                <c:when test="${status.index == 0}"><i class="fa fa-mobile-alt"></i></c:when>
                                                <c:when test="${status.index == 1}"><i class="fa fa-tablet-alt"></i></c:when>
                                                <c:when test="${status.index == 2}"><i class="fa fa-headphones-alt"></i></c:when>
                                                <c:when test="${status.index == 3}"><i class="fa fa-clock"></i></c:when>
                                                <c:when test="${status.index == 4}"><i class="fa fa-charging-station"></i></c:when>
                                                <c:when test="${status.index == 5}"><i class="fa fa-plug"></i></c:when>
                                                <c:when test="${status.index == 6}"><i class="fa fa-battery-full"></i></c:when>
                                                <c:otherwise><i class="fa fa-box-open"></i></c:otherwise>
                                            </c:choose>
                                        </span>
                                        <span class="client-cat-name">${category.categoryName}</span>
                                        <c:if test="${category.productCount > 0}">
                                            <span class="client-cat-count">${category.productCount}</span>
                                        </c:if>
                                        <i class="fa fa-chevron-right client-cat-arrow"></i>
                                    </a>
                                    <div class="client-category-brand-panel">
                                        <div class="client-category-brand-head">
                                            <strong>Hãng ${category.categoryName}</strong>
                                            <a href="${pageContext.request.contextPath}/products?categoryID=${category.categoryID}">Xem tất cả</a>
                                        </div>
                                        <c:choose>
                                            <c:when test="${not empty categoryBrands}">
                                                <div class="client-category-brand-grid">
                                                    <c:forEach var="brand" items="${categoryBrands}">
                                                        <c:set var="brandLogo" value="${brand.logoUrl}" />
                                                        <a class="client-category-brand-card" href="${pageContext.request.contextPath}/products?categoryID=${category.categoryID}&brandID=${brand.brandID}"
                                                           title="${brand.brandName}" aria-label="${brand.brandName}">
                                                            <span class="client-category-brand-logo">
                                                                <c:choose>
                                                                    <c:when test="${not empty brandLogo && (fn:startsWith(brandLogo, 'http://') || fn:startsWith(brandLogo, 'https://') || fn:startsWith(brandLogo, '/') || fn:startsWith(brandLogo, 'data:'))}">
                                                                        <img src="${brandLogo}" alt="${brand.brandName}" onerror="this.remove();">
                                                                    </c:when>
                                                                    <c:when test="${not empty brandLogo}">
                                                                        <img src="${pageContext.request.contextPath}/assets/client/img/${brandLogo}" alt="${brand.brandName}" onerror="this.remove();">
                                                                    </c:when>
                                                                </c:choose>
                                                                <em>${fn:substring(brand.brandName, 0, 1)}</em>
                                                            </span>
                                                        </a>
                                                    </c:forEach>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="client-category-brand-empty">Chưa có hãng phù hợp.</div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </li>
                            </c:forEach>
                        </ul>
                    </div>
                </div>
            </nav>
        </div>
        <div class="col-12 col-lg-9">
            <nav class="navbar navbar-expand-lg navbar-light bg-primary">
                <a href="${pageContext.request.contextPath}/home" class="navbar-brand d-block d-lg-none client-brand-logo client-brand-logo-mobile">
                    <img src="${pageContext.request.contextPath}/assets/client/img/aura-mobile-logo.png" alt="Aura Mobile">
                </a>
                <button class="navbar-toggler ms-auto" type="button" data-bs-toggle="collapse" data-bs-target="#navbarCollapse">
                    <span class="fa fa-bars fa-1x"></span>
                </button>
                <div class="collapse navbar-collapse" id="navbarCollapse">
                    <div class="navbar-nav ms-auto py-0">
                        <a href="${pageContext.request.contextPath}/home" class="nav-item nav-link ${param.activeMenu == 'home' ? 'active' : ''}">Trang chủ</a>
                        <a href="${pageContext.request.contextPath}/products" class="nav-item nav-link ${param.activeMenu == 'shop' ? 'active' : ''}">Cửa hàng</a>
                        <a href="${pageContext.request.contextPath}/cart" class="nav-item nav-link ${param.activeMenu == 'cart' ? 'active' : ''}">Giỏ hàng</a>
                        <a href="${pageContext.request.contextPath}/contact" class="nav-item nav-link me-2 ${param.activeMenu == 'contact' ? 'active' : ''}">Liên hệ</a>
                    </div>
                    <c:choose>
                        <c:when test="${empty sessionScope.account}">
                            <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary rounded-pill py-2 px-4 px-lg-3 mb-3 mb-md-3 mb-lg-0 client-nav-login-btn">
                                <i class="fa fa-user me-2"></i>Đăng nhập
                            </a>
                        </c:when>
                        <c:otherwise>
                            <c:set var="navProfileUrl" value="${pageContext.request.contextPath}/account/profile"/>
                            <c:set var="navProfileText" value="${not empty sessionScope.account.username ? sessionScope.account.username : sessionScope.account.fullName}"/>
                            <c:if test="${!sessionScope.account.customer}">
                                <c:set var="navAdminPath" value="/admin/dashboard"/>
                                <c:set var="navProfileUrl" value="${pageContext.request.contextPath}${navAdminPath}"/>
                                <c:set var="navProfileText" value="Bảng điều khiển"/>
                            </c:if>
                            <a href="${navProfileUrl}" class="btn btn-secondary rounded-pill py-2 px-4 px-lg-3 mb-3 mb-md-3 mb-lg-0 client-nav-login-btn">
                                <i class="fa fa-user me-2"></i>${navProfileText}
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </nav>
        </div>
    </div>
</div>
