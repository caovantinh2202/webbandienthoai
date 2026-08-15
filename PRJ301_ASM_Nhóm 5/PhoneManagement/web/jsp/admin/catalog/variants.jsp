<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Biến thể sản phẩm"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="variants"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid"><h3 class="mb-0">Biến thể sản phẩm</h3></div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Danh sách biến thể"/>
                <jsp:param name="description" value="Quản lý SKU, giá bán, tồn kho khả dụng và thuộc tính của từng option."/>
                <jsp:param name="hint" value="Tồn kho tăng qua phiếu nhập; ở đây chỉ chỉnh giá và thuộc tính."/>
                <jsp:param name="icon" value="bi-diagram-3"/>
                <jsp:param name="addUrl" value="/admin/variants/new"/>
                <jsp:param name="addLabel" value="Thêm biến thể"/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/variants">
                <div class="row g-3 align-items-end">
                    <div class="col-md-3">
                        <label class="form-label">Tìm kiếm</label>
                        <input class="form-control" name="keyword" value="${param.keyword}" placeholder="SKU, tên, thuộc tính">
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
                        <label class="form-label">Kho</label>
                        <select class="form-select" name="stockFilter">
                            <option value="">Tất cả</option>
                            <option value="available" ${param.stockFilter == 'available' ? 'selected' : ''}>Còn hàng</option>
                            <option value="low" ${param.stockFilter == 'low' ? 'selected' : ''}>Sắp hết hàng</option>
                            <option value="over" ${param.stockFilter == 'over' ? 'selected' : ''}>Dư thừa</option>
                            <option value="out" ${param.stockFilter == 'out' ? 'selected' : ''}>Hết hàng</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Trạng thái</label>
                        <select class="form-select" name="status">
                            <option value="">Tất cả</option>
                            <option value="1" ${param.status == '1' ? 'selected' : ''}>Đang bán</option>
                            <option value="0" ${param.status == '0' ? 'selected' : ''}>Tạm ẩn</option>
                        </select>
                    </div>
                    <div class="col-md-1">
                        <label class="form-label">Sắp xếp</label>
                        <select class="form-select" name="sort">
                            <option value="product" ${pageData.sort == 'product' ? 'selected' : ''}>SP</option>
                            <option value="sku" ${pageData.sort == 'sku' ? 'selected' : ''}>SKU</option>
                            <option value="stock" ${pageData.sort == 'stock' ? 'selected' : ''}>Kho</option>
                            <option value="price" ${pageData.sort == 'price' ? 'selected' : ''}>Giá</option>
                            <option value="margin" ${pageData.sort == 'margin' ? 'selected' : ''}>Lãi</option>
                        </select>
                    </div>
                    <div class="col-md-1 d-grid">
                        <button class="btn btn-primary" type="submit"><i class="bi bi-search"></i></button>
                    </div>
                </div>
            </form>

            <div class="card content-card">
                <div class="card-header"><h3 class="card-title">Danh sách biến thể</h3></div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Biến thể</th>
                                    <th>Thuộc tính</th>
                                    <th>Giá</th>
                                    <th>Kho</th>
                                    <th>Trạng thái</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageData.items}">
                                    <tr>
                                        <td>
                                            <div class="fw-semibold">${item.ProductName}</div>
                                            <small class="text-secondary">${item.SKU} - ${item.VariantName}</small>
                                        </td>
                                        <td class="admin-table-muted">${item.AttributesText}</td>
                                        <td>
                                            <div><fmt:formatNumber value="${item.SellingPrice}" type="number" maxFractionDigits="0"/> ₫</div>
                                            <small class="text-secondary">Gợi ý <fmt:formatNumber value="${item.SuggestedPrice}" type="number" maxFractionDigits="0"/> ₫</small>
                                        </td>
                                        <td>
                                            <div>Còn bán: ${item.Stock}</div>
                                            <small class="text-secondary">Đã giữ: ${item.ReservedStock} | Mốc: ${item.ReorderLevel}</small>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${item.Stock <= 0}">
                                                    <span class="badge text-bg-danger">Hết hàng</span>
                                                </c:when>
                                                <c:when test="${item.Stock < 10}">
                                                    <span class="badge text-bg-warning">Sắp hết</span>
                                                </c:when>
                                                <c:when test="${item.Stock > 70}">
                                                    <span class="badge text-bg-primary">Dư thừa</span>
                                                </c:when>
                                            </c:choose>
                                            <span class="badge ${item.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">${item.IsActive ? 'Đang bán' : 'Tạm ẩn'}</span>
                                            <c:if test="${item.IsPriceManual}"><span class="badge text-bg-warning">Giá tay</span></c:if>
                                        </td>
                                        <td class="text-end table-actions">
                                            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/variants/edit?id=${item.VariantID}" title="Sửa"><i class="bi bi-pencil"></i></a>
                                            <form class="d-inline" action="${pageContext.request.contextPath}/admin/variants/delete" method="post" onsubmit="return confirm('Xóa biến thể này?')">
                                                <input type="hidden" name="id" value="${item.VariantID}">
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
                    <div class="card-body text-center text-secondary">Không có biến thể phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
