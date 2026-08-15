<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Xác nhận OTP"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="login"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Xác nhận OTP</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item">
            <a href="${pageContext.request.contextPath}/home">Trang chủ</a>
        </li>
        <li class="breadcrumb-item active text-white">Xác nhận OTP</li>
    </ol>
</div>

<main class="client-auth-section">
    <div class="container">
        <div class="client-auth-card wow fadeInUp" data-wow-delay="0.1s">
            <div class="client-auth-heading">
                <h2>
                    <c:choose>
                        <c:when test="${otpPurpose == 'FORGOT_PASSWORD'}">Đặt lại mật khẩu</c:when>
                        <c:otherwise>Xác thực tài khoản</c:otherwise>
                    </c:choose>
                </h2>
                <p>Kiểm tra email <b>${otpEmail}</b> và nhập mã gồm 6 chữ số. Mã có hiệu lực trong ${otpValidMinutes} phút.</p>
            </div>

            <c:if test="${not empty errors}">
                <div class="alert alert-danger">
                    <c:forEach var="error" items="${errors}">
                        <div>${error}</div>
                    </c:forEach>
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/verify-otp" method="post" class="client-auth-form client-auth-otp-form" autocomplete="off">
                <input type="hidden" name="purpose" value="${otpPurpose}">
                <div class="client-auth-otp" aria-label="Mã OTP">
                    <input class="client-auth-otp-input" type="text" name="otp1" maxlength="1" inputmode="numeric" pattern="[0-9]" autocomplete="one-time-code" required>
                    <input class="client-auth-otp-input" type="text" name="otp2" maxlength="1" inputmode="numeric" pattern="[0-9]" required>
                    <input class="client-auth-otp-input" type="text" name="otp3" maxlength="1" inputmode="numeric" pattern="[0-9]" required>
                    <input class="client-auth-otp-input" type="text" name="otp4" maxlength="1" inputmode="numeric" pattern="[0-9]" required>
                    <input class="client-auth-otp-input" type="text" name="otp5" maxlength="1" inputmode="numeric" pattern="[0-9]" required>
                    <input class="client-auth-otp-input" type="text" name="otp6" maxlength="1" inputmode="numeric" pattern="[0-9]" required>
                </div>

                <c:if test="${otpPurpose == 'FORGOT_PASSWORD'}">
                    <div class="mt-4">
                        <label for="newPassword" class="form-label">Mật khẩu mới</label>
                        <div class="client-auth-input client-auth-input-plain">
                            <input id="newPassword" name="newPassword" type="password" class="form-control" placeholder="Tối thiểu 6 ký tự" autocomplete="new-password" required>
                        </div>
                    </div>
                    <div class="mt-4">
                        <label for="confirmPassword" class="form-label">Xác nhận mật khẩu mới</label>
                        <div class="client-auth-input client-auth-input-plain">
                            <input id="confirmPassword" name="confirmPassword" type="password" class="form-control" placeholder="Nhập lại mật khẩu mới" autocomplete="new-password" required>
                        </div>
                    </div>
                </c:if>

                <div class="client-auth-submit-row">
                    <c:choose>
                        <c:when test="${otpPurpose == 'FORGOT_PASSWORD'}">
                            <a href="${pageContext.request.contextPath}/forgot-password" class="btn client-auth-back-btn">
                                <i class="fa fa-chevron-left"></i>
                                Quay lại
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/register" class="btn client-auth-back-btn">
                                <i class="fa fa-chevron-left"></i>
                                Quay lại
                            </a>
                        </c:otherwise>
                    </c:choose>
                    <button type="submit" class="btn client-auth-submit client-auth-confirm-btn">
                        Xác nhận
                    </button>
                </div>
            </form>

            <div class="client-auth-resend">
                <p>Không nhận được mã?</p>
                <small>Mã OTP có thời hạn ${otpValidMinutes} phút.</small>
                <form action="${pageContext.request.contextPath}/verify-otp" method="post" class="mt-3">
                    <input type="hidden" name="action" value="resend">
                    <button type="submit"
                            class="btn client-auth-resend-btn"
                            data-resend-button
                            data-resend-seconds="${resendCooldownSeconds}"
                            data-ready-text="Gửi lại mã"
                            data-wait-text="Nhận mã sau {seconds}s"
                            <c:if test="${resendCooldownSeconds > 0}">disabled</c:if>>
                        <c:choose>
                            <c:when test="${resendCooldownSeconds > 0}">
                                Nhận mã sau ${resendCooldownSeconds}s
                            </c:when>
                            <c:otherwise>Gửi lại mã</c:otherwise>
                        </c:choose>
                    </button>
                </form>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
