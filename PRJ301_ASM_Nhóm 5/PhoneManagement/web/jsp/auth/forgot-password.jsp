<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Quên mật khẩu"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="login"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Quên mật khẩu</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item">
            <a href="${pageContext.request.contextPath}/home">Trang chủ</a>
        </li>
        <li class="breadcrumb-item active text-white">Quên mật khẩu</li>
    </ol>
</div>

<main class="client-auth-section">
    <div class="container">
        <div class="client-auth-card wow fadeInUp" data-wow-delay="0.1s">
            <div class="client-auth-heading">
                <h2>Lấy lại mật khẩu</h2>
                <p>Nhập email đã đăng ký để nhận mã OTP xác minh.</p>
            </div>

            <c:if test="${not empty errors}">
                <div class="alert alert-danger">
                    <c:forEach var="error" items="${errors}">
                        <div>${error}</div>
                    </c:forEach>
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/forgot-password" method="post" class="client-auth-form">
                <div class="mb-4">
                    <label for="email" class="form-label">Email</label>
                    <div class="client-auth-input">
                        <i class="fa fa-envelope"></i>
                        <input id="email" name="email" type="email" class="form-control" placeholder="Nhập email của bạn" value="${email}" autocomplete="email" required>
                    </div>
                </div>

                <button type="submit" class="btn client-auth-submit w-100">
                    Gửi mã OTP
                </button>
            </form>

            <div class="client-auth-muted-panel">
                <i class="fa fa-info-circle"></i>
                Mã OTP sẽ được gửi qua email và chỉ có hiệu lực trong 3 phút.
            </div>

            <p class="client-auth-switch">
                Nhớ mật khẩu rồi?
                <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
            </p>
        </div>
    </div>
</main>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
