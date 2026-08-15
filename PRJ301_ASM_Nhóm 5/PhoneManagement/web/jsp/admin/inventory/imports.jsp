<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp"><jsp:param name="pageTitle" value="Nhập kho"/></jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp"><jsp:param name="activeMenu" value="imports"/></jsp:include>

<main class="app-main">
    <div class="app-content-header"><div class="container-fluid"><h3 class="mb-0">Nhập kho</h3></div></div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Nhập kho"/>
                <jsp:param name="description" value="Chọn SKU cần nhập hàng, xem tồn hiện tại và cập nhật giá vốn bình quân sau mỗi lần nhập."/>
                <jsp:param name="hint" value="Mỗi lần nhập sẽ được ghi vào lịch sử tồn kho và lịch sử nhập của SKU."/>
                <jsp:param name="icon" value="bi-box-arrow-in-down"/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/imports">
                <div class="row g-3 align-items-end">
                    <div class="col-md-3">
                        <label class="form-label">Tìm kiếm</label>
                        <input class="form-control" name="keyword" value="${param.keyword}" placeholder="Tên sản phẩm, SKU, phiên bản">
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Danh mục</label>
                        <select class="form-select" name="categoryID">
                            <option value="">Tất cả</option>
                            <c:forEach var="option" items="${categoryOptions}">
                                <option value="${option.id}" ${param.categoryID == option.id ? 'selected' : ''}>${option.name}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Thương hiệu</label>
                        <select class="form-select" name="brandID">
                            <option value="">Tất cả</option>
                            <c:forEach var="option" items="${brandOptions}">
                                <option value="${option.id}" ${param.brandID == option.id ? 'selected' : ''}>${option.name}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Tình trạng</label>
                        <select class="form-select" name="stockStatus">
                            <option value="">Tất cả</option>
                            <option value="available" ${param.stockStatus == 'available' ? 'selected' : ''}>Còn hàng</option>
                            <option value="low" ${param.stockStatus == 'low' ? 'selected' : ''}>Sắp hết</option>
                            <option value="over" ${param.stockStatus == 'over' ? 'selected' : ''}>Dư thừa</option>
                            <option value="out" ${param.stockStatus == 'out' ? 'selected' : ''}>Hết hàng</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Sắp xếp</label>
                        <select class="form-select" name="sort">
                            <option value="name" ${pageData.sort == 'name' ? 'selected' : ''}>Tên sản phẩm</option>
                            <option value="sku" ${pageData.sort == 'sku' ? 'selected' : ''}>SKU</option>
                            <option value="stock" ${pageData.sort == 'stock' ? 'selected' : ''}>Số lượng</option>
                            <option value="cost" ${pageData.sort == 'cost' ? 'selected' : ''}>Giá vốn</option>
                            <option value="price" ${pageData.sort == 'price' ? 'selected' : ''}>Giá bán</option>
                        </select>
                    </div>
                    <div class="col-md-1 d-grid">
                        <button class="btn btn-primary" type="submit" title="Lọc"><i class="bi bi-search"></i></button>
                    </div>
                </div>
            </form>

            <div class="card content-card">
                <div class="card-header">
                    <h3 class="card-title mb-0">Danh sách SKU</h3>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Ảnh</th>
                                    <th>Sản phẩm / SKU</th>
                                    <th>Số lượng</th>
                                    <th>Đã giữ</th>
                                    <th>Giá vốn TB</th>
                                    <th>Giá bán</th>
                                    <th>Lợi nhuận</th>
                                    <th>Tình trạng</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageData.items}">
                                    <tr>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty item.ImageUrl}">
                                                    <img class="admin-thumb" src="${pageContext.request.contextPath}/assets/client/img/${item.ImageUrl}" alt="${item.ProductName}"
                                                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                                </c:when>
                                                <c:otherwise>
                                                    <div class="admin-thumb d-inline-flex align-items-center justify-content-center bg-body-secondary">
                                                        <i class="bi bi-image text-secondary"></i>
                                                    </div>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <div class="fw-semibold">${item.ProductName}</div>
                                            <small class="text-secondary">${item.SKU} - ${item.VariantName}</small>
                                        </td>
                                        <td class="${item.Stock <= 0 ? 'text-danger' : item.Stock < 10 ? 'text-warning' : item.Stock > 70 ? 'text-primary' : 'text-success'} fw-semibold">${item.Stock}</td>
                                        <td><span class="badge text-bg-info">${item.ReservedStock}</span></td>
                                        <td><fmt:formatNumber value="${item.CostPrice}" type="number" maxFractionDigits="0"/> đ</td>
                                        <td class="fw-semibold text-danger"><fmt:formatNumber value="${item.SellingPrice}" type="number" maxFractionDigits="0"/> đ</td>
                                        <td>
                                            <span class="text-success"><fmt:formatNumber value="${item.ProfitMarginTarget}" type="number" maxFractionDigits="2"/>%</span>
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
                                                <c:otherwise>
                                                    <span class="badge text-bg-success">Còn hàng</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end table-actions">
                                            <a class="btn btn-sm btn-success" href="${pageContext.request.contextPath}/admin/imports/detail?id=${item.VariantID}">
                                                <i class="bi bi-plus-lg"></i> Nhập hàng
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <c:if test="${empty pageData.items}">
                    <div class="card-body text-center text-secondary">Không có SKU phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
