<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Sản phẩm"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="products"/>
</jsp:include>
<main class="app-main">
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Quản lý sản phẩm"/>
                <jsp:param name="description" value="Theo dõi sản phẩm, biến thể, tồn kho và trạng thái hiển thị trên website."/>
                <jsp:param name="addUrl" value="/admin/products/new"/>
                <jsp:param name="addLabel" value="Thêm sản phẩm"/>
            </jsp:include>

            <form class="admin-products-filter-panel mb-3" method="get" action="${pageContext.request.contextPath}/admin/products">
                <div class="admin-products-filter-grid">
                    <div class="admin-products-filter-field admin-products-filter-keyword">
                        <label class="form-label" for="productKeyword">Tìm kiếm</label>
                        <input id="productKeyword" class="form-control" name="keyword" value="${param.keyword}" placeholder="Tên sản phẩm...">
                    </div>
                    <div class="admin-products-filter-field">
                        <label class="form-label" for="productCategory">Danh mục</label>
                        <select id="productCategory" class="form-select" name="categoryID">
                            <option value="">Tất cả</option>
                            <c:forEach var="option" items="${categoryOptions}">
                                <option value="${option.id}" ${param.categoryID == option.id ? 'selected' : ''}>${option.name}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="admin-products-filter-field">
                        <label class="form-label" for="productStock">Tình trạng</label>
                        <select id="productStock" class="form-select" name="stockFilter">
                            <option value="">Tất cả</option>
                            <option value="in" ${param.stockFilter == 'in' ? 'selected' : ''}>Còn hàng</option>
                            <option value="low" ${param.stockFilter == 'low' ? 'selected' : ''}>Sắp hết</option>
                            <option value="over" ${param.stockFilter == 'over' ? 'selected' : ''}>Dư thừa</option>
                            <option value="out" ${param.stockFilter == 'out' ? 'selected' : ''}>Hết hàng</option>
                        </select>
                    </div>
                    <div class="admin-products-filter-field">
                        <label class="form-label" for="productStatus">Trạng thái</label>
                        <select id="productStatus" class="form-select" name="status">
                            <option value="">Tất cả</option>
                            <option value="1" ${param.status == '1' ? 'selected' : ''}>Hoạt động</option>
                            <option value="0" ${param.status == '0' ? 'selected' : ''}>Tạm ẩn</option>
                        </select>
                    </div>
                    <div class="admin-products-filter-field">
                        <label class="form-label" for="productSort">Sắp xếp</label>
                        <select id="productSort" class="form-select" name="sort">
                            <option value="name" ${pageData.sort == 'name' || pageData.sort == 'id' ? 'selected' : ''}>Tên</option>
                            <option value="category" ${pageData.sort == 'category' ? 'selected' : ''}>Danh mục</option>
                            <option value="brand" ${pageData.sort == 'brand' ? 'selected' : ''}>Thương hiệu</option>
                            <option value="stock" ${pageData.sort == 'stock' ? 'selected' : ''}>Số lượng</option>
                        </select>
                    </div>
                    <div class="admin-products-filter-field">
                        <label class="form-label" for="productDirection">Chiều</label>
                        <select id="productDirection" class="form-select" name="direction">
                            <option value="desc" ${pageData.direction != 'asc' ? 'selected' : ''}>Giảm dần</option>
                            <option value="asc" ${pageData.direction == 'asc' ? 'selected' : ''}>Tăng dần</option>
                        </select>
                    </div>
                    <div class="admin-products-filter-action">
                        <button class="btn btn-primary admin-products-search-btn" type="submit">
                            <i class="bi bi-search"></i> Lọc
                        </button>
                    </div>
                </div>
            </form>

            <div class="card content-card admin-products-card">
                <div class="card-header">
                    <h3 class="card-title mb-0">
                        Danh sách sản phẩm
                    </h3>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0 admin-product-list-table">
                            <thead>
                                <tr>
                                    <th>Ảnh</th>
                                    <th>Tên sản phẩm</th>
                                    <th>Danh mục</th>
                                    <th>Thương hiệu</th>
                                    <th>Số lượng</th>
                                    <th>Đã giữ</th>
                                    <th>Tình trạng</th>
                                    <th>Trạng thái</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageData.items}">
                                    <tr>
                                        <td>
                                            <img class="admin-product-list-thumb"
                                                 src="${pageContext.request.contextPath}/assets/client/img/${empty item.MainImageUrl ? 'product-1.png' : item.MainImageUrl}"
                                                 alt="${item.ProductName}"
                                                 onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                        </td>
                                        <td class="admin-product-name-cell">
                                            <div class="admin-product-name">${item.ProductName}</div>
                                            <div class="admin-product-variant-meta">
                                                <i class="bi bi-boxes"></i>
                                                ${item.VariantCount} biến thể
                                            </div>
                                        </td>
                                        <td>
                                            <span class="badge admin-product-tag admin-product-tag-category">${item.CategoryName}</span>
                                        </td>
                                        <td>
                                            <span class="badge admin-product-tag admin-product-tag-brand">${empty item.BrandName ? 'Chưa có' : item.BrandName}</span>
                                        </td>
                                        <td>
                                            <span class="badge admin-product-count-badge ${item.TotalStock le 0 ? 'text-bg-danger' : item.TotalStock lt 10 ? 'text-bg-warning' : item.TotalStock gt 70 ? 'text-bg-primary' : 'text-bg-success'}">
                                                ${item.TotalStock}
                                            </span>
                                        </td>
                                        <td>
                                            <span class="badge text-bg-info admin-product-count-badge">${item.ReservedStock}</span>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${item.TotalStock le 0}">
                                                    <span class="badge text-bg-danger">Hết hàng</span>
                                                </c:when>
                                                <c:when test="${item.TotalStock lt 10}">
                                                    <span class="badge text-bg-warning">Sắp hết</span>
                                                </c:when>
                                                <c:when test="${item.TotalStock gt 70}">
                                                    <span class="badge text-bg-primary">Dư thừa</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge text-bg-success">Còn hàng</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <span class="badge ${item.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">${item.IsActive ? 'Hoạt động' : 'Tạm ẩn'}</span>
                                        </td>
                                        <td class="text-end table-actions admin-product-actions">
                                            <a class="btn btn-sm btn-outline-primary admin-product-action-btn" href="${pageContext.request.contextPath}/admin/products/edit?id=${item.ProductID}&tab=info" title="Sửa thông tin">
                                                <i class="bi bi-pencil-square"></i>
                                            </a>
                                            <a class="btn btn-sm btn-outline-secondary admin-product-action-btn" href="${pageContext.request.contextPath}/admin/products/edit?id=${item.ProductID}&tab=variants" title="Biến thể">
                                                <i class="bi bi-diagram-3"></i>
                                            </a>
                                            <a class="btn btn-sm btn-outline-info admin-product-action-btn" href="${pageContext.request.contextPath}/admin/products/edit?id=${item.ProductID}&tab=images" title="Ảnh sản phẩm">
                                                <i class="bi bi-images"></i>
                                            </a>
                                            <a class="btn btn-sm btn-outline-warning admin-product-action-btn" href="${pageContext.request.contextPath}/admin/products/edit?id=${item.ProductID}&tab=specs" title="Thông số">
                                                <i class="bi bi-card-checklist"></i>
                                            </a>
                                            <form class="d-inline" action="${pageContext.request.contextPath}/admin/products/delete" method="post" onsubmit="return confirm('Xóa sản phẩm này?')">
                                                <input type="hidden" name="id" value="${item.ProductID}">
                                                <button class="btn btn-sm btn-outline-danger admin-product-action-btn" type="submit" title="Xóa">
                                                    <i class="bi bi-trash"></i>
                                                </button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <c:if test="${empty pageData.items}">
                    <div class="card-body text-center text-secondary">Không có sản phẩm phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
