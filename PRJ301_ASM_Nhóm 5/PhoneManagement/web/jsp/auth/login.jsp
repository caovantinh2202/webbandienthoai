<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Đăng nhập"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="login"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Đăng nhập</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item">
            <a href="${pageContext.request.contextPath}/home">Trang chủ</a>
        </li>
        <li class="breadcrumb-item active text-white">Đăng nhập</li>
    </ol>
</div>

<main class="client-auth-section">
    <div class="container">
        <div class="client-auth-card wow fadeInUp" data-wow-delay="0.1s">
            <div class="client-auth-heading">
                <h2>Đăng nhập</h2>
                <p>Chào mừng bạn quay trở lại Aura Mobile.</p>
            </div>

            <div class="alert alert-danger ${empty errorMessage ? 'd-none' : ''}" role="alert">
                ${errorMessage}
            </div>
            <div class="alert alert-success ${empty successMessage ? 'd-none' : ''}" role="alert">
                ${successMessage}
            </div>

            <form id="loginForm" action="${pageContext.request.contextPath}/login" method="post" class="client-auth-form" novalidate>
                <input type="hidden" name="rememberMe" value="on">

                <div class="mb-3 auth-field ${empty emailError ? '' : 'has-error'}" data-field="email">
                    <label for="email" class="form-label">Email</label>
                    <div class="client-auth-input">
                        <input id="email" name="email" type="email" class="form-control ${empty emailError ? '' : 'is-invalid'}" placeholder="Nhập email" value="${email}" autocomplete="username" required>
                    </div>
                    <div class="auth-field-message">
                        <c:if test="${not empty emailError}">
                            <i class="fa fa-exclamation-circle"></i>${emailError}
                        </c:if>
                    </div>
                </div>

                <div class="mb-3 auth-field ${empty passwordError ? '' : 'has-error'}" data-field="password">
                    <label for="password" class="form-label">Mật khẩu</label>
                    <div class="client-auth-input password-toggle-field">
                        <input id="password" name="password" type="password" class="form-control ${empty passwordError ? '' : 'is-invalid'}" placeholder="Nhập mật khẩu của bạn" autocomplete="current-password" required>
                        <button type="button" class="password-toggle-button" data-password-toggle aria-label="Hiển thị mật khẩu">
                            <i class="fa fa-eye"></i>
                        </button>
                    </div>
                    <div class="auth-field-message">
                        <c:if test="${not empty passwordError}">
                            <i class="fa fa-exclamation-circle"></i>${passwordError}
                        </c:if>
                    </div>
                </div>

                <div class="client-auth-actions">
                    <a href="${pageContext.request.contextPath}/forgot-password" class="client-auth-link">Quên mật khẩu?</a>
                </div>

                <button type="submit" class="btn client-auth-submit w-100">
                    Đăng nhập
                </button>
            </form>

            <div class="client-auth-divider">
                <span>hoặc đăng nhập với</span>
            </div>

            <a href="${pageContext.request.contextPath}/auth/google" class="client-auth-google">
                <i class="fab fa-google"></i>
                <span>Đăng nhập với Google</span>
            </a>

            <p class="client-auth-switch">
                Chưa có tài khoản?
                <a href="${pageContext.request.contextPath}/register">Đăng ký ngay</a>
            </p>

            <details class="client-auth-demo">
                <summary>Tài khoản dùng thử</summary>
                <div><b>Khách hàng:</b> customer@gmail.com / 123456</div>
                <div><b>Nhân viên bán hàng:</b> staff@gmail.com / 123456</div>
                <div><b>Nhân viên giao hàng:</b> shipper@gmail.com / 123456</div>
                <div><b>Quản trị viên:</b> admin@gmail.com / 123456</div>
            </details>
        </div>
    </div>
</main>

<script>
    (function () {
        const form = document.getElementById('loginForm');
        if (!form) {
            return;
        }

        const fields = {
            email: () => {
                const value = document.getElementById('email').value.trim();
                if (!value) {
                    return 'Email không được để trống';
                }
                return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value) ? '' : 'Email không hợp lệ';
            },
            password: () => {
                const value = document.getElementById('password').value;
                if (!value) {
                    return 'Mật khẩu không được để trống';
                }
                return value.length >= 6 ? '' : 'Mật khẩu phải có ít nhất 6 ký tự';
            }
        };

        function setFieldState(group, message) {
            const controls = group.querySelectorAll('input');
            const messageBox = group.querySelector('.auth-field-message');
            group.classList.toggle('has-error', Boolean(message));
            controls.forEach(control => control.classList.toggle('is-invalid', Boolean(message)));
            if (messageBox) {
                messageBox.innerHTML = message ? '<i class="fa fa-exclamation-circle"></i>' + message : '';
            }
        }

        function validateGroup(group) {
            const validator = fields[group.dataset.field];
            if (!validator) {
                return true;
            }
            const message = validator();
            setFieldState(group, message);
            return !message;
        }

        form.querySelectorAll('.auth-field').forEach(group => {
            group.querySelectorAll('input').forEach(control => {
                control.addEventListener('input', () => validateGroup(group));
                control.addEventListener('blur', () => validateGroup(group));
            });
        });

        form.addEventListener('submit', function (event) {
            let valid = true;
            form.querySelectorAll('.auth-field').forEach(group => {
                valid = validateGroup(group) && valid;
            });
            if (!valid) {
                event.preventDefault();
                form.querySelector('.has-error input')?.focus();
            }
        });
    })();
</script>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
