<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Đặt hàng thành công"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="cart"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Đặt hàng thành công</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
        <li class="breadcrumb-item active text-white">Hoàn tất</li>
    </ol>
</div>

<div class="container py-5 client-page-content">
    <div class="order-success-card wow fadeInUp" data-wow-delay="0.1s">
        <div class="order-success-icon">
            <i class="fa fa-check"></i>
        </div>
        <span class="order-success-eyebrow">Cảm ơn bạn đã mua hàng</span>
        <h2>Đơn hàng đã được ghi nhận</h2>
        <p>Aura Mobile đã nhận đơn hàng của bạn. Cửa hàng sẽ xử lý đơn sớm nhất.</p>

        <div class="order-success-code">
            Mã đơn hàng: <strong>${order.orderCode}</strong>
        </div>

        <div class="order-success-summary">
            <div>
                <span>Người nhận</span>
                <strong>${order.receiverName}</strong>
            </div>
            <div>
                <span>Thanh toán</span>
                <strong>${order.paymentMethod}</strong>
            </div>
            <div>
                <span>Tổng cộng</span>
                <strong class="text-primary"><fmt:formatNumber value="${order.totalAmount}" type="number" maxFractionDigits="0"/> ₫</strong>
            </div>
        </div>

        <div class="order-success-actions">
            <a class="btn btn-primary rounded-pill px-4" href="${pageContext.request.contextPath}/orders/detail?id=${order.orderID}">
                Xem chi tiết đơn hàng
            </a>
            <a class="btn btn-outline-primary rounded-pill px-4" href="${pageContext.request.contextPath}/products">
                Tiếp tục mua hàng
            </a>
        </div>
    </div>
</div>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
