<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty image ? 'Tải ảnh sản phẩm lên' : 'Sửa ảnh sản phẩm'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="product-images"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-image"></i> ${empty image ? 'Tải ảnh sản phẩm lên' : 'Sửa ảnh sản phẩm'}</h3>
            <c:choose>
                <c:when test="${param.returnTo == 'product'}">
                    <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/products/edit?id=${image.ProductID}&amp;tab=images">Quay lại sản phẩm</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/product-images">Quay lại danh sách</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-success border-3"><h3 class="card-title"><i class="bi bi-upload"></i> Hình ảnh sản phẩm</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/product-images/save" method="post" enctype="multipart/form-data">
                            <div class="card-body">
                                <input type="hidden" name="id" value="${image.ImageID}">
                                <input type="hidden" name="currentImageUrl" value="${image.ImageUrl}">
                                <c:if test="${param.returnTo == 'product'}">
                                    <input type="hidden" name="returnTo" value="product">
                                    <input type="hidden" name="tab" value="images">
                                </c:if>
                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label class="form-label required">Sản phẩm</label>
                                        <select class="form-select" name="productID" required>
                                            <c:forEach var="option" items="${productOptions}">
                                                <option value="${option.id}" ${image.ProductID == option.id || selectedProductID == option.id ? 'selected' : ''}>${option.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Biến thể</label>
                                        <select class="form-select" name="variantID">
                                            <option value="">Ảnh chung của sản phẩm</option>
                                            <c:forEach var="option" items="${variantOptions}">
                                                <option value="${option.id}" ${image.VariantID == option.id ? 'selected' : ''}>${option.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                </div>
                                <hr>
                                <div class="mb-3">
                                    <label class="form-label ${empty image ? 'required' : ''}"><i class="bi bi-image"></i> Ảnh sản phẩm</label>
                                    <input class="form-control" type="file" name="imageFile" accept=".jpg,.jpeg,.png,.gif,.webp" ${empty image ? 'required' : ''} data-admin-image-input>
                                    <div class="form-text">Định dạng: JPG, PNG, GIF, WEBP. Tối đa 2MB. Khuyến nghị ảnh vuông 1200x1200px, nền trắng, sản phẩm chiếm khoảng 80-90% khung.</div>
                                </div>
                                <div class="admin-image-preview ${empty image.ImageUrl ? 'd-none' : ''}" data-admin-image-preview>
                                    <button class="admin-image-preview-thumb" type="button" data-admin-image-preview-open title="Xem ảnh lớn">
                                        <img src="${pageContext.request.contextPath}/assets/client/img/${empty image.ImageUrl ? 'product-1.png' : image.ImageUrl}"
                                             alt="${empty image.AltText ? 'Xem trước ảnh sản phẩm' : image.AltText}"
                                             data-admin-image-preview-img
                                             onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                    </button>
                                    <div>
                                        <strong>${empty image.ImageUrl ? 'Xem trước ảnh mới' : 'Ảnh hiện tại'}</strong>
                                        <span>Chọn file mới để cập nhật, sau đó bấm vào ảnh để xem kích thước lớn.</span>
                                    </div>
                                </div>
                                <div class="row g-3">
                                    <div class="col-md-8">
                                        <label class="form-label">Mô tả ảnh</label>
                                        <input class="form-control" name="altText" value="${image.AltText}" placeholder="Ví dụ: iPhone 15 Pro Max màu xanh">
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label">Thứ tự</label>
                                        <input class="form-control" type="number" name="displayOrder" value="${empty image ? 0 : image.DisplayOrder}">
                                    </div>
                                </div>
                                <div class="d-flex gap-4 mt-3">
                                    <div class="form-check form-switch">
                                        <input class="form-check-input" type="checkbox" name="main" id="mainImage" ${image.IsMain ? 'checked' : ''}>
                                        <label class="form-check-label" for="mainImage">Ảnh chính</label>
                                    </div>
                                    <div class="form-check form-switch">
                                        <input class="form-check-input" type="checkbox" name="active" id="imageActive" ${empty image || image.IsActive ? 'checked' : ''}>
                                        <label class="form-check-label" for="imageActive">Đang hiện</label>
                                    </div>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu ảnh</button>
                                <c:choose>
                                    <c:when test="${param.returnTo == 'product'}">
                                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/products/edit?id=${image.ProductID}&amp;tab=images">Hủy</a>
                                    </c:when>
                                    <c:otherwise>
                                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/product-images">Hủy</a>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Ảnh chính sẽ đại diện cho sản phẩm ở trang client.</li>
                                <li>Ảnh vuông 1000x1000px hoặc 1200x1200px sẽ đẹp nhất trên card, giỏ hàng và trang chi tiết.</li>
                                <li>Ảnh nền trắng, viền sản phẩm rõ, không có chữ/banner trên ảnh.</li>
                                <li>Nếu sửa mà không chọn file mới, hệ thống giữ ảnh cũ.</li>
                                <li>Tải ảnh theo từng biến thể nếu màu sắc khác nhau.</li>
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
