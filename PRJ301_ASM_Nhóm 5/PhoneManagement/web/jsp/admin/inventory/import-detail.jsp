<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Nhập hàng"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="imports"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid d-flex flex-column flex-md-row gap-2 justify-content-between align-items-md-center">
            <h3 class="mb-0"><i class="bi bi-box-arrow-in-down"></i> Nhập hàng</h3>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/admin/imports">
                <i class="bi bi-arrow-left"></i> Quay lại danh sách
            </a>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <div class="row g-3">
                <div class="col-lg-8">
                    <div class="card content-card mb-3">
                        <div class="card-header border-top border-info border-3">
                            <h3 class="card-title mb-0">Thông tin SKU</h3>
                        </div>
                        <div class="card-body">
                            <div class="d-flex flex-column flex-md-row gap-3 align-items-md-center mb-4">
                                <c:choose>
                                    <c:when test="${not empty inventoryVariant.ImageUrl}">
                                        <img class="admin-upload-preview" src="${pageContext.request.contextPath}/assets/client/img/${inventoryVariant.ImageUrl}" alt="${inventoryVariant.ProductName}">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="admin-upload-preview d-flex align-items-center justify-content-center bg-body-secondary">
                                            <i class="bi bi-image fs-1 text-secondary"></i>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                                <div>
                                    <h4 class="mb-1">${inventoryVariant.ProductName}</h4>
                                    <div class="text-secondary">
                                        <i class="bi bi-upc-scan"></i> SKU: <span class="fw-semibold">${inventoryVariant.SKU}</span>
                                        <span class="mx-2">|</span>
                                        Phiên bản: <span class="fw-semibold">${inventoryVariant.VariantName}</span>
                                    </div>
                                    <div class="small text-secondary mt-1">${inventoryVariant.CategoryName}${not empty inventoryVariant.BrandName ? ' - ' : ''}${inventoryVariant.BrandName}</div>
                                </div>
                            </div>

                            <div class="row g-3">
                                <div class="col-sm-6 col-xl-3">
                                    <div class="admin-inline-panel text-center h-100">
                                        <div class="text-secondary small"><i class="bi bi-boxes"></i> Số lượng</div>
                                        <div class="fs-3 fw-bold text-info">${inventoryVariant.Stock}</div>
                                    </div>
                                </div>
                                <div class="col-sm-6 col-xl-3">
                                    <div class="admin-inline-panel text-center h-100">
                                        <div class="text-secondary small"><i class="bi bi-cash-stack"></i> Giá vốn TB</div>
                                        <div class="fs-4 fw-bold text-warning"><fmt:formatNumber value="${inventoryVariant.CostPrice}" type="number" maxFractionDigits="0"/>đ</div>
                                    </div>
                                </div>
                                <div class="col-sm-6 col-xl-3">
                                    <div class="admin-inline-panel text-center h-100">
                                        <div class="text-secondary small"><i class="bi bi-tag"></i> Giá bán</div>
                                        <div class="fs-4 fw-bold text-success"><fmt:formatNumber value="${inventoryVariant.SellingPrice}" type="number" maxFractionDigits="0"/>đ</div>
                                    </div>
                                </div>
                                <div class="col-sm-6 col-xl-3">
                                    <div class="admin-inline-panel text-center h-100">
                                        <div class="text-secondary small"><i class="bi bi-graph-up-arrow"></i> % LN mong muốn</div>
                                        <div class="fs-3 fw-bold text-primary"><fmt:formatNumber value="${inventoryVariant.ProfitMarginTarget}" type="number" maxFractionDigits="2"/>%</div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="card content-card">
                        <div class="card-header">
                            <h3 class="card-title mb-0"><i class="bi bi-clock-history"></i> Lịch sử nhập</h3>
                        </div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-striped align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>Ngày nhập</th>
                                            <th>Số lượng</th>
                                            <th>Giá nhập/đơn vị</th>
                                            <th>Thành tiền</th>
                                            <th>Người nhập</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="item" items="${importHistory}">
                                            <tr>
                                                <td><fmt:formatDate value="${item.CreatedAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                                <td class="fw-semibold text-primary">${item.QuantityChange}</td>
                                                <td><fmt:formatNumber value="${item.UnitCost}" type="number" maxFractionDigits="0"/>đ</td>
                                                <td class="fw-semibold"><fmt:formatNumber value="${item.LineTotal}" type="number" maxFractionDigits="0"/>đ</td>
                                                <td><i class="bi bi-person-circle"></i> ${empty item.FullName ? 'Hệ thống' : item.FullName}</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                    <c:if test="${not empty importHistory}">
                                        <tfoot>
                                            <tr>
                                                <th>Tổng cộng</th>
                                                <th class="text-primary">${historyTotalQuantity}</th>
                                                <th>-</th>
                                                <th class="text-primary"><fmt:formatNumber value="${historyTotalAmount}" type="number" maxFractionDigits="0"/>đ</th>
                                                <th></th>
                                            </tr>
                                        </tfoot>
                                    </c:if>
                                </table>
                            </div>
                        </div>
                        <c:if test="${empty importHistory}">
                            <div class="card-body text-center text-secondary">SKU này chưa có lịch sử nhập hàng.</div>
                        </c:if>
                    </div>
                </div>

                <div class="col-lg-4">
                    <div class="card admin-form-card mb-3">
                        <div class="card-header border-top border-success border-3">
                            <h3 class="card-title mb-0"><i class="bi bi-plus-circle"></i> Nhập hàng</h3>
                        </div>
                        <form id="importForm" action="${pageContext.request.contextPath}/admin/imports/add-detail" method="post">
                            <input type="hidden" name="variantID" value="${inventoryVariant.VariantID}">
                            <div class="card-body">
                                <div class="mb-3">
                                    <label class="form-label required">% lợi nhuận mong muốn</label>
                                    <div class="input-group">
                                        <input class="form-control" id="importProfitMargin" type="number" min="0" step="0.1" name="profitMargin" value="${inventoryVariant.ProfitMarginTarget}" required>
                                        <span class="input-group-text">%</span>
                                    </div>
                                    <div class="form-text">Giá bán đề xuất = Giá vốn TB x (1 + % lợi nhuận / 100).</div>
                                </div>
                                <hr>
                                <div class="mb-3">
                                    <label class="form-label">Số lượng nhập</label>
                                    <input class="form-control" id="importQuantity" type="number" min="1" name="quantity" placeholder="Nhập số lượng...">
                                    <div class="form-text">Để trống nếu chỉ thay đổi % lợi nhuận hoặc giá bán.</div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Giá nhập/đơn vị</label>
                                    <div class="input-group">
                                        <input class="form-control" id="importUnitCost" type="number" min="0" step="1000" name="unitCost" placeholder="Nhập giá...">
                                        <span class="input-group-text">đ</span>
                                    </div>
                                    <div class="form-text">Bắt buộc nếu có số lượng nhập.</div>
                                </div>
                                <div class="admin-inline-panel text-center">
                                    <div class="text-secondary small">Thành tiền</div>
                                    <div class="fs-3 fw-bold text-success" id="importLineTotal">0đ</div>
                                </div>
                                <div class="alert alert-info mt-3 mb-3">
                                    <i class="bi bi-info-circle-fill"></i>
                                    Hệ thống sẽ tự động tính <strong>giá bán đề xuất</strong> theo giá vốn TB mới và % lợi nhuận.
                                </div>
                                <div class="admin-inline-panel">
                                    <div class="d-flex flex-column flex-md-row gap-2 align-items-md-center justify-content-between">
                                        <div>
                                            <div class="text-secondary small">Giá bán đề xuất</div>
                                            <div class="fs-4 fw-bold text-success" id="formSuggestedPrice">0đ</div>
                                        </div>
                                        <button class="btn btn-outline-primary btn-sm" id="manualPriceToggle" type="button">
                                            <i class="bi bi-pencil-square"></i> Chỉnh giá bán
                                        </button>
                                    </div>
                                    <input class="d-none" id="manualPrice" type="checkbox" name="manualPrice" ${inventoryVariant.IsPriceManual ? 'checked' : ''}>
                                    <div class="mt-3 ${inventoryVariant.IsPriceManual ? '' : 'd-none'}" id="manualPriceFields">
                                        <label class="form-label">Giá bán thủ công</label>
                                        <div class="input-group">
                                            <input class="form-control" id="manualSellingPrice" type="number" min="0" step="1000" name="manualSellingPrice" value="${inventoryVariant.IsPriceManual ? inventoryVariant.SellingPrice : ''}" placeholder="Nhập giá bán mong muốn...">
                                            <span class="input-group-text">đ</span>
                                        </div>
                                        <button class="btn btn-outline-success btn-sm mt-2" id="useSuggestedPrice" type="button">
                                            <i class="bi bi-magic"></i> Dùng giá đề xuất
                                        </button>
                                    </div>
                                </div>
                            </div>
                            <div class="card-footer d-grid gap-2">
                                <button class="btn btn-success" type="submit"><i class="bi bi-check-lg"></i> Xác nhận nhập hàng</button>
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/imports">
                                    <i class="bi bi-arrow-left"></i> Quay lại danh sách
                                </a>
                            </div>
                        </form>
                    </div>

                    <div class="card content-card">
                        <div class="card-header border-top border-warning border-3">
                            <h3 class="card-title mb-0"><i class="bi bi-calculator"></i> Dự tính sau nhập</h3>
                        </div>
                        <div class="card-body">
                            <div class="row g-3 text-center">
                                <div class="col-6">
                                    <div class="text-secondary small">Số lượng mới</div>
                                    <div class="fs-3 text-info" id="previewStock">${inventoryVariant.Stock}</div>
                                    <small class="d-block" id="previewStockDelta"></small>
                                </div>
                                <div class="col-6">
                                    <div class="text-secondary small">Giá vốn TB mới</div>
                                    <div class="fs-4 text-warning" id="previewCost"><fmt:formatNumber value="${inventoryVariant.CostPrice}" type="number" maxFractionDigits="0"/>đ</div>
                                    <small class="d-block" id="previewCostDelta"></small>
                                </div>
                                <div class="col-12 border-top pt-3">
                                    <div class="text-secondary small" id="previewPriceLabel">Giá bán mới</div>
                                    <div class="fs-3 text-success" id="previewPrice"><fmt:formatNumber value="${inventoryVariant.SellingPrice}" type="number" maxFractionDigits="0"/>đ</div>
                                    <small class="d-block" id="previewPriceDelta"></small>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<script>
    (function () {
        const currentStock = Number("${inventoryVariant.Stock}") || 0;
        const currentCost = Number("${inventoryVariant.CostPrice}") || 0;
        const currentSelling = Number("${inventoryVariant.SellingPrice}") || 0;
        const quantityInput = document.getElementById("importQuantity");
        const unitCostInput = document.getElementById("importUnitCost");
        const marginInput = document.getElementById("importProfitMargin");
        const manualPriceInput = document.getElementById("manualPrice");
        const manualPriceToggle = document.getElementById("manualPriceToggle");
        const manualPriceFields = document.getElementById("manualPriceFields");
        const manualSellingInput = document.getElementById("manualSellingPrice");
        const useSuggestedPrice = document.getElementById("useSuggestedPrice");
        const lineTotalEl = document.getElementById("importLineTotal");
        const formSuggestedPriceEl = document.getElementById("formSuggestedPrice");
        const stockEl = document.getElementById("previewStock");
        const costEl = document.getElementById("previewCost");
        const priceEl = document.getElementById("previewPrice");
        const priceLabelEl = document.getElementById("previewPriceLabel");
        const stockDeltaEl = document.getElementById("previewStockDelta");
        const costDeltaEl = document.getElementById("previewCostDelta");
        const priceDeltaEl = document.getElementById("previewPriceDelta");
        const formatMoney = (value) => Math.round(value || 0).toLocaleString("vi-VN") + "đ";
        const formatNumber = (value) => Math.round(value || 0).toLocaleString("vi-VN");
        let latestSuggestedPrice = currentSelling;

        function roundPretty(value) {
            return Math.ceil((value || 0) / 1000) * 1000;
        }

        function updateDelta(element, value, isMoney, note, positiveClass, negativeClass) {
            if (!element) {
                return;
            }
            const rounded = Math.round(value || 0);
            if (rounded === 0) {
                element.textContent = "";
                element.className = "d-block";
                return;
            }
            const positive = rounded > 0;
            const colorClass = positive ? (positiveClass || "text-success") : (negativeClass || "text-danger");
            const noteHtml = note ? '<span class="text-secondary ms-1">(' + note + ')</span>' : '';
            element.className = "d-block " + colorClass;
            element.innerHTML = '<i class="bi ' + (positive ? 'bi-arrow-up' : 'bi-arrow-down') + '"></i> '
                    + (positive ? '+' : '-') + (isMoney ? formatMoney(Math.abs(rounded)) : formatNumber(Math.abs(rounded))) + noteHtml;
        }

        function setManualMode(enabled, seedWithSuggested) {
            manualPriceInput.checked = enabled;
            manualPriceFields.classList.toggle("d-none", !enabled);
            manualSellingInput.required = enabled;
            if (enabled && seedWithSuggested) {
                manualSellingInput.value = roundPretty(latestSuggestedPrice);
            }
            updatePreview();
        }

        function updatePreview() {
            const quantity = quantityInput.value.trim() === "" ? 0 : Math.max(0, Number(quantityInput.value) || 0);
            const unitCost = Math.max(0, Number(unitCostInput.value) || 0);
            const margin = Math.max(0, Number(marginInput.value) || 0);
            const hasQuantity = quantity > 0;
            const newStock = currentStock + quantity;
            const newCost = hasQuantity && newStock > 0
                ? ((currentStock * currentCost) + (quantity * unitCost)) / newStock
                : currentCost;
            const suggestedPrice = newCost * (1 + margin / 100);
            const finalPrice = manualPriceInput.checked
                ? Math.max(0, Number(manualSellingInput.value) || 0)
                : suggestedPrice;
            latestSuggestedPrice = suggestedPrice;
            unitCostInput.required = hasQuantity;
            lineTotalEl.textContent = formatMoney(quantity * unitCost);
            stockEl.textContent = newStock.toLocaleString("vi-VN");
            costEl.textContent = formatMoney(newCost);
            formSuggestedPriceEl.textContent = formatMoney(suggestedPrice);
            priceEl.textContent = formatMoney(finalPrice);
            priceLabelEl.textContent = manualPriceInput.checked ? "Giá bán mới (chỉnh tay)" : "Giá bán mới";
            updateDelta(stockDeltaEl, quantity, false, "so với tồn hiện tại");
            updateDelta(costDeltaEl, newCost - currentCost, true, "so với giá vốn hiện tại", "text-danger", "text-success");
            updateDelta(priceDeltaEl, finalPrice - currentSelling, true, "so với giá đang bán");
        }

        [quantityInput, unitCostInput, marginInput, manualSellingInput].forEach((input) => {
            if (input) {
                input.addEventListener("input", updatePreview);
            }
        });
        manualPriceToggle.addEventListener("click", function () {
            setManualMode(true, true);
            manualSellingInput.focus();
        });
        useSuggestedPrice.addEventListener("click", function () {
            manualSellingInput.value = "";
            setManualMode(false, false);
        });
        manualPriceInput.addEventListener("change", function () {
            setManualMode(manualPriceInput.checked, false);
        });
        if (manualPriceInput.checked) {
            manualSellingInput.required = true;
        }
        updatePreview();
    })();
</script>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
