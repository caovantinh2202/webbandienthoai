<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Đăng ký"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="login"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Đăng ký</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item">
            <a href="${pageContext.request.contextPath}/home">Trang chủ</a>
        </li>
        <li class="breadcrumb-item active text-white">Đăng ký</li>
    </ol>
</div>

<main class="client-auth-section">
    <div class="container">
        <div class="client-auth-card client-auth-card-wide wow fadeInUp" data-wow-delay="0.1s">
            <div class="client-auth-heading">
                <h2>Đăng ký tài khoản</h2>
                <p>Tạo tài khoản để mua hàng, theo dõi đơn và đánh giá sản phẩm.</p>
            </div>

            <c:if test="${not empty errors}">
                <div class="alert alert-danger">
                    <c:forEach var="error" items="${errors}">
                        <div>${error}</div>
                    </c:forEach>
                </div>
            </c:if>

            <form id="registerForm" action="${pageContext.request.contextPath}/register" method="post" class="client-auth-form" novalidate>
                <div class="row g-4">
                    <div class="col-12 auth-field" data-field="fullName">
                        <label for="fullName" class="form-label">Họ và tên</label>
                        <div class="client-auth-input">
                            <input id="fullName" name="fullName" type="text" class="form-control" placeholder="Nhập họ và tên" value="${fullName}" autocomplete="name" required>
                        </div>
                        <div class="auth-field-message"></div>
                    </div>

                    <div class="col-12 auth-field" data-field="username">
                        <label for="username" class="form-label">Username</label>
                        <div class="client-auth-input">
                            <input id="username" name="username" type="text" class="form-control" placeholder="Ví dụ: phong2811" value="${username}" autocomplete="username" required>
                        </div>
                        <div class="auth-field-message"></div>
                    </div>

                    <div class="col-12 auth-field" data-field="gender">
                        <label class="form-label">Giới tính</label>
                        <div class="client-auth-radio-row">
                            <label>
                                <input type="radio" name="gender" value="Nam" ${gender == 'Nam' ? 'checked' : ''}>
                                <span>Nam</span>
                            </label>
                            <label>
                                <input type="radio" name="gender" value="Nữ" ${gender == 'Nữ' ? 'checked' : ''}>
                                <span>Nữ</span>
                            </label>
                        </div>
                        <div class="auth-field-message"></div>
                    </div>

                    <div class="col-12 auth-field" data-field="birthDate">
                        <label for="dateOfBirth" class="form-label">Ngày sinh</label>
                        <div class="client-auth-input">
                            <input id="dateOfBirth" name="dateOfBirth" type="date" class="form-control" value="${dateOfBirth}" max="" required>
                        </div>
                        <div class="auth-field-message"></div>
                    </div>

                    <div class="col-12 auth-field" data-field="email">
                        <label for="email" class="form-label">Email</label>
                        <div class="client-auth-input">
                            <input id="email" name="email" type="email" class="form-control" placeholder="Nhập email" value="${email}" autocomplete="email" required>
                        </div>
                        <div class="auth-field-message"></div>
                    </div>

                    <div class="col-12 auth-field" data-field="phone">
                        <label for="phone" class="form-label">Số điện thoại</label>
                        <div class="client-auth-input">
                            <input id="phone" name="phone" type="tel" class="form-control" placeholder="Nhập số điện thoại" value="${phone}" autocomplete="tel" required>
                        </div>
                        <div class="auth-field-message"></div>
                    </div>

                    <div class="col-12 auth-field" data-field="password">
                        <label for="password" class="form-label">Mật khẩu</label>
                        <div class="client-auth-input">
                            <input id="password" name="password" type="password" class="form-control" placeholder="Nhập mật khẩu của bạn" autocomplete="new-password" required>
                        </div>
                        <div class="client-auth-password-note"><i class="fa fa-info-circle"></i> Mật khẩu tối thiểu 6 ký tự</div>
                        <div class="auth-field-message"></div>
                    </div>

                    <div class="col-12 auth-field" data-field="confirmPassword">
                        <label for="confirmPassword" class="form-label">Xác nhận mật khẩu</label>
                        <div class="client-auth-input">
                            <input id="confirmPassword" name="confirmPassword" type="password" class="form-control" placeholder="Nhập lại mật khẩu" autocomplete="new-password" required>
                        </div>
                        <div class="auth-field-message"></div>
                    </div>
                </div>

                <button type="submit" class="btn client-auth-submit w-100 mt-4">
                    Đăng ký
                </button>
            </form>

            <div class="client-auth-divider">
                <span>hoặc đăng ký với</span>
            </div>

            <a href="${pageContext.request.contextPath}/auth/google" class="client-auth-google">
                <i class="fab fa-google"></i>
                <span>Đăng ký với Google</span>
            </a>

            <p class="client-auth-switch">
                Đã có tài khoản?
                <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
            </p>
        </div>
    </div>
</main>

<script>
    (function () {
        const form = document.getElementById('registerForm');
        if (!form) {
            return;
        }

        const dateOfBirth = document.getElementById('dateOfBirth');
        dateOfBirth.max = new Date().toISOString().slice(0, 10);

        const fields = {
            fullName: () => {
                const value = document.getElementById('fullName').value.trim();
                if (!value) {
                    return 'Họ và tên không được để trống';
                }
                return /^[\p{L}\s]+$/u.test(value) ? '' : 'Họ và tên không được chứa số hoặc ký tự đặc biệt';
            },
            username: () => {
                const value = document.getElementById('username').value.trim();
                if (!value) {
                    return 'Username không được để trống';
                }
                return /^[A-Za-z0-9]+$/.test(value) ? '' : 'Username không được chứa ký tự đặc biệt';
            },
            gender: () => form.querySelector('input[name="gender"]:checked') ? '' : 'Giới tính không được để trống',
            birthDate: () => {
                const value = dateOfBirth.value.trim();
                if (!value) {
                    return 'Ngày sinh không được để trống';
                }
                if (dateOfBirth.validity.badInput) {
                    return 'Định dạng ngày không hợp lệ';
                }
                const date = new Date(value + 'T00:00:00');
                const valid = /^\d{4}-\d{2}-\d{2}$/.test(value)
                    && !Number.isNaN(date.getTime())
                    && date <= new Date();
                return valid ? '' : 'Định dạng ngày không hợp lệ';
            },
            email: () => {
                const value = document.getElementById('email').value.trim();
                if (!value) {
                    return 'Email không được để trống';
                }
                return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value) ? '' : 'Email không hợp lệ';
            },
            phone: () => {
                const value = document.getElementById('phone').value.trim();
                if (!value) {
                    return 'Số điện thoại không được để trống';
                }
                return /^0\d{9}$/.test(value) ? '' : 'Số điện thoại không hợp lệ';
            },
            password: () => {
                const value = document.getElementById('password').value;
                if (!value) {
                    return 'Mật khẩu không được để trống';
                }
                return value.length >= 6
                    ? ''
                    : 'Mật khẩu phải có ít nhất 6 ký tự';
            },
            confirmPassword: () => {
                const password = document.getElementById('password').value;
                const confirmPassword = document.getElementById('confirmPassword').value;
                if (!confirmPassword) {
                    return 'Xác nhận mật khẩu không được để trống';
                }
                return confirmPassword && password === confirmPassword ? '' : 'Xác nhận mật khẩu không khớp';
            }
        };

        function setFieldState(group, message) {
            const controls = group.querySelectorAll('input, select');
            const messageBox = group.querySelector('.auth-field-message');
            group.classList.toggle('has-error', Boolean(message));
            controls.forEach(control => control.classList.toggle('is-invalid', Boolean(message)));
            if (messageBox) {
                messageBox.innerHTML = message ? '<i class="fa fa-exclamation-circle"></i>' + message : '';
            }
        }

        function validateGroup(group) {
            const fieldName = group.dataset.field;
            const validator = fields[fieldName];
            if (!validator) {
                return true;
            }
            const message = validator();
            setFieldState(group, message);
            return !message;
        }

        form.querySelectorAll('.auth-field').forEach(group => {
            group.querySelectorAll('input, select').forEach(control => {
                control.addEventListener('input', () => validateGroup(group));
                control.addEventListener('change', () => validateGroup(group));
                control.addEventListener('blur', () => validateGroup(group));
            });
        });

        document.getElementById('password').addEventListener('input', function () {
            const confirmGroup = form.querySelector('[data-field="confirmPassword"]');
            if (document.getElementById('confirmPassword').value) {
                validateGroup(confirmGroup);
            }
        });

        form.addEventListener('submit', function (event) {
            let valid = true;
            form.querySelectorAll('.auth-field').forEach(group => {
                valid = validateGroup(group) && valid;
            });
            if (!valid) {
                event.preventDefault();
                form.querySelector('.has-error input, .has-error select')?.focus();
            }
        });
    })();
</script>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
