<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Đánh giá"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="reviews"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid"><h3 class="mb-0">Đánh giá sản phẩm</h3></div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Quản lý đánh giá"/>
                <jsp:param name="description" value="Theo dõi đánh giá đang hiển thị và ẩn/bỏ ẩn nội dung không phù hợp."/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/reviews">
                <div class="row g-3 align-items-end">
                    <div class="col-md-4">
                        <label class="form-label">Tìm kiếm</label>
                        <input class="form-control" name="keyword" value="${param.keyword}" placeholder="Khách hàng, sản phẩm, nội dung">
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Trạng thái</label>
                        <select class="form-select" name="status">
                            <option value="">Tất cả</option>
                            <option value="visible" ${param.status == 'visible' ? 'selected' : ''}>Đang hiển thị</option>
                            <option value="hidden" ${param.status == 'hidden' ? 'selected' : ''}>Đã ẩn</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Số sao</label>
                        <select class="form-select" name="rating">
                            <option value="">Tất cả</option>
                            <c:forEach var="star" begin="1" end="5">
                                <option value="${star}" ${param.rating == star ? 'selected' : ''}>${star} sao</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Sắp xếp</label>
                        <select class="form-select" name="sort">
                            <option value="created" ${pageData.sort == 'created' ? 'selected' : ''}>Mới nhất</option>
                            <option value="rating" ${pageData.sort == 'rating' ? 'selected' : ''}>Số sao</option>
                            <option value="status" ${pageData.sort == 'status' ? 'selected' : ''}>Trạng thái</option>
                            <option value="product" ${pageData.sort == 'product' ? 'selected' : ''}>Sản phẩm</option>
                        </select>
                    </div>
                    <div class="col-md-2 d-grid">
                        <button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button>
                    </div>
                </div>
            </form>

            <div class="card content-card">
                <div class="card-header"><h3 class="card-title">Danh sách đánh giá</h3></div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Khách hàng</th>
                                    <th>Sản phẩm</th>
                                    <th>Đánh giá</th>
                                    <th>Nội dung</th>
                                    <th>Ngày đánh giá</th>
                                    <th>Trạng thái</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageData.items}">
                                    <tr>
                                        <td>
                                            <div class="fw-semibold">${item.FullName}</div>
                                            <small class="text-secondary">${item.Email}</small>
                                        </td>
                                        <td>
                                            <div class="admin-review-product">
                                                <img src="${pageContext.request.contextPath}/assets/client/img/${empty item.ProductImageUrl ? 'product-1.png' : item.ProductImageUrl}"
                                                     alt="${item.ProductName}"
                                                     onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                                <div>
                                                    <div class="fw-semibold">${item.ProductName}</div>
                                                    <small class="text-secondary">${empty item.VariantName ? 'Không chọn biến thể' : item.VariantName}</small>
                                                </div>
                                            </div>
                                        </td>
                                        <td class="admin-review-rating">
                                            <div class="text-warning admin-review-stars" title="${item.Rating} sao">
                                                <c:forEach begin="1" end="${item.Rating}"><i class="bi bi-star-fill"></i></c:forEach>
                                            </div>
                                        </td>
                                        <td class="admin-review-content-cell">
                                            <c:if test="${not empty item.ReviewTitle}">
                                                <div class="admin-review-title">${item.ReviewTitle}</div>
                                            </c:if>
                                            <div class="admin-review-body">${item.ReviewBody}</div>
                                        </td>
                                        <td class="admin-date-cell">
                                            <i class="bi bi-clock text-secondary"></i>
                                            <fmt:formatDate value="${item.CreatedAt}" pattern="dd/MM/yyyy HH:mm"/>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${item.IsDeleted}"><span class="badge text-bg-secondary">Đã ẩn</span></c:when>
                                                <c:otherwise><span class="badge text-bg-success">Đang hiển thị</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end table-actions">
                                            <a class="btn btn-sm btn-outline-info" title="Xem chi tiết"
                                               href="${pageContext.request.contextPath}/admin/reviews/detail?id=${item.ReviewID}">
                                                <i class="bi bi-eye"></i>
                                            </a>
                                            <form class="d-inline" action="${pageContext.request.contextPath}/admin/reviews/toggle" method="post"
                                                  onsubmit="return confirm('${item.IsDeleted ? 'Bỏ ẩn đánh giá này?' : 'Ẩn đánh giá này khỏi website?'}')">
                                                <input type="hidden" name="id" value="${item.ReviewID}">
                                                <c:choose>
                                                    <c:when test="${item.IsDeleted}">
                                                        <button class="btn btn-sm btn-outline-success" type="submit" title="Bỏ ẩn">
                                                            <i class="bi bi-eye"></i>
                                                        </button>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <input type="hidden" name="hidden" value="on">
                                                        <button class="btn btn-sm btn-outline-danger" type="submit" title="Ẩn">
                                                            <i class="bi bi-eye-slash"></i>
                                                        </button>
                                                    </c:otherwise>
                                                </c:choose>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <c:if test="${empty pageData.items}">
                    <div class="card-body text-center text-secondary">Không có đánh giá phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
