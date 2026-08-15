<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Thanh toán"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="cart"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Thanh toán</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/cart">Giỏ hàng</a></li>
        <li class="breadcrumb-item active text-white">Thanh toán</li>
    </ol>
</div>

<div class="container-fluid bg-light overflow-hidden py-5">
    <div class="container py-5">
        <div class="checkout-page-heading wow fadeInUp" data-wow-delay="0.1s">
            <h1>Thông tin giao hàng</h1>
            <a class="checkout-back-cart" href="${pageContext.request.contextPath}/cart">
                <i class="fa fa-arrow-left"></i>
                <span>Quay lại giỏ hàng</span>
            </a>
        </div>
        <div class="alert alert-danger ${empty errorMessage ? 'd-none' : ''}" role="alert">${errorMessage}</div>

        <c:set var="checkoutReceiverName" value="${sessionScope.account.fullName}"/>
        <c:set var="checkoutReceiverPhone" value="${sessionScope.account.phone}"/>
        <c:set var="checkoutReceiverEmail" value="${sessionScope.account.email}"/>
        <c:set var="checkoutProvinceName" value=""/>
        <c:set var="checkoutDistrictName" value=""/>
        <c:set var="checkoutWardName" value=""/>
        <c:set var="checkoutProvinceCode" value=""/>
        <c:set var="checkoutDistrictCode" value=""/>
        <c:set var="checkoutWardCode" value=""/>
        <c:set var="checkoutAddressLine" value=""/>
        <c:if test="${not empty defaultAddress}">
            <c:set var="checkoutReceiverName" value="${defaultAddress.receiverName}"/>
            <c:set var="checkoutReceiverPhone" value="${defaultAddress.receiverPhone}"/>
            <c:set var="checkoutReceiverEmail" value="${empty defaultAddress.receiverEmail ? sessionScope.account.email : defaultAddress.receiverEmail}"/>
            <c:set var="checkoutProvinceName" value="${defaultAddress.provinceName}"/>
            <c:set var="checkoutDistrictName" value="${defaultAddress.districtName}"/>
            <c:set var="checkoutWardName" value="${defaultAddress.wardName}"/>
            <c:set var="checkoutProvinceCode" value="${defaultAddress.provinceCode}"/>
            <c:set var="checkoutDistrictCode" value="${defaultAddress.districtCode}"/>
            <c:set var="checkoutWardCode" value="${defaultAddress.wardCode}"/>
            <c:set var="checkoutAddressLine" value="${defaultAddress.addressLine}"/>
        </c:if>
        <c:if test="${not empty receiverName}">
            <c:set var="checkoutReceiverName" value="${receiverName}"/>
        </c:if>
        <c:if test="${not empty receiverPhone}">
            <c:set var="checkoutReceiverPhone" value="${receiverPhone}"/>
        </c:if>
        <c:if test="${not empty receiverEmail}">
            <c:set var="checkoutReceiverEmail" value="${receiverEmail}"/>
        </c:if>
        <c:if test="${not empty provinceName}">
            <c:set var="checkoutProvinceName" value="${provinceName}"/>
        </c:if>
        <c:if test="${not empty districtName}">
            <c:set var="checkoutDistrictName" value="${districtName}"/>
        </c:if>
        <c:if test="${not empty wardName}">
            <c:set var="checkoutWardName" value="${wardName}"/>
        </c:if>
        <c:if test="${not empty provinceCode}">
            <c:set var="checkoutProvinceCode" value="${provinceCode}"/>
        </c:if>
        <c:if test="${not empty districtCode}">
            <c:set var="checkoutDistrictCode" value="${districtCode}"/>
        </c:if>
        <c:if test="${not empty wardCode}">
            <c:set var="checkoutWardCode" value="${wardCode}"/>
        </c:if>
        <c:if test="${not empty addressLine}">
            <c:set var="checkoutAddressLine" value="${addressLine}"/>
        </c:if>

        <form id="checkoutForm" action="${pageContext.request.contextPath}/checkout" method="post"
              data-subtotal="${cart.subtotal}" data-original-subtotal="${cart.originalSubtotal}">
            <input type="hidden" id="receiverName" name="receiverName" value="${checkoutReceiverName}">
            <input type="hidden" id="receiverPhone" name="receiverPhone" value="${checkoutReceiverPhone}">
            <input type="hidden" id="receiverEmail" name="receiverEmail" value="${checkoutReceiverEmail}">
            <input type="hidden" id="provinceName" name="provinceName" value="${checkoutProvinceName}">
            <input type="hidden" id="districtName" name="districtName" value="${checkoutDistrictName}">
            <input type="hidden" id="wardName" name="wardName" value="${checkoutWardName}">
            <input type="hidden" id="provinceCode" name="provinceCode" value="${checkoutProvinceCode}">
            <input type="hidden" id="districtCode" name="districtCode" value="${checkoutDistrictCode}">
            <input type="hidden" id="wardCode" name="wardCode" value="${checkoutWardCode}">
            <input type="hidden" id="addressLine" name="addressLine" value="${checkoutAddressLine}">
            <input type="hidden" id="shippingRateID" name="shippingRateID" value="">
            <input type="hidden" id="productVoucherCode" name="productVoucherCode" value="${productVoucherCode}">
            <input type="hidden" id="shippingVoucherCode" name="shippingVoucherCode" value="${shippingVoucherCode}">
            <c:forEach var="item" items="${cart.items}">
                <input type="hidden" name="selectedCartItemID" value="${item.cartItemID}">
            </c:forEach>
            <div class="row g-5 align-items-start">
                <div class="col-lg-7 wow fadeInUp" data-wow-delay="0.1s">
                    <div class="checkout-choice-card">
                        <div class="checkout-choice-card-header">
                            <h5 class="mb-0"><i class="fa fa-map-marker-alt me-2"></i>Địa chỉ giao hàng</h5>
                            <button type="button" class="checkout-change-button" data-bs-toggle="modal" data-bs-target="#addressModal">
                                Thay đổi <i class="fa fa-angle-right ms-1"></i>
                            </button>
                        </div>
                        <div id="selectedAddressSummary" class="checkout-selected-line">
                            <c:choose>
                                <c:when test="${empty addresses}">
                                    Chưa có địa chỉ giao hàng.
                                </c:when>
                                <c:otherwise>
                                    <strong>${checkoutReceiverName}</strong> | ${checkoutReceiverPhone}<br>
                                    <span><i class="fa fa-envelope me-1 text-muted"></i>${checkoutReceiverEmail}</span><br>
                                    <span class="checkout-address-home-line"><i class="fa fa-home me-1 text-muted"></i><span>${checkoutAddressLine}, ${checkoutWardName}, ${checkoutDistrictName}, ${checkoutProvinceName}</span></span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="checkout-choice-card">
                        <div class="checkout-choice-card-header">
                            <h5 class="mb-0"><i class="fa fa-truck me-2"></i>Phương thức vận chuyển</h5>
                            <button type="button" class="checkout-change-button" data-bs-toggle="modal" data-bs-target="#shippingModal">
                                Thay đổi <i class="fa fa-angle-right ms-1"></i>
                            </button>
                        </div>
                        <div id="selectedShippingSummary" class="checkout-selected-line">
                            ${empty addresses ? 'Chọn địa chỉ trước' : 'Đang tính phí giao hàng...'}
                        </div>
                        <small id="shippingOptionsHint" class="d-block text-muted mt-2">${empty addresses ? 'Thêm địa chỉ giao hàng để tính phí.' : 'Đang tải...'}</small>
                    </div>

                    <div class="mt-4">
                        <h5 class="mb-3"><i class="fa fa-credit-card me-2"></i>Phương thức thanh toán</h5>
                        <label class="checkout-payment-card" for="Delivery-1">
                            <input type="radio" class="form-check-input bg-primary border-0" id="Delivery-1" name="paymentMethod" value="COD" ${paymentMethod != 'VNPAY' ? 'checked' : ''}>
                            <span class="checkout-payment-logo checkout-payment-logo-cod"><i class="fa fa-money-bill-wave"></i> COD</span>
                            <span>
                                <strong>Thanh toán khi nhận hàng (COD)</strong>
                                <small class="d-block text-muted">Thanh toán bằng tiền mặt khi shipper giao hàng.</small>
                            </span>
                        </label>
                        <label class="checkout-payment-card" for="Delivery-2">
                            <input type="radio" class="form-check-input bg-primary border-0" id="Delivery-2" name="paymentMethod" value="VNPAY" ${paymentMethod == 'VNPAY' ? 'checked' : ''}>
                            <span class="checkout-payment-logo checkout-payment-logo-vnpay" data-brand-domain="vnpay.vn" data-brand-label="VNPay">
                                <span>VN</span><span>Pay</span>
                            </span>
                            <span>
                                <strong>VNPay</strong>
                                <small class="d-block text-muted">Thanh toán qua ATM/Visa/MasterCard/QR trên cổng VNPay.</small>
                            </span>
                        </label>
                    </div>

                    <div class="form-item mt-4">
                        <h5 class="mb-3"><i class="fa fa-pen me-2"></i>Ghi chú đơn hàng</h5>
                        <textarea name="customerNote" class="form-control" cols="30" rows="6" placeholder="Ghi chú về đơn hàng, ví dụ thời gian hay chỉ dẫn địa điểm giao hàng chi tiết hơn.">${customerNote}</textarea>
                    </div>
                </div>

                <div class="col-lg-5 wow fadeInUp" data-wow-delay="0.3s">
                    <div class="checkout-summary-card">
                        <h3 class="mb-4"><i class="fa fa-shopping-bag me-2"></i>Đơn hàng của bạn</h3>
                        <div class="checkout-summary-row fw-bold">
                            <span>Sản phẩm</span>
                            <span>Thành tiền</span>
                        </div>
                        <c:forEach var="item" items="${cart.items}" varStatus="loop">
                            <div class="checkout-summary-item">
                                <div class="checkout-summary-product">
                                    <span class="checkout-summary-index">${loop.index + 1}.</span>
                                    <img class="checkout-summary-thumb"
                                         src="${pageContext.request.contextPath}/assets/client/img/${empty item.imageUrl ? 'product-1.png' : item.imageUrl}"
                                         alt="${item.productName}"
                                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                    <span>
                                        <span class="checkout-summary-item-title">${item.productName} x${item.quantity}</span>
                                        <small class="d-block text-muted">${item.variantName} · ${item.sku}</small>
                                    </span>
                                </div>
                                <span class="checkout-line-price">
                                    <c:if test="${item.promotionApplied}">
                                        <del><fmt:formatNumber value="${item.originalLineTotal}" type="number" maxFractionDigits="0"/> ₫</del>
                                    </c:if>
                                    <strong><fmt:formatNumber value="${item.lineTotal}" type="number" maxFractionDigits="0"/> ₫</strong>
                                </span>
                            </div>
                        </c:forEach>
                        <div class="checkout-summary-row">
                            <span>Số lượng sản phẩm</span>
                            <strong>${cart.totalQuantity}</strong>
                        </div>
                        <div class="checkout-voucher-box">
                            <div class="checkout-voucher-head">
                                <strong><i class="fa fa-ticket-alt me-2"></i>Voucher</strong>
                                <button type="button" class="checkout-voucher-link" data-bs-toggle="modal" data-bs-target="#voucherModal">
                                    Chọn voucher <i class="fa fa-angle-right ms-1"></i>
                                </button>
                            </div>
                            <div class="checkout-voucher-slots">
                                <div class="checkout-voucher-slot">
                                    <div class="checkout-voucher-slot-title">
                                        <i class="fa fa-truck"></i>
                                        <span>Ưu đãi phí vận chuyển</span>
                                    </div>
                                    <div id="selectedShippingVoucherDisplay" class="checkout-voucher-selected d-none">
                                        <div>
                                            <i class="fa fa-check-circle"></i>
                                            <strong id="selectedShippingVoucherCode"></strong>
                                            <span id="selectedShippingVoucherMeta"></span>
                                        </div>
                                        <button type="button" id="removeShippingVoucherButton" aria-label="Bỏ voucher vận chuyển"><i class="fa fa-times"></i></button>
                                    </div>
                                </div>
                                <div class="checkout-voucher-slot">
                                    <div class="checkout-voucher-slot-title">
                                        <i class="fa fa-tag"></i>
                                        <span>Mã giảm giá</span>
                                    </div>
                                    <div id="selectedProductVoucherDisplay" class="checkout-voucher-selected d-none">
                                        <div>
                                            <i class="fa fa-check-circle"></i>
                                            <strong id="selectedProductVoucherCode"></strong>
                                            <span id="selectedProductVoucherMeta"></span>
                                        </div>
                                        <button type="button" id="removeProductVoucherButton" aria-label="Bỏ mã giảm giá"><i class="fa fa-times"></i></button>
                                    </div>
                                </div>
                            </div>
                            <div id="voucherSuccessText" class="checkout-voucher-success d-none"></div>
                        </div>
                        <div class="checkout-summary-row">
                            <span>Tổng tiền hàng</span>
                            <strong><fmt:formatNumber value="${cart.originalSubtotal}" type="number" maxFractionDigits="0"/> ₫</strong>
                        </div>
                        <div class="checkout-summary-row checkout-direct-discount-row ${cart.promotionSavings > 0 ? '' : 'd-none'}">
                            <span>Giảm giá trực tiếp</span>
                            <strong>-<fmt:formatNumber value="${cart.promotionSavings}" type="number" maxFractionDigits="0"/> ₫</strong>
                        </div>
                        <div class="checkout-summary-row checkout-subtotal-row">
                            <span>Tạm tính</span>
                            <strong><fmt:formatNumber value="${cart.subtotal}" type="number" maxFractionDigits="0"/> ₫</strong>
                        </div>
                        <div class="checkout-summary-row">
                            <span>Phí vận chuyển<br><small id="shippingServiceText" class="checkout-shipping-service-text text-muted">Đang tính phí</small></span>
                            <strong id="shippingFeeText"><fmt:formatNumber value="${shippingFee}" type="number" maxFractionDigits="0"/> ₫</strong>
                        </div>
                        <div class="checkout-summary-row checkout-discount-row d-none" id="checkoutProductDiscountRow">
                            <span>Mã giảm giá</span>
                            <strong id="checkoutProductDiscountText">-0 ₫</strong>
                        </div>
                        <div class="checkout-summary-row checkout-discount-row d-none" id="checkoutShippingDiscountRow">
                            <span>Ưu đãi vận chuyển</span>
                            <strong id="checkoutShippingDiscountText">-0 ₫</strong>
                        </div>
                        <div class="checkout-summary-row total">
                            <span>Tổng cộng</span>
                            <span id="checkoutTotalText"><fmt:formatNumber value="${cart.subtotal + shippingFee}" type="number" maxFractionDigits="0"/> ₫</span>
                        </div>
                        <button type="submit" class="btn btn-primary border-secondary py-3 px-4 text-uppercase w-100 mt-3" ${empty addresses ? 'disabled' : ''}>
                            <i class="fa fa-check-circle me-2"></i>Đặt hàng
                        </button>
                    </div>
                </div>
            </div>
        </form>

        <div class="modal fade" id="addressModal" tabindex="-1" aria-labelledby="addressModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-lg modal-dialog-scrollable">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title" id="addressModalLabel"><i class="fa fa-map-marker-alt me-2"></i>Chọn địa chỉ giao hàng</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <c:choose>
                            <c:when test="${empty addresses}">
                                <div class="client-empty-state">
                                    <i class="fa fa-map-marker-alt"></i>
                                    <h5>Chưa có địa chỉ giao hàng</h5>
                                    <p>Vui lòng thêm địa chỉ trong trang tài khoản trước khi thanh toán để cửa hàng giao đúng nơi.</p>
                                    <a class="btn client-address-add-button" href="${pageContext.request.contextPath}/account/addresses">
                                        <i class="fa fa-plus"></i>Thêm địa chỉ
                                    </a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="address" items="${addresses}" varStatus="loop">
                                    <button type="button"
                                            class="checkout-modal-option checkout-address-option ${address.defaultAddress || (empty defaultAddress && loop.first) ? 'active' : ''}"
                                            data-name="${fn:escapeXml(address.receiverName)}"
                                             data-phone="${fn:escapeXml(address.receiverPhone)}"
                                             data-email="${fn:escapeXml(empty address.receiverEmail ? sessionScope.account.email : address.receiverEmail)}"
                                             data-province="${fn:escapeXml(address.provinceName)}"
                                             data-district="${fn:escapeXml(address.districtName)}"
                                             data-ward="${fn:escapeXml(address.wardName)}"
                                             data-province-code="${fn:escapeXml(address.provinceCode)}"
                                             data-district-code="${fn:escapeXml(address.districtCode)}"
                                             data-ward-code="${fn:escapeXml(address.wardCode)}"
                                             data-line="${fn:escapeXml(address.addressLine)}">
                                        <i class="fa fa-map-marker-alt text-primary mt-1"></i>
                                        <span class="flex-grow-1">
                                            <strong>${address.receiverName} <span class="text-muted fw-normal">| ${address.receiverPhone}</span></strong>
                                            <span class="d-block mt-1"><i class="fa fa-envelope me-1 text-muted"></i>${empty address.receiverEmail ? sessionScope.account.email : address.receiverEmail}</span>
                                            <span class="d-block mt-1"><i class="fa fa-home me-1 text-muted"></i>${address.fullAddress}</span>
                                            <c:if test="${address.defaultAddress}">
                                                <span class="badge bg-primary mt-2">Mặc định</span>
                                            </c:if>
                                        </span>
                                    </button>
                                </c:forEach>
                                <div class="d-flex justify-content-center mt-3">
                                    <a class="btn client-address-add-button" href="${pageContext.request.contextPath}/account/addresses">
                                        <i class="fa fa-plus"></i>Thêm địa chỉ mới
                                    </a>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-primary rounded-pill px-4" data-bs-dismiss="modal">Xác nhận</button>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="shippingModal" tabindex="-1" aria-labelledby="shippingModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-lg modal-dialog-scrollable">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title" id="shippingModalLabel"><i class="fa fa-truck me-2"></i>Chọn phương thức vận chuyển</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <div id="shippingOptions" class="d-grid gap-2"></div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-dark rounded-pill px-4" data-bs-dismiss="modal">Xác nhận</button>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="voucherModal" tabindex="-1" aria-labelledby="voucherModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-lg modal-dialog-scrollable">
                <div class="modal-content checkout-voucher-modal">
                    <div class="modal-header">
                        <h5 class="modal-title" id="voucherModalLabel"><i class="fa fa-ticket-alt me-2"></i>Chọn voucher</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <c:choose>
                            <c:when test="${empty availableVouchers}">
                                <div class="client-empty-state">
                                    <i class="fa fa-ticket-alt"></i>
                                    <h5>Chưa có voucher phù hợp</h5>
                                    <p>Voucher đang hoạt động sẽ xuất hiện tại đây khi đơn hàng đạt điều kiện áp dụng.</p>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <section class="checkout-voucher-section">
                                    <div class="checkout-voucher-section-head">
                                        <span><i class="fa fa-truck"></i> Ưu đãi phí vận chuyển</span>
                                        <small>Chỉ chọn tối đa 1 mã freeship</small>
                                    </div>
                                    <div class="checkout-voucher-list">
                                        <c:set var="hasShippingVoucher" value="false"/>
                                        <c:set var="shippingVoucherCount" value="0"/>
                                        <c:forEach var="voucher" items="${availableVouchers}">
                                            <c:if test="${voucher.DiscountType == 'FREESHIP'}">
                                                <c:set var="hasShippingVoucher" value="true"/>
                                                <c:set var="shippingVoucherCount" value="${shippingVoucherCount + 1}"/>
                                                <article class="checkout-voucher-entry ${shippingVoucherCount > 5 ? 'd-none' : ''}"
                                                         data-voucher-entry="shipping" data-voucher-index="${shippingVoucherCount}">
                                                    <button type="button"
                                                            class="checkout-voucher-option ${shippingVoucherCode == voucher.VoucherCode ? 'active' : ''}"
                                                            data-voucher-type="shipping"
                                                            data-code="${fn:escapeXml(voucher.VoucherCode)}"
                                                            data-name="${fn:escapeXml(voucher.VoucherName)}"
                                                            data-discount-type="${fn:escapeXml(voucher.DiscountType)}"
                                                            data-discount="${voucher.CalculatedDiscount}">
                                                        <span class="checkout-voucher-value checkout-voucher-value-shipping">${voucher.VoucherCode}</span>
                                                        <span class="checkout-voucher-info">
                                                            <strong>${voucher.VoucherName}</strong>
                                                            <small><i class="fa fa-info-circle"></i> Đơn tối thiểu: <fmt:formatNumber value="${voucher.MinOrderAmount}" type="number" maxFractionDigits="0"/>đ</small>
                                                            <small><i class="fa fa-clock"></i> HSD: <fmt:formatDate value="${voucher.EndAt}" pattern="dd/MM/yyyy"/></small>
                                                        </span>
                                                        <i class="fa fa-check-circle checkout-voucher-check"></i>
                                                    </button>
                                                    <button type="button" class="checkout-voucher-conditions-toggle"
                                                            data-voucher-conditions-toggle="voucher-conditions-${voucher.VoucherID}"
                                                            aria-expanded="false">
                                                        <i class="fa fa-chevron-down"></i><span>Xem điều kiện</span>
                                                    </button>
                                                    <div class="checkout-voucher-conditions" id="voucher-conditions-${voucher.VoucherID}" hidden>
                                                        <span><strong>Ưu đãi:</strong> Miễn phí vận chuyển.</span>
                                                        <span><strong>Phạm vi:</strong> ${voucher.ApplyScope == 'ALL' ? 'Toàn bộ đơn hàng' : 'Sản phẩm đủ điều kiện của voucher'}.</span>
                                                        <c:if test="${voucher.IsPrivate}"><span>Dành riêng cho tài khoản được chỉ định.</span></c:if>
                                                        <c:if test="${not empty voucher.Description}"><span>${voucher.Description}</span></c:if>
                                                    </div>
                                                </article>
                                            </c:if>
                                        </c:forEach>
                                        <c:if test="${not hasShippingVoucher}">
                                            <div class="checkout-voucher-empty-small">Chưa có ưu đãi phí vận chuyển phù hợp.</div>
                                        </c:if>
                                        <c:if test="${shippingVoucherCount > 5}">
                                            <button type="button" class="checkout-voucher-more" data-voucher-more="shipping"
                                                    data-visible-count="5" data-total-count="${shippingVoucherCount}">
                                                Xem thêm ${shippingVoucherCount - 5} voucher <i class="fa fa-chevron-down"></i>
                                            </button>
                                        </c:if>
                                    </div>
                                </section>
                                <section class="checkout-voucher-section">
                                    <div class="checkout-voucher-section-head">
                                        <span><i class="fa fa-tags"></i> Mã giảm giá sản phẩm</span>
                                        <small>Chỉ chọn tối đa 1 mã giảm giá</small>
                                    </div>
                                    <div class="checkout-voucher-list">
                                        <c:set var="hasProductVoucher" value="false"/>
                                        <c:set var="productVoucherCount" value="0"/>
                                        <c:forEach var="voucher" items="${availableVouchers}">
                                            <c:if test="${voucher.DiscountType != 'FREESHIP'}">
                                                <c:set var="hasProductVoucher" value="true"/>
                                                <c:set var="productVoucherCount" value="${productVoucherCount + 1}"/>
                                                <article class="checkout-voucher-entry ${productVoucherCount > 5 ? 'd-none' : ''}"
                                                         data-voucher-entry="product" data-voucher-index="${productVoucherCount}">
                                                    <button type="button"
                                                            class="checkout-voucher-option ${productVoucherCode == voucher.VoucherCode ? 'active' : ''}"
                                                            data-voucher-type="product"
                                                            data-code="${fn:escapeXml(voucher.VoucherCode)}"
                                                            data-name="${fn:escapeXml(voucher.VoucherName)}"
                                                            data-discount-type="${fn:escapeXml(voucher.DiscountType)}"
                                                            data-discount="${voucher.CalculatedDiscount}">
                                                        <span class="checkout-voucher-value">${voucher.VoucherCode}</span>
                                                        <span class="checkout-voucher-info">
                                                            <strong>${voucher.VoucherName}</strong>
                                                            <small><i class="fa fa-info-circle"></i> Đơn tối thiểu: <fmt:formatNumber value="${voucher.MinOrderAmount}" type="number" maxFractionDigits="0"/>đ</small>
                                                            <small><i class="fa fa-clock"></i> HSD: <fmt:formatDate value="${voucher.EndAt}" pattern="dd/MM/yyyy"/></small>
                                                        </span>
                                                        <i class="fa fa-check-circle checkout-voucher-check"></i>
                                                    </button>
                                                    <button type="button" class="checkout-voucher-conditions-toggle"
                                                            data-voucher-conditions-toggle="voucher-conditions-${voucher.VoucherID}"
                                                            aria-expanded="false">
                                                        <i class="fa fa-chevron-down"></i><span>Xem điều kiện</span>
                                                    </button>
                                                    <div class="checkout-voucher-conditions" id="voucher-conditions-${voucher.VoucherID}" hidden>
                                                        <span><strong>Ưu đãi:</strong>
                                                            <c:choose>
                                                                <c:when test="${voucher.DiscountType == 'PERCENT'}">
                                                                    Giảm <fmt:formatNumber value="${voucher.DiscountValue}" maxFractionDigits="2"/>%
                                                                    <c:if test="${voucher.MaxDiscountAmount > 0}">, tối đa <fmt:formatNumber value="${voucher.MaxDiscountAmount}" type="number" maxFractionDigits="0"/>đ</c:if>.
                                                                </c:when>
                                                                <c:otherwise>Giảm <fmt:formatNumber value="${voucher.DiscountValue}" type="number" maxFractionDigits="0"/>đ.</c:otherwise>
                                                            </c:choose>
                                                        </span>
                                                        <span><strong>Phạm vi:</strong> ${voucher.ApplyScope == 'ALL' ? 'Toàn bộ đơn hàng' : 'Sản phẩm đủ điều kiện của voucher'}.</span>
                                                        <c:if test="${voucher.IsPrivate}"><span>Dành riêng cho tài khoản được chỉ định.</span></c:if>
                                                        <c:if test="${not empty voucher.Description}"><span>${voucher.Description}</span></c:if>
                                                    </div>
                                                </article>
                                            </c:if>
                                        </c:forEach>
                                        <c:if test="${not hasProductVoucher}">
                                            <div class="checkout-voucher-empty-small">Chưa có mã giảm giá sản phẩm phù hợp.</div>
                                        </c:if>
                                        <c:if test="${productVoucherCount > 5}">
                                            <button type="button" class="checkout-voucher-more" data-voucher-more="product"
                                                    data-visible-count="5" data-total-count="${productVoucherCount}">
                                                Xem thêm ${productVoucherCount - 5} voucher <i class="fa fa-chevron-down"></i>
                                            </button>
                                        </c:if>
                                    </div>
                                </section>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="modal-footer">
                        <button type="button" id="applyVoucherButton" class="btn btn-dark rounded-pill px-4" ${empty availableVouchers ? 'disabled' : ''}>Áp dụng voucher</button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>

<script>
    (function () {
        const form = document.getElementById('checkoutForm');
        if (!form) {
            return;
        }

        const fields = ['provinceName', 'districtName', 'wardName', 'addressLine']
            .map(id => document.getElementById(id));
        const locationCodeFields = ['provinceCode', 'districtCode', 'wardCode']
            .map(id => document.getElementById(id));
        const receiverName = document.getElementById('receiverName');
        const receiverPhone = document.getElementById('receiverPhone');
        const receiverEmail = document.getElementById('receiverEmail');
        const shippingRateID = document.getElementById('shippingRateID');
        const shippingOptions = document.getElementById('shippingOptions');
        const shippingOptionsHint = document.getElementById('shippingOptionsHint');
        const feeText = document.getElementById('shippingFeeText');
        const serviceText = document.getElementById('shippingServiceText');
        const totalText = document.getElementById('checkoutTotalText');
        const productDiscountRow = document.getElementById('checkoutProductDiscountRow');
        const productDiscountText = document.getElementById('checkoutProductDiscountText');
        const shippingDiscountRow = document.getElementById('checkoutShippingDiscountRow');
        const shippingDiscountText = document.getElementById('checkoutShippingDiscountText');
        const productVoucherCodeInput = document.getElementById('productVoucherCode');
        const shippingVoucherCodeInput = document.getElementById('shippingVoucherCode');
        const selectedProductVoucherDisplay = document.getElementById('selectedProductVoucherDisplay');
        const selectedProductVoucherCode = document.getElementById('selectedProductVoucherCode');
        const selectedProductVoucherMeta = document.getElementById('selectedProductVoucherMeta');
        const selectedShippingVoucherDisplay = document.getElementById('selectedShippingVoucherDisplay');
        const selectedShippingVoucherCode = document.getElementById('selectedShippingVoucherCode');
        const selectedShippingVoucherMeta = document.getElementById('selectedShippingVoucherMeta');
        const voucherSuccessText = document.getElementById('voucherSuccessText');
        const removeProductVoucherButton = document.getElementById('removeProductVoucherButton');
        const removeShippingVoucherButton = document.getElementById('removeShippingVoucherButton');
        const applyVoucherButton = document.getElementById('applyVoucherButton');
        const addressSummary = document.getElementById('selectedAddressSummary');
        const shippingSummary = document.getElementById('selectedShippingSummary');
        const subtotal = Number(form.dataset.subtotal || 0);
        const brandfetchClientID = '${brandfetchClientID}';
        const checkoutAssetBase = '${pageContext.request.contextPath}/assets/client/img/';
        let shippingFee = Number('${shippingFee}' || 0);
        let productVoucherDiscount = 0;
        let shippingVoucherDiscount = 0;
        const pendingVouchers = {product: null, shipping: null};
        const selectedVouchers = {product: null, shipping: null};
        let timer;

        const formatMoney = value => new Intl.NumberFormat('vi-VN').format(Math.max(0, Number(value || 0))) + ' ₫';

        function updateTotals() {
            if (productDiscountRow && productDiscountText) {
                productDiscountRow.classList.toggle('d-none', productVoucherDiscount <= 0);
                productDiscountText.textContent = '-' + formatMoney(productVoucherDiscount);
            }
            if (shippingDiscountRow && shippingDiscountText) {
                shippingDiscountRow.classList.toggle('d-none', shippingVoucherDiscount <= 0);
                shippingDiscountText.textContent = '-' + formatMoney(shippingVoucherDiscount);
            }
            totalText.textContent = formatMoney(subtotal + shippingFee - productVoucherDiscount - shippingVoucherDiscount);
        }

        function setShippingFee(value, serviceLabel, rate) {
            shippingFee = Number(value || 0);
            feeText.textContent = formatMoney(value);
            renderShippingServiceText(rate, serviceLabel);
            refreshSelectedVoucherDiscounts();
        }

        function serviceLabelOf(rate) {
            return [rate.carrierName, rate.serviceName, rate.expected].filter(Boolean).join(' - ');
        }

        function brandLogoSrc(domain) {
            if (!brandfetchClientID || !domain) {
                return '';
            }
            return 'https://cdn.brandfetch.io/' + encodeURIComponent(domain) + '?c=' + encodeURIComponent(brandfetchClientID);
        }

        function renderBrandLogo(container, domain, label) {
            const src = brandLogoSrc(domain);
            if (!container || !src) {
                return;
            }
            const fallback = container.innerHTML;
            container.innerHTML = '';
            const img = document.createElement('img');
            img.src = src;
            img.alt = label || domain;
            img.loading = 'lazy';
            img.onerror = function () {
                container.innerHTML = fallback;
            };
            container.appendChild(img);
        }

        function renderCarrierLogo(container, logoInfo) {
            if (!container || !logoInfo) {
                return;
            }
            if (logoInfo.asset) {
                const fallback = container.innerHTML;
                container.innerHTML = '';
                const img = document.createElement('img');
                img.src = checkoutAssetBase + logoInfo.asset;
                img.alt = logoInfo.label || 'Logo vận chuyển';
                img.loading = 'lazy';
                img.onerror = function () {
                    container.innerHTML = fallback;
                };
                container.appendChild(img);
                return;
            }
            renderBrandLogo(container, logoInfo.domain, logoInfo.label);
        }

        function carrierLogoOf(name) {
            const normalized = String(name || '').toLowerCase();
            if (normalized.includes('spx')) {
                return {label: 'SPX', className: 'spx', domain: 'spx.vn'};
            }
            if (normalized.includes('viet') || normalized.includes('post')) {
                return {label: 'VNPost', className: 'vnpost', domain: 'vnpost.vn', asset: 'shipping-vnpost.svg'};
            }
            if (normalized.includes('tiết kiệm') || normalized.includes('tiet kiem') || normalized.includes('ghtk')) {
                return {label: 'GHTK', className: 'ghtk', domain: 'giaohangtietkiem.vn'};
            }
            if (normalized.includes('nhanh') || normalized.includes('ghn')) {
                return {label: 'GHN', className: 'ghn', domain: 'ghn.vn'};
            }
            if (normalized.includes('j&t') || normalized.includes('jt')) {
                return {label: 'J&T', className: 'jt', domain: 'jtexpress.vn'};
            }
            return {label: 'AM', className: 'internal'};
        }

        function createCarrierLogo(rate, compact) {
            const logoInfo = carrierLogoOf(rate?.carrierName);
            const logo = document.createElement('span');
            logo.className = 'checkout-carrier-logo checkout-carrier-logo-' + logoInfo.className
                    + (compact ? ' checkout-carrier-logo-compact' : '');
            logo.textContent = logoInfo.label;
            renderCarrierLogo(logo, logoInfo);
            return logo;
        }

        function appendShippingDescription(container, rate, fallbackLabel) {
            if (!container) {
                return;
            }
            const carrierLabel = rate
                    ? [rate.carrierName, rate.serviceName].filter(Boolean).join(' - ')
                    : String(fallbackLabel || '');
            if (carrierLabel) {
                const carrier = document.createElement('span');
                carrier.textContent = carrierLabel;
                container.appendChild(carrier);
            }
            if (rate?.expected) {
                const eta = document.createElement('span');
                eta.className = 'checkout-shipping-eta';
                const clock = document.createElement('i');
                clock.className = 'fa fa-clock';
                eta.appendChild(clock);
                eta.appendChild(document.createTextNode(rate.expected));
                container.appendChild(eta);
            }
        }

        function renderShippingServiceText(rate, fallbackLabel) {
            if (!serviceText) {
                return;
            }
            serviceText.innerHTML = '';
            if (rate) {
                serviceText.appendChild(createCarrierLogo(rate, true));
            }
            const details = document.createElement('span');
            details.className = 'checkout-shipping-service-details';
            appendShippingDescription(details, rate, fallbackLabel);
            serviceText.appendChild(details);
        }

        function normalizeLocationName(value) {
            return String(value || '')
                .normalize('NFD')
                .replace(/[\u0300-\u036f]/g, '')
                .toLowerCase()
                .replace(/\btp\.?\b/g, '')
                .replace(/thanh pho/g, '')
                .replace(/quan/g, '')
                .replace(/huyen/g, '')
                .replace(/thi xa/g, '')
                .replace(/phuong/g, '')
                .replace(/\bxa\b/g, '')
                .replace(/[^a-z0-9]/g, '');
        }

        function normalizeLocationItems(items) {
            if (!Array.isArray(items)) {
                return [];
            }
            return items.map(function (item) {
                return {
                    id: String(item.id || item.ID || item.code || item.Code || ''),
                    name: String(item.name || item.Name || item.label || item.Label || '')
                };
            }).filter(item => item.id && item.name);
        }

        function findLocationByName(items, name) {
            const needle = normalizeLocationName(name);
            if (!needle) {
                return null;
            }
            return normalizeLocationItems(items).find(function (item) {
                const current = normalizeLocationName(item.name);
                return current === needle || current.includes(needle) || needle.includes(current);
            }) || null;
        }

        async function loadLocationJson(url) {
            const response = await fetch(url, {
                credentials: 'same-origin',
                headers: {'Accept': 'application/json', 'X-Requested-With': 'XMLHttpRequest'}
            });
            if (!response.ok) {
                throw new Error('Không tải được dữ liệu địa chỉ Goship.');
            }
            const json = await response.json();
            return json.data || [];
        }

        async function resolveLocationCodes(provinceName, districtName, wardName) {
            if (locationCodeFields.every(field => field && field.value.trim())) {
                return;
            }
            try {
                const cities = await loadLocationJson('${pageContext.request.contextPath}/goship/cities');
                const city = findLocationByName(cities, provinceName);
                if (city && locationCodeFields[0]) {
                    locationCodeFields[0].value = city.id;
                }
                const cityID = locationCodeFields[0]?.value.trim();
                if (!cityID) {
                    return;
                }
                const districts = await loadLocationJson('${pageContext.request.contextPath}/goship/districts?cityId=' + encodeURIComponent(cityID));
                const district = findLocationByName(districts, districtName);
                if (district && locationCodeFields[1]) {
                    locationCodeFields[1].value = district.id;
                }
                const districtID = locationCodeFields[1]?.value.trim();
                if (!districtID) {
                    return;
                }
                const wards = await loadLocationJson('${pageContext.request.contextPath}/goship/wards?districtId=' + encodeURIComponent(districtID));
                const ward = findLocationByName(wards, wardName);
                if (ward && locationCodeFields[2]) {
                    locationCodeFields[2].value = ward.id;
                }
            } catch (error) {
                // Backend can still resolve by name or fall back to internal rates.
            }
        }

        function voucherFromOption(option) {
            if (!option) {
                return null;
            }
            return {
                type: option.dataset.voucherType || 'product',
                code: option.dataset.code || '',
                name: option.dataset.name || '',
                discountType: option.dataset.discountType || '',
                discount: Number(option.dataset.discount || 0)
            };
        }

        function selectVoucherOption(option) {
            const type = option.dataset.voucherType || 'product';
            if (option.classList.contains('active')) {
                clearVoucher(type);
                return;
            }
            document.querySelectorAll('.checkout-voucher-option[data-voucher-type="' + type + '"]')
                .forEach(item => item.classList.remove('active'));
            option.classList.add('active');
            pendingVouchers[type] = voucherFromOption(option);
        }

        function voucherSlotOf(type) {
            if (type === 'shipping') {
                return {
                    input: shippingVoucherCodeInput,
                    display: selectedShippingVoucherDisplay,
                    code: selectedShippingVoucherCode,
                    meta: selectedShippingVoucherMeta,
                    success: 'Áp dụng ưu đãi phí vận chuyển thành công!'
                };
            }
            return {
                input: productVoucherCodeInput,
                display: selectedProductVoucherDisplay,
                code: selectedProductVoucherCode,
                meta: selectedProductVoucherMeta,
                success: 'Áp dụng mã giảm giá thành công!'
            };
        }

        function renderSelectedVoucher(type, voucher, showMessage) {
            const slot = voucherSlotOf(type);
            if (!slot.input || !slot.display || !voucher || !voucher.code) {
                return;
            }
            selectedVouchers[type] = voucher;
            const discount = effectiveVoucherDiscount(voucher);
            if (type === 'shipping') {
                shippingVoucherDiscount = discount;
            } else {
                productVoucherDiscount = discount;
            }
            slot.input.value = voucher.code;
            slot.code.textContent = voucher.code;
            slot.meta.textContent = voucher.discountType === 'FREESHIP'
                    ? ' - Miễn phí vận chuyển'
                    : ' - Giảm ' + formatMoney(discount);
            slot.display.classList.remove('d-none');
            if (voucherSuccessText) {
                voucherSuccessText.textContent = slot.success;
                voucherSuccessText.classList.toggle('d-none', !showMessage);
            }
            updateTotals();
        }

        function effectiveVoucherDiscount(voucher) {
            if (!voucher) {
                return 0;
            }
            return voucher.discountType === 'FREESHIP'
                    ? Math.max(0, shippingFee)
                    : Math.max(0, Number(voucher.discount || 0));
        }

        function refreshSelectedVoucherDiscounts() {
            const productVoucher = selectedVouchers.product;
            const shippingVoucher = selectedVouchers.shipping;
            if (productVoucher) {
                productVoucherDiscount = effectiveVoucherDiscount(productVoucher);
                if (selectedProductVoucherMeta) {
                    selectedProductVoucherMeta.textContent = ' - Giảm ' + formatMoney(productVoucherDiscount);
                }
            }
            if (shippingVoucher) {
                shippingVoucherDiscount = effectiveVoucherDiscount(shippingVoucher);
                if (selectedShippingVoucherMeta) {
                    selectedShippingVoucherMeta.textContent = ' - Miễn phí vận chuyển';
                }
            }
            updateTotals();
        }

        function clearVoucher(type) {
            const slot = voucherSlotOf(type);
            if (type === 'shipping') {
                shippingVoucherDiscount = 0;
            } else {
                productVoucherDiscount = 0;
            }
            pendingVouchers[type] = null;
            selectedVouchers[type] = null;
            if (slot.input) {
                slot.input.value = '';
            }
            if (slot.display) {
                slot.display.classList.add('d-none');
            }
            if (voucherSuccessText) {
                voucherSuccessText.classList.add('d-none');
            }
            document.querySelectorAll('.checkout-voucher-option[data-voucher-type="' + type + '"]')
                .forEach(item => item.classList.remove('active'));
            updateTotals();
        }

        function renderAddressSummary(button) {
            if (!addressSummary || !button) {
                return;
            }
            const fullAddress = [button.dataset.line, button.dataset.ward, button.dataset.district, button.dataset.province]
                .filter(Boolean)
                .join(', ');
            addressSummary.innerHTML = '';
            const nameLine = document.createElement('div');
            nameLine.innerHTML = '<strong></strong> <span class="text-muted"></span>';
            nameLine.querySelector('strong').textContent = button.dataset.name || 'Người nhận';
            nameLine.querySelector('span').textContent = '| ' + (button.dataset.phone || '');
            const emailLine = document.createElement('div');
            const emailIcon = document.createElement('i');
            emailIcon.className = 'fa fa-envelope me-1 text-muted';
            const emailText = document.createElement('span');
            emailText.textContent = button.dataset.email || receiverEmail?.value || '';
            emailLine.appendChild(emailIcon);
            emailLine.appendChild(emailText);
            const addressLine = document.createElement('div');
            addressLine.className = 'checkout-address-home-line';
            const icon = document.createElement('i');
            icon.className = 'fa fa-home me-1 text-muted';
            const addressText = document.createElement('span');
            addressText.textContent = fullAddress || 'Chưa có địa chỉ chi tiết';
            addressLine.appendChild(icon);
            addressLine.appendChild(addressText);
            addressSummary.appendChild(nameLine);
            if (emailText.textContent) {
                addressSummary.appendChild(emailLine);
            }
            addressSummary.appendChild(addressLine);
        }

        function renderShippingSummary(rate) {
            if (!shippingSummary) {
                return;
            }
            shippingSummary.innerHTML = '';
            const selected = document.createElement('div');
            selected.className = 'checkout-selected-shipping';
            selected.appendChild(createCarrierLogo(rate, true));
            const details = document.createElement('span');
            details.className = 'checkout-selected-shipping-details';
            const title = document.createElement('strong');
            title.textContent = rate.fallback
                    ? 'Giao hàng nội bộ'
                    : [rate.carrierName, rate.serviceName].filter(Boolean).join(' - ');
            details.appendChild(title);
            if (rate.expected) {
                const eta = document.createElement('span');
                eta.className = 'checkout-shipping-eta text-muted';
                const clock = document.createElement('i');
                clock.className = 'fa fa-clock';
                eta.appendChild(clock);
                eta.appendChild(document.createTextNode(rate.expected));
                details.appendChild(eta);
            }
            selected.appendChild(details);
            const fee = document.createElement('div');
            fee.className = 'text-primary fw-bold mt-1';
            fee.textContent = formatMoney(rate.shippingFee);
            shippingSummary.appendChild(selected);
            shippingSummary.appendChild(fee);
        }

        function selectShippingRate(rate) {
            if (shippingRateID) {
                shippingRateID.value = rate.rateID || '';
            }
            setShippingFee(rate.shippingFee, rate.fallback ? 'Dịch vụ giao hàng nội bộ dự phòng' : serviceLabelOf(rate), rate);
            renderShippingSummary(rate);
        }

        function renderShippingOptions(rates) {
            if (!shippingOptions) {
                return;
            }
            shippingOptions.innerHTML = '';
            if (!rates || !rates.length) {
                shippingOptions.innerHTML = '<div class="text-muted">Chưa có dịch vụ giao hàng phù hợp.</div>';
                return;
            }
            rates.forEach(function (rate, index) {
                const option = document.createElement('label');
                option.className = 'checkout-modal-option checkout-shipping-option';
                option.innerHTML =
                    '<input class="form-check-input" type="radio" name="shippingRateChoice">' +
                    '<span class="checkout-carrier-logo"></span>' +
                    '<span class="flex-grow-1">' +
                    '<strong></strong>' +
                    '<span class="small text-muted"></span>' +
                    '</span>' +
                    '<strong class="checkout-shipping-price"></strong>';
                const input = option.querySelector('input');
                const logo = option.querySelector('.checkout-carrier-logo');
                const title = option.querySelector('.flex-grow-1 strong');
                const meta = option.querySelector('.small');
                const price = option.querySelector('.checkout-shipping-price');
                const logoInfo = carrierLogoOf(rate.carrierName);
                input.value = rate.rateID || '';
                input.checked = index === 0;
                logo.textContent = logoInfo.label;
                logo.classList.add('checkout-carrier-logo-' + logoInfo.className);
                renderCarrierLogo(logo, logoInfo);
                title.textContent = [rate.carrierName, rate.serviceName].filter(Boolean).join(' - ');
                if (rate.expected) {
                    const clock = document.createElement('i');
                    clock.className = 'fa fa-clock me-1';
                    meta.appendChild(clock);
                    meta.appendChild(document.createTextNode(rate.expected));
                } else {
                    meta.textContent = rate.fallback ? 'Dịch vụ nội bộ của cửa hàng' : 'Đang cập nhật thời gian giao';
                }
                price.textContent = formatMoney(rate.shippingFee);
                input.addEventListener('change', function () {
                    if (input.checked) {
                        selectShippingRate(rate);
                    }
                });
                option.addEventListener('click', function () {
                    document.querySelectorAll('.checkout-shipping-option').forEach(item => item.classList.remove('active'));
                    option.classList.add('active');
                    input.checked = true;
                    selectShippingRate(rate);
                });
                if (index === 0) {
                    option.classList.add('active');
                }
                shippingOptions.appendChild(option);
            });
            selectShippingRate(rates[0]);
        }

        async function quoteShipping() {
            const [provinceName, districtName, wardName, addressLine] = fields.map(field => field.value.trim());
            if (!provinceName || !districtName || !wardName || addressLine.length < 5) {
                if (shippingRateID) {
                    shippingRateID.value = '';
                }
                setShippingFee(0, 'Chọn địa chỉ trước');
                if (shippingSummary) {
                    shippingSummary.textContent = 'Chọn địa chỉ trước';
                }
                if (shippingOptionsHint) {
                    shippingOptionsHint.textContent = 'Chọn địa chỉ trước';
                }
                if (shippingOptions) {
                    shippingOptions.innerHTML = '<div class="text-muted">Chọn địa chỉ giao hàng để tính phí.</div>';
                }
                return;
            }

            serviceText.textContent = 'Đang tính phí giao hàng từ Goship...';
            if (shippingOptionsHint) {
                shippingOptionsHint.textContent = 'Đang tải...';
            }
            await resolveLocationCodes(provinceName, districtName, wardName);
            const body = new URLSearchParams({
                provinceName,
                districtName,
                wardName,
                provinceCode: locationCodeFields[0]?.value.trim() || '',
                districtCode: locationCodeFields[1]?.value.trim() || '',
                wardCode: locationCodeFields[2]?.value.trim() || '',
                addressLine,
                codAmount: (form.querySelector('input[name="paymentMethod"]:checked')?.value === 'COD' ? subtotal : 0).toFixed(0)
            });

            fetch('${pageContext.request.contextPath}/goship/rates', {
                method: 'POST',
                credentials: 'same-origin',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8', 'Accept': 'application/json'},
                body
            })
                .then(response => response.json().then(data => {
                    if (!response.ok) {
                        throw new Error(data.message || 'Không tính được phí giao hàng.');
                    }
                    return data;
                }))
                .then(data => {
                    if (!data.success) {
                        throw new Error(data.message || 'Không tính được phí giao hàng.');
                    }
                    renderShippingOptions(data.rates || [data]);
                    if (shippingOptionsHint) {
                        shippingOptionsHint.textContent = data.fallback ? 'Dùng dịch vụ dự phòng' : '';
                    }
                })
                .catch(() => {
                    const fallbackRates = [
                        {rateID: 'demo_jt', carrierName: 'J&T Express2', serviceName: 'Nhanh', expected: 'Dự kiến giao 1 ngày', shippingFee: 15700, fallback: true},
                        {rateID: 'demo_spx', carrierName: 'SPX Express', serviceName: 'Nhanh', expected: 'Dự kiến giao 1 ngày', shippingFee: 16750, fallback: true},
                        {rateID: 'demo_ghn', carrierName: 'Giao Hàng Nhanh (v3)', serviceName: 'Nhanh', expected: 'Dự kiến giao 1 ngày', shippingFee: 18325, fallback: true},
                        {rateID: 'demo_vnpost', carrierName: 'Vietnam Post', serviceName: 'Nhanh', expected: 'Dự kiến giao 12 giờ', shippingFee: 23050, fallback: true},
                        {rateID: 'demo_ghtk', carrierName: 'Giao Hàng Tiết Kiệm', serviceName: 'Nhanh', expected: 'Dự kiến giao 1 ngày', shippingFee: 24100, fallback: true}
                    ];
                    renderShippingOptions(fallbackRates);
                    if (shippingOptionsHint) {
                        shippingOptionsHint.textContent = 'Không lấy được Goship';
                    }
                });
        }

        document.querySelectorAll('.checkout-address-option').forEach(button => {
            button.addEventListener('click', () => {
                document.querySelectorAll('.checkout-address-option').forEach(item => item.classList.remove('active'));
                button.classList.add('active');
                if (receiverName) {
                    receiverName.value = button.dataset.name || '';
                }
                if (receiverPhone) {
                    receiverPhone.value = button.dataset.phone || '';
                }
                if (receiverEmail) {
                    receiverEmail.value = button.dataset.email || receiverEmail.value || '';
                }
                fields[0].value = button.dataset.province || '';
                fields[1].value = button.dataset.district || '';
                fields[2].value = button.dataset.ward || '';
                fields[3].value = button.dataset.line || '';
                locationCodeFields[0].value = button.dataset.provinceCode || '';
                locationCodeFields[1].value = button.dataset.districtCode || '';
                locationCodeFields[2].value = button.dataset.wardCode || '';
                renderAddressSummary(button);
                quoteShipping();
            });
        });

        fields.forEach(field => {
            field.addEventListener('input', function () {
                clearTimeout(timer);
                timer = setTimeout(quoteShipping, 600);
            });
            field.addEventListener('change', quoteShipping);
        });

        form.querySelectorAll('input[name="paymentMethod"]').forEach(input => {
            input.addEventListener('change', quoteShipping);
        });

        document.querySelectorAll('.checkout-voucher-option').forEach(option => {
            option.addEventListener('click', function () {
                selectVoucherOption(option);
            });
        });

        document.querySelectorAll('[data-voucher-conditions-toggle]').forEach(function (toggle) {
            toggle.addEventListener('click', function () {
                const details = document.getElementById(toggle.dataset.voucherConditionsToggle || '');
                if (!details) {
                    return;
                }
                const opening = details.hidden;
                details.hidden = !opening;
                toggle.setAttribute('aria-expanded', String(opening));
                toggle.querySelector('span').textContent = opening ? 'Ẩn điều kiện' : 'Xem điều kiện';
            });
        });

        document.querySelectorAll('[data-voucher-more]').forEach(function (button) {
            button.addEventListener('click', function () {
                const type = button.dataset.voucherMore;
                const entries = Array.from(document.querySelectorAll('[data-voucher-entry="' + type + '"]'));
                const total = Number(button.dataset.totalCount || entries.length);
                let visible = Number(button.dataset.visibleCount || 5);
                if (visible >= total) {
                    visible = 5;
                } else {
                    visible = Math.min(total, visible + 5);
                }
                entries.forEach(function (entry) {
                    const index = Number(entry.dataset.voucherIndex || 0);
                    entry.classList.toggle('d-none', index > visible);
                });
                button.dataset.visibleCount = String(visible);
                if (visible >= total) {
                    button.innerHTML = 'Thu gọn <i class="fa fa-chevron-up"></i>';
                } else {
                    button.innerHTML = 'Xem thêm ' + (total - visible) + ' voucher <i class="fa fa-chevron-down"></i>';
                }
            });
        });

        document.querySelectorAll('[data-brand-domain]').forEach(function (logo) {
            renderBrandLogo(logo, logo.dataset.brandDomain, logo.dataset.brandLabel || logo.dataset.brandDomain);
        });

        function applyInitialVoucher(type, input) {
            const initialVoucher = input && input.value
                ? Array.from(document.querySelectorAll('.checkout-voucher-option[data-voucher-type="' + type + '"]'))
                    .find(option => option.dataset.code === input.value)
                : null;
            if (initialVoucher) {
                selectVoucherOption(initialVoucher);
                renderSelectedVoucher(type, pendingVouchers[type], false);
            }
        }
        applyInitialVoucher('product', productVoucherCodeInput);
        applyInitialVoucher('shipping', shippingVoucherCodeInput);

        if (applyVoucherButton) {
            applyVoucherButton.addEventListener('click', function () {
                if (!pendingVouchers.product && !pendingVouchers.shipping) {
                    return;
                }
                if (pendingVouchers.shipping) {
                    renderSelectedVoucher('shipping', pendingVouchers.shipping, true);
                }
                if (pendingVouchers.product) {
                    renderSelectedVoucher('product', pendingVouchers.product, true);
                }
                const modalElement = document.getElementById('voucherModal');
                if (window.bootstrap && modalElement) {
                    const modal = bootstrap.Modal.getInstance(modalElement) || new bootstrap.Modal(modalElement);
                    modal.hide();
                }
            });
        }

        if (removeProductVoucherButton) {
            removeProductVoucherButton.addEventListener('click', function () {
                clearVoucher('product');
            });
        }
        if (removeShippingVoucherButton) {
            removeShippingVoucherButton.addEventListener('click', function () {
                clearVoucher('shipping');
            });
        }

        const firstAddress = document.querySelector('.checkout-address-option.active') || document.querySelector('.checkout-address-option');
        if (firstAddress) {
            firstAddress.click();
        } else {
            quoteShipping();
        }
    })();
</script>
