<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Đơn hàng"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="account"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Đơn hàng của tôi</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
        <li class="breadcrumb-item active text-white">Đơn hàng</li>
    </ol>
</div>

<div class="container py-5 client-page-content">
    <c:if test="${not empty orderMessage}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(orderMessage)}" data-client-toast-type="success"></div>
    </c:if>
    <c:if test="${not empty orderError}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(orderError)}" data-client-toast-type="error"></div>
    </c:if>
    <div class="row g-4">
        <aside class="col-lg-3 wow fadeInLeft" data-wow-delay="0.1s">
            <div class="client-account-panel">
                <div class="client-account-user">
                    <div class="client-account-avatar">
                        <c:choose>
                            <c:when test="${not empty profileAccount.avatarUrl}">
                                <img src="${pageContext.request.contextPath}/assets/client/img/${profileAccount.avatarUrl}" alt="${profileAccount.fullName}">
                            </c:when>
                            <c:otherwise>
                                <i class="fa fa-user"></i>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div>
                        <h5 class="mb-1">${profileAccount.fullName}</h5>
                        <small>${profileAccount.email}</small>
                    </div>
                </div>
                <nav class="client-account-menu">
                    <a href="${pageContext.request.contextPath}/account/profile">
                        <i class="fa fa-id-card"></i>Thông tin cá nhân
                    </a>
                    <a href="${pageContext.request.contextPath}/account/addresses">
                        <i class="fa fa-map-marker-alt"></i>Địa chỉ giao hàng
                    </a>
                    <a href="${pageContext.request.contextPath}/account/password">
                        <i class="fa fa-lock"></i>Đổi mật khẩu
                    </a>
                    <a class="active" href="${pageContext.request.contextPath}/orders">
                        <i class="fa fa-receipt"></i>Đơn hàng của tôi
                    </a>
                    <a href="${pageContext.request.contextPath}/account/reviews">
                        <i class="fa fa-star"></i>Lịch sử đánh giá
                    </a>
                    <a href="${pageContext.request.contextPath}/wishlist">
                        <i class="fa fa-heart"></i>Danh sách yêu thích
                    </a>
                    <a class="client-account-logout" href="${pageContext.request.contextPath}/logout">
                        <i class="fa fa-sign-out-alt"></i>Đăng xuất
                    </a>
                </nav>
            </div>
        </aside>

        <section class="col-lg-9 wow fadeInRight" data-wow-delay="0.1s">
            <div class="client-account-card">
                <div class="client-account-card-header">
                    <span class="text-primary">Lịch sử mua hàng</span>
                    <h3>Đơn hàng của tôi</h3>
                    <p>Theo dõi trạng thái xử lý, giao hàng và xác nhận khi đã nhận sản phẩm.</p>
                </div>

                <div class="client-order-status-tabs mb-4">
                    <a class="${statusFilter == 'all' ? 'active' : ''}" href="${pageContext.request.contextPath}/orders">
                        Tất cả <span>${allOrderCount}</span>
                    </a>
                    <a class="${statusFilter == 'pending' ? 'active' : ''}" href="${pageContext.request.contextPath}/orders?status=pending">
                        Chờ xác nhận <span>${pendingOrderCount}</span>
                    </a>
                    <a class="${statusFilter == 'processing' ? 'active' : ''}" href="${pageContext.request.contextPath}/orders?status=processing">
                        Đang xử lý <span>${processingOrderCount}</span>
                    </a>
                    <a class="${statusFilter == 'shipping' ? 'active' : ''}" href="${pageContext.request.contextPath}/orders?status=shipping">
                        Chờ lấy hàng <span>${shippingOrderCount}</span>
                    </a>
                    <a class="${statusFilter == 'delivered' ? 'active' : ''}" href="${pageContext.request.contextPath}/orders?status=delivered">
                        Đã giao <span>${deliveredOrderCount}</span>
                    </a>
                    <a class="${statusFilter == 'cancelled' ? 'active' : ''}" href="${pageContext.request.contextPath}/orders?status=cancelled">
                        Đã hủy <span>${cancelledOrderCount}</span>
                    </a>
                </div>

                <c:choose>
                    <c:when test="${empty orders}">
                        <div class="client-empty-state">
                            <i class="fas fa-receipt"></i>
                            <h5>Chưa có đơn hàng</h5>
                            <p>Những đơn hàng theo trạng thái bạn chọn sẽ xuất hiện ở đây.</p>
                            <a href="${pageContext.request.contextPath}/products" class="btn btn-primary rounded-pill px-4">Tiếp tục mua hàng</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="client-profile-order-list">
                            <c:forEach var="order" items="${orders}">
                                <article class="client-profile-order-row">
                                    <c:choose>
                                        <c:when test="${order.orderStatus == 'Pending'}"><c:set var="statusClass" value="status-pending"/></c:when>
                                        <c:when test="${order.orderStatus == 'Confirmed' || order.orderStatus == 'Processing'}"><c:set var="statusClass" value="status-processing"/></c:when>
                                        <c:when test="${order.orderStatus == 'Shipping'}"><c:set var="statusClass" value="status-shipping"/></c:when>
                                        <c:when test="${order.orderStatus == 'Delivered' || order.orderStatus == 'Completed'}"><c:set var="statusClass" value="status-delivered"/></c:when>
                                        <c:when test="${order.orderStatus == 'Cancelled'}"><c:set var="statusClass" value="status-cancelled"/></c:when>
                                        <c:otherwise><c:set var="statusClass" value="status-pending"/></c:otherwise>
                                    </c:choose>
                                    <div class="client-order-list-head">
                                        <div>
                                            <span>Đơn hàng: <strong>${order.orderCode}</strong></span>
                                            <small>Ngày đặt: ${order.createdAtDisplay}</small>
                                        </div>
                                        <span class="client-status-pill ${statusClass}">
                                            <jsp:include page="/jsp/common/status-label.jsp">
                                                <jsp:param name="value" value="${order.orderStatus}"/>
                                            </jsp:include>
                                        </span>
                                    </div>
                                    <div class="client-order-list-items">
                                        <c:forEach var="item" items="${order.items}" varStatus="itemLoop">
                                            <c:if test="${itemLoop.index lt 2}">
                                            <a class="client-order-list-item" href="${pageContext.request.contextPath}/product-detail?id=${item.productID}">
                                                <img src="${pageContext.request.contextPath}/assets/client/img/${item.imageUrl}" alt="${item.productName}">
                                                <div class="client-order-list-item-info">
                                                    <strong>${item.productName}</strong>
                                                    <small>${item.variantName} · SKU: ${item.sku}</small>
                                                    <span>x${item.quantity}</span>
                                                </div>
                                                <b><fmt:formatNumber value="${item.lineTotal}" type="number" maxFractionDigits="0"/> ₫</b>
                                            </a>
                                            </c:if>
                                        </c:forEach>
                                        <c:if test="${fn:length(order.items) gt 2}">
                                            <span class="client-order-more-items">+ ${fn:length(order.items) - 2} sản phẩm khác</span>
                                        </c:if>
                                    </div>
                                    <div class="client-order-list-foot">
                                        <div>
                                            <span>Tổng tiền:</span>
                                            <strong><fmt:formatNumber value="${order.totalAmount}" type="number" maxFractionDigits="0"/> ₫</strong>
                                        </div>
                                        <div class="client-order-actions">
                                            <c:if test="${(order.orderStatus == 'Pending' || order.orderStatus == 'Confirmed') && order.paymentStatus != 'Paid'}">
                                                <form action="${pageContext.request.contextPath}/orders/cancel" method="post" class="m-0" onsubmit="return confirm('Bạn chắc chắn muốn hủy đơn hàng này?');">
                                                    <input type="hidden" name="orderID" value="${order.orderID}">
                                                    <button class="btn btn-outline-danger rounded-pill px-4" type="submit">Hủy đơn</button>
                                                </form>
                                            </c:if>
                                            <c:if test="${order.orderStatus == 'Delivered'}">
                                                <form action="${pageContext.request.contextPath}/orders/confirm" method="post" class="m-0">
                                                    <input type="hidden" name="orderID" value="${order.orderID}">
                                                    <button class="btn btn-primary rounded-pill px-4" type="submit">Đã nhận hàng</button>
                                                </form>
                                            </c:if>
                                            <c:if test="${order.orderStatus == 'Completed'}">
                                                <c:choose>
                                                    <c:when test="${order.fullyReviewed}">
                                                        <form action="${pageContext.request.contextPath}/cart" method="post" class="m-0">
                                                            <input type="hidden" name="action" value="buyAgainOrder">
                                                            <input type="hidden" name="orderID" value="${order.orderID}">
                                                            <button class="btn btn-primary rounded-pill px-4" type="submit">
                                                                <i class="fa fa-shopping-cart me-1"></i>Mua lại
                                                            </button>
                                                        </form>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <a href="${pageContext.request.contextPath}/orders/review?orderID=${order.orderID}" class="btn btn-primary rounded-pill px-4">
                                                            <i class="fa fa-star me-1"></i>Đánh giá
                                                        </a>
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:if>
                                            <a href="${pageContext.request.contextPath}/orders/detail?id=${order.orderID}" class="btn btn-outline-primary rounded-pill px-4">
                                                Xem chi tiết
                                            </a>
                                        </div>
                                    </div>
                                </article>
                            </c:forEach>
                        </div>

                        <c:if test="${totalPages gt 1}">
                            <c:set var="orderStartPage" value="${currentPage - 2}"/>
                            <c:if test="${orderStartPage lt 2}">
                                <c:set var="orderStartPage" value="2"/>
                            </c:if>
                            <c:set var="orderEndPage" value="${currentPage + 2}"/>
                            <c:if test="${orderEndPage gt totalPages - 1}">
                                <c:set var="orderEndPage" value="${totalPages - 1}"/>
                            </c:if>
                            <nav class="mt-4" aria-label="Phân trang đơn hàng">
                                <ul class="pagination client-compact-pagination justify-content-center">
                                    <li class="page-item ${!hasPreviousPage ? 'disabled' : ''}">
                                        <a class="page-link" href="${pageContext.request.contextPath}/orders?status=${statusFilter}&page=${hasPreviousPage ? currentPage - 1 : 1}">Trước</a>
                                    </li>
                                    <li class="page-item ${currentPage == 1 ? 'active' : ''}">
                                        <a class="page-link" href="${pageContext.request.contextPath}/orders?status=${statusFilter}&page=1">1</a>
                                    </li>
                                    <c:if test="${orderStartPage gt 2}">
                                        <li class="page-item disabled pagination-ellipsis">
                                            <span class="page-link">...</span>
                                        </li>
                                    </c:if>
                                    <c:if test="${orderStartPage le orderEndPage}">
                                        <c:forEach begin="${orderStartPage}" end="${orderEndPage}" var="page">
                                            <li class="page-item ${page == currentPage ? 'active' : ''}">
                                                <a class="page-link" href="${pageContext.request.contextPath}/orders?status=${statusFilter}&page=${page}">${page}</a>
                                            </li>
                                        </c:forEach>
                                    </c:if>
                                    <c:if test="${orderEndPage lt totalPages - 1}">
                                        <li class="page-item disabled pagination-ellipsis">
                                            <span class="page-link">...</span>
                                        </li>
                                    </c:if>
                                    <li class="page-item ${currentPage == totalPages ? 'active' : ''}">
                                        <a class="page-link" href="${pageContext.request.contextPath}/orders?status=${statusFilter}&page=${totalPages}">${totalPages}</a>
                                    </li>
                                    <li class="page-item ${!hasNextPage ? 'disabled' : ''}">
                                        <a class="page-link" href="${pageContext.request.contextPath}/orders?status=${statusFilter}&page=${hasNextPage ? currentPage + 1 : totalPages}">Sau</a>
                                    </li>
                                </ul>
                            </nav>
                        </c:if>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>
    </div>
</div>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
