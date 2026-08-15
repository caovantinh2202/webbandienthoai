<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Ảnh sản phẩm"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="product-images"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid"><h3 class="mb-0">Ảnh sản phẩm</h3></div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Danh sách ảnh sản phẩm"/>
                <jsp:param name="description" value="Quản lý ảnh chính và ảnh theo biến thể để client hiển thị đẹp hơn."/>
                <jsp:param name="hint" value="Dùng nút tải ảnh lên để chọn ảnh từ máy, không cần nhập URL thủ công."/>
                <jsp:param name="icon" value="bi-images"/>
                <jsp:param name="addUrl" value="/admin/product-images/new"/>
                <jsp:param name="addLabel" value="Tải ảnh lên"/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/product-images">
                <div class="row g-3 align-items-end">
                    <div class="col-md-4">
                        <label class="form-label">Tìm kiếm</label>
                        <input class="form-control" name="keyword" value="${param.keyword}" placeholder="Sản phẩm, đường dẫn ảnh">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Sản phẩm</label>
                        <select class="form-select" name="productID">
                            <option value="">Tất cả</option>
                            <c:forEach var="option" items="${productOptions}">
                                <option value="${option.id}" ${param.productID == option.id ? 'selected' : ''}>${option.name}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Trạng thái</label>
                        <select class="form-select" name="status">
                            <option value="">Tất cả</option>
                            <option value="1" ${param.status == '1' ? 'selected' : ''}>Đang hiện</option>
                            <option value="0" ${param.status == '0' ? 'selected' : ''}>Đang ẩn</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Sắp xếp</label>
                        <select class="form-select" name="sort">
                            <option value="product" ${pageData.sort == 'product' ? 'selected' : ''}>Sản phẩm</option>
                            <option value="display" ${pageData.sort == 'display' ? 'selected' : ''}>Thứ tự</option>
                            <option value="created" ${pageData.sort == 'created' ? 'selected' : ''}>Mới tạo</option>
                        </select>
                    </div>
                    <div class="col-md-1 d-grid">
                        <button class="btn btn-primary" type="submit"><i class="bi bi-search"></i></button>
                    </div>
                </div>
            </form>

            <div class="card content-card">
                <div class="card-header"><h3 class="card-title">Danh sách ảnh</h3></div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Ảnh</th>
                                    <th>Sản phẩm</th>
                                    <th>Biến thể</th>
                                    <th>Thứ tự</th>
                                    <th>Trạng thái</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageData.items}">
                                    <tr>
                                        <td><img class="admin-thumb" src="${pageContext.request.contextPath}/assets/client/img/${item.ImageUrl}" alt="${item.AltText}"></td>
                                        <td>${item.ProductName}<br><small class="text-secondary">${item.ImageUrl}</small></td>
                                        <td>${empty item.VariantName ? '-' : item.VariantName}</td>
                                        <td>${item.DisplayOrder}</td>
                                        <td>
                                            <span class="badge ${item.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">${item.IsActive ? 'Đang hiện' : 'Đang ẩn'}</span>
                                            <c:if test="${item.IsMain}"><span class="badge text-bg-warning">Ảnh chính</span></c:if>
                                        </td>
                                        <td class="text-end table-actions">
                                            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/product-images/edit?id=${item.ImageID}&productID=${item.ProductID}" title="Sửa"><i class="bi bi-pencil"></i></a>
                                            <form class="d-inline" action="${pageContext.request.contextPath}/admin/product-images/delete" method="post" onsubmit="return confirm('Xóa ảnh này?')">
                                                <input type="hidden" name="id" value="${item.ImageID}">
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
                    <div class="card-body text-center text-secondary">Không có ảnh phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
