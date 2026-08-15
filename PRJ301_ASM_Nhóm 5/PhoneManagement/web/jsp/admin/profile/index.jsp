<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Hồ sơ"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="profile"/>
</jsp:include>

<c:set var="profileAvatarUrl" value="${profileAccount.avatarUrl}"/>
<c:set var="profileAvatarInitial" value="${empty profileAccount.fullName ? 'Q' : fn:substring(profileAccount.fullName, 0, 1)}"/>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid">
            <div class="row align-items-center">
                <div class="col-sm-6">
                    <h3 class="mb-0"><i class="bi bi-person-circle me-2"></i>Hồ sơ cá nhân</h3>
                </div>
                <div class="col-sm-6">
                    <ol class="breadcrumb float-sm-end">
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/dashboard">Home</a></li>
                        <li class="breadcrumb-item">User</li>
                        <li class="breadcrumb-item active">Profile</li>
                    </ol>
                </div>
            </div>
        </div>
    </div>

    <div class="app-content">
        <div class="container-fluid">
            <c:if test="${not empty adminProfileMessage}">
                <div class="alert alert-success">${adminProfileMessage}</div>
            </c:if>
            <c:if test="${not empty errors}">
                <div class="alert alert-danger">
                    <c:forEach var="error" items="${errors}">
                        <div>${error}</div>
                    </c:forEach>
                </div>
            </c:if>

            <div class="row g-3">
                <div class="col-xl-4 col-lg-5">
                    <div class="card admin-profile-summary-card">
                        <div class="admin-profile-summary-head">
                            <span class="admin-user-avatar admin-user-avatar-xl">
                                <span>${profileAvatarInitial}</span>
                                <c:if test="${not empty profileAvatarUrl}">
                                    <c:choose>
                                        <c:when test="${fn:startsWith(profileAvatarUrl, 'http')}">
                                            <img src="${profileAvatarUrl}" alt="${profileAccount.fullName}" onerror="this.remove()">
                                        </c:when>
                                        <c:when test="${fn:startsWith(profileAvatarUrl, 'app/')}">
                                            <img src="${pageContext.request.contextPath}/assets/app/img/${fn:substringAfter(profileAvatarUrl, 'app/')}" alt="${profileAccount.fullName}" onerror="this.remove()">
                                        </c:when>
                                        <c:otherwise>
                                            <img src="${pageContext.request.contextPath}/assets/client/img/${profileAvatarUrl}" alt="${profileAccount.fullName}" onerror="this.remove()">
                                        </c:otherwise>
                                    </c:choose>
                                </c:if>
                            </span>
                            <h4>${empty profileAccount.fullName ? 'Quản trị viên' : profileAccount.fullName}</h4>
                            <p>
                                <jsp:include page="/jsp/common/role-label.jsp">
                                    <jsp:param name="value" value="${profileAccount.roleName}"/>
                                </jsp:include>
                            </p>
                            <small>Member since ${empty profileAccount.memberSinceLabel ? 'chưa có dữ liệu' : profileAccount.memberSinceLabel}</small>
                        </div>
                        <div class="admin-profile-summary-body">
                            <div>
                                <span>Email</span>
                                <strong>${profileAccount.email}</strong>
                            </div>
                            <div>
                                <span>Số điện thoại</span>
                                <strong>${empty profileAccount.phone ? 'Chưa cập nhật' : profileAccount.phone}</strong>
                            </div>
                            <div>
                                <span>Trạng thái</span>
                                <strong>${profileAccount.active ? 'Đang hoạt động' : 'Đã tắt'}</strong>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-xl-8 col-lg-7">
                    <div class="card mb-3">
                        <div class="card-header border-top border-primary border-3">
                            <h3 class="card-title"><i class="bi bi-id-card me-2"></i>Thông tin tài khoản</h3>
                        </div>
                        <form action="${pageContext.request.contextPath}/admin/profile" method="post" enctype="multipart/form-data">
                            <div class="card-body">
                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label class="form-label">Họ và tên</label>
                                        <input class="form-control" name="fullName" value="${profileAccount.fullName}" maxlength="100" required>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Số điện thoại</label>
                                        <input class="form-control" name="phone" value="${profileAccount.phone}" maxlength="20">
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Email</label>
                                        <input class="form-control" value="${profileAccount.email}" disabled>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Ngày tham gia</label>
                                        <input class="form-control" value="${profileAccount.memberSinceLabel}" disabled>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Vai trò</label>
                                        <div class="form-control bg-body-tertiary">
                                            <jsp:include page="/jsp/common/role-label.jsp">
                                                <jsp:param name="value" value="${profileAccount.roleName}"/>
                                            </jsp:include>
                                        </div>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Trạng thái</label>
                                        <div class="form-control bg-body-tertiary">
                                            ${profileAccount.active ? 'Đang hoạt động' : 'Đã tắt'}
                                        </div>
                                    </div>
                                    <div class="col-12">
                                        <label class="form-label">Ảnh đại diện</label>
                                        <input class="form-control" type="file" name="avatar" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp" data-admin-image-input>
                                        <div class="form-text">Tối đa 2MB, hỗ trợ JPG, PNG hoặc WEBP.</div>
                                        <div class="admin-image-preview d-none" data-admin-image-preview>
                                            <button class="admin-image-preview-thumb" type="button" data-admin-image-preview-open title="Xem ảnh lớn">
                                                <img src="" alt="Xem trước ảnh đại diện" data-admin-image-preview-img>
                                            </button>
                                            <div>
                                                <strong>Xem trước ảnh đại diện</strong>
                                                <span>Bấm vào ảnh để xem kích thước lớn.</span>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div class="card-footer text-end">
                                <button class="btn btn-primary" type="submit">
                                    <i class="bi bi-save me-1"></i>Lưu hồ sơ
                                </button>
                            </div>
                        </form>
                    </div>

                    <div class="card">
                        <div class="card-header border-top border-warning border-3">
                            <h3 class="card-title"><i class="bi bi-shield-lock me-2"></i>Đổi mật khẩu</h3>
                        </div>
                        <form action="${pageContext.request.contextPath}/admin/profile" method="post">
                            <input type="hidden" name="action" value="password">
                            <div class="card-body">
                                <div class="row g-3">
                                    <div class="col-md-4">
                                        <label class="form-label">Mật khẩu hiện tại</label>
                                        <input class="form-control" type="password" name="currentPassword" autocomplete="current-password">
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label">Mật khẩu mới</label>
                                        <input class="form-control" type="password" name="newPassword" autocomplete="new-password" required>
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label">Xác nhận mật khẩu</label>
                                        <input class="form-control" type="password" name="confirmPassword" autocomplete="new-password" required>
                                    </div>
                                </div>
                            </div>
                            <div class="card-footer text-end">
                                <button class="btn btn-warning" type="submit">
                                    <i class="bi bi-key me-1"></i>Đổi mật khẩu
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
