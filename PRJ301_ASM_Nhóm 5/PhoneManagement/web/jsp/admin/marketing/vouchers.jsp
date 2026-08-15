<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Voucher"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="vouchers"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid"><h3 class="mb-0">Voucher</h3></div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Danh sách voucher"/>
                <jsp:param name="description" value="Quản lý mã giảm giá dùng ở bước thanh toán."/>
                <jsp:param name="addUrl" value="/admin/vouchers/new"/>
                <jsp:param name="addLabel" value="Thêm voucher"/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/vouchers">
                <div class="row g-3 align-items-end">
                    <div class="col-md-4">
                        <label class="form-label">Tìm kiếm</label>
                        <input class="form-control" name="keyword" value="${param.keyword}" placeholder="Mã hoặc tên voucher">
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Kiểu giảm</label>
                        <select class="form-select" name="discountType">
                            <option value="">Tất cả</option>
                            <option value="PERCENT" ${param.discountType == 'PERCENT' ? 'selected' : ''}>Phần trăm</option>
                            <option value="AMOUNT" ${param.discountType == 'AMOUNT' ? 'selected' : ''}>Số tiền</option>
                            <option value="FREESHIP" ${param.discountType == 'FREESHIP' ? 'selected' : ''}>Freeship</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Trạng thái</label>
                        <select class="form-select" name="status">
                            <option value="">Tất cả</option>
                            <option value="active" ${param.status == 'active' ? 'selected' : ''}>Hoạt động</option>
                            <option value="expired" ${param.status == 'expired' ? 'selected' : ''}>Hết hạn</option>
                            <option value="paused" ${param.status == 'paused' ? 'selected' : ''}>Tạm ngưng</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Sắp xếp</label>
                        <select class="form-select" name="sort">
                            <option value="created" ${pageData.sort == 'created' ? 'selected' : ''}>Mới nhất</option>
                            <option value="code" ${pageData.sort == 'code' ? 'selected' : ''}>Mã</option>
                            <option value="value" ${pageData.sort == 'value' ? 'selected' : ''}>Giá trị</option>
                            <option value="used" ${pageData.sort == 'used' ? 'selected' : ''}>Lượt dùng</option>
                        </select>
                    </div>
                    <div class="col-md-2 d-grid">
                        <button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button>
                    </div>
                </div>
            </form>

            <div class="card content-card">
                <div class="card-header"><h3 class="card-title">Danh sách voucher</h3></div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Mã code</th>
                                    <th>Tên voucher</th>
                                    <th>Giảm giá</th>
                                    <th>Điều kiện</th>
                                    <th>Áp dụng</th>
                                    <th>Lượt dùng</th>
                                    <th>Thời gian</th>
                                    <th>Trạng thái</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageData.items}">
                                    <tr>
                                        <td>
                                            <div class="admin-voucher-code-ticket">${item.VoucherCode}</div>
                                        </td>
                                        <td>
                                            <div class="fw-semibold">${item.VoucherName}</div>
                                            <small class="text-secondary">${empty item.Description ? 'Không có mô tả' : item.Description}</small>
                                            <c:if test="${item.IsPrivate}">
                                                <div><span class="badge text-bg-warning"><i class="bi bi-person-lock"></i> Riêng tư</span></div>
                                            </c:if>
                                        </td>
                                        <td class="admin-marketing-discount">
                                            <c:choose>
                                                <c:when test="${item.DiscountType == 'PERCENT'}">
                                                    <i class="bi bi-percent"></i>
                                                    <fmt:formatNumber value="${item.DiscountValue}" maxFractionDigits="2"/>%
                                                </c:when>
                                                <c:when test="${item.DiscountType == 'FREESHIP'}">
                                                    <i class="bi bi-truck"></i>
                                                    Freeship
                                                    <div><small class="text-secondary">Theo phí vận chuyển</small></div>
                                                </c:when>
                                                <c:otherwise>
                                                    <i class="bi bi-cash-coin"></i>
                                                    <fmt:formatNumber value="${item.DiscountValue}" type="number" maxFractionDigits="0"/> ₫
                                                </c:otherwise>
                                            </c:choose>
                                            <c:if test="${not empty item.MaxDiscountAmount}">
                                                <div><small class="text-secondary">Tối đa <fmt:formatNumber value="${item.MaxDiscountAmount}" type="number" maxFractionDigits="0"/> ₫</small></div>
                                            </c:if>
                                        </td>
                                        <td>
                                            <div><i class="bi bi-cart-check-fill text-success"></i> Đơn từ <fmt:formatNumber value="${item.MinOrderAmount}" type="number" maxFractionDigits="0"/> ₫</div>
                                            <small class="text-secondary">Mỗi khách: ${empty item.UsageLimitPerCustomer ? 'Không giới hạn' : item.UsageLimitPerCustomer}</small>
                                        </td>
                                        <td>
                                            <span class="badge text-bg-light">
                                                <c:choose>
                                                    <c:when test="${item.ApplyScope == 'CATEGORY'}">Danh mục: ${item.CategoryName}</c:when>
                                                    <c:when test="${item.ApplyScope == 'BRAND'}">Thương hiệu: ${item.BrandName}</c:when>
                                                    <c:when test="${item.ApplyScope == 'PRODUCT'}">Sản phẩm: ${item.ProductName}</c:when>
                                                    <c:when test="${item.ApplyScope == 'VARIANT'}">Biến thể: ${item.VariantName}</c:when>
                                                    <c:otherwise>Tất cả sản phẩm</c:otherwise>
                                                </c:choose>
                                            </span>
                                        </td>
                                        <td>${item.UsedCount} / ${empty item.UsageLimit ? '∞' : item.UsageLimit}</td>
                                        <td>
                                            <div class="admin-time-range">
                                                <div><i class="bi bi-calendar-check-fill text-success"></i><span><fmt:formatDate value="${item.StartAt}" pattern="HH:mm dd/MM/yyyy"/></span></div>
                                                <div><i class="bi bi-calendar-x-fill text-danger"></i><span><fmt:formatDate value="${item.EndAt}" pattern="HH:mm dd/MM/yyyy"/></span></div>
                                            </div>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${item.MarketingStatus == 'Expired'}"><span class="badge text-bg-danger">Hết hạn</span></c:when>
                                                <c:when test="${item.MarketingStatus == 'Paused'}"><span class="badge text-bg-secondary">Tạm ngưng</span></c:when>
                                                <c:otherwise><span class="badge text-bg-success">Hoạt động</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end table-actions">
                                            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/vouchers/edit?id=${item.VoucherID}" title="Sửa"><i class="bi bi-pencil"></i></a>
                                            <form class="d-inline" action="${pageContext.request.contextPath}/admin/vouchers/delete" method="post" onsubmit="return confirm('Xóa voucher này?')">
                                                <input type="hidden" name="id" value="${item.VoucherID}">
                                                <button class="btn btn-sm btn-outline-danger" type="submit" title="Xóa"><i class="bi bi-trash"></i></button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <c:if test="${empty pageData.items}">
                    <div class="card-body text-center text-secondary">Không có voucher phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
