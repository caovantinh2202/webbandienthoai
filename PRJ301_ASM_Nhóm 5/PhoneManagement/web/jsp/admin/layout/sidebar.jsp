<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="role" value="${sessionScope.account.roleName}"/>
<c:set var="adminHomePath" value="/admin/dashboard"/>
<aside class="app-sidebar bg-body-secondary shadow" data-bs-theme="dark">
    <div class="sidebar-brand">
        <a href="${pageContext.request.contextPath}${adminHomePath}" class="brand-link">
            <img src="${pageContext.request.contextPath}/assets/adminlte/img/AdminLTELogo.png" alt="Logo" class="brand-image opacity-75 shadow">
            <span class="brand-text fw-light app-brand-text">Quản lý Aura Mobile</span>
        </a>
    </div>

    <div class="sidebar-wrapper">
        <nav class="mt-2">
            <ul class="nav sidebar-menu flex-column" data-lte-toggle="treeview" role="navigation" aria-label="Main navigation" data-accordion="false">
                <li class="nav-item">
                    <a href="${pageContext.request.contextPath}/admin/dashboard" class="nav-link ${param.activeMenu == 'dashboard' ? 'active' : ''}">
                        <i class="nav-icon bi bi-speedometer"></i>
                        <p>Bảng điều khiển</p>
                    </a>
                </li>

                <c:if test="${role == 'Admin' || role == 'Staff' || role == 'Marketer'}">
                    <li class="nav-header">TRAO ĐỔI</li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/internal-chat" class="nav-link ${param.activeMenu == 'internal-chat' ? 'active' : ''}">
                            <i class="nav-icon bi bi-chat-dots"></i>
                            <p>Chat nội bộ</p>
                        </a>
                    </li>
                </c:if>
                <c:if test="${role == 'Staff'}">
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/support-chat" class="nav-link ${param.activeMenu == 'support-chat' ? 'active' : ''}">
                            <i class="nav-icon bi bi-headset"></i>
                            <p>Hỗ trợ khách hàng</p>
                        </a>
                    </li>
                </c:if>

                <c:if test="${role == 'Admin' || role == 'Staff' || role == 'Shipper'}">
                    <li class="nav-header">XỬ LÝ ĐƠN HÀNG</li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/orders" class="nav-link ${param.activeMenu == 'orders' ? 'active' : ''}">
                            <i class="nav-icon bi bi-receipt"></i>
                            <p>Đơn hàng</p>
                        </a>
                    </li>
                </c:if>

                <c:if test="${role == 'Admin'}">
                    <li class="nav-header">CỬA HÀNG</li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/products" class="nav-link ${param.activeMenu == 'products' ? 'active' : ''}">
                            <i class="nav-icon bi bi-phone"></i>
                            <p>Sản phẩm</p>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/categories" class="nav-link ${param.activeMenu == 'categories' ? 'active' : ''}">
                            <i class="nav-icon bi bi-tags"></i>
                            <p>Danh mục</p>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/brands" class="nav-link ${param.activeMenu == 'brands' ? 'active' : ''}">
                            <i class="nav-icon bi bi-award"></i>
                            <p>Thương hiệu</p>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/product-config" class="nav-link ${param.activeMenu == 'product-config' ? 'active' : ''}">
                            <i class="nav-icon bi bi-sliders"></i>
                            <p>Cấu hình sản phẩm</p>
                        </a>
                    </li>
                </c:if>

                <c:if test="${role == 'Admin'}">
                    <li class="nav-header">KHO HÀNG</li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/imports" class="nav-link ${param.activeMenu == 'imports' ? 'active' : ''}">
                            <i class="nav-icon bi bi-box-arrow-in-down"></i>
                            <p>Nhập kho</p>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/inventory-transactions" class="nav-link ${param.activeMenu == 'inventory-transactions' ? 'active' : ''}">
                            <i class="nav-icon bi bi-box-seam"></i>
                            <p>Lịch sử tồn kho</p>
                        </a>
                    </li>
                </c:if>

                <c:if test="${role == 'Marketer'}">
                    <li class="nav-header">MARKETING</li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/banners" class="nav-link ${param.activeMenu == 'banners' ? 'active' : ''}">
                            <i class="nav-icon bi bi-images"></i>
                            <p>Banner</p>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/promotions" class="nav-link ${param.activeMenu == 'promotions' ? 'active' : ''}">
                            <i class="nav-icon bi bi-percent"></i>
                            <p>Khuyến mãi</p>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/vouchers" class="nav-link ${param.activeMenu == 'vouchers' ? 'active' : ''}">
                            <i class="nav-icon bi bi-ticket-perforated"></i>
                            <p>Voucher</p>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/reviews" class="nav-link ${param.activeMenu == 'reviews' ? 'active' : ''}">
                            <i class="nav-icon bi bi-chat-square-heart"></i>
                            <p>Đánh giá</p>
                        </a>
                    </li>
                </c:if>

                <c:if test="${role == 'Admin'}">
                    <li class="nav-header">KHÁCH HÀNG</li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/customers" class="nav-link ${param.activeMenu == 'customers' ? 'active' : ''}">
                            <i class="nav-icon bi bi-people"></i>
                            <p>Quản lý khách hàng</p>
                        </a>
                    </li>
                </c:if>

                <c:if test="${role == 'Admin'}">
                    <li class="nav-header">HỆ THỐNG</li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/reports" class="nav-link ${param.activeMenu == 'reports' ? 'active' : ''}">
                            <i class="nav-icon bi bi-graph-up-arrow"></i>
                            <p>Báo cáo</p>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/employees" class="nav-link ${param.activeMenu == 'employees' ? 'active' : ''}">
                            <i class="nav-icon bi bi-person-badge"></i>
                            <p>Nhân viên</p>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="${pageContext.request.contextPath}/admin/activity-logs" class="nav-link ${param.activeMenu == 'activity-logs' ? 'active' : ''}">
                            <i class="nav-icon bi bi-clipboard-data"></i>
                            <p>Nhật ký hệ thống</p>
                        </a>
                    </li>
                </c:if>
            </ul>
        </nav>
    </div>
</aside>
