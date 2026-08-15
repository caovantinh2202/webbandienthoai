<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Nhật ký hệ thống"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="activity-logs"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid"><h3 class="mb-0">Nhật ký hệ thống</h3></div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Audit log"/>
                <jsp:param name="description" value="Theo dõi các hành động quan trọng như tạo nhân viên, khóa tài khoản, cập nhật marketing."/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/activity-logs">
                <div class="row g-3 align-items-end">
                    <div class="col-md-6">
                        <label class="form-label">Tìm kiếm</label>
                        <input class="form-control" name="keyword" value="${param.keyword}" placeholder="Người thao tác, hành động, bảng dữ liệu, mô tả">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Sắp xếp</label>
                        <select class="form-select" name="sort">
                            <option value="date" ${pageData.sort == 'date' ? 'selected' : ''}>Thời gian</option>
                            <option value="action" ${pageData.sort == 'action' ? 'selected' : ''}>Hành động</option>
                            <option value="user" ${pageData.sort == 'user' ? 'selected' : ''}>Người thao tác</option>
                        </select>
                    </div>
                    <div class="col-md-3 d-grid">
                        <button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button>
                    </div>
                </div>
            </form>

            <div class="card content-card">
                <div class="card-header"><h3 class="card-title">Danh sách log</h3></div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Thời gian</th>
                                    <th>Người thao tác</th>
                                    <th>Hành động</th>
                                    <th>Đối tượng</th>
                                    <th>Mô tả</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageData.items}">
                                    <tr>
                                        <td><small><fmt:formatDate value="${item.CreatedAt}" pattern="dd/MM/yyyy HH:mm"/></small></td>
                                        <td>${empty item.FullName ? 'Hệ thống' : item.FullName}</td>
                                        <td><span class="badge text-bg-primary">${item.ActionName}</span></td>
                                        <td>${item.TargetTable}<c:if test="${not empty item.TargetID}"> #${item.TargetID}</c:if></td>
                                        <td>${item.Description}</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <c:if test="${empty pageData.items}">
                    <div class="card-body text-center text-secondary">Chưa có log phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
