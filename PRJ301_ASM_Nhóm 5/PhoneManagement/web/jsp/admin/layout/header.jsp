<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="adminHomePath" value="/admin/dashboard"/>
<c:set var="adminAvatarUrl" value="${sessionScope.account.avatarUrl}"/>
<c:set var="adminAvatarInitial" value="${empty sessionScope.account.fullName ? 'Q' : fn:substring(sessionScope.account.fullName, 0, 1)}"/>
<!DOCTYPE html>
<html lang="vi" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${empty param.pageTitle ? 'Quản trị' : param.pageTitle} - Quản lý điện thoại</title>
    <script>
        (function () {
            var theme = localStorage.getItem("adminTheme") || "light";
            document.documentElement.setAttribute("data-bs-theme", theme);
        })();
    </script>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Source+Sans+3:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/vendor/overlayscrollbars/css/overlayscrollbars.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/vendor/bootstrap-icons/font/bootstrap-icons.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/adminlte/css/adminlte.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app/css/admin-custom.css?v=20260711-brand-logo-list-1">
</head>
<body class="layout-fixed sidebar-expand-lg bg-body-tertiary"
      data-context-path="${pageContext.request.contextPath}"
      data-account-id="${sessionScope.account.accountID}"
      data-role-name="${sessionScope.account.roleName}">
<div id="adminPageLoader" class="admin-page-loader" aria-hidden="true">
    <div class="admin-loader-box">
        <div class="spinner-border text-primary" role="status"></div>
        <span>Đang tải...</span>
    </div>
</div>
<div class="app-wrapper">
    <nav class="app-header navbar navbar-expand bg-body">
        <div class="container-fluid">
            <ul class="navbar-nav">
                <li class="nav-item">
                    <a class="nav-link" data-lte-toggle="sidebar" href="#" role="button">
                        <i class="bi bi-list"></i>
                    </a>
                </li>
                <li class="nav-item d-none d-md-block">
                    <a href="${pageContext.request.contextPath}${adminHomePath}" class="nav-link">Bảng điều khiển</a>
                </li>
            </ul>

            <ul class="navbar-nav ms-auto">
                <c:if test="${sessionScope.account.roleName == 'Admin' || sessionScope.account.roleName == 'Staff' || sessionScope.account.roleName == 'Marketer'}">
                    <li class="nav-item dropdown admin-realtime-menu">
                        <a class="nav-link" data-bs-toggle="dropdown" href="#" aria-expanded="false" title="Tin nhắn">
                            <i class="bi bi-chat-text"></i>
                            <span class="navbar-badge badge text-bg-danger d-none" data-admin-chat-badge>0</span>
                        </a>
                        <div class="dropdown-menu dropdown-menu-lg dropdown-menu-end admin-header-dropdown" data-admin-chat-dropdown>
                            <span class="dropdown-item dropdown-header" data-admin-chat-header>Chat nội bộ gần đây</span>
                            <div class="dropdown-divider"></div>
                            <div data-admin-chat-items>
                                <div class="dropdown-item text-secondary">Chưa có tin nhắn mới</div>
                            </div>
                            <div class="dropdown-divider"></div>
                            <a href="${pageContext.request.contextPath}/admin/internal-chat" class="dropdown-item dropdown-footer">Xem chat nội bộ</a>
                        </div>
                    </li>
                </c:if>
                <li class="nav-item dropdown admin-realtime-menu">
                    <a class="nav-link" data-bs-toggle="dropdown" href="#" aria-expanded="false" title="Thông báo">
                        <i class="bi bi-bell-fill"></i>
                        <span class="navbar-badge badge text-bg-warning d-none" data-admin-notification-badge>0</span>
                    </a>
                    <div class="dropdown-menu dropdown-menu-lg dropdown-menu-end admin-header-dropdown" data-admin-notification-dropdown>
                        <span class="dropdown-item dropdown-header" data-admin-notification-header>0 thông báo</span>
                        <div class="dropdown-divider"></div>
                        <div data-admin-notification-items>
                            <div class="dropdown-item text-secondary">Chưa có thông báo mới</div>
                        </div>
                        <div class="dropdown-divider"></div>
                        <div class="admin-header-dropdown-actions">
                            <button type="button" class="dropdown-item dropdown-footer" data-admin-notification-read>Đánh dấu đã xem</button>
                            <a href="${pageContext.request.contextPath}/admin/notifications" class="dropdown-item dropdown-footer">Xem tất cả</a>
                        </div>
                    </div>
                </li>
                <li class="nav-item">
                    <button class="nav-link btn btn-link admin-theme-toggle" type="button" id="adminThemeToggle" title="Đổi giao diện sáng/tối">
                        <i class="bi bi-moon-stars"></i>
                    </button>
                </li>
                <li class="nav-item dropdown admin-user-menu">
                    <a class="nav-link admin-user-toggle" data-bs-toggle="dropdown" href="#" aria-expanded="false">
                        <span class="admin-user-avatar admin-user-avatar-sm">
                            <span>${adminAvatarInitial}</span>
                            <c:if test="${not empty adminAvatarUrl}">
                                <c:choose>
                                    <c:when test="${fn:startsWith(adminAvatarUrl, 'http')}">
                                        <img src="${adminAvatarUrl}" alt="${empty sessionScope.account.fullName ? 'Quản trị viên' : sessionScope.account.fullName}" onerror="this.remove()">
                                    </c:when>
                                    <c:when test="${fn:startsWith(adminAvatarUrl, 'app/')}">
                                        <img src="${pageContext.request.contextPath}/assets/app/img/${fn:substringAfter(adminAvatarUrl, 'app/')}" alt="${empty sessionScope.account.fullName ? 'Quản trị viên' : sessionScope.account.fullName}" onerror="this.remove()">
                                    </c:when>
                                    <c:otherwise>
                                        <img src="${pageContext.request.contextPath}/assets/client/img/${adminAvatarUrl}" alt="${empty sessionScope.account.fullName ? 'Quản trị viên' : sessionScope.account.fullName}" onerror="this.remove()">
                                    </c:otherwise>
                                </c:choose>
                            </c:if>
                        </span>
                        <span class="d-none d-md-inline ms-2">${empty sessionScope.account.fullName ? 'Quản trị viên' : sessionScope.account.fullName}</span>
                        <c:if test="${not empty sessionScope.account.roleName}">
                            <span class="badge text-bg-primary ms-2"><jsp:include page="/jsp/common/role-label.jsp"><jsp:param name="value" value="${sessionScope.account.roleName}"/></jsp:include></span>
                        </c:if>
                    </a>
                    <div class="dropdown-menu dropdown-menu-end admin-user-dropdown">
                        <div class="admin-user-dropdown-head">
                            <span class="admin-user-avatar admin-user-avatar-lg">
                                <span>${adminAvatarInitial}</span>
                                <c:if test="${not empty adminAvatarUrl}">
                                    <c:choose>
                                        <c:when test="${fn:startsWith(adminAvatarUrl, 'http')}">
                                            <img src="${adminAvatarUrl}" alt="${empty sessionScope.account.fullName ? 'Quản trị viên' : sessionScope.account.fullName}" onerror="this.remove()">
                                        </c:when>
                                        <c:when test="${fn:startsWith(adminAvatarUrl, 'app/')}">
                                            <img src="${pageContext.request.contextPath}/assets/app/img/${fn:substringAfter(adminAvatarUrl, 'app/')}" alt="${empty sessionScope.account.fullName ? 'Quản trị viên' : sessionScope.account.fullName}" onerror="this.remove()">
                                        </c:when>
                                        <c:otherwise>
                                            <img src="${pageContext.request.contextPath}/assets/client/img/${adminAvatarUrl}" alt="${empty sessionScope.account.fullName ? 'Quản trị viên' : sessionScope.account.fullName}" onerror="this.remove()">
                                        </c:otherwise>
                                    </c:choose>
                                </c:if>
                            </span>
                            <strong>
                                ${empty sessionScope.account.fullName ? 'Quản trị viên' : sessionScope.account.fullName}
                                <c:if test="${not empty sessionScope.account.roleName}">
                                    - <jsp:include page="/jsp/common/role-label.jsp"><jsp:param name="value" value="${sessionScope.account.roleName}"/></jsp:include>
                                </c:if>
                            </strong>
                            <small>Member since ${empty sessionScope.account.memberSinceLabel ? 'chưa có dữ liệu' : sessionScope.account.memberSinceLabel}</small>
                        </div>
                        <div class="admin-user-dropdown-foot">
                            <a href="${pageContext.request.contextPath}/admin/profile" class="btn btn-outline-secondary btn-sm">Profile</a>
                            <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger btn-sm">Sign out</a>
                        </div>
                    </div>
                </li>
            </ul>
        </div>
    </nav>

    <c:if test="${not empty sessionScope.adminFormValues}">
        <div class="d-none"
             data-admin-form-restore
             data-form-action="${fn:escapeXml(sessionScope.adminFormAction)}">
            <c:forEach var="entry" items="${sessionScope.adminFormValues}">
                <c:forEach var="value" items="${entry.value}">
                    <span data-admin-form-value
                          data-name="${fn:escapeXml(entry.key)}"
                          data-value="${fn:escapeXml(value)}"></span>
                </c:forEach>
            </c:forEach>
            <c:forEach var="error" items="${sessionScope.adminErrors}">
                <span data-admin-form-error data-message="${fn:escapeXml(error)}"></span>
            </c:forEach>
        </div>
    </c:if>

    <c:if test="${not empty sessionScope.adminSuccess or not empty sessionScope.adminError or not empty sessionScope.adminErrors}">
        <div class="admin-flash-container">
            <c:if test="${not empty sessionScope.adminSuccess}">
                <div class="alert alert-success alert-dismissible fade show" role="alert">
                    <i class="bi bi-check-circle me-2"></i>${sessionScope.adminSuccess}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
                </div>
            </c:if>
            <c:if test="${not empty sessionScope.adminError}">
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <i class="bi bi-exclamation-triangle me-2"></i>${sessionScope.adminError}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
                </div>
            </c:if>
            <c:if test="${not empty sessionScope.adminErrors}">
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <div class="fw-semibold mb-1"><i class="bi bi-exclamation-triangle me-2"></i>Vui lòng kiểm tra lại dữ liệu</div>
                    <ul class="mb-0 ps-3">
                        <c:forEach var="error" items="${sessionScope.adminErrors}">
                            <li>${error}</li>
                        </c:forEach>
                    </ul>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
                </div>
            </c:if>
        </div>
        <c:remove var="adminSuccess" scope="session"/>
        <c:remove var="adminError" scope="session"/>
        <c:remove var="adminErrors" scope="session"/>
    </c:if>
    <c:remove var="adminFormValues" scope="session"/>
    <c:remove var="adminFormAction" scope="session"/>
