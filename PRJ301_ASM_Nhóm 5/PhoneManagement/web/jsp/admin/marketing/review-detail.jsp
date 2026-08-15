<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Chi tiết đánh giá"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="reviews"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid">
            <div class="d-flex flex-column flex-lg-row gap-2 justify-content-between align-items-lg-center">
                <div>
                    <h3 class="mb-1">Chi tiết đánh giá</h3>
                    <div class="text-secondary">Xem nội dung và bật/tắt hiển thị đánh giá, ảnh đánh giá.</div>
                </div>
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/reviews">
                    <i class="bi bi-arrow-left"></i> Quay lại danh sách
                </a>
            </div>
        </div>
    </div>

    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-xl-8">
                    <div class="card content-card admin-review-detail-card">
                        <div class="card-header">
                            <h3 class="card-title mb-0">Thông tin đánh giá</h3>
                        </div>
                        <div class="card-body">
                            <div class="admin-review-detail-head">
                                <img src="${pageContext.request.contextPath}/assets/client/img/${empty review.ProductImageUrl ? 'product-1.png' : review.ProductImageUrl}"
                                     alt="${review.ProductName}"
                                     onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                <div>
                                    <div class="fw-bold fs-5">${review.ProductName}</div>
                                    <div class="text-secondary">${empty review.VariantName ? 'Không chọn biến thể' : review.VariantName}</div>
                                    <div class="text-warning admin-review-stars mt-2">
                                        <c:forEach begin="1" end="${review.Rating}"><i class="bi bi-star-fill"></i></c:forEach>
                                    </div>
                                </div>
                            </div>

                            <dl class="row admin-review-detail-meta mt-4 mb-0">
                                <dt class="col-sm-3">Khách hàng</dt>
                                <dd class="col-sm-9">${review.FullName} <span class="text-secondary">(${review.Email})</span></dd>

                                <dt class="col-sm-3">Ngày đánh giá</dt>
                                <dd class="col-sm-9"><fmt:formatDate value="${review.CreatedAt}" pattern="dd/MM/yyyy HH:mm"/></dd>

                                <dt class="col-sm-3">Trạng thái</dt>
                                <dd class="col-sm-9">
                                    <c:choose>
                                        <c:when test="${review.IsDeleted}"><span class="badge text-bg-secondary">Đã ẩn</span></c:when>
                                        <c:otherwise><span class="badge text-bg-success">Đang hiển thị</span></c:otherwise>
                                    </c:choose>
                                    <c:if test="${review.IsDeleted && not empty review.DeletedAt}">
                                        <span class="text-secondary ms-2">
                                            Ẩn lúc <fmt:formatDate value="${review.DeletedAt}" pattern="dd/MM/yyyy HH:mm"/>
                                            <c:if test="${not empty review.DeletedByName}"> bởi ${review.DeletedByName}</c:if>
                                        </span>
                                    </c:if>
                                </dd>

                                <dt class="col-sm-3">Nội dung</dt>
                                <dd class="col-sm-9">
                                    <c:if test="${not empty review.ReviewTitle}">
                                        <div class="admin-review-title">${review.ReviewTitle}</div>
                                    </c:if>
                                    <div class="admin-review-body">${review.ReviewBody}</div>
                                </dd>
                            </dl>
                        </div>
                    </div>

                    <div class="card content-card mt-3">
                        <div class="card-header">
                            <h3 class="card-title mb-0">Ảnh đánh giá</h3>
                        </div>
                        <div class="card-body">
                            <div class="admin-review-detail-images">
                                <c:forEach var="image" items="${reviewImages}">
                                    <div class="admin-review-detail-image-card ${image.IsDeleted ? 'is-hidden' : ''}">
                                        <div class="admin-review-detail-image-wrap">
                                            <img src="${pageContext.request.contextPath}/assets/client/img/${image.ImageUrl}"
                                                 alt="Ảnh đánh giá"
                                                 onerror="this.closest('.admin-review-detail-image-card').remove();">
                                            <c:if test="${image.IsDeleted}">
                                                <span class="admin-review-image-hidden-badge">Đã ẩn</span>
                                            </c:if>
                                        </div>
                                        <form action="${pageContext.request.contextPath}/admin/review-images/toggle" method="post">
                                            <input type="hidden" name="id" value="${image.ReviewImageID}">
                                            <c:choose>
                                                <c:when test="${image.IsDeleted}">
                                                    <button class="btn btn-sm btn-outline-success w-100" type="submit" title="Bỏ ẩn ảnh">
                                                        <i class="bi bi-eye"></i> Bỏ ẩn
                                                    </button>
                                                </c:when>
                                                <c:otherwise>
                                                    <input type="hidden" name="hidden" value="on">
                                                    <button class="btn btn-sm btn-outline-danger w-100" type="submit">
                                                        <i class="bi bi-eye-slash"></i> Ẩn ảnh
                                                    </button>
                                                </c:otherwise>
                                            </c:choose>
                                        </form>
                                    </div>
                                </c:forEach>
                                <c:if test="${empty reviewImages}">
                                    <div class="text-secondary">Đánh giá này không có ảnh.</div>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-xl-4">
                    <div class="card content-card">
                        <div class="card-header">
                            <h3 class="card-title mb-0">Thao tác</h3>
                        </div>
                        <div class="card-body d-grid gap-2">
                            <c:choose>
                                <c:when test="${review.IsDeleted}">
                                    <form action="${pageContext.request.contextPath}/admin/reviews/toggle" method="post">
                                        <input type="hidden" name="id" value="${review.ReviewID}">
                                        <button class="btn btn-success w-100" type="submit">
                                            <i class="bi bi-eye"></i> Bỏ ẩn đánh giá
                                        </button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <button class="btn btn-success" type="button" disabled>
                                        <i class="bi bi-eye"></i> Đang hiển thị
                                    </button>
                                </c:otherwise>
                            </c:choose>

                            <form action="${pageContext.request.contextPath}/admin/reviews/toggle" method="post"
                                  onsubmit="return confirm('Ẩn đánh giá này khỏi website?')">
                                <input type="hidden" name="id" value="${review.ReviewID}">
                                <input type="hidden" name="hidden" value="on">
                                <button class="btn btn-outline-danger w-100" type="submit" ${review.IsDeleted ? 'disabled' : ''}>
                                    <i class="bi bi-eye-slash"></i> Ẩn đánh giá
                                </button>
                            </form>
                        </div>
                    </div>

                    <div class="alert alert-info mt-3 mb-0">
                        Ảnh đã ẩn vẫn được giữ lại trong trang quản trị. Khách hàng chỉ thấy các ảnh đang hiện.
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
