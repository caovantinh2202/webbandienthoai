<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="So sánh sản phẩm"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="shop"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">So sánh sản phẩm</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/products">Cửa hàng</a></li>
        <li class="breadcrumb-item active text-white">So sánh</li>
    </ol>
</div>

<div class="container-fluid py-5 client-page-content compare-page">
    <div class="container py-4">
        <c:choose>
            <c:when test="${empty compareProducts}">
                <div class="compare-empty wow fadeInUp" data-wow-delay="0.1s">
                    <i class="fa fa-random"></i>
                    <h3>Chưa có sản phẩm để so sánh</h3>
                    <p>Hãy chọn nút so sánh ở trang cửa hàng hoặc trang chi tiết sản phẩm.</p>
                    <a class="btn btn-primary rounded-pill px-4" href="${pageContext.request.contextPath}/products">Chọn sản phẩm</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="compare-title text-center wow fadeInUp" data-wow-delay="0.1s">
                    <span>So sánh</span>
                    <h2>
                        <c:forEach var="product" items="${compareProducts}" varStatus="loop">
                            ${product.productName}<c:if test="${!loop.last}"> và </c:if>
                        </c:forEach>
                    </h2>
                </div>

                <div class="compare-product-grid wow fadeInUp" data-wow-delay="0.15s">
                    <c:forEach var="product" items="${compareProducts}">
                        <article class="compare-product-card">
                            <a href="${pageContext.request.contextPath}/product-detail?id=${product.productID}" class="compare-product-image">
                                <img src="${pageContext.request.contextPath}/assets/client/img/${empty product.imageUrl ? 'product-1.png' : product.imageUrl}" alt="${product.productName}" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                            </a>
                            <h5>${product.productName}</h5>
                            <div class="compare-product-price">
                                <strong><fmt:formatNumber value="${product.price}" type="number" maxFractionDigits="0"/> ₫</strong>
                                <c:if test="${product.oldPrice > product.price}">
                                    <del><fmt:formatNumber value="${product.oldPrice}" type="number" maxFractionDigits="0"/> ₫</del>
                                </c:if>
                            </div>
                            <a href="${pageContext.request.contextPath}/product-detail?id=${product.productID}" class="btn compare-buy-button">Mua ngay</a>
                        </article>
                    </c:forEach>
                    <c:if test="${fn:length(compareProducts) < 3}">
                        <a class="compare-add-card" href="${pageContext.request.contextPath}/products">
                            <i class="fa fa-plus"></i>
                            <span>Chọn thêm sản phẩm</span>
                        </a>
                    </c:if>
                </div>

                <section class="compare-spec-section wow fadeInUp" data-wow-delay="0.2s">
                    <h3>Thông tin cơ bản</h3>
                    <div class="table-responsive">
                        <table class="table compare-spec-table">
                            <tbody>
                            <c:forEach var="row" items="${specRows}">
                                <tr>
                                    <th>${row.name}</th>
                                    <c:forEach var="value" items="${row.values}">
                                        <td>${value}</td>
                                    </c:forEach>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </section>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
