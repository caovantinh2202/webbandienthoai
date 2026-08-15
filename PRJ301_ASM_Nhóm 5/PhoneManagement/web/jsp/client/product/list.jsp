<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Cửa hàng"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="shop"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Cửa hàng</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
        <li class="breadcrumb-item active text-white">Cửa hàng</li>
    </ol>
</div>

<c:if test="${not empty shopTopBanners}">
    <div class="container-fluid client-shop-banner-section py-4">
        <div class="container">
            <div class="client-shop-banner-carousel owl-carousel">
                <c:forEach var="banner" items="${shopTopBanners}">
                    <c:set var="shopBannerLink" value="${empty banner.LinkUrl ? '/products' : banner.LinkUrl}"/>
                    <a href="${pageContext.request.contextPath}${shopBannerLink}" class="client-shop-banner-card">
                        <img src="${pageContext.request.contextPath}/assets/client/img/${banner.ImageUrl}" alt="${empty banner.Title ? 'Banner cửa hàng' : banner.Title}">
                    </a>
                </c:forEach>
            </div>
        </div>
    </div>
</c:if>

<div class="container-fluid shop product py-5 client-page-content">
    <div class="container py-5">
        <div class="row g-4">
            <aside class="col-lg-3 wow fadeInUp" data-wow-delay="0.1s">

                <div class="client-filter-box">
                    <h4>Bộ lọc</h4>
                    <form action="${pageContext.request.contextPath}/products" method="get">
                        <div class="mb-3">
                            <label class="form-label">Từ khóa</label>
                            <div class="input-group">
                                <input class="form-control" name="keyword" value="${keyword}" placeholder="Tìm điện thoại, phụ kiện...">
                                <button class="btn btn-primary" type="submit"><i class="fas fa-search"></i></button>
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Danh mục</label>
                            <select class="form-select" name="categoryID">
                                <option value="">Tất cả danh mục</option>
                                <c:forEach var="category" items="${categories}">
                                    <option value="${category.categoryID}" ${category.categoryID == categoryID ? 'selected' : ''}>${category.categoryName}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Thương hiệu</label>
                            <select class="form-select" name="brandID">
                                <option value="">Tất cả thương hiệu</option>
                                <c:forEach var="brand" items="${brands}">
                                    <option value="${brand.brandID}" ${brand.brandID == brandID ? 'selected' : ''}>${brand.brandName}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="row g-2 mb-3">
                            <div class="col-6">
                                <label class="form-label">Giá từ</label>
                                <input class="form-control" type="number" min="0" step="1000" name="minPrice" value="${minPrice}" placeholder="0">
                            </div>
                            <div class="col-6">
                                <label class="form-label">Giá đến</label>
                                <input class="form-control" type="number" min="0" step="1000" name="maxPrice" value="${maxPrice}" placeholder="20000000">
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Kiểu sản phẩm</label>
                            <select class="form-select" name="productType">
                                <option value="" ${empty productType ? 'selected' : ''}>Tất cả kiểu</option>
                                <option value="new" ${productType == 'new' ? 'selected' : ''}>Sản phẩm mới</option>
                                <option value="hot" ${productType == 'hot' ? 'selected' : ''}>Bán chạy</option>
                                <option value="sale" ${productType == 'sale' ? 'selected' : ''}>Đang giảm giá</option>
                            </select>
                        </div>
                        <div class="mb-4">
                            <label class="form-label">Sắp xếp</label>
                            <select class="form-select" name="sort">
                                <option value="newest" ${sort == 'newest' ? 'selected' : ''}>Mới nhất</option>
                                <option value="oldest" ${sort == 'oldest' ? 'selected' : ''}>Cũ nhất</option>
                                <option value="name_asc" ${sort == 'name_asc' ? 'selected' : ''}>Tên A → Z</option>
                                <option value="name_desc" ${sort == 'name_desc' ? 'selected' : ''}>Tên Z → A</option>
                                <option value="price_asc" ${sort == 'price_asc' ? 'selected' : ''}>Giá thấp → cao</option>
                                <option value="price_desc" ${sort == 'price_desc' ? 'selected' : ''}>Giá cao → thấp</option>
                            </select>
                        </div>
                        <div class="d-grid gap-2">
                            <button class="btn btn-primary rounded-pill" type="submit">
                                <i class="fas fa-filter me-2"></i>Áp dụng lọc
                            </button>
                            <a class="btn btn-outline-secondary rounded-pill" href="${pageContext.request.contextPath}/products">Xóa bộ lọc</a>
                        </div>
                    </form>
                </div>

                <c:if test="${not empty bestSellerProducts}">
                    <div class="shop-bestseller-products client-filter-box mt-4">
                        <h4>Sản phẩm bán chạy</h4>
                        <div class="shop-bestseller-list">
                            <c:forEach var="bestSeller" items="${bestSellerProducts}">
                                <a class="shop-bestseller-item" href="${pageContext.request.contextPath}/product-detail?id=${bestSeller.productID}">
                                    <img src="${pageContext.request.contextPath}/assets/client/img/${bestSeller.imageUrl}" alt="${bestSeller.productName}" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                    <span>
                                        <strong>${bestSeller.productName}</strong>
                                        <span class="shop-bestseller-stars">
                                            <c:forEach begin="1" end="5" var="star">
                                                <i class="${star <= bestSeller.roundedRating ? 'fas' : 'far'} fa-star"></i>
                                            </c:forEach>
                                        </span>
                                        <span class="shop-bestseller-price">
                                            <b><fmt:formatNumber value="${bestSeller.price}" type="number" maxFractionDigits="0"/> ₫</b>
                                            <c:if test="${bestSeller.oldPrice > bestSeller.price}">
                                                <del><fmt:formatNumber value="${bestSeller.oldPrice}" type="number" maxFractionDigits="0"/> ₫</del>
                                            </c:if>
                                        </span>
                                    </span>
                                </a>
                            </c:forEach>
                        </div>
                        <a class="shop-bestseller-more" href="${pageContext.request.contextPath}/products?productType=hot&amp;sort=bestselling">Xem thêm</a>
                    </div>
                </c:if>
            </aside>

            <section class="col-lg-9">
                <div class="d-flex flex-column flex-md-row gap-3 justify-content-between align-items-md-center mb-4 wow fadeInUp" data-wow-delay="0.1s">
                    <h4 class="mb-0">Sản phẩm</h4>
                    <div class="d-flex align-items-center gap-3">
                        <c:set var="sortLabel" value="Mới nhất"/>
                        <c:choose>
                            <c:when test="${sort == 'oldest'}"><c:set var="sortLabel" value="Cũ nhất"/></c:when>
                            <c:when test="${sort == 'name_asc'}"><c:set var="sortLabel" value="Tên A → Z"/></c:when>
                            <c:when test="${sort == 'name_desc'}"><c:set var="sortLabel" value="Tên Z → A"/></c:when>
                            <c:when test="${sort == 'price_asc'}"><c:set var="sortLabel" value="Giá thấp → cao"/></c:when>
                            <c:when test="${sort == 'price_desc'}"><c:set var="sortLabel" value="Giá cao → thấp"/></c:when>
                            <c:when test="${sort == 'bestselling'}"><c:set var="sortLabel" value="Bán chạy"/></c:when>
                        </c:choose>
                        <div class="dropdown shop-sort-dropdown">
                            <button class="shop-sort-toggle" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                                Sắp xếp: <strong>${sortLabel}</strong> <i class="fa fa-angle-up"></i>
                            </button>
                            <ul class="dropdown-menu dropdown-menu-end">
                                <li><a class="dropdown-item ${sort == 'newest' ? 'active' : ''}" href="${pageContext.request.contextPath}/products?${queryWithoutPageAndSort}${empty queryWithoutPageAndSort ? '' : '&'}sort=newest">Mới nhất</a></li>
                                <li><a class="dropdown-item ${sort == 'oldest' ? 'active' : ''}" href="${pageContext.request.contextPath}/products?${queryWithoutPageAndSort}${empty queryWithoutPageAndSort ? '' : '&'}sort=oldest">Cũ nhất</a></li>
                                <li><a class="dropdown-item ${sort == 'name_asc' ? 'active' : ''}" href="${pageContext.request.contextPath}/products?${queryWithoutPageAndSort}${empty queryWithoutPageAndSort ? '' : '&'}sort=name_asc">Tên A → Z</a></li>
                                <li><a class="dropdown-item ${sort == 'name_desc' ? 'active' : ''}" href="${pageContext.request.contextPath}/products?${queryWithoutPageAndSort}${empty queryWithoutPageAndSort ? '' : '&'}sort=name_desc">Tên Z → A</a></li>
                                <li><a class="dropdown-item ${sort == 'price_asc' ? 'active' : ''}" href="${pageContext.request.contextPath}/products?${queryWithoutPageAndSort}${empty queryWithoutPageAndSort ? '' : '&'}sort=price_asc">Giá thấp → cao</a></li>
                                <li><a class="dropdown-item ${sort == 'price_desc' ? 'active' : ''}" href="${pageContext.request.contextPath}/products?${queryWithoutPageAndSort}${empty queryWithoutPageAndSort ? '' : '&'}sort=price_desc">Giá cao → thấp</a></li>
                            </ul>
                        </div>
                    </div>
                </div>

                <div class="row g-4 justify-content-center">
                    <c:forEach var="product" items="${products}" varStatus="loop">
                        <div class="col-md-6 col-lg-6 col-xl-4">
                            <jsp:include page="/jsp/client/components/product-card.jsp">
                                <jsp:param name="image" value="${product.imageUrl}"/>
                                <jsp:param name="name" value="${product.productName}"/>
                                <jsp:param name="productID" value="${product.productID}"/>
                                <jsp:param name="category" value="${product.categoryName}"/>
                                <jsp:param name="price" value="${product.price}"/>
                                <jsp:param name="oldPrice" value="${product.oldPrice}"/>
                                <jsp:param name="badgeLabel" value="${product.badgeLabel}"/>
                                <jsp:param name="badgeClass" value="${product.badgeClass}"/>
                                <jsp:param name="sold" value="${product.soldQuantity}"/>
                                <jsp:param name="wishlisted" value="${product.wishlisted}"/>
                                <jsp:param name="averageRating" value="${product.averageRating}"/>
                                <jsp:param name="roundedRating" value="${product.roundedRating}"/>
                                <jsp:param name="detailUrl" value="${pageContext.request.contextPath}/product-detail?id=${product.productID}"/>
                                <jsp:param name="delay" value="0.${(loop.index % 3) + 1}s"/>
                            </jsp:include>
                        </div>
                    </c:forEach>

                    <c:if test="${empty products}">
                        <div class="col-12 text-center py-5 wow fadeInUp" data-wow-delay="0.1s">
                            <i class="fas fa-search fa-3x text-primary mb-3"></i>
                            <h4>Không tìm thấy sản phẩm</h4>
                            <a href="${pageContext.request.contextPath}/products" class="btn btn-primary rounded-pill px-4 mt-2">Xóa bộ lọc</a>
                        </div>
                    </c:if>

                    <c:if test="${totalPages gt 1}">
                        <c:set var="startPage" value="${page - 2}"/>
                        <c:if test="${startPage lt 2}">
                            <c:set var="startPage" value="2"/>
                        </c:if>
                        <c:set var="endPage" value="${page + 2}"/>
                        <c:if test="${endPage gt totalPages - 1}">
                            <c:set var="endPage" value="${totalPages - 1}"/>
                        </c:if>
                        <div class="col-12 wow fadeInUp" data-wow-delay="0.1s">
                            <div class="pagination client-compact-pagination d-flex justify-content-center mt-5" aria-label="Phân trang sản phẩm">
                                <a href="${pageContext.request.contextPath}/products?${queryWithoutPage}${empty queryWithoutPage ? '' : '&'}page=${page > 1 ? page - 1 : 1}" class="rounded ${page <= 1 ? 'disabled' : ''}" aria-disabled="${page <= 1}">Trước</a>
                                <a href="${pageContext.request.contextPath}/products?${queryWithoutPage}${empty queryWithoutPage ? '' : '&'}page=1" class="${page == 1 ? 'active' : ''} rounded">1</a>
                                <c:if test="${startPage gt 2}">
                                    <span class="pagination-ellipsis">...</span>
                                </c:if>
                                <c:if test="${startPage le endPage}">
                                    <c:forEach begin="${startPage}" end="${endPage}" var="pageNumber">
                                        <a href="${pageContext.request.contextPath}/products?${queryWithoutPage}${empty queryWithoutPage ? '' : '&'}page=${pageNumber}" class="${pageNumber == page ? 'active' : ''} rounded">${pageNumber}</a>
                                    </c:forEach>
                                </c:if>
                                <c:if test="${endPage lt totalPages - 1}">
                                    <span class="pagination-ellipsis">...</span>
                                </c:if>
                                <a href="${pageContext.request.contextPath}/products?${queryWithoutPage}${empty queryWithoutPage ? '' : '&'}page=${totalPages}" class="${page == totalPages ? 'active' : ''} rounded">${totalPages}</a>
                                <a href="${pageContext.request.contextPath}/products?${queryWithoutPage}${empty queryWithoutPage ? '' : '&'}page=${page < totalPages ? page + 1 : totalPages}" class="rounded ${page >= totalPages ? 'disabled' : ''}" aria-disabled="${page >= totalPages}">Sau</a>
                            </div>
                        </div>
                    </c:if>
                </div>
            </section>
        </div>
    </div>
</div>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>

<script>
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.client-filter-box select.form-select').forEach(function (select) {
        if (select.dataset.customSelectReady === 'true') {
            return;
        }
        select.dataset.customSelectReady = 'true';
        select.classList.add('custom-select-native');

        const wrapper = document.createElement('div');
        wrapper.className = 'custom-filter-select';
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'custom-filter-select-toggle';
        const label = document.createElement('span');
        const icon = document.createElement('i');
        icon.className = 'fa fa-angle-down';
        button.appendChild(label);
        button.appendChild(icon);

        const menu = document.createElement('div');
        menu.className = 'custom-filter-select-menu';

        function refreshLabel() {
            const option = select.options[select.selectedIndex] || select.options[0];
            label.textContent = option ? option.textContent : '';
            button.classList.toggle('placeholder', !select.value);
        }

        function rebuildMenu() {
            menu.innerHTML = '';
            Array.from(select.options).forEach(function (option) {
                const item = document.createElement('button');
                item.type = 'button';
                item.className = 'custom-filter-select-option' + (option.selected ? ' active' : '') + (!option.value ? ' placeholder' : '');
                item.textContent = option.textContent;
                item.addEventListener('click', function () {
                    select.value = option.value;
                    select.dispatchEvent(new Event('change', {bubbles: true}));
                    wrapper.classList.remove('open');
                    rebuildMenu();
                    refreshLabel();
                });
                menu.appendChild(item);
            });
        }

        button.addEventListener('click', function () {
            document.querySelectorAll('.custom-filter-select.open').forEach(function (openSelect) {
                if (openSelect !== wrapper) {
                    openSelect.classList.remove('open');
                }
            });
            wrapper.classList.toggle('open');
        });

        select.addEventListener('change', function () {
            rebuildMenu();
            refreshLabel();
        });

        wrapper.appendChild(button);
        wrapper.appendChild(menu);
        select.insertAdjacentElement('afterend', wrapper);
        rebuildMenu();
        refreshLabel();
    });

    document.addEventListener('click', function (event) {
        if (event.target.closest('.custom-filter-select')) {
            return;
        }
        document.querySelectorAll('.custom-filter-select.open').forEach(function (select) {
            select.classList.remove('open');
        });
    });
});
</script>
