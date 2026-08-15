<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Thông báo"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"/>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid">
            <ol class="breadcrumb admin-breadcrumb">
                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/dashboard">Bảng điều khiển</a></li>
                <li class="breadcrumb-item active">Thông báo</li>
            </ol>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Thông báo"/>
                <jsp:param name="description" value="Theo dõi đơn hàng mới, yêu cầu hỗ trợ khách hàng và các việc cần xử lý."/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/notifications">
                <div class="row g-3 align-items-end">
                    <div class="col-md-4">
                        <label class="form-label">Loại thông báo</label>
                        <select class="form-select" name="type">
                            <option value="" ${empty selectedType ? 'selected' : ''}>Tất cả loại</option>
                            <option value="ORDER_NEW" ${selectedType == 'ORDER_NEW' ? 'selected' : ''}>Đơn hàng mới</option>
                            <option value="ORDER_READY_PICKUP" ${selectedType == 'ORDER_READY_PICKUP' ? 'selected' : ''}>Đơn chờ lấy hàng</option>
                            <option value="REVIEW_NEW" ${selectedType == 'REVIEW_NEW' ? 'selected' : ''}>Đánh giá mới</option>
                            <option value="SUPPORT_WAITING" ${selectedType == 'SUPPORT_WAITING' ? 'selected' : ''}>Khách chờ hỗ trợ</option>
                            <option value="SUPPORT_ASSIGNED" ${selectedType == 'SUPPORT_ASSIGNED' ? 'selected' : ''}>Hỗ trợ được giao</option>
                            <option value="SUPPORT_MESSAGE" ${selectedType == 'SUPPORT_MESSAGE' ? 'selected' : ''}>Tin nhắn hỗ trợ</option>
                        </select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Trạng thái</label>
                        <select class="form-select" name="status">
                            <option value="" ${empty selectedStatus ? 'selected' : ''}>Tất cả trạng thái</option>
                            <option value="unread" ${selectedStatus == 'unread' ? 'selected' : ''}>Chưa xem</option>
                            <option value="read" ${selectedStatus == 'read' ? 'selected' : ''}>Đã xem</option>
                        </select>
                    </div>
                    <div class="col-md-4 d-grid">
                        <button class="btn btn-primary" type="submit"><i class="bi bi-funnel"></i> Lọc thông báo</button>
                    </div>
                </div>
            </form>

            <div class="card content-card admin-notification-page-card">
                <div class="card-header"><h3 class="card-title">Danh sách thông báo</h3></div>
                <div class="card-body p-0">
                    <div class="admin-notification-list">
                        <c:forEach var="item" items="${pageData.items}">
                            <a class="admin-notification-row ${item.IsRead ? '' : 'is-unread'}"
                               href="${pageContext.request.contextPath}/admin/realtime/notifications/open?id=${item.NotificationID}">
                                <span class="admin-notification-icon">
                                    <c:choose>
                                        <c:when test="${item.NotificationType == 'ORDER_NEW'}"><i class="bi bi-receipt"></i></c:when>
                                        <c:when test="${item.NotificationType == 'ORDER_READY_PICKUP'}"><i class="bi bi-truck"></i></c:when>
                                        <c:when test="${item.NotificationType == 'REVIEW_NEW'}"><i class="bi bi-star"></i></c:when>
                                        <c:when test="${item.NotificationType == 'SUPPORT_WAITING' || item.NotificationType == 'SUPPORT_ASSIGNED' || item.NotificationType == 'SUPPORT_MESSAGE'}"><i class="bi bi-headset"></i></c:when>
                                        <c:otherwise><i class="bi bi-bell"></i></c:otherwise>
                                    </c:choose>
                                </span>
                                <span class="admin-notification-content">
                                    <strong>${item.Title}</strong>
                                    <small>${item.Message}</small>
                                    <em>
                                        <fmt:formatDate value="${item.CreatedAt}" pattern="dd/MM/yyyy HH:mm"/>
                                        <c:if test="${not empty item.ReferenceType}">
                                            · ${item.ReferenceType}<c:if test="${not empty item.ReferenceID}"> #${item.ReferenceID}</c:if>
                                        </c:if>
                                    </em>
                                </span>
                                <span class="admin-notification-state">
                                    <c:choose>
                                        <c:when test="${item.IsRead}">Đã xem</c:when>
                                        <c:otherwise>Chưa xem</c:otherwise>
                                    </c:choose>
                                </span>
                            </a>
                        </c:forEach>
                    </div>
                </div>
                <c:if test="${empty pageData.items}">
                    <div class="card-body text-center text-secondary">Chưa có thông báo phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
