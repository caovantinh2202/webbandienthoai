<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${empty importReceipt ? 'Tạo phiếu nhập' : 'Sửa phiếu nhập'}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="imports"/>
</jsp:include>
<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <h3 class="mb-0"><i class="bi bi-box-arrow-in-down"></i> ${empty importReceipt ? 'Tạo phiếu nhập' : 'Sửa phiếu nhập'}</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/imports">Quay lại danh sách</a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card admin-form-card">
                        <div class="card-header border-top border-primary border-3"><h3 class="card-title">Thông tin phiếu nhập</h3></div>
                        <form action="${pageContext.request.contextPath}/admin/imports/save" method="post">
                            <div class="card-body">
                                <input type="hidden" name="id" value="${importReceipt.ImportReceiptID}">
                                <div class="mb-3">
                                    <label class="form-label required">Nhà cung cấp</label>
                                    <select class="form-select" name="supplierID" required ${not empty importReceipt && importReceipt.Status != 'Draft' ? 'disabled' : ''}>
                                        <c:forEach var="option" items="${supplierOptions}">
                                            <option value="${option.id}" ${importReceipt.SupplierID == option.id ? 'selected' : ''}>${option.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Mã phiếu</label>
                                    <input class="form-control" name="receiptCode" value="${importReceipt.ReceiptCode}" placeholder="Để trống để tự tạo" ${not empty importReceipt && importReceipt.Status != 'Draft' ? 'disabled' : ''}>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Ghi chú</label>
                                    <textarea class="form-control" name="note" rows="4" ${not empty importReceipt && importReceipt.Status != 'Draft' ? 'disabled' : ''}>${importReceipt.Note}</textarea>
                                </div>
                            </div>
                            <div class="card-footer d-flex gap-2">
                                <c:if test="${empty importReceipt || importReceipt.Status == 'Draft'}">
                                    <button class="btn btn-primary" type="submit"><i class="bi bi-save"></i> Lưu phiếu nhập</button>
                                </c:if>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/imports">Hủy</a>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card admin-guide-card">
                        <div class="card-header border-top border-warning border-3"><h3 class="card-title"><i class="bi bi-lightbulb"></i> Gợi ý</h3></div>
                        <div class="card-body">
                            <ul class="mb-0">
                                <li>Lưu phiếu ở trạng thái Nháp trước.</li>
                                <li>Vào chi tiết phiếu để thêm từng dòng hàng nhập.</li>
                                <li>Bấm Hoàn tất nhập kho mới cộng tồn và tính lại giá vốn.</li>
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
