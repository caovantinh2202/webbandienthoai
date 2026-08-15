<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Nhân viên"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="employees"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid"><h3 class="mb-0">Nhân viên</h3></div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Quản lý nhân viên"/>
                <jsp:param name="description" value="Tạo tài khoản staff, marketer, shipper và khóa/mở khóa khi cần."/>
                <jsp:param name="addUrl" value="/admin/employees/new"/>
                <jsp:param name="addLabel" value="Thêm nhân viên"/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/employees">
                <div class="row g-3 align-items-end">
                    <div class="col-md-4">
                        <label class="form-label">Tìm kiếm</label>
                        <input class="form-control" name="keyword" value="${param.keyword}" placeholder="Tên, email, mã nhân viên">
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Vai trò</label>
                        <select class="form-select" name="roleName">
                            <option value="">Tất cả</option>
                            <c:forEach var="role" items="${roleOptions}">
                                <option value="${role.name}" ${param.roleName == role.name ? 'selected' : ''}>${role.name}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Trạng thái</label>
                        <select class="form-select" name="status">
                            <option value="">Tất cả</option>
                            <option value="active" ${param.status == 'active' ? 'selected' : ''}>Đang hoạt động</option>
                            <option value="locked" ${param.status == 'locked' ? 'selected' : ''}>Bị khóa</option>
                            <option value="inactive" ${param.status == 'inactive' ? 'selected' : ''}>Tạm tắt</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Sắp xếp</label>
                        <select class="form-select" name="sort">
                            <option value="created" ${pageData.sort == 'created' ? 'selected' : ''}>Mới nhất</option>
                            <option value="name" ${pageData.sort == 'name' ? 'selected' : ''}>Tên</option>
                            <option value="role" ${pageData.sort == 'role' ? 'selected' : ''}>Vai trò</option>
                            <option value="code" ${pageData.sort == 'code' ? 'selected' : ''}>Mã nhân viên</option>
                        </select>
                    </div>
                    <div class="col-md-2 d-grid">
                        <button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button>
                    </div>
                </div>
            </form>

            <div class="card content-card">
                <div class="card-header"><h3 class="card-title">Danh sách nhân viên</h3></div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Nhân viên</th>
                                    <th>Vai trò</th>
                                    <th>Hồ sơ</th>
                                    <th>Trạng thái</th>
                                    <th>Lần đăng nhập cuối</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageData.items}">
                                    <tr>
                                        <td>
                                            <div class="fw-semibold">${item.FullName}</div>
                                            <small class="text-secondary">${item.Email}</small>
                                            <div><small class="text-secondary">${empty item.Phone ? 'Chưa có số điện thoại' : item.Phone}</small></div>
                                        </td>
                                        <td><jsp:include page="/jsp/common/role-label.jsp"><jsp:param name="value" value="${item.RoleName}"/></jsp:include></td>
                                        <td>
                                            <div>${empty item.EmployeeCode ? 'Chưa có mã' : item.EmployeeCode}</div>
                                            <small class="text-secondary">${empty item.Department ? '-' : item.Department} / ${empty item.Position ? '-' : item.Position}</small>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${item.IsLocked}"><span class="badge text-bg-danger">Bị khóa</span></c:when>
                                                <c:when test="${item.IsActive}"><span class="badge text-bg-success">Đang hoạt động</span></c:when>
                                                <c:otherwise><span class="badge text-bg-secondary">Tạm tắt</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <small>
                                                <c:choose>
                                                    <c:when test="${empty item.LastLoginAt}">Chưa đăng nhập</c:when>
                                                    <c:otherwise><fmt:formatDate value="${item.LastLoginAt}" pattern="dd/MM/yyyy HH:mm"/></c:otherwise>
                                                </c:choose>
                                            </small>
                                        </td>
                                        <td class="text-end table-actions">
                                            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/employees/edit?id=${item.AccountID}" title="Sửa"><i class="bi bi-pencil"></i></a>
                                            <c:choose>
                                                <c:when test="${item.IsLocked}">
                                                    <form class="d-inline" action="${pageContext.request.contextPath}/admin/accounts/unlock" method="post">
                                                        <input type="hidden" name="id" value="${item.AccountID}">
                                                        <button class="btn btn-sm btn-outline-success" type="submit" title="Mở khóa"><i class="bi bi-unlock"></i></button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <button class="btn btn-sm btn-outline-warning" type="button" title="Khóa"
                                                            data-bs-toggle="modal"
                                                            data-bs-target="#accountLockModal"
                                                            data-lock-account-id="${item.AccountID}"
                                                            data-lock-account-name="${item.FullName}">
                                                        <i class="bi bi-lock"></i>
                                                    </button>
                                                </c:otherwise>
                                            </c:choose>
                                            <form class="d-inline" action="${pageContext.request.contextPath}/admin/accounts/delete" method="post" onsubmit="return confirm('Xóa mềm nhân viên này?')">
                                                <input type="hidden" name="id" value="${item.AccountID}">
                                                <button class="btn btn-sm btn-outline-danger" type="submit" title="Xóa mềm"><i class="bi bi-trash"></i></button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <c:if test="${empty pageData.items}">
                    <div class="card-body text-center text-secondary">Không có nhân viên phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>
<div class="modal fade" id="accountLockModal" tabindex="-1" aria-labelledby="accountLockModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <form action="${pageContext.request.contextPath}/admin/accounts/lock" method="post">
                <div class="modal-header">
                    <h5 class="modal-title" id="accountLockModalLabel">Khóa tài khoản</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="id" data-lock-account-id-field>
                    <p class="mb-3">Bạn đang khóa tài khoản: <strong data-lock-account-name>--</strong></p>
                    <label class="form-label fw-bold" for="lockReason">Lý do khóa *</label>
                    <textarea class="form-control" id="lockReason" name="reason" rows="4" maxlength="255" required
                              data-lock-reason-field placeholder="Nhập lý do khóa tài khoản"></textarea>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Hủy</button>
                    <button type="submit" class="btn btn-warning">
                        <i class="bi bi-lock me-1"></i>Khóa tài khoản
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
