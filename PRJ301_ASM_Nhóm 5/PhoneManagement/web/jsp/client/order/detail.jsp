<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Chi tiết đơn hàng"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="orders"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Chi tiết đơn hàng</h1>
</div>

<div class="container py-5 client-page-content">
    <c:if test="${not empty orderMessage}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(orderMessage)}" data-client-toast-type="success"></div>
    </c:if>
    <c:if test="${not empty orderError}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(orderError)}" data-client-toast-type="error"></div>
    </c:if>

    <c:set var="status" value="${order.orderStatus}"/>
    <c:set var="shippingCode" value="${empty order.shippingStatusCode ? '' : fn:replace(fn:replace(fn:toUpperCase(order.shippingStatusCode), '-', '_'), ' ', '_')}"/>
    <c:set var="shippingText" value="${empty order.shippingStatusText ? '' : fn:toLowerCase(order.shippingStatusText)}"/>
    <c:set var="carrierLookup" value="${fn:toLowerCase(order.carrierName)} ${fn:toLowerCase(order.carrierShortName)}"/>
    <c:set var="isOutForDelivery" value="${status == 'Delivered' || status == 'Completed' || (status == 'Shipping' && (shippingCode == 'OUT_FOR_DELIVERY' || shippingCode == 'DELIVERING' || shippingCode == 'SHIPPING' || shippingCode == 'IN_TRANSIT' || fn:contains(shippingText, 'đang giao')))}"/>
    <c:set var="canCancelOrder" value="${(status == 'Pending' || status == 'Confirmed') && order.paymentStatus != 'Paid'}"/>
    <c:choose>
        <c:when test="${status == 'PendingPayment' || status == 'Pending'}"><c:set var="statusClass" value="status-pending"/></c:when>
        <c:when test="${status == 'Confirmed' || status == 'Processing'}"><c:set var="statusClass" value="status-processing"/></c:when>
        <c:when test="${status == 'Shipping'}"><c:set var="statusClass" value="status-shipping"/></c:when>
        <c:when test="${status == 'Delivered' || status == 'Completed'}"><c:set var="statusClass" value="status-delivered"/></c:when>
        <c:when test="${status == 'Cancelled'}"><c:set var="statusClass" value="status-cancelled"/></c:when>
        <c:otherwise><c:set var="statusClass" value="status-pending"/></c:otherwise>
    </c:choose>

    <div class="client-order-detail-layout">
        <section class="client-order-detail-main">
            <div class="card border-0 shadow-sm">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start gap-3 mb-4">
                        <div>
                            <h3 class="mb-1">${order.orderCode}</h3>
                            <small class="client-order-detail-date">Ngày đặt: ${order.createdAtDisplay}</small>
                            <div class="mt-2 d-flex flex-wrap gap-2">
                                <span class="client-status-pill ${statusClass}">
                                    <c:choose>
                                        <c:when test="${isOutForDelivery && status == 'Shipping'}">Đang giao hàng</c:when>
                                        <c:otherwise>
                                            <jsp:include page="/jsp/common/status-label.jsp">
                                                <jsp:param name="value" value="${order.orderStatus}"/>
                                            </jsp:include>
                                        </c:otherwise>
                                    </c:choose>
                                </span>
                                <span class="client-payment-pill ${order.paymentStatus == 'Paid' ? 'paid' : (order.paymentStatus == 'Pending' ? 'pending' : 'unpaid')}">
                                    <c:choose>
                                        <c:when test="${order.paymentStatus == 'Pending'}">Chờ thanh toán</c:when>
                                        <c:otherwise>
                                            <jsp:include page="/jsp/common/status-label.jsp">
                                                <jsp:param name="value" value="${order.paymentStatus}"/>
                                            </jsp:include>
                                        </c:otherwise>
                                    </c:choose>
                                </span>
                            </div>
                        </div>
                        <div class="client-order-actions">
                            <c:if test="${canCancelOrder}">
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
                                                <i class="fa fa-shopping-cart me-2"></i>Mua lại
                                            </button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <a class="btn btn-primary rounded-pill px-4" href="${pageContext.request.contextPath}/orders/review?orderID=${order.orderID}">
                                            <i class="fa fa-star me-2"></i>Đánh giá
                                        </a>
                                    </c:otherwise>
                                </c:choose>
                            </c:if>
                        </div>
                    </div>

                    <c:if test="${status != 'Cancelled'}">
                        <div class="order-progress mb-4">
                            <div class="order-progress-line"></div>
                            <div class="order-step active"><i class="fa fa-receipt"></i><span>Đặt hàng</span></div>
                            <div class="order-step ${status == 'Confirmed' || status == 'Processing' || status == 'Shipping' || status == 'Delivered' || status == 'Completed' ? 'active' : ''}"><i class="fa fa-clipboard-check"></i><span>Xác nhận</span></div>
                            <div class="order-step ${status == 'Processing' || status == 'Shipping' || status == 'Delivered' || status == 'Completed' ? 'active' : ''}"><i class="fa fa-box-open"></i><span>Xử lý</span></div>
                            <div class="order-step ${status == 'Shipping' || status == 'Delivered' || status == 'Completed' ? 'active' : ''}"><i class="fa fa-truck"></i><span>Chờ lấy hàng</span></div>
                            <div class="order-step ${isOutForDelivery ? 'active' : ''}"><i class="fa fa-shipping-fast"></i><span>Đang giao hàng</span></div>
                            <div class="order-step ${status == 'Delivered' || status == 'Completed' ? 'active' : ''}"><i class="fa fa-home"></i><span>Đã giao</span></div>
                            <div class="order-step ${status == 'Completed' ? 'active' : ''}"><i class="fa fa-check-circle"></i><span>Hoàn thành</span></div>
                        </div>
                    </c:if>

                    <div class="table-responsive">
                        <table class="table align-middle order-detail-table">
                            <thead>
                                <tr>
                                    <th>Sản phẩm</th>
                                    <th>SKU</th>
                                    <th>SL</th>
                                    <th>Đơn giá</th>
                                    <th>Thành tiền</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${order.items}">
                                    <tr>
                                        <td>
                                            <div class="order-detail-product-cell">
                                                <img src="${pageContext.request.contextPath}/assets/client/img/${empty item.imageUrl ? 'product-1.png' : item.imageUrl}"
                                                     alt="${item.productName}"
                                                     onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                                <div>
                                                    <a href="${pageContext.request.contextPath}/product-detail?id=${item.productID}&amp;variantID=${item.variantID}" class="order-detail-product-link">${item.productName}</a>
                                                    <small>${item.variantName}</small>
                                                </div>
                                            </div>
                                        </td>
                                        <td>${item.sku}</td>
                                        <td>${item.quantity}</td>
                                        <td><fmt:formatNumber value="${item.unitPrice}" type="number" maxFractionDigits="0"/> ₫</td>
                                        <td><fmt:formatNumber value="${item.lineTotal}" type="number" maxFractionDigits="0"/> ₫</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <div class="card border-0 shadow-sm mt-3 order-history-card">
                <div class="card-body p-3">
                    <h4 class="mb-3"><i class="fa fa-history me-2"></i>Lịch sử đơn hàng</h4>
                    <div class="order-history-list">
                        <c:choose>
                            <c:when test="${not empty orderHistories}">
                                <c:forEach var="history" items="${orderHistories}">
                                    <div class="order-history-row">
                                        <div class="order-history-time">
                                            <span>${history.dateDisplay}</span>
                                            <small>${history.timeDisplay}</small>
                                        </div>
                                        <div class="order-history-content">
                                            <strong>${history.transitionLabel}</strong>
                                            <c:if test="${not empty history.note}">
                                                <small>${history.note}</small>
                                            </c:if>
                                        </div>
                                    </div>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <div class="order-history-row">
                                    <div class="order-history-time"><span>${order.createdAtDisplay}</span></div>
                                    <div class="order-history-content"><strong>Đơn hàng mới được tạo</strong></div>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </section>

        <aside class="client-order-detail-side">
            <div class="order-detail-side-card">
                <h4><i class="fa fa-map-marker-alt me-2"></i>Địa chỉ nhận hàng</h4>
                <p class="mb-1"><b>${order.receiverName}</b></p>
                <p class="mb-1">${order.receiverPhone}</p>
                <p class="mb-0 text-muted">${order.shippingAddress}</p>
            </div>
            <div class="order-detail-side-card">
                <h4><i class="fa fa-credit-card me-2"></i>Thanh toán</h4>
                <div class="order-detail-brand-row mb-3" data-order-brandfetch-client="${fn:escapeXml(brandfetchClientID)}">
                    <c:choose>
                        <c:when test="${order.paymentMethod == 'VNPAY'}">
                            <span class="order-detail-brand-logo order-detail-payment-logo"
                                  data-order-brand-domain="vnpay.vn"
                                  data-order-brand-label="VNPay">VNPay</span>
                        </c:when>
                        <c:otherwise>
                            <span class="order-detail-brand-logo order-detail-cod-logo">
                                <i class="fa fa-money-bill-wave"></i>
                            </span>
                        </c:otherwise>
                    </c:choose>
                    <div>
                        <small>Phương thức</small>
                        <strong>${order.paymentMethodDisplay}</strong>
                    </div>
                </div>
                <p class="mb-0"><b>Trạng thái:</b>
                    <span class="client-payment-pill ${order.paymentStatus == 'Paid' ? 'paid' : (order.paymentStatus == 'Pending' ? 'pending' : 'unpaid')}">
                        <jsp:include page="/jsp/common/status-label.jsp">
                            <jsp:param name="value" value="${order.paymentStatus}"/>
                        </jsp:include>
                    </span>
                </p>
            </div>
            <div class="order-detail-side-card order-detail-total-card">
                <h4><i class="fa fa-file-invoice me-2"></i>Tổng đơn hàng</h4>
                <div class="d-flex justify-content-between mb-2">
                    <span>Tạm tính:</span>
                    <strong><fmt:formatNumber value="${order.subtotalAmount}" type="number" maxFractionDigits="0"/> ₫</strong>
                </div>
                <c:if test="${order.discountAmount gt 0}">
                    <div class="d-flex justify-content-between mb-2">
                        <span>Tổng ưu đãi:</span>
                        <strong class="text-success">-<fmt:formatNumber value="${order.discountAmount}" type="number" maxFractionDigits="0"/> ₫</strong>
                    </div>
                </c:if>
                <div class="d-flex justify-content-between mb-2">
                    <span>Phí vận chuyển:</span>
                    <strong><fmt:formatNumber value="${order.shippingFee}" type="number" maxFractionDigits="0"/> ₫</strong>
                </div>
                <hr>
                <div class="d-flex justify-content-between fs-5">
                    <span>Tổng cộng:</span>
                    <strong class="text-primary"><fmt:formatNumber value="${order.totalAmount}" type="number" maxFractionDigits="0"/> ₫</strong>
                </div>
            </div>
            <div class="order-detail-side-card">
                <h4><i class="fa fa-truck me-2"></i>Vận chuyển</h4>
                <div class="order-detail-brand-row" data-order-brandfetch-client="${fn:escapeXml(brandfetchClientID)}">
                    <c:choose>
                        <c:when test="${fn:contains(carrierLookup, 'viet') || fn:contains(carrierLookup, 'post')}">
                            <span class="order-detail-brand-logo order-detail-carrier-logo">
                                <img src="${pageContext.request.contextPath}/assets/client/img/shipping-vnpost.svg"
                                     alt="Vietnam Post">
                            </span>
                        </c:when>
                        <c:when test="${fn:contains(carrierLookup, 'nhanh') || fn:contains(carrierLookup, 'ghn')}">
                            <span class="order-detail-brand-logo order-detail-carrier-logo"
                                  data-order-brand-domain="ghn.vn"
                                  data-order-brand-label="Giao Hàng Nhanh">GHN</span>
                        </c:when>
                        <c:when test="${fn:contains(carrierLookup, 'tiết kiệm') || fn:contains(carrierLookup, 'tiet kiem') || fn:contains(carrierLookup, 'ghtk')}">
                            <span class="order-detail-brand-logo order-detail-carrier-logo"
                                  data-order-brand-domain="giaohangtietkiem.vn"
                                  data-order-brand-label="Giao Hàng Tiết Kiệm">GHTK</span>
                        </c:when>
                        <c:when test="${fn:contains(carrierLookup, 'spx')}">
                            <span class="order-detail-brand-logo order-detail-carrier-logo"
                                  data-order-brand-domain="spx.vn"
                                  data-order-brand-label="SPX Express">SPX</span>
                        </c:when>
                        <c:when test="${fn:contains(carrierLookup, 'j&amp;t') || fn:contains(carrierLookup, 'jt')}">
                            <span class="order-detail-brand-logo order-detail-carrier-logo"
                                  data-order-brand-domain="jtexpress.vn"
                                  data-order-brand-label="J&amp;T Express">J&amp;T</span>
                        </c:when>
                        <c:otherwise>
                            <span class="order-detail-brand-logo order-detail-cod-logo">
                                <i class="fa fa-truck"></i>
                            </span>
                        </c:otherwise>
                    </c:choose>
                    <div>
                        <strong>${order.carrierName}<c:if test="${not empty order.serviceName}"> - ${order.serviceName}</c:if></strong>
                        <small class="order-detail-estimated-delivery">
                            <i class="fa fa-clock"></i>${order.estimatedDeliveryDisplay}
                        </small>
                    </div>
                </div>
            </div>
            <a class="btn btn-secondary w-100 rounded-pill mt-3" href="${pageContext.request.contextPath}/orders">
                <i class="fa fa-arrow-left me-2"></i>Quay lại
            </a>
        </aside>
    </div>
</div>

<script>
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('[data-order-brand-domain]').forEach(function (logo) {
        const holder = logo.closest('[data-order-brandfetch-client]');
        const clientID = holder ? holder.dataset.orderBrandfetchClient || '' : '';
        const domain = logo.dataset.orderBrandDomain || '';
        if (!clientID || !domain) {
            return;
        }
        const fallback = logo.innerHTML;
        const image = document.createElement('img');
        image.src = 'https://cdn.brandfetch.io/' + encodeURIComponent(domain) + '?c=' + encodeURIComponent(clientID);
        image.alt = logo.dataset.orderBrandLabel || domain;
        image.loading = 'lazy';
        image.onerror = function () {
            logo.innerHTML = fallback;
        };
        logo.innerHTML = '';
        logo.appendChild(image);
    });
});
</script>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
