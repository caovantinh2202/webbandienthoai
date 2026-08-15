<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Đánh giá đơn hàng"/>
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

    <section class="review-flow-card">
        <div class="review-flow-hero">
            <h2><i class="fa fa-star me-2"></i>Đánh giá đơn hàng ${order.orderCode}</h2>
            <p>Chọn sản phẩm bạn muốn đánh giá</p>
        </div>
        <div class="review-flow-subhead">
            <i class="fa fa-clock"></i> Chờ đánh giá (${fn:length(reviewItems)})
        </div>
        <div class="review-flow-list">
            <c:choose>
                <c:when test="${empty reviewItems}">
                    <div class="client-empty-state">
                        <i class="fa fa-star"></i>
                        <h5>Không có sản phẩm cần đánh giá</h5>
                        <p>Đơn hàng này chưa đủ điều kiện hoặc tất cả sản phẩm đã được đánh giá.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <c:forEach var="item" items="${reviewItems}">
                        <article class="review-flow-item">
                            <a class="review-flow-product-thumb" href="${pageContext.request.contextPath}/product-detail?id=${item.ProductID}&amp;variantID=${item.VariantID}">
                                <img src="${pageContext.request.contextPath}/assets/client/img/${item.ImageUrl}" alt="${item.ProductName}">
                            </a>
                            <div>
                                <h4>
                                    <a href="${pageContext.request.contextPath}/product-detail?id=${item.ProductID}&amp;variantID=${item.VariantID}">${item.ProductName}</a>
                                </h4>
                                <p>Phiên bản: ${item.VariantName}</p>
                                <p>SKU: ${item.SKU}</p>
                                <p>Số lượng: ${item.Quantity}</p>
                                <c:if test="${not empty item.ReviewID}">
                                    <span class="reviewed-pill">Đã đánh giá</span>
                                </c:if>
                            </div>
                            <c:choose>
                                <c:when test="${empty item.ReviewID}">
                                    <a class="btn review-flow-action" href="${pageContext.request.contextPath}/orders/review/item?orderID=${order.orderID}&amp;orderDetailID=${item.OrderDetailID}">
                                        <i class="fa fa-star me-1"></i>Đánh giá ngay
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <form class="m-0" action="${pageContext.request.contextPath}/cart" method="post">
                                        <input type="hidden" name="action" value="add">
                                        <input type="hidden" name="variantID" value="${item.VariantID}">
                                        <input type="hidden" name="quantity" value="${item.Quantity}">
                                        <input type="hidden" name="buyAgain" value="true">
                                        <button class="btn review-flow-action review-flow-buy-again" type="submit">
                                            <i class="fa fa-shopping-cart me-1"></i>Mua lại
                                        </button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </article>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
        <div class="review-flow-footer">
            <a class="btn btn-secondary rounded-pill px-4" href="${pageContext.request.contextPath}/orders/detail?id=${order.orderID}">
                <i class="fa fa-arrow-left me-2"></i>Quay lại đơn hàng
            </a>
            <a class="btn btn-outline-primary rounded-pill px-4" href="${pageContext.request.contextPath}/account/reviews">
                <i class="fa fa-list me-2"></i>Xem đánh giá của tôi
            </a>
        </div>
    </section>
</div>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
