<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty product ? 'Thêm sản phẩm mới' : 'Sửa sản phẩm'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="products"/>
</jsp:include>

<c:set var="productID" value="${product.ProductID}"/>
<c:set var="hasProduct" value="${not empty product}"/>
<c:set var="activeTab" value="${empty activeProductTab ? 'info' : activeProductTab}"/>

<main class="app-main">
    <div class="app-content">
        <div class="container-fluid">
            <div class="d-flex flex-column flex-md-row gap-2 justify-content-between align-items-md-center mb-3">
                <div>
                    <h4 class="mb-1">${empty product ? 'Thêm sản phẩm mới' : product.ProductName}</h4>
                    <div class="text-secondary small">Hoàn thiện sản phẩm theo luồng: thông tin, biến thể, ảnh, thông số rồi bật bán.</div>
                </div>
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/products">
                    <i class="bi bi-arrow-left"></i> Quay lại danh sách
                </a>
            </div>

            <div class="card content-card admin-product-editor">
                <div class="card-header p-0">
                    <ul class="nav nav-tabs admin-product-tabs" role="tablist">
                        <li class="nav-item" role="presentation">
                            <button class="nav-link ${activeTab == 'info' ? 'active' : ''}" id="product-info-tab" data-bs-toggle="tab" data-bs-target="#product-info" type="button" role="tab">
                                <i class="bi bi-info-circle"></i> Thông tin
                            </button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link ${activeTab == 'variants' ? 'active' : ''} ${!hasProduct ? 'disabled' : ''}" id="product-variants-tab" data-bs-toggle="tab" data-bs-target="#product-variants" type="button" role="tab" ${!hasProduct ? 'disabled' : ''}>
                                <i class="bi bi-diagram-3"></i> Biến thể
                            </button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link ${activeTab == 'images' ? 'active' : ''} ${!hasProduct ? 'disabled' : ''}" id="product-images-tab" data-bs-toggle="tab" data-bs-target="#product-images" type="button" role="tab" ${!hasProduct ? 'disabled' : ''}>
                                <i class="bi bi-images"></i> Ảnh
                            </button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link ${activeTab == 'specs' ? 'active' : ''} ${!hasProduct ? 'disabled' : ''}" id="product-specs-tab" data-bs-toggle="tab" data-bs-target="#product-specs" type="button" role="tab" ${!hasProduct ? 'disabled' : ''}>
                                <i class="bi bi-card-checklist"></i> Thông số
                            </button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link ${activeTab == 'complete' ? 'active' : ''} ${!hasProduct ? 'disabled' : ''}" id="product-complete-tab" data-bs-toggle="tab" data-bs-target="#product-complete" type="button" role="tab" ${!hasProduct ? 'disabled' : ''}>
                                <i class="bi bi-check2-circle"></i> Hoàn thiện
                            </button>
                        </li>
                    </ul>
                </div>

                <div class="card-body">
                    <c:if test="${!hasProduct}">
                        <div class="alert alert-info d-flex align-items-center gap-2">
                            <i class="bi bi-info-circle"></i>
                            <span>Lưu thông tin cơ bản trước, sau đó hệ thống sẽ mở các tab biến thể, ảnh và thông số cho sản phẩm này.</span>
                        </div>
                    </c:if>

                    <div class="tab-content">
                        <div class="tab-pane fade ${activeTab == 'info' || !hasProduct ? 'show active' : ''}" id="product-info" role="tabpanel" aria-labelledby="product-info-tab">
                            <form action="${pageContext.request.contextPath}/admin/products/save" method="post">
                                <input type="hidden" name="returnTo" value="product">
                                <input type="hidden" name="tab" value="${hasProduct ? 'info' : 'variants'}">
                                <input type="hidden" name="id" value="${product.ProductID}">

                                <div class="row g-3">
                                    <div class="col-lg-8">
                                        <div class="admin-inline-panel">
                                            <div class="mb-3">
                                                <label class="form-label required">Tên sản phẩm</label>
                                                <input class="form-control" name="productName" value="${product.ProductName}" placeholder="Ví dụ: iPhone 15 Pro Max" required>
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label">Mô tả ngắn</label>
                                                <textarea class="form-control" name="shortDescription" rows="2" placeholder="Mô tả nhanh để hiển thị ở danh sách">${product.ShortDescription}</textarea>
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label">Mô tả chi tiết</label>
                                                <textarea class="form-control" name="description" rows="6" placeholder="Nhập mô tả chi tiết về sản phẩm">${product.Description}</textarea>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="col-lg-4">
                                        <div class="admin-inline-panel">
                                            <div class="mb-3">
                                                <label class="form-label required">Danh mục</label>
                                                <select class="form-select" name="categoryID" required>
                                                    <c:forEach var="option" items="${categoryOptions}">
                                                        <option value="${option.id}" ${product.CategoryID == option.id ? 'selected' : ''}>${option.name}</option>
                                                    </c:forEach>
                                                </select>
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label">Thương hiệu</label>
                                                <select class="form-select" name="brandID">
                                                    <option value="">Không chọn</option>
                                                    <c:forEach var="option" items="${brandOptions}">
                                                        <option value="${option.id}" ${product.BrandID == option.id ? 'selected' : ''}>${option.name}</option>
                                                    </c:forEach>
                                                </select>
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label">Slug</label>
                                                <input class="form-control" name="slug" value="${product.Slug}" placeholder="Để trống để tự tạo">
                                            </div>
                                            <div class="d-grid gap-2">
                                                <div class="form-check form-switch">
                                                    <input class="form-check-input" type="checkbox" name="active" id="productActive" ${empty product || product.IsActive ? 'checked' : ''}>
                                                    <label class="form-check-label" for="productActive">Đang bán</label>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <div class="d-flex gap-2 mt-3">
                                    <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu sản phẩm</button>
                                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/products">Hủy</a>
                                </div>
                            </form>
                        </div>

                        <c:if test="${hasProduct}">
                            <div class="tab-pane fade ${activeTab == 'variants' ? 'show active' : ''}" id="product-variants" role="tabpanel" aria-labelledby="product-variants-tab">
                                <div class="admin-inline-panel mb-3">
                                    <div class="mb-3">
                                        <h5 class="mb-1">Thêm biến thể</h5>
                                        <div class="text-secondary small">Biến thể là phiên bản bán của sản phẩm. Tồn kho và giá vốn chuẩn sẽ được cập nhật ở màn Nhập kho.</div>
                                    </div>
                                    <ul class="nav nav-pills admin-variant-mode-tabs mb-3" role="tablist">
                                        <li class="nav-item" role="presentation">
                                            <button class="nav-link active" id="variant-single-mode-tab" data-bs-toggle="pill" data-bs-target="#variant-single-mode" type="button" role="tab">
                                                <i class="bi bi-plus-circle"></i> Thêm 1 biến thể
                                            </button>
                                        </li>
                                        <li class="nav-item" role="presentation">
                                            <button class="nav-link" id="variant-matrix-mode-tab" data-bs-toggle="pill" data-bs-target="#variant-matrix-mode" type="button" role="tab">
                                                <i class="bi bi-grid-3x3-gap"></i> Tạo từ thuộc tính
                                            </button>
                                        </li>
                                    </ul>

                                    <div class="tab-content">
                                        <div class="tab-pane fade show active" id="variant-single-mode" role="tabpanel" aria-labelledby="variant-single-mode-tab">
                                            <form action="${pageContext.request.contextPath}/admin/variants/save" method="post">
                                                <input type="hidden" name="returnTo" value="product">
                                                <input type="hidden" name="tab" value="variants">
                                                <input type="hidden" name="productID" value="${productID}">
                                                <input type="hidden" name="costPrice" value="0">
                                                <input type="hidden" name="profitMarginTarget" value="0">
                                                <input type="hidden" name="sellingPrice" value="0">
                                                <input type="hidden" name="reorderLevel" value="0">
                                                <div class="row g-3">
                                                    <div class="col-md-3">
                                                        <label class="form-label required">SKU</label>
                                                        <input class="form-control" name="sku" placeholder="VD: IP15-128-BLK" maxlength="100" required>
                                                    </div>
                                                    <div class="col-md-6">
                                                        <label class="form-label required">Tên biến thể</label>
                                                        <input class="form-control" name="variantName" placeholder="VD: 128GB - Đen" required>
                                                    </div>
                                                    <div class="col-md-3 d-flex align-items-end">
                                                        <div class="form-check form-switch">
                                                            <input class="form-check-input" type="checkbox" name="active" id="newVariantActive" checked>
                                                            <label class="form-check-label" for="newVariantActive">Đang bán</label>
                                                        </div>
                                                    </div>
                                                    <c:forEach var="group" items="${attributeGroups}">
                                                        <div class="col-md-3">
                                                            <label class="form-label">${group.AttributeName}</label>
                                                            <select class="form-select" name="attribute_${group.AttributeID}">
                                                                <option value="">Không chọn</option>
                                                                <c:forEach var="value" items="${group.values}">
                                                                    <option value="${value.AttributeValueID}">${value.ValueName}</option>
                                                                </c:forEach>
                                                            </select>
                                                        </div>
                                                    </c:forEach>
                                                    <c:if test="${empty attributeGroups}">
                                                        <div class="col-12">
                                                            <div class="alert alert-warning mb-0">
                                                                Danh mục của sản phẩm này chưa được gán thuộc tính biến thể. Bạn vẫn có thể tạo biến thể thường bằng SKU và tên biến thể.
                                                            </div>
                                                        </div>
                                                    </c:if>
                                                </div>
                                                <button class="btn btn-primary mt-3" type="submit"><i class="bi bi-plus-circle"></i> Thêm biến thể</button>
                                            </form>
                                        </div>

                                        <div class="tab-pane fade" id="variant-matrix-mode" role="tabpanel" aria-labelledby="variant-matrix-mode-tab">
                                            <form action="${pageContext.request.contextPath}/admin/variants/generate" method="post" data-variant-matrix-form>
                                                <input type="hidden" name="returnTo" value="product">
                                                <input type="hidden" name="tab" value="variants">
                                                <input type="hidden" name="productID" value="${productID}">
                                                <input type="hidden" name="profitMarginTarget" value="0">
                                                <input type="hidden" name="sellingPrice" value="0">
                                                <div class="row g-3 mb-3">
                                                    <div class="col-md-6">
                                                        <label class="form-label required">Tiền tố SKU</label>
                                                        <input class="form-control" name="skuPrefix" placeholder="VD: IP15" maxlength="40" required data-matrix-sku-prefix>
                                                    </div>
                                                    <div class="col-md-6 d-flex align-items-end">
                                                        <div class="form-check form-switch">
                                                            <input class="form-check-input" type="checkbox" name="active" id="matrixVariantActive" checked>
                                                            <label class="form-check-label" for="matrixVariantActive">Tạo ở trạng thái đang bán</label>
                                                        </div>
                                                    </div>
                                                </div>
                                                <div class="admin-variant-matrix">
                                                    <c:forEach var="group" items="${attributeGroups}">
                                                        <div class="admin-variant-matrix-group" data-matrix-group data-attribute-name="${group.AttributeName}">
                                                            <div class="fw-semibold mb-2">${group.AttributeName}</div>
                                                            <div class="admin-variant-matrix-values">
                                                                <c:forEach var="value" items="${group.values}">
                                                                    <label class="form-check">
                                                                        <input class="form-check-input" type="checkbox" name="matrix_attribute_${group.AttributeID}" value="${value.AttributeValueID}" data-value-name="${value.ValueName}">
                                                                        <span class="form-check-label">${value.ValueName}</span>
                                                                    </label>
                                                                </c:forEach>
                                                            </div>
                                                        </div>
                                                    </c:forEach>
                                                </div>
                                                <c:if test="${empty attributeGroups}">
                                                    <div class="alert alert-warning mb-3">
                                                        Danh mục của sản phẩm này chưa được gán thuộc tính, nên chưa thể tạo hàng loạt biến thể từ thuộc tính.
                                                    </div>
                                                </c:if>
                                                <div class="admin-variant-matrix-preview mt-3" data-variant-matrix-preview>
                                                    <div class="text-secondary">Chọn thuộc tính để xem các biến thể sẽ được tạo.</div>
                                                </div>
                                                <button class="btn btn-primary mt-3" type="submit"><i class="bi bi-grid-3x3-gap"></i> Tạo biến thể</button>
                                            </form>
                                        </div>
                                    </div>
                                </div>

                                <div class="admin-inline-panel">
                                    <div class="d-flex flex-column flex-lg-row justify-content-between gap-2 mb-3">
                                        <div>
                                            <h5 class="mb-1">Biến thể hiện có</h5>
                                            <div class="text-secondary small">Sửa nhanh SKU, tên, trạng thái và thuộc tính. Tồn kho, giá vốn và giá bán được cập nhật ở Nhập kho.</div>
                                        </div>
                                    </div>
                                    <div class="table-responsive">
                                    <table class="table table-striped align-middle admin-variant-table">
                                        <thead><tr><th>Biến thể</th><th>Thuộc tính</th><th>Kho</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
                                        <tbody>
                                            <c:forEach var="item" items="${productVariants}">
                                                <c:set var="selectedAttributes" value="${variantAttributeSelections[item.VariantID]}"/>
                                                <tr>
                                                    <td class="admin-variant-name-cell">
                                                        <form id="variantQuickForm${item.VariantID}" action="${pageContext.request.contextPath}/admin/variants/quick-save" method="post"
                                                              data-variant-quick-form data-product-name="${product.ProductName}">
                                                            <input type="hidden" name="returnTo" value="product">
                                                            <input type="hidden" name="tab" value="variants">
                                                            <input type="hidden" name="id" value="${item.VariantID}">
                                                            <input type="hidden" name="productID" value="${productID}">
                                                            <label class="form-label small mb-1">Tên biến thể</label>
                                                            <input class="form-control form-control-sm fw-semibold" name="variantName" value="${item.VariantName}" required data-variant-name-input>
                                                            <label class="form-label small mt-2 mb-1">SKU</label>
                                                            <input class="form-control form-control-sm" name="sku" value="${item.SKU}" required data-variant-sku-input>
                                                        </form>
                                                    </td>
                                                    <td class="admin-variant-attributes-cell">
                                                        <div class="admin-variant-attribute-grid">
                                                            <c:forEach var="group" items="${attributeGroups}">
                                                                <label class="small">
                                                                    <span>${group.AttributeName}</span>
                                                                    <select class="form-select form-select-sm" form="variantQuickForm${item.VariantID}" name="attribute_${group.AttributeID}">
                                                                        <option value="">Không chọn</option>
                                                                        <c:forEach var="value" items="${group.values}">
                                                                            <option value="${value.AttributeValueID}" data-value-name="${value.ValueName}" ${selectedAttributes[group.AttributeID] == value.AttributeValueID ? 'selected' : ''}>${value.ValueName}</option>
                                                                        </c:forEach>
                                                                    </select>
                                                                </label>
                                                            </c:forEach>
                                                        </div>
                                                    </td>
                                                    <td>${item.Stock}<br><small class="text-secondary">Giữ: ${item.ReservedStock}</small></td>
                                                    <td>
                                                        <div class="form-check form-switch">
                                                            <input class="form-check-input" form="variantQuickForm${item.VariantID}" type="checkbox" name="active" id="variantActive${item.VariantID}" ${item.IsActive ? 'checked' : ''}>
                                                            <label class="form-check-label" for="variantActive${item.VariantID}">${item.IsActive ? 'Đang bán' : 'Tạm ẩn'}</label>
                                                        </div>
                                                    </td>
                                                    <td class="text-end table-actions">
                                                        <button class="btn btn-sm btn-outline-primary" form="variantQuickForm${item.VariantID}" type="submit" title="Cập nhật biến thể"><i class="bi bi-save"></i> Cập nhật</button>
                                                        <form class="d-inline" action="${pageContext.request.contextPath}/admin/variants/delete" method="post" onsubmit="return confirm('Xóa biến thể này?')">
                                                            <input type="hidden" name="returnTo" value="product">
                                                            <input type="hidden" name="tab" value="variants">
                                                            <input type="hidden" name="productID" value="${productID}">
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
                                <c:if test="${empty productVariants}">
                                    <div class="text-center text-secondary py-4">Sản phẩm chưa có biến thể.</div>
                                </c:if>
                            </div>

                            <div class="tab-pane fade ${activeTab == 'images' ? 'show active' : ''}" id="product-images" role="tabpanel" aria-labelledby="product-images-tab">
                                <div class="admin-inline-panel mb-3">
                                    <h5 class="mb-1">Upload ảnh sản phẩm</h5>
                                    <div class="text-secondary small mb-3">Có thể chọn nhiều ảnh cùng lúc. Ảnh đầu tiên sẽ thành ảnh chính nếu bật tùy chọn bên dưới.</div>
                                    <form action="${pageContext.request.contextPath}/admin/product-images/save" method="post" enctype="multipart/form-data">
                                        <input type="hidden" name="returnTo" value="product">
                                        <input type="hidden" name="tab" value="images">
                                        <input type="hidden" name="productID" value="${productID}">
                                        <div class="row g-3">
                                            <div class="col-md-5">
                                                <label class="form-label required">Ảnh sản phẩm</label>
                                                <input class="form-control" type="file" name="imageFiles" accept=".jpg,.jpeg,.png,.gif,.webp" multiple required data-admin-image-preview-input>
                                                <div class="form-text">Khuyến nghị ảnh vuông 1200x1200px, nền trắng, sản phẩm chiếm khoảng 80-90% khung. JPG/PNG/WEBP, tối đa 2MB mỗi ảnh.</div>
                                            </div>
                                            <div class="col-md-3">
                                                <label class="form-label">Gán biến thể</label>
                                                <select class="form-select" name="variantID">
                                                    <option value="">Ảnh chung</option>
                                                    <c:forEach var="option" items="${variantOptions}">
                                                        <option value="${option.id}">${option.name}</option>
                                                    </c:forEach>
                                                </select>
                                            </div>
                                            <div class="col-md-2">
                                                <label class="form-label">Thứ tự từ</label>
                                                <input class="form-control" type="number" name="displayOrder" value="0">
                                            </div>
                                            <div class="col-md-2">
                                                <label class="form-label">Trạng thái</label>
                                                <div class="d-grid gap-1">
                                                    <div class="form-check form-switch">
                                                        <input class="form-check-input" type="checkbox" name="main" id="newMainImage">
                                                        <label class="form-check-label" for="newMainImage">Ảnh chính</label>
                                                    </div>
                                                    <div class="form-check form-switch">
                                                        <input class="form-check-input" type="checkbox" name="active" id="newImageActive" checked>
                                                        <label class="form-check-label" for="newImageActive">Đang hiện</label>
                                                    </div>
                                                </div>
                                            </div>
                                            <div class="col-12">
                                                <label class="form-label">Mô tả ảnh</label>
                                                <input class="form-control" name="altText" value="${product.ProductName}" placeholder="Mô tả ảnh">
                                            </div>
                                        </div>
                                        <div class="admin-upload-preview-panel mt-3" data-admin-image-preview-panel hidden>
                                            <div class="fw-semibold mb-2">Ảnh xem trước</div>
                                            <div class="admin-product-image-preview-grid" data-admin-image-preview-grid></div>
                                        </div>
                                        <button class="btn btn-primary mt-3" type="submit"><i class="bi bi-upload"></i> Upload ảnh</button>
                                    </form>
                                </div>

                                <div class="admin-product-image-grid">
                                    <c:forEach var="image" items="${productImages}">
                                        <div class="admin-product-image-item">
                                            <img src="${pageContext.request.contextPath}/assets/client/img/${image.ImageUrl}" alt="${image.AltText}"
                                                 onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/client/img/product-1.png';">
                                            <div class="admin-image-meta">
                                                <div class="fw-semibold text-truncate" title="${image.AltText}">${empty image.AltText ? product.ProductName : image.AltText}</div>
                                                <div class="d-flex flex-wrap gap-2 mt-2">
                                                    <span class="badge text-bg-light border">${empty image.VariantID ? 'Ảnh chung' : image.VariantName}</span>
                                                    <span class="badge text-bg-light border">Thứ tự ${image.DisplayOrder}</span>
                                                    <c:if test="${image.IsMain}"><span class="badge text-bg-primary">Ảnh chính</span></c:if>
                                                    <span class="badge ${image.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">${image.IsActive ? 'Đang hiện' : 'Tạm ẩn'}</span>
                                                </div>
                                            </div>
                                            <div class="d-flex gap-2 mt-2">
                                                <a class="btn btn-sm btn-outline-primary flex-fill"
                                                   href="${pageContext.request.contextPath}/admin/product-images/edit?id=${image.ImageID}&amp;productID=${productID}&amp;returnTo=product&amp;tab=images">
                                                    <i class="bi bi-pencil"></i> Sửa ảnh
                                                </a>
                                                <form action="${pageContext.request.contextPath}/admin/product-images/delete" method="post" onsubmit="return confirm('Xóa ảnh này?')" class="m-0 flex-fill">
                                                    <input type="hidden" name="returnTo" value="product">
                                                    <input type="hidden" name="tab" value="images">
                                                    <input type="hidden" name="productID" value="${productID}">
                                                    <input type="hidden" name="id" value="${image.ImageID}">
                                                    <button class="btn btn-sm btn-outline-danger w-100" type="submit"><i class="bi bi-trash"></i> Xóa ảnh</button>
                                                </form>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                                <c:if test="${empty productImages}">
                                    <div class="text-center text-secondary py-4">Sản phẩm chưa có ảnh.</div>
                                </c:if>
                            </div>

                            <div class="tab-pane fade ${activeTab == 'specs' ? 'show active' : ''}" id="product-specs" role="tabpanel" aria-labelledby="product-specs-tab">
                                <div class="admin-inline-panel mb-3">
                                    <h5 class="mb-1">Thêm thông số riêng</h5>
                                    <div class="text-secondary small mb-3">Nhập theo từng dòng: nhóm, tên thông số, giá trị và thứ tự hiển thị. Có thể gõ mới hoặc chọn lại dữ liệu đã dùng.</div>
                                    <datalist id="specGroupOptions">
                                        <c:forEach var="spec" items="${productSpecifications}">
                                            <c:if test="${not empty spec.SpecGroup}"><option value="${spec.SpecGroup}"></option></c:if>
                                        </c:forEach>
                                    </datalist>
                                    <datalist id="specNameOptions">
                                        <c:forEach var="spec" items="${productSpecifications}">
                                            <c:if test="${not empty spec.SpecName}"><option value="${spec.SpecName}"></option></c:if>
                                        </c:forEach>
                                    </datalist>

                                    <div class="admin-spec-table">
                                        <div class="admin-spec-table-head">
                                            <span>Nhóm</span>
                                            <span>Thông số</span>
                                            <span>Giá trị</span>
                                            <span>Thứ tự</span>
                                            <span>Thao tác</span>
                                        </div>
                                        <form class="admin-spec-table-row admin-spec-table-row-new" action="${pageContext.request.contextPath}/admin/specifications/save" method="post">
                                            <input type="hidden" name="returnTo" value="product">
                                            <input type="hidden" name="tab" value="specs">
                                            <input type="hidden" name="productID" value="${productID}">
                                            <input class="form-control form-control-sm" name="specGroup" list="specGroupOptions" placeholder="VD: Màn hình">
                                            <input class="form-control form-control-sm" name="specName" list="specNameOptions" placeholder="VD: Kích thước" required>
                                            <input class="form-control form-control-sm" name="specValue" placeholder="VD: 6.7 inch" required>
                                            <input class="form-control form-control-sm" type="number" name="displayOrder" value="0">
                                            <button class="btn btn-primary btn-sm" type="submit"><i class="bi bi-plus-circle"></i> Thêm dòng</button>
                                        </form>
                                        <c:forEach var="spec" items="${productSpecifications}">
                                            <form class="admin-spec-table-row" action="${pageContext.request.contextPath}/admin/specifications/save" method="post">
                                                <input type="hidden" name="returnTo" value="product">
                                                <input type="hidden" name="tab" value="specs">
                                                <input type="hidden" name="id" value="${spec.SpecificationID}">
                                                <input type="hidden" name="productID" value="${productID}">
                                                <input class="form-control form-control-sm" name="specGroup" list="specGroupOptions" value="${spec.SpecGroup}">
                                                <input class="form-control form-control-sm" name="specName" list="specNameOptions" value="${spec.SpecName}" required>
                                                <input class="form-control form-control-sm" name="specValue" value="${spec.SpecValue}" required>
                                                <input class="form-control form-control-sm" type="number" name="displayOrder" value="${spec.DisplayOrder}">
                                                <div class="admin-spec-actions">
                                                    <button class="btn btn-sm btn-outline-primary" type="submit"><i class="bi bi-save"></i> Cập nhật</button>
                                                    <button class="btn btn-sm btn-outline-danger" type="submit" formaction="${pageContext.request.contextPath}/admin/specifications/delete" formmethod="post" formnovalidate onclick="return confirm('Xóa thông số này?')"><i class="bi bi-trash"></i> Xóa</button>
                                                </div>
                                            </form>
                                        </c:forEach>
                                    </div>
                                </div>
                                <c:if test="${empty productSpecifications}">
                                    <div class="text-center text-secondary py-4">Sản phẩm chưa có thông số kỹ thuật.</div>
                                </c:if>
                            </div>

                            <div class="tab-pane fade ${activeTab == 'complete' ? 'show active' : ''}" id="product-complete" role="tabpanel" aria-labelledby="product-complete-tab">
                                <div class="row g-3">
                                    <div class="col-lg-7">
                                        <div class="admin-inline-panel">
                                            <h5 class="mb-3">Checklist trước khi đẩy lên client</h5>
                                            <div class="admin-completion-list">
                                                <div class="admin-completion-item ${productCompletion.VariantCount > 0 ? 'is-done' : ''}">
                                                    <i class="bi ${productCompletion.VariantCount > 0 ? 'bi-check-circle-fill' : 'bi-exclamation-circle'}"></i>
                                                    <div><strong>Biến thể</strong><span>${productCompletion.VariantCount} biến thể</span></div>
                                                </div>
                                                <div class="admin-completion-item ${productCompletion.PricedVariantCount > 0 ? 'is-done' : ''}">
                                                    <i class="bi ${productCompletion.PricedVariantCount > 0 ? 'bi-check-circle-fill' : 'bi-exclamation-circle'}"></i>
                                                    <div><strong>Giá bán</strong><span>${productCompletion.PricedVariantCount} biến thể đang bán có giá</span></div>
                                                </div>
                                                <div class="admin-completion-item ${productCompletion.MainImageCount > 0 ? 'is-done' : ''}">
                                                    <i class="bi ${productCompletion.MainImageCount > 0 ? 'bi-check-circle-fill' : 'bi-exclamation-circle'}"></i>
                                                    <div><strong>Ảnh chính</strong><span>${productCompletion.ImageCount} ảnh, ${productCompletion.MainImageCount} ảnh chính</span></div>
                                                </div>
                                                <div class="admin-completion-item ${productCompletion.SpecCount > 0 ? 'is-done' : ''}">
                                                    <i class="bi ${productCompletion.SpecCount > 0 ? 'bi-check-circle-fill' : 'bi-exclamation-circle'}"></i>
                                                    <div><strong>Thông số</strong><span>${productCompletion.SpecCount} dòng thông số</span></div>
                                                </div>
                                                <div class="admin-completion-item ${product.IsActive ? 'is-done' : ''}">
                                                    <i class="bi ${product.IsActive ? 'bi-check-circle-fill' : 'bi-eye-slash'}"></i>
                                                    <div><strong>Trạng thái</strong><span>${product.IsActive ? 'Đang bán trên client' : 'Đang tạm ẩn'}</span></div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="col-lg-5">
                                        <div class="admin-inline-panel">
                                            <h5 class="mb-3">Bật/tắt hiển thị</h5>
                                            <form action="${pageContext.request.contextPath}/admin/products/save" method="post">
                                                <input type="hidden" name="returnTo" value="product">
                                                <input type="hidden" name="tab" value="complete">
                                                <input type="hidden" name="id" value="${product.ProductID}">
                                                <input type="hidden" name="productName" value="${product.ProductName}">
                                                <input type="hidden" name="shortDescription" value="${product.ShortDescription}">
                                                <input type="hidden" name="description" value="${product.Description}">
                                                <input type="hidden" name="categoryID" value="${product.CategoryID}">
                                                <input type="hidden" name="brandID" value="${product.BrandID}">
                                                <input type="hidden" name="slug" value="${product.Slug}">
                                                <input type="hidden" name="warrantyMonths" value="${product.WarrantyMonths}">
                                                <div class="form-check form-switch mb-3">
                                                    <input class="form-check-input" type="checkbox" name="active" id="completeProductActive" ${product.IsActive ? 'checked' : ''}>
                                                    <label class="form-check-label" for="completeProductActive">Đang bán trên client</label>
                                                </div>
                                                <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Cập nhật trạng thái</button>
                                            </form>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<div class="modal fade" id="adminImagePreviewModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-xl">
        <div class="modal-content admin-image-preview-modal">
            <div class="modal-header">
                <h5 class="modal-title" data-admin-image-preview-title>Ảnh xem trước</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
            </div>
            <div class="modal-body">
                <img src="" alt="" data-admin-image-preview-full>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
<script>
(() => {
    const input = document.querySelector('[data-admin-image-preview-input]');
    const panel = document.querySelector('[data-admin-image-preview-panel]');
    const grid = document.querySelector('[data-admin-image-preview-grid]');
    const modalElement = document.getElementById('adminImagePreviewModal');
    const modalTitle = modalElement?.querySelector('[data-admin-image-preview-title]');
    const modalImage = modalElement?.querySelector('[data-admin-image-preview-full]');
    const previewModal = modalElement && window.bootstrap ? new bootstrap.Modal(modalElement) : null;
    if (!input || !panel || !grid) {
        return;
    }

    let previewUrls = [];

    const formatSize = (bytes) => {
        if (!bytes) {
            return '0 KB';
        }
        if (bytes < 1024 * 1024) {
            return Math.max(1, Math.round(bytes / 1024)) + ' KB';
        }
        return (bytes / 1024 / 1024).toFixed(1) + ' MB';
    };

    const clearPreview = () => {
        previewUrls.forEach((url) => URL.revokeObjectURL(url));
        previewUrls = [];
        grid.innerHTML = '';
    };

    const openFullPreview = (url, fileName) => {
        if (modalImage && modalTitle && previewModal) {
            modalImage.src = url;
            modalImage.alt = fileName;
            modalTitle.textContent = fileName || 'Ảnh xem trước';
            previewModal.show();
            return;
        }
        window.open(url, '_blank', 'noopener');
    };

    input.addEventListener('change', () => {
        clearPreview();
        const files = Array.from(input.files || []);
        panel.hidden = files.length === 0;

        files.forEach((file) => {
            const card = document.createElement('div');
            card.className = 'admin-product-image-preview-card';

            if (file.type.startsWith('image/')) {
                const previewButton = document.createElement('button');
                previewButton.type = 'button';
                previewButton.className = 'admin-product-image-preview-button';

                const image = document.createElement('img');
                const url = URL.createObjectURL(file);
                previewUrls.push(url);
                image.src = url;
                image.alt = file.name;

                previewButton.appendChild(image);
                previewButton.addEventListener('click', () => openFullPreview(url, file.name));
                card.appendChild(previewButton);
            }

            const name = document.createElement('strong');
            name.className = 'd-block text-truncate';
            name.title = file.name;
            name.textContent = file.name;

            const size = document.createElement('span');
            size.textContent = formatSize(file.size);

            card.appendChild(name);
            card.appendChild(size);
            grid.appendChild(card);
        });
    });
})();

(() => {
    const form = document.querySelector('[data-variant-matrix-form]');
    if (!form) {
        return;
    }
    const preview = form.querySelector('[data-variant-matrix-preview]');
    const skuPrefixInput = form.querySelector('[data-matrix-sku-prefix]');
    const groups = Array.from(form.querySelectorAll('[data-matrix-group]'));
    const checkboxes = Array.from(form.querySelectorAll('input[type="checkbox"][name^="matrix_attribute_"]'));

    const normalizeSkuPart = (value) => {
        return (value || '')
                .normalize('NFD')
                .replace(/[\u0300-\u036f]/g, '')
                .replace(/đ/g, 'd')
                .replace(/Đ/g, 'D')
                .toUpperCase()
                .replace(/[^A-Z0-9]+/g, '-')
                .replace(/^-+|-+$/g, '');
    };

    const selectedGroups = () => groups.map(group => {
        const values = Array.from(group.querySelectorAll('input[type="checkbox"]:checked')).map(input => ({
            name: input.dataset.valueName || '',
            sku: normalizeSkuPart(input.dataset.valueName || '')
        }));
        return {
            name: group.dataset.attributeName || '',
            values
        };
    }).filter(group => group.values.length > 0);

    const buildCombinations = (selected, index, current, result) => {
        if (index >= selected.length) {
            result.push(current.slice());
            return;
        }
        selected[index].values.forEach(value => {
            current.push(value);
            buildCombinations(selected, index + 1, current, result);
            current.pop();
        });
    };

    const renderPreview = () => {
        const selected = selectedGroups();
        const combinations = [];
        buildCombinations(selected, 0, [], combinations);
        if (!preview) {
            return;
        }
        if (combinations.length === 0) {
            preview.innerHTML = '<div class="text-secondary">Chọn thuộc tính để xem các biến thể sẽ được tạo.</div>';
            return;
        }
        const prefix = normalizeSkuPart(skuPrefixInput?.value || '');
        const rows = combinations.slice(0, 24).map(combo => {
            const name = combo.map(item => item.name).join(' - ');
            const skuSuffix = combo.map(item => item.sku).filter(Boolean).join('-');
            const sku = (prefix ? prefix + (skuSuffix ? '-' + skuSuffix : '') : skuSuffix).slice(0, 100);
            return '<tr><td>' + name + '</td><td><code>' + sku + '</code></td></tr>';
        }).join('');
        const more = combinations.length > 24 ? '<div class="text-secondary small mt-2">Còn ' + (combinations.length - 24) + ' biến thể khác chưa hiển thị trong preview.</div>' : '';
        preview.innerHTML = '<div class="fw-semibold mb-2">Sẽ tạo ' + combinations.length + ' biến thể</div>'
                + '<div class="table-responsive"><table class="table table-sm align-middle mb-0">'
                + '<thead><tr><th>Tên biến thể</th><th>SKU dự kiến</th></tr></thead><tbody>'
                + rows + '</tbody></table></div>' + more;
    };

    checkboxes.forEach(checkbox => checkbox.addEventListener('change', () => {
        checkboxes.forEach(item => item.setCustomValidity(''));
        renderPreview();
    }));
    skuPrefixInput?.addEventListener('input', renderPreview);
    form.addEventListener('submit', event => {
        if (!checkboxes.some(checkbox => checkbox.checked)) {
            event.preventDefault();
            const firstCheckbox = checkboxes[0];
            firstCheckbox?.setCustomValidity('Vui lòng chọn ít nhất một giá trị thuộc tính.');
            firstCheckbox?.reportValidity();
        }
    });
    renderPreview();
})();

(() => {
    const forms = Array.from(document.querySelectorAll('[data-variant-quick-form]'));
    if (!forms.length) {
        return;
    }

    const normalizeSkuPart = (value) => {
        return String(value || '')
                .normalize('NFD')
                .replace(/[\u0300-\u036f]/g, '')
                .replace(/đ/g, 'd')
                .replace(/Đ/g, 'D')
                .toUpperCase()
                .replace(/[^A-Z0-9]+/g, '-')
                .replace(/^-+|-+$/g, '');
    };

    const productPrefix = (productName) => {
        const normalized = normalizeSkuPart(productName);
        const tokens = normalized.split('-').filter(Boolean);
        const compact = tokens.map(token => /\d/.test(token) ? token : token.charAt(0)).join('');
        return (compact || normalized).slice(0, 18);
    };

    forms.forEach(form => {
        const nameInput = form.querySelector('[data-variant-name-input]');
        const skuInput = form.querySelector('[data-variant-sku-input]');
        const selects = Array.from(document.querySelectorAll('select[form="' + form.id + '"][name^="attribute_"]'));
        if (!nameInput || !skuInput || !selects.length) {
            return;
        }

        const selectedValues = () => selects.map(select => {
            const option = select.selectedOptions[0];
            if (!option || !option.value) {
                return '';
            }
            return option.dataset.valueName || option.textContent.trim();
        }).filter(Boolean);

        const suggest = () => {
            const values = selectedValues();
            if (!values.length) {
                return;
            }
            const suggestedName = values.join(' - ');
            const suggestedSku = [productPrefix(form.dataset.productName), ...values.map(normalizeSkuPart)]
                    .filter(Boolean)
                    .join('-')
                    .slice(0, 100);
            nameInput.value = suggestedName;
            skuInput.value = suggestedSku;
        };

        selects.forEach(select => select.addEventListener('change', suggest));
    });
})();
</script>
