<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty employee ? 'Thêm nhân viên' : 'Sửa nhân viên'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="employees"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-person-badge"></i> ${empty employee ? 'Thêm nhân viên' : 'Sửa nhân viên'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/employees">Quay lại</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin tài khoản</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/employees/save" method="post">
                            <div class="card-body">
                                <input type="hidden" name="id" value="${employee.AccountID}">
                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label class="form-label required">Họ tên</label>
                                        <input class="form-control" name="fullName" value="${employee.FullName}" required>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label required">Email đăng nhập</label>
                                        <input class="form-control" type="email" name="email" value="${employee.Email}" required>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label ${empty employee ? 'required' : ''}">Mật khẩu</label>
                                        <input class="form-control" type="password" name="password" ${empty employee ? 'required' : ''} autocomplete="new-password">
                                        <div class="form-text">${empty employee ? 'Nhập mật khẩu ban đầu cho nhân viên.' : 'Để trống nếu không đổi mật khẩu.'}</div>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Số điện thoại</label>
                                        <input class="form-control" name="phone" value="${employee.Phone}">
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label required">Vai trò</label>
                                        <select class="form-select" name="roleID" required>
                                            <c:forEach var="role" items="${roleOptions}">
                                                <option value="${role.id}" ${employee.RoleID == role.id ? 'selected' : ''}>${role.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label required">Mã nhân viên</label>
                                        <input class="form-control" name="employeeCode" value="${employee.EmployeeCode}" placeholder="VD: EMP001" required>
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label">Bộ phận</label>
                                        <input class="form-control" name="department" value="${employee.Department}" placeholder="Bán hàng, Marketing, Giao hàng">
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label">Chức vụ</label>
                                        <input class="form-control" name="position" value="${employee.Position}">
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label">Ngày vào làm</label>
                                        <input class="form-control" type="date" name="hiredAt" value="${employee.HiredAt}">
                                    </div>
                                </div>
                                <div class="form-check form-switch mt-3">
                                    <input class="form-check-input" type="checkbox" name="active" id="employeeActive" ${empty employee || employee.IsActive ? 'checked' : ''}>
                                    <label class="form-check-label" for="employeeActive">Đang hoạt động</label>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu nhân viên</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/employees">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-shield-check"></i> Phân quyền</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Nhân viên bán hàng chỉ xử lý đơn hàng và quản lý khách hàng.</li>
                                <li>Nhân viên marketing chỉ quản lý banner, khuyến mãi, voucher và đánh giá.</li>
                                <li>Nhân viên giao hàng chỉ xem đơn cần giao và cập nhật trạng thái giao hàng.</li>
                                <li>Quản trị viên quản lý cửa hàng, kho hàng và hệ thống, không quản lý khách hàng.</li>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
