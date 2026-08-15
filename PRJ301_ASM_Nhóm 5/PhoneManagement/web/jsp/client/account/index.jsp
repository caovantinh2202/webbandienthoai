<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Tài khoản"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="account"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Tài khoản của tôi</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
        <li class="breadcrumb-item active text-white">Tài khoản</li>
    </ol>
</div>

<div class="container py-5 client-page-content">
    <c:if test="${not empty accountMessage}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(accountMessage)}" data-client-toast-type="success"></div>
    </c:if>
    <c:if test="${not empty accountError}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(accountError)}" data-client-toast-type="error"></div>
    </c:if>
    <c:if test="${not empty wishlistMessage}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(wishlistMessage)}" data-client-toast-type="success"></div>
    </c:if>
    <c:if test="${not empty wishlistError}">
        <div class="d-none" data-client-toast-message="${fn:escapeXml(wishlistError)}" data-client-toast-type="error"></div>
    </c:if>
    <c:if test="${not empty errors}">
        <c:forEach var="error" items="${errors}">
            <div class="d-none" data-client-toast-message="${fn:escapeXml(error)}" data-client-toast-type="error"></div>
        </c:forEach>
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
                    <a class="${activeAccountTab == 'profile' ? 'active' : ''}" href="${pageContext.request.contextPath}/account/profile">
                        <i class="fa fa-id-card"></i>Thông tin cá nhân
                    </a>
                    <a class="${activeAccountTab == 'addresses' ? 'active' : ''}" href="${pageContext.request.contextPath}/account/addresses">
                        <i class="fa fa-map-marker-alt"></i>Địa chỉ giao hàng
                    </a>
                    <a class="${activeAccountTab == 'password' ? 'active' : ''}" href="${pageContext.request.contextPath}/account/password">
                        <i class="fa fa-lock"></i>Đổi mật khẩu
                    </a>
                    <a href="${pageContext.request.contextPath}/orders">
                        <i class="fa fa-receipt"></i>Đơn hàng của tôi
                    </a>
                    <a class="${activeAccountTab == 'reviews' ? 'active' : ''}" href="${pageContext.request.contextPath}/account/reviews">
                        <i class="fa fa-star"></i>Lịch sử đánh giá
                    </a>
                    <a class="${activeAccountTab == 'wishlist' ? 'active' : ''}" href="${pageContext.request.contextPath}/wishlist">
                        <i class="fa fa-heart"></i>Danh sách yêu thích
                    </a>
                    <a class="client-account-logout" href="${pageContext.request.contextPath}/logout">
                        <i class="fa fa-sign-out-alt"></i>Đăng xuất
                    </a>
                </nav>
            </div>
        </aside>

        <section class="col-lg-9 wow fadeInRight" data-wow-delay="0.1s">
            <c:if test="${activeAccountTab == 'profile'}">
                <div class="client-account-card">
                    <div class="client-account-card-header">
                        <h3>Thông tin cá nhân</h3>
                        <p>Cập nhật thông tin liên hệ để cửa hàng xử lý đơn hàng nhanh hơn.</p>
                    </div>
                    <form action="${pageContext.request.contextPath}/account/profile" method="post" enctype="multipart/form-data" class="row g-3 client-profile-form">
                        <div class="col-12">
                            <div class="client-profile-avatar-editor">
                                <div class="client-profile-avatar-preview">
                                    <c:choose>
                                        <c:when test="${not empty profileAccount.avatarUrl}">
                                            <img src="${pageContext.request.contextPath}/assets/client/img/${profileAccount.avatarUrl}" alt="${profileAccount.fullName}">
                                        </c:when>
                                        <c:otherwise>
                                            <i class="fa fa-user"></i>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <label class="client-profile-avatar-upload">
                                    <input type="file" name="avatar" accept=".jpg,.jpeg,.png,.gif,.webp">
                                    <i class="fa fa-camera"></i>
                                </label>
                                <div>
                                    <h4>${profileAccount.fullName}</h4>
                                    <p>${profileAccount.email}</p>
                                    <small>Ảnh JPG, PNG, GIF hoặc WEBP, tối đa 2MB.</small>
                                </div>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Họ và tên</label>
                            <input class="form-control" name="fullName" value="${profileAccount.fullName}" maxlength="100" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Username</label>
                            <input class="form-control" name="username" value="${profileAccount.username}" maxlength="50" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Số điện thoại</label>
                            <input class="form-control" name="phone" value="${profileAccount.phone}" maxlength="20" placeholder="0912345678">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Email</label>
                            <input class="form-control" value="${profileAccount.email}" disabled>
                            <small class="text-muted">Email dùng để đăng nhập và nhận OTP.</small>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Ngày sinh</label>
                            <input class="form-control" name="dateOfBirth" type="date" value="${profileAccount.dateOfBirth}">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Giới tính</label>
                            <select class="form-select" name="gender">
                                <option value="" ${empty profileAccount.gender ? 'selected' : ''}>Chọn giới tính</option>
                                <option value="Nam" ${profileAccount.gender == 'Nam' ? 'selected' : ''}>Nam</option>
                                <option value="Nữ" ${profileAccount.gender == 'Nữ' ? 'selected' : ''}>Nữ</option>
                                <option value="Khác" ${profileAccount.gender == 'Khác' ? 'selected' : ''}>Khác</option>
                            </select>
                        </div>
                        <div class="col-12">
                            <button class="btn btn-primary rounded-pill px-4" type="submit">
                                <i class="fa fa-save me-2"></i>Lưu thông tin
                            </button>
                        </div>
                    </form>
                </div>
            </c:if>

            <c:if test="${activeAccountTab == 'addresses'}">
                <div class="client-account-card mb-4">
                    <div class="client-account-card-header d-flex flex-column flex-md-row justify-content-between gap-3">
                        <div>
                            <h3>Địa chỉ giao hàng</h3>
                            <p>Lưu nhiều địa chỉ và chọn địa chỉ mặc định để checkout nhanh hơn.</p>
                        </div>
                        <button type="button" class="btn client-address-add-button align-self-md-start" id="addressAddButton"
                                data-bs-toggle="modal" data-bs-target="#addressModal">
                            <i class="fa fa-plus"></i>Thêm địa chỉ
                        </button>
                    </div>
                    <div class="row g-3">
                        <c:forEach var="address" items="${addresses}">
                            <div class="col-md-6">
                                <div class="client-address-card ${address.defaultAddress ? 'active' : ''}">
                                    <div class="d-flex justify-content-between gap-3">
                                        <div>
                                            <h5>${address.receiverName}</h5>
                                            <p class="mb-1">${address.receiverPhone}</p>
                                            <p class="mb-1">${empty address.receiverEmail ? profileAccount.email : address.receiverEmail}</p>
                                            <p class="mb-0 text-muted">${address.fullAddress}</p>
                                        </div>
                                        <c:if test="${address.defaultAddress}">
                                            <span class="badge bg-primary align-self-start">Mặc định</span>
                                        </c:if>
                                    </div>
                                    <div class="d-flex flex-wrap gap-2 mt-3">
                                        <button type="button" class="btn btn-sm btn-outline-primary rounded-pill address-edit"
                                                data-id="${address.addressID}"
                                                data-name="${address.receiverName}"
                                                data-phone="${address.receiverPhone}"
                                                data-email="${empty address.receiverEmail ? profileAccount.email : address.receiverEmail}"
                                                data-province-code="${address.provinceCode}"
                                                data-province="${address.provinceName}"
                                                data-district-code="${address.districtCode}"
                                                data-district="${address.districtName}"
                                                data-ward-code="${address.wardCode}"
                                                data-ward="${address.wardName}"
                                                data-line="${address.addressLine}"
                                                data-default="${address.defaultAddress}"
                                                data-bs-toggle="modal" data-bs-target="#addressModal">
                                            Sửa
                                        </button>
                                        <c:if test="${!address.defaultAddress}">
                                            <form action="${pageContext.request.contextPath}/account/address/default" method="post" class="m-0">
                                                <input type="hidden" name="addressID" value="${address.addressID}">
                                                <button class="btn btn-sm btn-outline-secondary rounded-pill" type="submit">Đặt mặc định</button>
                                            </form>
                                        </c:if>
                                        <form action="${pageContext.request.contextPath}/account/address/delete" method="post" class="m-0">
                                            <input type="hidden" name="addressID" value="${address.addressID}">
                                            <button class="btn btn-sm btn-outline-danger rounded-pill" type="submit">Xóa</button>
                                        </form>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                        <c:if test="${empty addresses}">
                            <div class="col-12">
                                <div class="client-empty-state">
                                    <i class="fa fa-map-marker-alt"></i>
                                    <h5>Chưa có địa chỉ giao hàng</h5>
                                    <p>Thêm địa chỉ đầu tiên để checkout nhanh hơn.</p>
                                </div>
                            </div>
                        </c:if>
                    </div>
                </div>

                <div class="modal fade client-address-modal" id="addressModal" tabindex="-1" aria-labelledby="addressFormTitle" aria-hidden="true">
                    <div class="modal-dialog modal-dialog-centered">
                        <div class="modal-content">
                            <div class="modal-header">
                                <h5 class="modal-title" id="addressFormTitle">Thêm địa chỉ</h5>
                                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                            </div>
                            <form id="addressForm" action="${pageContext.request.contextPath}/account/address/save" method="post">
                                <div class="modal-body">
                                    <input type="hidden" id="addressID" name="addressID" value="${addressForm.addressID}">
                                    <input type="hidden" id="provinceCode" name="provinceCode" value="${addressForm.provinceCode}">
                                    <input type="hidden" id="districtCode" name="districtCode" value="${addressForm.districtCode}">
                                    <input type="hidden" id="wardCode" name="wardCode" value="${addressForm.wardCode}">
                                    <div class="mb-3">
                                        <label class="form-label">Tên người nhận</label>
                                        <input id="receiverName" class="form-control" name="receiverName" value="${addressForm.receiverName}" maxlength="100" required>
                                        <div class="invalid-feedback">Tên người nhận phải có từ 2 đến 100 ký tự.</div>
                                    </div>
                                    <div class="mb-3">
                                        <label class="form-label">Số điện thoại</label>
                                        <input id="receiverPhone" class="form-control" name="receiverPhone" value="${addressForm.receiverPhone}" maxlength="20" required>
                                        <div class="invalid-feedback">Số điện thoại phải bắt đầu bằng 0 và có 10-11 chữ số.</div>
                                    </div>
                                    <div class="mb-3">
                                        <label class="form-label">Email nhận hàng</label>
                                        <input id="receiverEmail" class="form-control" type="email" name="receiverEmail" value="${empty addressForm.receiverEmail ? profileAccount.email : addressForm.receiverEmail}" maxlength="255" required>
                                        <div class="invalid-feedback">Email nhận hàng không hợp lệ.</div>
                                    </div>
                                    <div class="mb-3">
                                        <label class="form-label">Tỉnh/Thành phố</label>
                                        <select id="provinceName" class="form-select" name="provinceName" required>
                                            <option value="">Chọn Tỉnh/Thành phố</option>
                                            <c:forEach var="city" items="${goshipCities}">
                                                <option value="${city.name}" data-id="${city.id}" ${addressForm.provinceCode == city.id || (empty addressForm.provinceCode && addressForm.provinceName == city.name) ? 'selected' : ''}>${city.name}</option>
                                            </c:forEach>
                                        </select>
                                        <div class="invalid-feedback">Vui lòng chọn tỉnh/thành phố.</div>
                                    </div>
                                    <div class="mb-3">
                                        <label class="form-label">Quận/Huyện</label>
                                        <select id="districtName" class="form-select" name="districtName" required disabled>
                                            <option value="">Chọn Quận/Huyện</option>
                                        </select>
                                        <div class="invalid-feedback">Vui lòng chọn quận/huyện.</div>
                                    </div>
                                    <div class="mb-3">
                                        <label class="form-label">Phường/Xã</label>
                                        <select id="wardName" class="form-select" name="wardName" required disabled>
                                            <option value="">Chọn Phường/Xã</option>
                                        </select>
                                        <div class="invalid-feedback">Vui lòng chọn phường/xã.</div>
                                    </div>
                                    <div class="mb-3">
                                        <label class="form-label">Địa chỉ nhà</label>
                                        <input id="addressLine" class="form-control" name="addressLine" value="${addressForm.addressLine}" maxlength="255" placeholder="Số nhà, tên đường..." required>
                                        <div class="invalid-feedback">Địa chỉ nhà phải có từ 5 đến 255 ký tự.</div>
                                    </div>
                                    <div class="form-check form-switch">
                                        <input id="isDefault" class="form-check-input" type="checkbox" name="isDefault" ${addressForm.defaultAddress ? 'checked' : ''}>
                                        <label class="form-check-label" for="isDefault">Đặt làm địa chỉ mặc định</label>
                                    </div>
                                </div>
                                <div class="modal-footer">
                                    <button type="button" class="btn btn-outline-secondary rounded-pill px-4" data-bs-dismiss="modal">Đóng</button>
                                    <button class="btn btn-primary rounded-pill px-4" type="submit">
                                        <i class="fa fa-save me-2"></i>Lưu địa chỉ
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </c:if>

            <c:if test="${activeAccountTab == 'password'}">
                <div class="client-account-card">
                    <div class="client-account-card-header">
                        <h3>Đổi mật khẩu</h3>
                        <p>Nếu tài khoản được tạo bằng Google và chưa có mật khẩu, bạn có thể đặt mật khẩu mới tại đây.</p>
                    </div>
                    <form action="${pageContext.request.contextPath}/account/password" method="post" class="row g-3">
                        <div class="col-12">
                            <label class="form-label">Mật khẩu hiện tại</label>
                            <div class="password-toggle-field">
                                <input class="form-control" name="currentPassword" type="password" autocomplete="current-password">
                                <button type="button" class="password-toggle-button" data-password-toggle aria-label="Hiển thị mật khẩu">
                                    <i class="fa fa-eye"></i>
                                </button>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Mật khẩu mới</label>
                            <div class="password-toggle-field">
                                <input class="form-control" name="newPassword" type="password" autocomplete="new-password" required>
                                <button type="button" class="password-toggle-button" data-password-toggle aria-label="Hiển thị mật khẩu">
                                    <i class="fa fa-eye"></i>
                                </button>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Xác nhận mật khẩu mới</label>
                            <div class="password-toggle-field">
                                <input class="form-control" name="confirmPassword" type="password" autocomplete="new-password" required>
                                <button type="button" class="password-toggle-button" data-password-toggle aria-label="Hiển thị mật khẩu">
                                    <i class="fa fa-eye"></i>
                                </button>
                            </div>
                        </div>
                        <div class="col-12">
                            <button class="btn btn-primary rounded-pill px-4" type="submit">
                                <i class="fa fa-key me-2"></i>Đổi mật khẩu
                            </button>
                        </div>
                    </form>
                </div>
            </c:if>

            <c:if test="${activeAccountTab == 'reviews'}">
                <div class="client-account-card">
                    <div class="client-account-card-header">
                        <h3>Lịch sử đánh giá</h3>
                        <p>Các đánh giá bạn đã gửi sau khi mua hàng.</p>
                    </div>
                    <c:choose>
                        <c:when test="${empty reviews}">
                            <div class="client-empty-state">
                                <i class="fa fa-star"></i>
                                <h5>Chưa có đánh giá</h5>
                                <p>Sau khi đơn hàng hoàn thành, bạn có thể đánh giá sản phẩm trong chi tiết đơn hàng.</p>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="list-group list-group-flush" data-profile-pagination data-page-size="3" data-item-selector=".profile-review-item">
                                <c:forEach var="review" items="${reviews}">
                                    <a href="${pageContext.request.contextPath}/product-detail?id=${review.ProductID}" class="list-group-item list-group-item-action px-0 profile-review-item">
                                        <div class="profile-review-row">
                                            <img class="profile-review-product-image" src="${pageContext.request.contextPath}/assets/client/img/${empty review.ImageUrl ? 'product-1.png' : review.ImageUrl}" alt="${review.ProductName}">
                                            <div class="profile-review-body">
                                                <h5 class="mb-1">${review.ProductName}</h5>
                                                <small class="text-muted">${review.VariantName} · ${review.OrderCode}</small>
                                                <p class="mb-0 mt-2">${review.Comment}</p>
                                                <c:if test="${not empty review.Images}">
                                                    <div class="profile-review-images">
                                                        <c:forEach var="image" items="${review.Images}">
                                                            <img src="${pageContext.request.contextPath}/assets/client/img/${image}" alt="Ảnh đánh giá"
                                                                 onerror="this.remove();">
                                                        </c:forEach>
                                                    </div>
                                                </c:if>
                                            </div>
                                            <div class="text-primary flex-shrink-0">
                                                <c:forEach begin="1" end="5" var="star">
                                                    <i class="${star <= review.Rating ? 'fas' : 'far'} fa-star"></i>
                                                </c:forEach>
                                            </div>
                                        </div>
                                    </a>
                                </c:forEach>
                            </div>
                            <div class="profile-pagination" data-profile-pagination-controls></div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>

            <c:if test="${activeAccountTab == 'wishlist'}">
                <div class="client-account-card">
                    <div class="client-account-card-header">
                        <h3>Danh sách yêu thích</h3>
                        <p>Lưu lại sản phẩm bạn quan tâm để quay lại mua nhanh hơn.</p>
                    </div>
                    <c:choose>
                        <c:when test="${empty wishlistProducts}">
                            <div class="client-empty-state">
                                <i class="fa fa-heart"></i>
                                <h5>Chưa có sản phẩm yêu thích</h5>
                                <p>Bấm biểu tượng trái tim trên sản phẩm để lưu vào danh sách này.</p>
                                <a class="btn btn-primary rounded-pill px-4" href="${pageContext.request.contextPath}/products">Khám phá sản phẩm</a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="client-wishlist-list" data-profile-pagination data-page-size="3" data-item-selector=".client-wishlist-row">
                                <c:forEach var="product" items="${wishlistProducts}" varStatus="loop">
                                    <article class="client-wishlist-row" data-product-id="${product.productID}">
                                        <a class="client-wishlist-thumb" href="${pageContext.request.contextPath}/product-detail?id=${product.productID}">
                                            <img src="${pageContext.request.contextPath}/assets/client/img/${product.imageUrl}" alt="${product.productName}">
                                        </a>
                                        <div class="client-wishlist-info">
                                            <small>${product.categoryName}</small>
                                            <a href="${pageContext.request.contextPath}/product-detail?id=${product.productID}">${product.productName}</a>
                                            <div>
                                                <c:if test="${product.oldPrice > product.price}">
                                                    <del><fmt:formatNumber value="${product.oldPrice}" type="number" maxFractionDigits="0"/> ₫</del>
                                                </c:if>
                                                <strong><fmt:formatNumber value="${product.price}" type="number" maxFractionDigits="0"/> ₫</strong>
                                            </div>
                                        </div>
                                        <form action="${pageContext.request.contextPath}/wishlist/toggle" method="post"
                                              class="m-0 wishlist-toggle-form" data-remove-on-unwishlist="true" data-product-id="${product.productID}">
                                            <input type="hidden" name="productID" value="${product.productID}">
                                            <input type="hidden" name="id" value="${product.productID}">
                                            <input type="hidden" name="returnUrl" value="${pageContext.request.contextPath}/wishlist">
                                            <button class="client-wishlist-remove active" type="submit" data-wishlist-card="true" data-product-id="${product.productID}" title="Bỏ yêu thích">
                                                <i class="fa fa-heart"></i>
                                            </button>
                                        </form>
                                    </article>
                                </c:forEach>
                            </div>
                            <div class="profile-pagination" data-profile-pagination-controls></div>
                            <div class="client-empty-state d-none" data-wishlist-empty>
                                <i class="fa fa-heart"></i>
                                <h5>Chưa có sản phẩm yêu thích</h5>
                                <p>Bấm biểu tượng trái tim trên sản phẩm để lưu vào danh sách này.</p>
                                <a class="btn btn-primary rounded-pill px-4" href="${pageContext.request.contextPath}/products">Khám phá sản phẩm</a>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>
        </section>
    </div>
</div>

<script>
document.addEventListener('DOMContentLoaded', function () {
    const form = document.getElementById('addressForm');
    if (!form) {
        return;
    }
    const contextPath = '${pageContext.request.contextPath}';
    const modalElement = document.getElementById('addressModal');
    const modal = modalElement && window.bootstrap && window.bootstrap.Modal
        ? (typeof window.bootstrap.Modal.getInstance === 'function'
            ? window.bootstrap.Modal.getInstance(modalElement) || new window.bootstrap.Modal(modalElement)
            : new window.bootstrap.Modal(modalElement))
        : null;
    const title = document.getElementById('addressFormTitle');
    const fields = {
        addressID: document.getElementById('addressID'),
        receiverName: document.getElementById('receiverName'),
        receiverPhone: document.getElementById('receiverPhone'),
        receiverEmail: document.getElementById('receiverEmail'),
        provinceCode: document.getElementById('provinceCode'),
        provinceName: document.getElementById('provinceName'),
        districtCode: document.getElementById('districtCode'),
        districtName: document.getElementById('districtName'),
        wardCode: document.getElementById('wardCode'),
        wardName: document.getElementById('wardName'),
        addressLine: document.getElementById('addressLine'),
        isDefault: document.getElementById('isDefault')
    };
    const defaultLabels = {
        provinceName: 'Chọn Tỉnh/Thành phố',
        districtName: 'Chọn Quận/Huyện',
        wardName: 'Chọn Phường/Xã'
    };
    const locationCodeHints = {
        cities: {
            'ha noi': '100000',
            'ho chi minh': '700000',
            'hcm': '700000',
            'tp ho chi minh': '700000',
            'da nang': '500000',
            'ba ria vung tau': '790000'
        },
        districts: {
            'quan 1': '701000',
            'quan 3': '703000',
            'quan tan binh': '721000',
            'quan hai chau': '501000',
            'quan son tra': '502000',
            'huyen chau duc': '790700',
            'huyen dat do': '790800',
            'huyen long dien': '790400',
            'nam tu liem': '103000',
            'cau giay': '105000',
            'ba dinh': '101000'
        },
        wards: {
            'xa bau chinh': '26548',
            'xa binh ba': '26542',
            'xa binh gia': '26545',
            'phuong phu do': '12509',
            'phuong my dinh 1': '12508',
            'phuong dich vong': '12528',
            'phuong mai dich': '12532'
        }
    };
    const accountEmail = '${fn:escapeXml(profileAccount.email)}';
    const validationFields = ['receiverName', 'receiverPhone', 'receiverEmail', 'provinceName', 'districtName', 'wardName', 'addressLine'];

    function fieldValue(name) {
        return (fields[name]?.value || '').trim();
    }

    function isAddressFieldValid(name) {
        const value = fieldValue(name);
        if (name === 'receiverName') {
            return value.length >= 2 && value.length <= 100;
        }
        if (name === 'receiverPhone') {
            return /^0\d{9,10}$/.test(value);
        }
        if (name === 'receiverEmail') {
            return /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/.test(value);
        }
        if (name === 'addressLine') {
            return value.length >= 5 && value.length <= 255;
        }
        return value.length > 0;
    }

    function validateField(name, force) {
        const field = fields[name];
        if (!field) {
            return true;
        }
        const valid = isAddressFieldValid(name);
        const shouldShow = force || field.dataset.touched === 'true' || field.classList.contains('is-invalid');
        field.classList.toggle('is-invalid', shouldShow && !valid);
        return valid;
    }

    function validateAddressForm(force) {
        return validationFields.every(function (name) {
            return validateField(name, force);
        });
    }

    function clearValidation() {
        validationFields.forEach(function (name) {
            const field = fields[name];
            if (!field) {
                return;
            }
            field.classList.remove('is-invalid');
            delete field.dataset.touched;
        });
    }

    function normalizeLocationName(value) {
        return (value || '')
            .normalize('NFD')
            .replace(/[\u0300-\u036f]/g, '')
            .toLowerCase()
            .replace(/\b(tp|tp\.)\b/g, '')
            .replace(/\bthanh pho\b/g, '')
            .replace(/\s+/g, ' ')
            .trim();
    }

    function locationCodeHint(type, name) {
        const map = locationCodeHints[type] || {};
        const key = normalizeLocationName(name);
        return map[key] || '';
    }

    function locationTypeForSelect(select) {
        if (!select) {
            return '';
        }
        if (select.id === 'provinceName') {
            return 'cities';
        }
        if (select.id === 'districtName') {
            return 'districts';
        }
        if (select.id === 'wardName') {
            return 'wards';
        }
        return '';
    }

    function clearSelect(select, label) {
        if (!select) {
            return;
        }
        select.innerHTML = '';
        const option = document.createElement('option');
        option.value = '';
        option.textContent = label;
        option.dataset.id = '';
        select.appendChild(option);
    }

    function setLoading(select, label) {
        clearSelect(select, label);
        if (select) {
            select.options[0].textContent = 'Đang tải...';
            select.disabled = true;
        }
    }

    function normalizeLocationItems(items) {
        if (!Array.isArray(items)) {
            return [];
        }
        return items.map(function (item) {
            const id = item.id || item.ID || item.code || item.Code || '';
            const name = item.name || item.Name || item.label || item.Label || '';
            return {id: String(id), name: String(name)};
        }).filter(function (item) {
            return item.id && item.name;
        });
    }

    function fallbackLocations(type, parentID) {
        if (type === 'cities') {
            return [
                {id: '100000', name: 'Hà Nội'},
                {id: '700000', name: 'Hồ Chí Minh'},
                {id: '500000', name: 'Đà Nẵng'},
                {id: '790000', name: 'Bà Rịa - Vũng Tàu'}
            ];
        }
        if (type === 'districts' && parentID === '700000') {
            return [
                {id: '701000', name: 'Quận 1'},
                {id: '703000', name: 'Quận 3'},
                {id: '721000', name: 'Quận Tân Bình'}
            ];
        }
        if (type === 'districts' && parentID === '500000') {
            return [
                {id: '501000', name: 'Quận Hải Châu'},
                {id: '502000', name: 'Quận Sơn Trà'}
            ];
        }
        if (type === 'districts' && parentID === '790000') {
            return [
                {id: '790700', name: 'Huyện Châu Đức'},
                {id: '790800', name: 'Huyện Đất Đỏ'},
                {id: '790400', name: 'Huyện Long Điền'}
            ];
        }
        if (type === 'districts') {
            return [
                {id: '103000', name: 'Nam Từ Liêm'},
                {id: '105000', name: 'Cầu Giấy'},
                {id: '101000', name: 'Ba Đình'}
            ];
        }
        if (type === 'wards' && parentID === '790700') {
            return [
                {id: '26548', name: 'Xã Bàu Chinh'},
                {id: '26542', name: 'Xã Bình Ba'},
                {id: '26545', name: 'Xã Bình Giã'}
            ];
        }
        return [
            {id: '12509', name: 'Phường Phú Đô'},
            {id: '12508', name: 'Phường Mỹ Đình 1'},
            {id: 'fallback_ward', name: 'Phường/Xã khác'}
        ];
    }

    function fillSelect(select, items, label, selectedName, selectedCode) {
        if (!select) {
            return;
        }
        clearSelect(select, label);
        const locationType = locationTypeForSelect(select);
        const normalizedItems = normalizeLocationItems(items);
        normalizedItems.forEach(function (item) {
            const option = document.createElement('option');
            option.value = item.name;
            option.textContent = item.name;
            option.dataset.id = item.id || locationCodeHint(locationType, item.name);
            if ((selectedCode && option.dataset.id === selectedCode) || (!selectedCode && selectedName && option.value === selectedName)) {
                option.selected = true;
            }
            select.appendChild(option);
        });
        if (selectedName && !select.value) {
            Array.from(select.options).forEach(function (option) {
                if (option.value === selectedName) {
                    option.selected = true;
                }
            });
        }
        select.disabled = false;
    }

    function selectedCode(select) {
        if (!select || !select.selectedOptions.length) {
            return '';
        }
        const option = select.selectedOptions[0];
        return option.dataset.id || option.getAttribute('data-id') || locationCodeHint(locationTypeForSelect(select), option.value || option.textContent || '');
    }

    async function loadJson(url) {
        const controller = new AbortController();
        const timeout = window.setTimeout(() => controller.abort(), 6000);
        const response = await fetch(url, {
            credentials: 'same-origin',
            signal: controller.signal,
            headers: {'Accept': 'application/json', 'X-Requested-With': 'XMLHttpRequest'}
        }).finally(function () {
            window.clearTimeout(timeout);
        });
        if (!response.ok) {
            let message = 'Không tải được dữ liệu địa chỉ.';
            try {
                const errorJson = await response.json();
                message = errorJson.message || message;
            } catch (error) {
                // Keep the default message.
            }
            throw new Error(message);
        }
        const json = await response.json();
        return json.data || [];
    }

    async function loadCities(selectedName, selectedCode) {
        setLoading(fields.provinceName, defaultLabels.provinceName);
        let items;
        try {
            items = await loadJson(contextPath + '/goship/cities');
        } catch (error) {
            items = fallbackLocations('cities');
        }
        if (!normalizeLocationItems(items).length) {
            items = fallbackLocations('cities');
        }
        fillSelect(fields.provinceName, items, defaultLabels.provinceName, selectedName, selectedCode);
        fields.provinceCode.value = selectedCode || selectedCodeFromSelect(fields.provinceName);
    }

    function selectedCodeFromSelect(select) {
        return selectedCode(select);
    }

    async function loadDistricts(cityID, selectedName, selectedCode) {
        cityID = cityID || selectedCodeFromSelect(fields.provinceName) || locationCodeHint('cities', fields.provinceName?.value || '');
        fields.districtName.disabled = true;
        fields.wardName.disabled = true;
        clearSelect(fields.districtName, defaultLabels.districtName);
        clearSelect(fields.wardName, defaultLabels.wardName);
        if (!cityID) {
            return;
        }
        setLoading(fields.districtName, defaultLabels.districtName);
        let items = [];
        try {
            items = await loadJson(contextPath + '/goship/districts?cityId=' + encodeURIComponent(cityID));
        } catch (error) {
            items = fallbackLocations('districts', cityID);
        }
        if (!normalizeLocationItems(items).length) {
            items = fallbackLocations('districts', cityID);
        }
        try {
            fillSelect(fields.districtName, items, defaultLabels.districtName, selectedName, selectedCode);
            fields.districtCode.value = selectedCode || selectedCodeFromSelect(fields.districtName);
        } finally {
            fields.districtName.disabled = false;
        }
    }

    async function loadWards(districtID, selectedName, selectedCode) {
        districtID = districtID || selectedCodeFromSelect(fields.districtName) || locationCodeHint('districts', fields.districtName?.value || '');
        fields.wardName.disabled = true;
        clearSelect(fields.wardName, defaultLabels.wardName);
        if (!districtID) {
            return;
        }
        setLoading(fields.wardName, defaultLabels.wardName);
        let items = [];
        try {
            items = await loadJson(contextPath + '/goship/wards?districtId=' + encodeURIComponent(districtID));
        } catch (error) {
            items = fallbackLocations('wards', districtID);
        }
        if (!normalizeLocationItems(items).length) {
            items = fallbackLocations('wards', districtID);
        }
        try {
            fillSelect(fields.wardName, items, defaultLabels.wardName, selectedName, selectedCode);
            fields.wardCode.value = selectedCode || selectedCodeFromSelect(fields.wardName);
        } finally {
            fields.wardName.disabled = false;
        }
    }

    function resetAddressForm() {
        form.reset();
        clearValidation();
        fields.addressID.value = '';
        fields.provinceCode.value = '';
        fields.districtCode.value = '';
        fields.wardCode.value = '';
        clearSelect(fields.districtName, defaultLabels.districtName);
        clearSelect(fields.wardName, defaultLabels.wardName);
        fields.districtName.disabled = true;
        fields.wardName.disabled = true;
        if (fields.receiverEmail) {
            fields.receiverEmail.value = accountEmail || '';
        }
        title.textContent = 'Thêm địa chỉ';
    }

    document.getElementById('addressAddButton')?.addEventListener('click', async function () {
        resetAddressForm();
        await loadCities('', '');
    });

    modalElement?.addEventListener('show.bs.modal', async function () {
        if (!fields.provinceName || fields.provinceName.options.length > 1) {
            return;
        }
        await loadCities(fields.provinceName.value || '', fields.provinceCode.value || '');
    });

    document.querySelectorAll('.address-edit').forEach(function (button) {
        button.addEventListener('click', async function () {
            resetAddressForm();
            fields.addressID.value = button.dataset.id || '';
            fields.receiverName.value = button.dataset.name || '';
            fields.receiverPhone.value = button.dataset.phone || '';
            fields.receiverEmail.value = button.dataset.email || accountEmail || '';
            fields.addressLine.value = button.dataset.line || '';
            fields.isDefault.checked = button.dataset.default === 'true';
            await loadCities(button.dataset.province || '', button.dataset.provinceCode || '');
            fields.provinceCode.value = selectedCodeFromSelect(fields.provinceName);
            await loadDistricts(fields.provinceCode.value, button.dataset.district || '', button.dataset.districtCode || '');
            fields.districtCode.value = selectedCodeFromSelect(fields.districtName);
            await loadWards(fields.districtCode.value, button.dataset.ward || '', button.dataset.wardCode || '');
            fields.wardCode.value = selectedCodeFromSelect(fields.wardName);
            title.textContent = 'Cập nhật địa chỉ';
            modal?.show();
        });
    });

    async function handleProvinceChange() {
        fields.provinceCode.value = selectedCodeFromSelect(fields.provinceName);
        fields.districtCode.value = '';
        fields.wardCode.value = '';
        try {
            await loadDistricts(fields.provinceCode.value, '', '');
        } catch (error) {
            fillSelect(fields.districtName, fallbackLocations('districts', fields.provinceCode.value), defaultLabels.districtName, '', '');
            fields.districtName.disabled = false;
        }
    }

    fields.provinceName?.addEventListener('change', handleProvinceChange);
    fields.provinceName?.addEventListener('input', handleProvinceChange);

    async function handleDistrictChange() {
        fields.districtCode.value = selectedCodeFromSelect(fields.districtName);
        fields.wardCode.value = '';
        try {
            await loadWards(fields.districtCode.value, '', '');
        } catch (error) {
            fillSelect(fields.wardName, fallbackLocations('wards', fields.districtCode.value), defaultLabels.wardName, '', '');
            fields.wardName.disabled = false;
        }
    }

    fields.districtName?.addEventListener('change', handleDistrictChange);
    fields.districtName?.addEventListener('input', handleDistrictChange);

    fields.wardName?.addEventListener('change', function () {
        fields.wardCode.value = selectedCodeFromSelect(fields.wardName);
    });

    validationFields.forEach(function (name) {
        const field = fields[name];
        if (!field) {
            return;
        }
        ['input', 'change', 'blur'].forEach(function (eventName) {
            field.addEventListener(eventName, function () {
                field.dataset.touched = 'true';
                validateField(name, false);
            });
        });
    });

    form.addEventListener('submit', function (event) {
        validationFields.forEach(function (name) {
            if (fields[name]) {
                fields[name].dataset.touched = 'true';
            }
        });
        if (!validateAddressForm(true)) {
            event.preventDefault();
            event.stopPropagation();
        }
    });

    loadCities('${addressForm.provinceName}', '${addressForm.provinceCode}')
        .then(() => loadDistricts(fields.provinceCode.value || selectedCodeFromSelect(fields.provinceName), '${addressForm.districtName}', '${addressForm.districtCode}'))
        .then(() => loadWards(fields.districtCode.value || selectedCodeFromSelect(fields.districtName), '${addressForm.wardName}', '${addressForm.wardCode}'))
        .then(() => {
            if (${openAddressModal == true}) {
                modal?.show();
            }
        })
        .catch(() => {});
});
</script>

<script>
document.addEventListener('DOMContentLoaded', function () {
    const avatarInput = document.querySelector('.client-profile-avatar-upload input[type="file"]');
    const avatarPreview = document.querySelector('.client-profile-avatar-preview');
    if (avatarInput && avatarPreview) {
        avatarInput.addEventListener('change', function () {
            const file = avatarInput.files && avatarInput.files[0];
            if (!file || !file.type || !file.type.startsWith('image/')) {
                return;
            }
            const reader = new FileReader();
            reader.onload = function (event) {
                avatarPreview.innerHTML = '<img src="' + event.target.result + '" alt="Ảnh đại diện">';
            };
            reader.readAsDataURL(file);
        });
    }

    document.querySelectorAll('[data-profile-pagination]').forEach(function (container) {
        const pageSize = Math.max(1, Number(container.dataset.pageSize || 3));
        const selector = container.dataset.itemSelector || ':scope > *';
        const controls = container.parentElement?.querySelector('[data-profile-pagination-controls]');
        const items = Array.from(container.querySelectorAll(selector));
        if (!controls || items.length <= pageSize) {
            if (controls) {
                controls.remove();
            }
            return;
        }
        let currentPage = 1;
        const totalPages = Math.ceil(items.length / pageSize);

        function render() {
            items.forEach(function (item, index) {
                const visible = index >= (currentPage - 1) * pageSize && index < currentPage * pageSize;
                item.classList.toggle('d-none', !visible);
            });
            controls.innerHTML = '';
            const previous = document.createElement('button');
            previous.type = 'button';
            previous.className = 'profile-page-button';
            previous.textContent = '«';
            previous.disabled = currentPage === 1;
            previous.addEventListener('click', function () {
                currentPage = Math.max(1, currentPage - 1);
                render();
            });
            controls.appendChild(previous);

            for (let page = 1; page <= totalPages; page += 1) {
                const button = document.createElement('button');
                button.type = 'button';
                button.className = 'profile-page-button' + (page === currentPage ? ' active' : '');
                button.textContent = String(page);
                button.addEventListener('click', function () {
                    currentPage = page;
                    render();
                });
                controls.appendChild(button);
            }

            const next = document.createElement('button');
            next.type = 'button';
            next.className = 'profile-page-button';
            next.textContent = '»';
            next.disabled = currentPage === totalPages;
            next.addEventListener('click', function () {
                currentPage = Math.min(totalPages, currentPage + 1);
                render();
            });
            controls.appendChild(next);
        }

        render();
    });
});
</script>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
