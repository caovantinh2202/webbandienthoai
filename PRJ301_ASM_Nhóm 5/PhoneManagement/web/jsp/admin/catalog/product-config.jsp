<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Cấu hình sản phẩm"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="product-config"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid">
            <h3 class="mb-0"><i class="bi bi-sliders"></i> Cấu hình sản phẩm</h3>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Danh sách thuộc tính"/>
                <jsp:param name="description" value="Tạo thuộc tính, thêm giá trị, rồi gán thuộc tính đó cho danh mục cần dùng."/>
                <jsp:param name="hint" value="Mỗi thuộc tính là một điểm cấu hình độc lập cho biến thể sản phẩm."/>
                <jsp:param name="icon" value="bi-sliders"/>
                <jsp:param name="addUrl" value="/admin/product-config/attribute/new"/>
                <jsp:param name="addLabel" value="Thêm thuộc tính mới"/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/product-config">
                <div class="row g-3 align-items-end">
                    <div class="col-md-4">
                        <label class="form-label">Tìm kiếm</label>
                        <input class="form-control" name="keyword" value="${param.keyword}" placeholder="Tên thuộc tính, mô tả">
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Trạng thái</label>
                        <select class="form-select" name="status">
                            <option value="">Tất cả</option>
                            <option value="1" ${param.status == '1' ? 'selected' : ''}>Đang dùng</option>
                            <option value="0" ${param.status == '0' ? 'selected' : ''}>Tạm tắt</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Sắp xếp</label>
                        <select class="form-select" name="sort">
                            <option value="name" ${empty param.sort || param.sort == 'name' ? 'selected' : ''}>Tên</option>
                            <option value="values" ${param.sort == 'values' ? 'selected' : ''}>Số giá trị</option>
                            <option value="categories" ${param.sort == 'categories' ? 'selected' : ''}>Số danh mục</option>
                            <option value="status" ${param.sort == 'status' ? 'selected' : ''}>Trạng thái</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Chiều</label>
                        <select class="form-select" name="direction">
                            <option value="asc" ${param.direction != 'desc' ? 'selected' : ''}>Tăng dần</option>
                            <option value="desc" ${param.direction == 'desc' ? 'selected' : ''}>Giảm dần</option>
                        </select>
                    </div>
                    <div class="col-md-2 d-grid">
                        <button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button>
                    </div>
                </div>
            </form>

            <c:if test="${not empty attributesMissingValues}">
                <div class="alert alert-warning d-flex gap-2 align-items-start">
                    <i class="bi bi-exclamation-triangle-fill mt-1"></i>
                    <div>
                        <div class="fw-semibold">Một số thuộc tính đang dùng chưa có giá trị.</div>
                        <div class="small">Hãy bấm <strong>Giá trị</strong> ở dòng thuộc tính để thêm option trước khi dùng cho biến thể.</div>
                    </div>
                </div>
            </c:if>

            <div class="card content-card">
                <div class="card-header">
                    <h3 class="card-title mb-0">Thuộc tính biến thể</h3>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Tên thuộc tính</th>
                                    <th>Mô tả</th>
                                    <th>Số giá trị</th>
                                    <th>Danh mục đã gán</th>
                                    <th>Trạng thái</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageData.items}">
                                    <tr>
                                        <td class="fw-semibold">${item.AttributeName}</td>
                                        <td class="text-body">${empty item.Description ? 'Chưa có mô tả' : item.Description}</td>
                                        <td><span class="badge text-bg-light">${item.ValueCount} giá trị</span></td>
                                        <td><span class="badge text-bg-light">${item.CategoryCount} danh mục</span></td>
                                        <td>
                                            <span class="badge ${item.IsActive ? 'text-bg-success' : 'text-bg-secondary'}">
                                                ${item.IsActive ? 'Đang dùng' : 'Tạm tắt'}
                                            </span>
                                        </td>
                                        <td class="text-end table-actions">
                                            <a class="btn btn-sm btn-outline-info" href="${pageContext.request.contextPath}/admin/product-config/values?attributeID=${item.AttributeID}">
                                                <i class="bi bi-list-ul"></i> Giá trị
                                            </a>
                                            <a class="btn btn-sm btn-outline-success" href="${pageContext.request.contextPath}/admin/product-config/categories?attributeID=${item.AttributeID}">
                                                <i class="bi bi-link-45deg"></i> Gán DM
                                            </a>
                                            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/product-config/attribute/edit?id=${item.AttributeID}" title="Sửa thuộc tính">
                                                <i class="bi bi-pencil"></i>
                                            </a>
                                            <form class="d-inline" action="${pageContext.request.contextPath}/admin/attributes/delete" method="post" onsubmit="return confirm('Xóa thuộc tính này?')">
                                                <input type="hidden" name="returnTo" value="config">
                                                <input type="hidden" name="id" value="${item.AttributeID}">
                                                <button class="btn btn-sm btn-outline-danger" type="submit" title="Xóa thuộc tính"><i class="bi bi-trash"></i></button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <c:if test="${empty pageData.items}">
                    <div class="card-body text-center text-secondary">Chưa có thuộc tính phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
