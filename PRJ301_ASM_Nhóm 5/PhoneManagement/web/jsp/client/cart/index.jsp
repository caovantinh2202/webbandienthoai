<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Giỏ hàng"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="cart"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Giỏ hàng</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.3s">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
        <li class="breadcrumb-item active text-white">Giỏ hàng</li>
    </ol>
</div>

<div class="container-fluid py-5 client-page-content">
    <div class="container py-5">
        <c:if test="${not empty cartMessage}">
            <div class="d-none" data-client-toast-message="${fn:escapeXml(cartMessage)}" data-client-toast-type="success"></div>
        </c:if>
        <c:if test="${not empty cartError}">
            <div class="d-none" data-client-toast-message="${fn:escapeXml(cartError)}" data-client-toast-type="error"></div>
        </c:if>
        <c:choose>
            <c:when test="${cart.totalQuantity == 0}">
                <div class="text-center py-5 wow fadeInUp" data-wow-delay="0.1s">
                    <i class="fas fa-shopping-cart fa-4x text-primary mb-4"></i>
                    <h3>Giỏ hàng của bạn đang trống</h3>
                    <a href="${pageContext.request.contextPath}/products" class="btn btn-primary rounded-pill px-4 py-3 mt-3">Tiếp tục mua hàng</a>
                </div>
            </c:when>
            <c:otherwise>
                <c:set var="selectedCartItemIDsCsv" value="${empty selectedCartItemIDsCsv ? '' : selectedCartItemIDsCsv}"/>
                <c:set var="hasPreferredCartSelection" value="${not empty selectedCartItemID || not empty selectedCartItemIDsCsv}"/>
                <div class="row g-4 align-items-start cart-page-layout">
                    <div class="col-xl-9 col-lg-8">
                        <div class="table-responsive cart-items-panel wow fadeInUp" data-wow-delay="0.1s">
                            <div class="cart-selection-bar">
                                <label class="cart-select-all">
                                    <input id="cartSelectAll" class="form-check-input" type="checkbox" ${hasPreferredCartSelection ? '' : 'checked'}>
                                    <span>Chọn tất cả</span>
                                </label>
                                <span id="cartSelectedCount" class="text-muted"></span>
                            </div>
                            <table class="table align-middle cart-items-table">
                                <thead>
                                    <tr>
                                        <th>Sản phẩm</th>
                                        <th>SKU</th>
                                        <th>Đơn giá</th>
                                        <th style="width: 118px;">Số lượng</th>
                                        <th>Thành tiền</th>
                                        <th></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="item" items="${cart.items}">
                                        <c:set var="cartItemToken" value=",${item.cartItemID},"/>
                                        <tr>
                                            <td>
                                                <div class="cart-product-cell">
                                                    <label class="cart-item-check">
                                                        <input class="form-check-input cart-select-item" type="checkbox" value="${item.cartItemID}"
                                                               data-line-total="${item.lineTotal}"
                                                               data-original-line-total="${item.originalLineTotal}"
                                                               data-unit-price="${item.unitPrice}"
                                                               data-original-unit-price="${item.originalUnitPrice}"
                                                               ${!hasPreferredCartSelection || item.cartItemID == selectedCartItemID || fn:contains(selectedCartItemIDsCsv, cartItemToken) ? 'checked' : ''} aria-label="Chọn ${item.productName}">
                                                    </label>
                                                    <img src="${pageContext.request.contextPath}/assets/client/img/${item.imageUrl}" class="cart-thumb" alt="${item.productName}">
                                                    <div>
                                                        <a class="cart-product-link" href="${pageContext.request.contextPath}/product-detail?id=${item.productID}&amp;variantID=${item.variantID}">${item.productName}</a>
                                                        <small class="cart-product-variant">${item.variantName}</small>
                                                        <c:if test="${item.quantity > item.stock || item.stock <= 0}">
                                                            <small class="d-block text-danger">Tồn kho hiện tại không đủ, vui lòng cập nhật số lượng.</small>
                                                        </c:if>
                                                    </div>
                                                </div>
                                            </td>
                                            <td class="cart-sku">${item.sku}</td>
                                            <td class="cart-money">
                                                <span class="cart-price-stack">
                                                    <c:if test="${item.promotionApplied}">
                                                        <del><fmt:formatNumber value="${item.originalUnitPrice}" type="number" maxFractionDigits="0"/> ₫</del>
                                                    </c:if>
                                                    <strong><fmt:formatNumber value="${item.unitPrice}" type="number" maxFractionDigits="0"/> ₫</strong>
                                                </span>
                                            </td>
                                            <td>
                                                <form action="${pageContext.request.contextPath}/cart" method="post" class="cart-quantity-form">
                                                    <input type="hidden" name="action" value="update">
                                                    <input type="hidden" name="cartItemID" value="${item.cartItemID}">
                                                    <input name="quantity" type="number" min="1" max="${item.stock}" class="form-control form-control-sm" value="${item.quantity}" data-cart-quantity>
                                                </form>
                                                <small class="text-muted">Còn ${item.stock}</small>
                                            </td>
                                            <td class="cart-money">
                                                <span class="cart-price-stack" data-line-total-cell="${item.cartItemID}">
                                                    <del class="${item.promotionApplied ? '' : 'd-none'}" data-original-line-total-text>
                                                        <fmt:formatNumber value="${item.originalLineTotal}" type="number" maxFractionDigits="0"/> ₫
                                                    </del>
                                                    <strong data-effective-line-total-text><fmt:formatNumber value="${item.lineTotal}" type="number" maxFractionDigits="0"/> ₫</strong>
                                                </span>
                                            </td>
                                            <td>
                                                <form action="${pageContext.request.contextPath}/cart" method="post">
                                                    <input type="hidden" name="action" value="remove">
                                                    <input type="hidden" name="cartItemID" value="${item.cartItemID}">
                                                    <button class="btn btn-md rounded-circle bg-light border cart-remove-button" type="submit">
                                                        <i class="fa fa-times"></i>
                                                    </button>
                                                </form>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                    <div class="col-xl-3 col-lg-4">
                        <div class="cart-summary-card wow fadeInUp" data-wow-delay="0.2s">
                            <div class="p-4">
                                <h2 class="cart-summary-title mb-4">Tổng giỏ hàng</h2>
                                <div class="cart-summary-row">
                                    <span>Tổng tiền hàng</span>
                                    <strong id="cartSelectedOriginalSubtotal"><fmt:formatNumber value="${cart.originalSubtotal}" type="number" maxFractionDigits="0"/> ₫</strong>
                                </div>
                                <div class="cart-summary-row cart-summary-discount ${cart.promotionSavings > 0 ? '' : 'd-none'}" id="cartPromotionDiscountRow">
                                    <span>Tiết kiệm</span>
                                    <strong id="cartPromotionDiscount">-<fmt:formatNumber value="${cart.promotionSavings}" type="number" maxFractionDigits="0"/> ₫</strong>
                                </div>
                                <div class="cart-summary-row total">
                                    <span>Tạm tính</span>
                                    <strong id="cartSelectedTotal"><fmt:formatNumber value="${cart.subtotal}" type="number" maxFractionDigits="0"/> ₫</strong>
                                </div>
                                <a id="cartCheckoutButton" class="btn cart-checkout-button" href="${pageContext.request.contextPath}/checkout" data-base-url="${pageContext.request.contextPath}/checkout">Thanh toán</a>
                            </div>
                        </div>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>

<script>
document.addEventListener('DOMContentLoaded', function () {
    const selectAll = document.getElementById('cartSelectAll');
    const items = Array.from(document.querySelectorAll('.cart-select-item'));
    const originalSubtotalText = document.getElementById('cartSelectedOriginalSubtotal');
    const totalText = document.getElementById('cartSelectedTotal');
    const promotionDiscountRow = document.getElementById('cartPromotionDiscountRow');
    const promotionDiscountText = document.getElementById('cartPromotionDiscount');
    const countText = document.getElementById('cartSelectedCount');
    const checkoutButton = document.getElementById('cartCheckoutButton');
    const updateTimers = new Map();
    if (!items.length || !checkoutButton) {
        return;
    }

    const formatMoney = value => new Intl.NumberFormat('vi-VN').format(Math.max(0, Number(value || 0))) + ' ₫';
    const formActionUrl = form => new URL(form.getAttribute('action') || window.location.href, window.location.origin).toString();

    function cartItemCheckbox(cartItemID) {
        return items.find(item => item.value === String(cartItemID));
    }

    function setRowTotal(cartItemID, lineTotal, originalLineTotal) {
        const checkbox = cartItemCheckbox(cartItemID);
        if (checkbox) {
            checkbox.dataset.lineTotal = String(Math.max(0, Number(lineTotal || 0)));
            checkbox.dataset.originalLineTotal = String(Math.max(0, Number(originalLineTotal || lineTotal || 0)));
        }
        const cell = document.querySelector('[data-line-total-cell="' + cartItemID + '"]');
        if (cell) {
            const originalText = cell.querySelector('[data-original-line-total-text]');
            const effectiveText = cell.querySelector('[data-effective-line-total-text]');
            const originalValue = Math.max(0, Number(originalLineTotal || lineTotal || 0));
            const effectiveValue = Math.max(0, Number(lineTotal || 0));
            if (originalText) {
                originalText.textContent = formatMoney(originalValue);
                originalText.classList.toggle('d-none', originalValue <= effectiveValue);
            }
            if (effectiveText) {
                effectiveText.textContent = formatMoney(effectiveValue);
            }
        }
    }

    function clampQuantity(input) {
        const min = Number(input.min || 1);
        const max = Number(input.max || 0);
        let quantity = Number(input.value || min);
        if (!Number.isFinite(quantity) || quantity < min) {
            quantity = min;
        }
        if (max > 0 && quantity > max) {
            quantity = max;
        }
        input.value = String(quantity);
        return quantity;
    }

    function updateRowPreview(input) {
        const form = input.closest('.cart-quantity-form');
        const cartItemID = form?.elements.cartItemID?.value || '';
        const checkbox = cartItemCheckbox(cartItemID);
        if (!cartItemID || !checkbox) {
            return;
        }
        const quantity = clampQuantity(input);
        const lineTotal = Number(checkbox.dataset.unitPrice || 0) * quantity;
        const originalLineTotal = Number(checkbox.dataset.originalUnitPrice || checkbox.dataset.unitPrice || 0) * quantity;
        setRowTotal(cartItemID, lineTotal, originalLineTotal);
        updateSelection();
    }

    function saveQuantity(form) {
        const input = form.querySelector('[data-cart-quantity]');
        const button = form.querySelector('button[type="submit"]');
        const cartItemID = form.elements.cartItemID?.value || '';
        if (!input || !cartItemID) {
            return;
        }
        clampQuantity(input);
        if (button) {
            button.disabled = true;
            button.classList.add('is-saving');
        }
        fetch(formActionUrl(form), {
            method: 'POST',
            credentials: 'include',
            headers: {
                'X-Requested-With': 'XMLHttpRequest',
                'Accept': 'application/json'
            },
            body: new URLSearchParams(new FormData(form))
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error('Không cập nhật được giỏ hàng.');
                }
                return response.json();
            })
            .then(data => {
                if (!data.success) {
                    throw new Error(data.message || 'Không cập nhật được giỏ hàng.');
                }
                input.value = String(data.quantity || input.value);
                setRowTotal(cartItemID, data.lineTotal, data.originalLineTotal);
                updateSelection();
            })
            .catch(() => {
                updateRowPreview(input);
            })
            .finally(() => {
                if (button) {
                    button.disabled = false;
                    button.classList.remove('is-saving');
                }
            });
    }

    function scheduleQuantityUpdate(input) {
        const form = input.closest('.cart-quantity-form');
        if (!form) {
            return;
        }
        const cartItemID = form.elements.cartItemID?.value || '';
        updateRowPreview(input);
        if (updateTimers.has(cartItemID)) {
            window.clearTimeout(updateTimers.get(cartItemID));
        }
        updateTimers.set(cartItemID, window.setTimeout(function () {
            saveQuantity(form);
            updateTimers.delete(cartItemID);
        }, 450));
    }

    function updateSelection() {
        const selected = items.filter(item => item.checked);
        const total = selected.reduce((sum, item) => sum + Number(item.dataset.lineTotal || 0), 0);
        const originalTotal = selected.reduce((sum, item) => sum + Number(item.dataset.originalLineTotal || item.dataset.lineTotal || 0), 0);
        const promotionSavings = Math.max(0, originalTotal - total);
        const selectedIDs = selected.map(item => item.value);
        if (originalSubtotalText) {
            originalSubtotalText.textContent = formatMoney(originalTotal);
        }
        if (promotionDiscountRow && promotionDiscountText) {
            promotionDiscountRow.classList.toggle('d-none', promotionSavings <= 0);
            promotionDiscountText.textContent = '-' + formatMoney(promotionSavings);
        }
        if (totalText) {
            totalText.textContent = formatMoney(total);
        }
        if (countText) {
            countText.textContent = selected.length + '/' + items.length + ' sản phẩm được chọn';
        }
        if (selectAll) {
            selectAll.checked = selected.length === items.length;
            selectAll.indeterminate = selected.length > 0 && selected.length < items.length;
        }
        if (selectedIDs.length) {
            checkoutButton.classList.remove('disabled');
            checkoutButton.removeAttribute('aria-disabled');
            checkoutButton.href = checkoutButton.dataset.baseUrl + '?items=' + encodeURIComponent(selectedIDs.join(','));
        } else {
            checkoutButton.classList.add('disabled');
            checkoutButton.setAttribute('aria-disabled', 'true');
            checkoutButton.href = 'javascript:void(0)';
        }
    }

    selectAll?.addEventListener('change', function () {
        items.forEach(item => {
            item.checked = selectAll.checked;
        });
        updateSelection();
    });
    items.forEach(item => item.addEventListener('change', updateSelection));
    document.querySelectorAll('.cart-quantity-form').forEach(form => {
        const input = form.querySelector('[data-cart-quantity]');
        if (!input) {
            return;
        }
        input.addEventListener('input', function () {
            scheduleQuantityUpdate(input);
        });
        input.addEventListener('change', function () {
            scheduleQuantityUpdate(input);
        });
        form.addEventListener('submit', function (event) {
            event.preventDefault();
            saveQuantity(form);
        });
    });
    updateSelection();
});
</script>
