<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Lịch sử tồn kho"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="inventory-transactions"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid"><h3 class="mb-0">Lịch sử tồn kho</h3></div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Danh sách giao dịch kho"/>
                <jsp:param name="description" value="Theo dõi mọi thay đổi tồn kho: nhập hàng, giữ hàng, bán hàng và hủy đơn."/>
                <jsp:param name="hint" value="Lọc theo biến thể hoặc loại giao dịch để kiểm tra nguyên nhân thay đổi tồn."/>
                <jsp:param name="icon" value="bi-box-seam"/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/inventory-transactions">
                <div class="row g-3 align-items-end">
                    <div class="col-md-3">
                        <label class="form-label">Tìm kiếm</label>
                        <input class="form-control" name="keyword" value="${param.keyword}" placeholder="Sản phẩm, SKU, ghi chú">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Biến thể</label>
                        <select class="form-select" name="variantID">
                            <option value="">Tất cả</option>
                            <c:forEach var="option" items="${variantOptions}">
                                <option value="${option.id}" ${param.variantID == option.id ? 'selected' : ''}>${option.name}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Loại giao dịch</label>
                        <select class="form-select" name="type">
                            <option value="">Tất cả</option>
                            <option value="IMPORT" ${param.type == 'IMPORT' ? 'selected' : ''}>Nhập kho</option>
                            <option value="RESERVE" ${param.type == 'RESERVE' ? 'selected' : ''}>Giữ hàng</option>
                            <option value="RELEASE_RESERVE" ${param.type == 'RELEASE_RESERVE' ? 'selected' : ''}>Trả giữ hàng</option>
                            <option value="SALE" ${param.type == 'SALE' ? 'selected' : ''}>Bán hàng</option>
                            <option value="CANCEL_ORDER" ${param.type == 'CANCEL_ORDER' ? 'selected' : ''}>Hủy đơn</option>
                            <option value="ADJUSTMENT" ${param.type == 'ADJUSTMENT' ? 'selected' : ''}>Điều chỉnh</option>
                            <option value="RETURN" ${param.type == 'RETURN' ? 'selected' : ''}>Trả hàng</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Sắp xếp</label>
                        <select class="form-select" name="sort">
                            <option value="date" ${pageData.sort == 'date' ? 'selected' : ''}>Ngày</option>
                            <option value="type" ${pageData.sort == 'type' ? 'selected' : ''}>Loại</option>
                            <option value="variant" ${pageData.sort == 'variant' ? 'selected' : ''}>Biến thể</option>
                            <option value="quantity" ${pageData.sort == 'quantity' ? 'selected' : ''}>Số lượng</option>
                            <option value="stock" ${pageData.sort == 'stock' ? 'selected' : ''}>Tồn sau</option>
                        </select>
                    </div>
                    <div class="col-md-2 d-grid">
                        <button class="btn btn-primary" type="submit"><i class="bi bi-search"></i> Lọc</button>
                    </div>
                </div>
            </form>

            <div class="card content-card">
                <div class="card-header"><h3 class="card-title">Danh sách giao dịch kho</h3></div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-striped align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Thời gian</th>
                                    <th>Biến thể</th>
                                    <th>Loại</th>
                                    <th>Thay đổi</th>
                                    <th>Tồn sau</th>
                                    <th>Giá nhập</th>
                                    <th>Ghi chú</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${pageData.items}">
                                    <c:choose>
                                        <c:when test="${item.TransactionType == 'IMPORT'}"><c:set var="transactionTypeLabel" value="Nhập kho"/></c:when>
                                        <c:when test="${item.TransactionType == 'RESERVE'}"><c:set var="transactionTypeLabel" value="Giữ hàng"/></c:when>
                                        <c:when test="${item.TransactionType == 'RELEASE_RESERVE'}"><c:set var="transactionTypeLabel" value="Trả giữ hàng"/></c:when>
                                        <c:when test="${item.TransactionType == 'SALE'}"><c:set var="transactionTypeLabel" value="Bán hàng"/></c:when>
                                        <c:when test="${item.TransactionType == 'CANCEL_ORDER'}"><c:set var="transactionTypeLabel" value="Hủy đơn"/></c:when>
                                        <c:when test="${item.TransactionType == 'ADJUSTMENT'}"><c:set var="transactionTypeLabel" value="Điều chỉnh"/></c:when>
                                        <c:when test="${item.TransactionType == 'RETURN'}"><c:set var="transactionTypeLabel" value="Trả hàng"/></c:when>
                                        <c:otherwise><c:set var="transactionTypeLabel" value="${item.TransactionType}"/></c:otherwise>
                                    </c:choose>
                                    <c:choose>
                                        <c:when test="${item.Note == 'Order stock movement'}"><c:set var="transactionNoteLabel" value="Biến động kho từ đơn hàng"/></c:when>
                                        <c:when test="${empty item.Note}"><c:set var="transactionNoteLabel" value="-"/></c:when>
                                        <c:otherwise><c:set var="transactionNoteLabel" value="${item.Note}"/></c:otherwise>
                                    </c:choose>
                                    <tr>
                                        <td><fmt:formatDate value="${item.CreatedAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                        <td>
                                            <div class="fw-semibold">${item.ProductName}</div>
                                            <small class="text-secondary">${item.SKU} - ${item.VariantName}</small>
                                        </td>
                                        <td><span class="badge text-bg-secondary">${transactionTypeLabel}</span></td>
                                        <td class="${item.QuantityChange < 0 ? 'text-danger' : 'text-success'}">${item.QuantityChange}</td>
                                        <td>${item.StockAfter}<br><small class="text-secondary">Giữ: ${item.ReservedStockAfter}</small></td>
                                        <td><fmt:formatNumber value="${item.UnitCost}" type="number" maxFractionDigits="0"/> ₫</td>
                                        <td>${transactionNoteLabel}</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <c:if test="${empty pageData.items}">
                    <div class="card-body text-center text-secondary">Không có giao dịch kho phù hợp.</div>
                </c:if>
                <jsp:include page="/jsp/admin/components/pagination.jsp"/>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
