<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Trang chủ"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="home"/>
</jsp:include>

<c:if test="${not empty heroBanners}">
    <div class="container-fluid carousel home-hero-banner-section px-0">
        <div class="header-carousel owl-carousel client-banner-carousel">
            <c:forEach var="banner" items="${heroBanners}">
                <c:set var="heroLink" value="${empty banner.LinkUrl ? '/products' : banner.LinkUrl}"/>
                <div class="client-hero-banner-slide">
                    <a href="${pageContext.request.contextPath}${heroLink}" class="client-banner-link">
                        <img src="${pageContext.request.contextPath}/assets/client/img/${banner.ImageUrl}" alt="${empty banner.Title ? 'Banner Aura Mobile' : banner.Title}">
                    </a>
                </div>
            </c:forEach>
        </div>
    </div>
</c:if>

<div class="container-fluid px-0">
    <div class="row g-0">
        <div class="col-6 col-md-4 col-lg-2 border-start border-end wow fadeInUp" data-wow-delay="0.1s">
            <div class="p-4"><div class="d-inline-flex align-items-center"><i class="fa fa-sync-alt fa-2x text-primary"></i><div class="ms-4"><h6 class="text-uppercase mb-2">Đổi trả dễ dàng</h6><p class="mb-0">Hỗ trợ đổi trả</p></div></div></div>
        </div>
        <div class="col-6 col-md-4 col-lg-2 border-end wow fadeInUp" data-wow-delay="0.2s">
            <div class="p-4"><div class="d-flex align-items-center"><i class="fab fa-telegram-plane fa-2x text-primary"></i><div class="ms-4"><h6 class="text-uppercase mb-2">Giao hàng nhanh</h6><p class="mb-0">Nhận hàng tiện lợi</p></div></div></div>
        </div>
        <div class="col-6 col-md-4 col-lg-2 border-end wow fadeInUp" data-wow-delay="0.3s">
            <div class="p-4"><div class="d-flex align-items-center"><i class="fas fa-life-ring fa-2x text-primary"></i><div class="ms-4"><h6 class="text-uppercase mb-2">Hỗ trợ</h6><p class="mb-0">Tư vấn trực tuyến</p></div></div></div>
        </div>
        <div class="col-6 col-md-4 col-lg-2 border-end wow fadeInUp" data-wow-delay="0.4s">
            <div class="p-4"><div class="d-flex align-items-center"><i class="fas fa-credit-card fa-2x text-primary"></i><div class="ms-4"><h6 class="text-uppercase mb-2">Thanh toán</h6><p class="mb-0">An toàn, rõ ràng</p></div></div></div>
        </div>
        <div class="col-6 col-md-4 col-lg-2 border-end wow fadeInUp" data-wow-delay="0.5s">
            <div class="p-4"><div class="d-flex align-items-center"><i class="fas fa-lock fa-2x text-primary"></i><div class="ms-4"><h6 class="text-uppercase mb-2">Bảo mật</h6><p class="mb-0">Tài khoản an toàn</p></div></div></div>
        </div>
        <div class="col-6 col-md-4 col-lg-2 border-end wow fadeInUp" data-wow-delay="0.6s">
            <div class="p-4"><div class="d-flex align-items-center"><i class="fas fa-tools fa-2x text-primary"></i><div class="ms-4"><h6 class="text-uppercase mb-2">Bảo hành</h6><p class="mb-0">Chăm sóc sản phẩm</p></div></div></div>
        </div>
    </div>
</div>

<c:if test="${not empty offerBanners}">
    <div class="container-fluid bg-light py-5">
        <div class="container">
            <div class="row g-4">
                <c:forEach var="banner" items="${offerBanners}" begin="0" end="1" varStatus="loop">
                    <c:set var="bannerLink" value="${empty banner.LinkUrl ? '/products' : banner.LinkUrl}"/>
                    <div class="${fn:length(offerBanners) == 1 ? 'col-12' : 'col-lg-6'} wow ${loop.index == 0 ? 'fadeInLeft' : 'fadeInRight'}" data-wow-delay="0.${loop.index + 2}s">
                        <a href="${pageContext.request.contextPath}${bannerLink}" class="home-offer-banner-card">
                            <img src="${pageContext.request.contextPath}/assets/client/img/${banner.ImageUrl}" alt="${empty banner.Title ? 'Banner ưu đãi' : banner.Title}">
                        </a>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</c:if>

<div class="container-fluid product py-5">
    <div class="container py-5">
        <div class="tab-class">
            <div class="row g-4 align-items-center">
                <div class="col-lg-4 text-start wow fadeInLeft" data-wow-delay="0.1s">
                    <h1>Sản phẩm của Aura Mobile</h1>
                </div>
                <div class="col-lg-8 text-lg-end wow fadeInRight" data-wow-delay="0.1s">
                    <ul class="nav nav-pills d-inline-flex text-center mb-5">
                        <li class="nav-item mb-3"><a class="d-flex mx-2 py-2 bg-light rounded-pill active" data-bs-toggle="pill" href="#home-tab-all"><span class="text-dark home-tab-label">Tất cả</span></a></li>
                        <li class="nav-item mb-3"><a class="d-flex mx-2 py-2 bg-light rounded-pill" data-bs-toggle="pill" href="#home-tab-new"><span class="text-dark home-tab-label">Mới về</span></a></li>
                        <li class="nav-item mb-3"><a class="d-flex mx-2 py-2 bg-light rounded-pill" data-bs-toggle="pill" href="#home-tab-sale"><span class="text-dark home-tab-label">Giảm giá</span></a></li>
                        <li class="nav-item mb-3"><a class="d-flex mx-2 py-2 bg-light rounded-pill" data-bs-toggle="pill" href="#home-tab-best"><span class="text-dark home-tab-label">Bán chạy</span></a></li>
                    </ul>
                </div>
            </div>
            <div class="tab-content">
                <div id="home-tab-all" class="tab-pane fade show p-0 active">
                    <div class="row g-4">
                        <c:forEach var="product" items="${allHomeProducts}" begin="0" end="7" varStatus="loop">
                            <div class="col-md-6 col-lg-4 col-xl-3">
                                <jsp:include page="/jsp/client/components/product-card.jsp">
                                    <jsp:param name="image" value="${product.imageUrl}"/>
                                    <jsp:param name="name" value="${product.productName}"/>
                                    <jsp:param name="productID" value="${product.productID}"/>
                                    <jsp:param name="category" value="${product.categoryName}"/>
                                    <jsp:param name="price" value="${product.price}"/>
                                    <jsp:param name="oldPrice" value="${product.oldPrice}"/>
                                    <jsp:param name="badgeLabel" value="${product.badgeLabel}"/>
                                    <jsp:param name="badgeClass" value="${product.badgeClass}"/>
                                    <jsp:param name="wishlisted" value="${product.wishlisted}"/>
                                    <jsp:param name="averageRating" value="${product.averageRating}"/>
                                    <jsp:param name="roundedRating" value="${product.roundedRating}"/>
                                    <jsp:param name="detailUrl" value="${pageContext.request.contextPath}/product-detail?id=${product.productID}"/>
                                    <jsp:param name="delay" value="0.${(loop.index % 4) + 1}s"/>
                                </jsp:include>
                            </div>
                        </c:forEach>
                    </div>
                </div>
                <div id="home-tab-new" class="tab-pane fade p-0">
                    <div class="row g-4">
                        <c:forEach var="product" items="${newArrivalProducts}" varStatus="loop">
                            <div class="col-md-6 col-lg-4 col-xl-3">
                                <jsp:include page="/jsp/client/components/product-card.jsp">
                                    <jsp:param name="image" value="${product.imageUrl}"/>
                                    <jsp:param name="name" value="${product.productName}"/>
                                    <jsp:param name="productID" value="${product.productID}"/>
                                    <jsp:param name="category" value="${product.categoryName}"/>
                                    <jsp:param name="price" value="${product.price}"/>
                                    <jsp:param name="oldPrice" value="${product.oldPrice}"/>
                                    <jsp:param name="badgeLabel" value="${product.badgeLabel}"/>
                                    <jsp:param name="badgeClass" value="${product.badgeClass}"/>
                                    <jsp:param name="wishlisted" value="${product.wishlisted}"/>
                                    <jsp:param name="averageRating" value="${product.averageRating}"/>
                                    <jsp:param name="roundedRating" value="${product.roundedRating}"/>
                                    <jsp:param name="detailUrl" value="${pageContext.request.contextPath}/product-detail?id=${product.productID}"/>
                                    <jsp:param name="delay" value="0.${(loop.index % 4) + 1}s"/>
                                </jsp:include>
                            </div>
                        </c:forEach>
                    </div>
                </div>
                <div id="home-tab-sale" class="tab-pane fade p-0">
                    <div class="row g-4">
                        <c:forEach var="product" items="${saleProducts}" varStatus="loop">
                            <div class="col-md-6 col-lg-4 col-xl-3">
                                <jsp:include page="/jsp/client/components/product-card.jsp">
                                    <jsp:param name="image" value="${product.imageUrl}"/>
                                    <jsp:param name="name" value="${product.productName}"/>
                                    <jsp:param name="productID" value="${product.productID}"/>
                                    <jsp:param name="category" value="${product.categoryName}"/>
                                    <jsp:param name="price" value="${product.price}"/>
                                    <jsp:param name="oldPrice" value="${product.oldPrice}"/>
                                    <jsp:param name="badgeLabel" value="${product.badgeLabel}"/>
                                    <jsp:param name="badgeClass" value="${product.badgeClass}"/>
                                    <jsp:param name="wishlisted" value="${product.wishlisted}"/>
                                    <jsp:param name="averageRating" value="${product.averageRating}"/>
                                    <jsp:param name="roundedRating" value="${product.roundedRating}"/>
                                    <jsp:param name="detailUrl" value="${pageContext.request.contextPath}/product-detail?id=${product.productID}"/>
                                    <jsp:param name="delay" value="0.${(loop.index % 4) + 1}s"/>
                                </jsp:include>
                            </div>
                        </c:forEach>
                    </div>
                </div>
                <div id="home-tab-best" class="tab-pane fade p-0">
                    <div class="row g-4">
                        <c:forEach var="product" items="${bestSellerProducts}" varStatus="loop">
                            <div class="col-md-6 col-lg-4 col-xl-3">
                                <jsp:include page="/jsp/client/components/product-card.jsp">
                                    <jsp:param name="image" value="${product.imageUrl}"/>
                                    <jsp:param name="name" value="${product.productName}"/>
                                    <jsp:param name="productID" value="${product.productID}"/>
                                    <jsp:param name="category" value="${product.categoryName}"/>
                                    <jsp:param name="price" value="${product.price}"/>
                                    <jsp:param name="oldPrice" value="${product.oldPrice}"/>
                                    <jsp:param name="badgeLabel" value="${product.badgeLabel}"/>
                                    <jsp:param name="badgeClass" value="${product.badgeClass}"/>
                                    <jsp:param name="wishlisted" value="${product.wishlisted}"/>
                                    <jsp:param name="averageRating" value="${product.averageRating}"/>
                                    <jsp:param name="roundedRating" value="${product.roundedRating}"/>
                                    <jsp:param name="detailUrl" value="${pageContext.request.contextPath}/product-detail?id=${product.productID}"/>
                                    <jsp:param name="delay" value="0.${(loop.index % 4) + 1}s"/>
                                </jsp:include>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<c:if test="${not empty middleBanners}">
    <div class="container-fluid py-5">
        <div class="container">
            <div class="row g-4">
                <c:forEach var="banner" items="${middleBanners}" begin="0" end="1" varStatus="loop">
                    <c:set var="bannerLink" value="${empty banner.LinkUrl ? '/products' : banner.LinkUrl}"/>
                    <div class="${fn:length(middleBanners) == 1 ? 'col-12' : 'col-lg-6'} wow ${loop.index == 0 ? 'fadeInLeft' : 'fadeInRight'}" data-wow-delay="0.${loop.index + 1}s">
                        <a href="${pageContext.request.contextPath}${bannerLink}" class="home-banner-card">
                            <img src="${pageContext.request.contextPath}/assets/client/img/${banner.ImageUrl}" alt="${empty banner.Title ? 'Banner trang chủ' : banner.Title}">
                        </a>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</c:if>

<div class="container-fluid products productList overflow-hidden py-5">
    <div class="container products-mini">
        <div class="mx-auto text-center mb-5" style="max-width: 900px;">
            <h4 class="text-primary border-bottom border-primary border-2 d-inline-block p-2 title-border-radius wow fadeInUp" data-wow-delay="0.1s">Sản phẩm</h4>
            <h1 class="mb-0 display-5 wow fadeInUp" data-wow-delay="0.3s">Tất Cả Sản Phẩm</h1>
        </div>
        <div class="home-product-marquee wow fadeInUp" data-wow-delay="0.3s">
            <div class="home-product-track">
                <c:forEach var="product" items="${allHomeProducts}">
                    <div class="home-product-track-item">
                        <jsp:include page="/jsp/client/components/product-mini-card.jsp">
                            <jsp:param name="image" value="${product.imageUrl}"/>
                            <jsp:param name="name" value="${product.productName}"/>
                            <jsp:param name="category" value="${product.categoryName}"/>
                            <jsp:param name="price" value="${product.price}"/>
                            <jsp:param name="oldPrice" value="${product.oldPrice}"/>
                            <jsp:param name="productID" value="${product.productID}"/>
                            <jsp:param name="wishlisted" value="${product.wishlisted}"/>
                            <jsp:param name="averageRating" value="${product.averageRating}"/>
                            <jsp:param name="roundedRating" value="${product.roundedRating}"/>
                            <jsp:param name="detailUrl" value="${pageContext.request.contextPath}/product-detail?id=${product.productID}"/>
                        </jsp:include>
                    </div>
                </c:forEach>
                <c:forEach var="product" items="${allHomeProducts}">
                    <div class="home-product-track-item" aria-hidden="true">
                        <jsp:include page="/jsp/client/components/product-mini-card.jsp">
                            <jsp:param name="image" value="${product.imageUrl}"/>
                            <jsp:param name="name" value="${product.productName}"/>
                            <jsp:param name="category" value="${product.categoryName}"/>
                            <jsp:param name="price" value="${product.price}"/>
                            <jsp:param name="oldPrice" value="${product.oldPrice}"/>
                            <jsp:param name="productID" value="${product.productID}"/>
                            <jsp:param name="wishlisted" value="${product.wishlisted}"/>
                            <jsp:param name="averageRating" value="${product.averageRating}"/>
                            <jsp:param name="roundedRating" value="${product.roundedRating}"/>
                            <jsp:param name="detailUrl" value="${pageContext.request.contextPath}/product-detail?id=${product.productID}"/>
                        </jsp:include>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</div>

<div class="container-fluid products pb-5">
    <div class="container products-mini py-5">
        <div class="mx-auto text-center mb-5" style="max-width: 720px;">
            <h4 class="text-primary mb-4 border-bottom border-primary border-2 d-inline-block p-2 title-border-radius wow fadeInUp" data-wow-delay="0.1s">Sản Phẩm Bán Chạy</h4>
            <p class="mb-0 wow fadeInUp" data-wow-delay="0.2s">Những sản phẩm được khách hàng chọn mua nhiều nhất tại Aura Mobile.</p>
        </div>
        <div class="row g-4">
            <c:forEach var="product" items="${bestSellerProducts}" varStatus="loop">
                <div class="col-md-6 col-lg-6 col-xl-4 wow fadeInUp" data-wow-delay="0.${(loop.index % 3) + 1}s">
                    <jsp:include page="/jsp/client/components/product-mini-card.jsp">
                        <jsp:param name="image" value="${product.imageUrl}"/>
                        <jsp:param name="name" value="${product.productName}"/>
                        <jsp:param name="category" value="${product.categoryName}"/>
                        <jsp:param name="price" value="${product.price}"/>
                        <jsp:param name="oldPrice" value="${product.oldPrice}"/>
                        <jsp:param name="productID" value="${product.productID}"/>
                        <jsp:param name="wishlisted" value="${product.wishlisted}"/>
                        <jsp:param name="averageRating" value="${product.averageRating}"/>
                        <jsp:param name="roundedRating" value="${product.roundedRating}"/>
                        <jsp:param name="detailUrl" value="${pageContext.request.contextPath}/product-detail?id=${product.productID}"/>
                    </jsp:include>
                </div>
            </c:forEach>
        </div>
    </div>
</div>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
