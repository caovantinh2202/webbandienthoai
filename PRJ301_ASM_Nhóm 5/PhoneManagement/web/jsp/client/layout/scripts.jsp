<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <script src="${pageContext.request.contextPath}/assets/client/vendor/jquery/jquery-3.6.4.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/client/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/client/lib/easing/easing.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/client/lib/wow/wow.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/client/lib/owlcarousel/owl.carousel.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/client/lib/lightbox/js/lightbox.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/client/js/electro-main.js?v=20260702-2"></script>
    <script src="${pageContext.request.contextPath}/assets/client/js/support-widget.js?v=20260711-restore-product-chat-4"></script>
    <script>
        (function () {
            const contextPath = '${pageContext.request.contextPath}';
            const compareStorageKey = 'auraCompareProducts';
            const compareClosedStorageKey = 'auraCompareTrayClosed';
            const compareDetailFlowKey = 'auraCompareDetailFlow';
            let toastStack;

            function setupCategoryDropdownClose() {
                try {
                    const categoryNav = document.querySelector('.client-category-nav');
                    const categoryPanel = document.getElementById('allCat');
                    if (!categoryNav || !categoryPanel || !window.bootstrap || !window.bootstrap.Collapse) {
                        return;
                    }
                    const collapse = window.bootstrap.Collapse.getInstance(categoryPanel)
                        || new window.bootstrap.Collapse(categoryPanel, {toggle: false});
                    document.addEventListener('click', event => {
                        if (!categoryPanel.classList.contains('show') && !categoryPanel.classList.contains('collapsing')) {
                            return;
                        }
                        if (categoryNav.contains(event.target)) {
                            return;
                        }
                        collapse.hide();
                    });
                    document.addEventListener('keydown', event => {
                        if (event.key === 'Escape') {
                            collapse.hide();
                        }
                    });
                } catch (error) {
                    if (window.console && window.console.warn) {
                        window.console.warn('Không khởi tạo được menu danh mục.', error);
                    }
                }
            }

            setupCategoryDropdownClose();

            function showClientToast(message, error, type) {
                if (!toastStack) {
                    toastStack = document.createElement('div');
                    toastStack.className = 'client-toast-stack';
                    document.body.appendChild(toastStack);
                }
                const toast = document.createElement('div');
                const noIcon = type === 'compare-success' || type === 'compare-neutral';
                toast.className = 'client-toast' + (error ? ' error' : '') + (type ? ' ' + type : '') + (noIcon ? ' no-icon' : '');
                const icon = error ? 'fa-exclamation-circle' : (type === 'success' ? 'fa-check-circle' : 'fa-heart');
                toast.innerHTML = (noIcon ? '' : '<i class="fa ' + icon + '"></i>') + '<span></span>';
                toast.querySelector('span').textContent = message || 'Đã cập nhật.';
                toastStack.appendChild(toast);
                window.setTimeout(() => toast.classList.add('show'), 10);
                window.setTimeout(() => {
                    toast.classList.remove('show');
                    window.setTimeout(() => toast.remove(), 220);
                }, 2200);
            }

            window.showClientToast = showClientToast;
            document.querySelectorAll('[data-client-toast-message]').forEach(item => {
                const type = item.dataset.clientToastType || 'success';
                showClientToast(item.dataset.clientToastMessage || 'Đã cập nhật.', type === 'error', type);
                item.remove();
            });

            function formActionUrl(form) {
                const rawAction = form.getAttribute('action') || '';
                return new URL(rawAction || window.location.href, window.location.origin).toString();
            }

            function updateWishlistButton(button, wishlisted) {
                if (!button) {
                    return;
                }
                const icon = button.querySelector('i.fa-heart');
                if (icon) {
                    icon.classList.toggle('fas', wishlisted);
                    icon.classList.toggle('far', !wishlisted);
                }
                if (button.dataset.wishlistCard === 'true') {
                    button.classList.toggle('active', wishlisted);
                    button.title = wishlisted ? 'Bỏ yêu thích' : 'Thêm yêu thích';
                    const label = button.querySelector('span');
                    if (label && button.classList.contains('product-detail-action-link')) {
                        label.textContent = wishlisted ? 'Đã yêu thích' : 'Yêu thích';
                    }
                    return;
                }
                if (button.dataset.wishlistDetail === 'true') {
                    button.classList.toggle('btn-primary', wishlisted);
                    button.classList.toggle('btn-outline-primary', !wishlisted);
                    button.innerHTML = '<i class="fa fa-heart me-2"></i>' + (wishlisted ? 'Đã yêu thích' : 'Thêm vào yêu thích');
                }
            }

            function updateWishlistForms(productID, wishlisted) {
                document.querySelectorAll('.wishlist-toggle-form').forEach(item => {
                    const input = item.querySelector('input[name="productID"]');
                    const button = item.querySelector('button[type="submit"]');
                    const formProductID = (input && input.value ? input.value : item.dataset.productId || button?.dataset.productId || '').trim();
                    if (formProductID === productID) {
                        updateWishlistButton(button, wishlisted);
                    }
                });
            }

            function productIDFromUrl(url) {
                try {
                    return new URL(url, window.location.origin).searchParams.get('id') || '';
                } catch (error) {
                    return '';
                }
            }

            function resolveWishlistProductID(form, button) {
                const productInput = form.elements.productID || form.querySelector('input[name="productID"]');
                const idInput = form.elements.id || form.querySelector('input[name="id"]');
                let productID = productInput && productInput.value ? productInput.value.trim() : '';
                if (!productID && idInput && idInput.value) {
                    productID = idInput.value.trim();
                }
                if (!productID) {
                    productID = form.dataset.productId || (button ? button.dataset.productId || button.getAttribute('data-product-id') : '') || '';
                }
                if (!productID) {
                    const holder = form.closest('[data-product-id]');
                    productID = holder ? holder.dataset.productId || '' : '';
                }
                if (!productID) {
                    const scope = form.closest('.product-item, .home-mini-product, .client-wishlist-row, .col-lg-7') || document;
                    const detailLink = scope.querySelector('a[href*="product-detail?id="], a[href*="product-detail%3Fid%3D"]');
                    productID = detailLink ? productIDFromUrl(detailLink.href) : '';
                }
                if (!productID && button) {
                    const compareSibling = button.closest('.product-detail-quick-actions')?.querySelector('.compare-toggle-button');
                    productID = compareSibling ? (compareSibling.dataset.compareId || '') : '';
                }
                if (!productID) {
                    productID = new URLSearchParams(window.location.search).get('id') || '';
                }
                if (productInput && productID) {
                    productInput.value = productID;
                }
                if (idInput && productID) {
                    idInput.value = productID;
                }
                return productID;
            }

            function formatVnd(value) {
                const number = Number(value || 0);
                return new Intl.NumberFormat('vi-VN').format(number) + ' ₫';
            }

            function updateCartHeader(itemCount, totalAmount) {
                const cartLink = document.querySelector('a[href="' + contextPath + '/cart"]');
                const total = document.querySelector('[data-cart-total]');
                if (total) {
                    total.textContent = formatVnd(totalAmount);
                }
                if (!cartLink) {
                    return;
                }
                let badge = cartLink.querySelector('[data-cart-count]');
                const safeCount = Number(itemCount || 0);
                if (safeCount > 0) {
                    if (!badge) {
                        badge = document.createElement('span');
                        badge.className = 'client-nav-badge client-nav-badge-cart';
                        badge.dataset.cartCount = 'true';
                        cartLink.appendChild(badge);
                    }
                    badge.textContent = safeCount;
                } else if (badge) {
                    badge.remove();
                }
            }

            function readCompareProducts() {
                try {
                    const products = JSON.parse(localStorage.getItem(compareStorageKey) || '[]');
                    return Array.isArray(products) ? products.filter(item => item && item.id) : [];
                } catch (error) {
                    return [];
                }
            }

            function saveCompareProducts(products) {
                localStorage.setItem(compareStorageKey, JSON.stringify(products.slice(0, 3)));
            }

            function productFromCompareButton(button) {
                return {
                    id: button.dataset.compareId || '',
                    name: button.dataset.compareName || 'Sản phẩm',
                    image: button.dataset.compareImage || 'product-1.png',
                    price: button.dataset.comparePrice || '0',
                    oldPrice: button.dataset.compareOldPrice || '0',
                    url: button.dataset.compareUrl || '#'
                };
            }

            function ensureCompareTray() {
                let tray = document.querySelector('[data-compare-tray]');
                if (tray) {
                    return tray;
                }
                tray = document.createElement('div');
                tray.className = 'compare-tray';
                tray.dataset.compareTray = 'true';
                tray.innerHTML =
                    '<div class="compare-tray-slots" data-compare-slots></div>' +
                    '<div class="compare-tray-actions">' +
                    '  <span data-compare-count>Đã chọn 0 sản phẩm</span>' +
                    '  <button type="button" class="btn btn-light compare-clear-button" data-compare-clear>Thu gọn</button>' +
                    '  <button type="button" class="btn compare-submit-button" data-compare-submit>So sánh</button>' +
                    '</div>';
                document.body.appendChild(tray);
                tray.querySelector('[data-compare-clear]').addEventListener('click', () => {
                    localStorage.setItem(compareClosedStorageKey, 'true');
                    tray.classList.remove('show');
                });
                tray.querySelector('[data-compare-submit]').addEventListener('click', () => {
                    const products = readCompareProducts();
                    if (products.length < 2) {
                        showClientToast('Vui lòng chọn ít nhất 2 sản phẩm để so sánh.', true);
                        return;
                    }
                    window.location.href = contextPath + '/compare?ids=' + products.map(item => item.id).join(',');
                });
                return tray;
            }

            function renderCompareTray() {
                const products = readCompareProducts();
                const tray = ensureCompareTray();
                const slots = tray.querySelector('[data-compare-slots]');
                const count = tray.querySelector('[data-compare-count]');
                slots.innerHTML = '';
                products.forEach(product => {
                    const slot = document.createElement('div');
                    slot.className = 'compare-tray-slot';
                    slot.innerHTML =
                        '<img src="' + contextPath + '/assets/client/img/' + product.image + '" alt="">' +
                        '<div><strong></strong><small></small></div>' +
                        '<button type="button" aria-label="Bỏ sản phẩm"><i class="fa fa-times"></i></button>';
                    slot.querySelector('strong').textContent = product.name;
                    slot.querySelector('small').textContent = formatVnd(product.price);
                    slot.querySelector('button').addEventListener('click', () => {
                        const nextProducts = readCompareProducts().filter(item => item.id !== product.id);
                        saveCompareProducts(nextProducts);
                        renderCompareTray();
                    });
                    slots.appendChild(slot);
                });
                for (let index = products.length; index < 3; index++) {
                    const empty = document.createElement('a');
                    empty.className = 'compare-tray-empty';
                    empty.href = contextPath + '/products';
                    empty.innerHTML = '<i class="fa fa-plus"></i><span>Chọn sản phẩm so sánh</span>';
                    slots.appendChild(empty);
                }
                count.textContent = 'Đã chọn ' + products.length + ' sản phẩm';
                const trayClosed = localStorage.getItem(compareClosedStorageKey) === 'true';
                tray.classList.toggle('show', products.length > 0 && !trayClosed);
            }

            document.addEventListener('click', event => {
                const button = event.target.closest('.compare-toggle-button');
                if (!button) {
                    return;
                }
                event.preventDefault();
                const product = productFromCompareButton(button);
                if (!product.id) {
                    showClientToast('Không tìm thấy sản phẩm cần so sánh.', true);
                    return;
                }
                const products = readCompareProducts();
                if (products.some(item => item.id === product.id)) {
                    localStorage.removeItem(compareClosedStorageKey);
                    showClientToast('Sản phẩm đã có trong danh sách so sánh.', false, 'compare-neutral');
                    renderCompareTray();
                    return;
                }
                if (products.length >= 3) {
                    showClientToast('Bạn chỉ có thể so sánh tối đa 3 sản phẩm.', true);
                    renderCompareTray();
                    return;
                }
                products.push(product);
                saveCompareProducts(products);
                localStorage.removeItem(compareClosedStorageKey);
                showClientToast('Đã thêm sản phẩm vào so sánh.', false, 'compare-success');
                renderCompareTray();
            });

            document.querySelectorAll('.client-search-category-option').forEach(option => {
                option.addEventListener('click', () => {
                    const wrapper = option.closest('.client-search-category');
                    if (!wrapper) {
                        return;
                    }
                    const input = wrapper.querySelector('.client-search-category-input');
                    const label = wrapper.querySelector('.client-search-selected-label');
                    const selectedIcon = wrapper.querySelector('.client-search-selected-icon');
                    const optionIcon = option.querySelector('i');
                    if (input) {
                        input.value = option.dataset.categoryId || '';
                    }
                    if (label) {
                        label.textContent = option.dataset.categoryName || 'Tất cả danh mục';
                    }
                    if (selectedIcon && optionIcon) {
                        selectedIcon.innerHTML = '<i class="' + optionIcon.className + '"></i>';
                    }
                });
            });

            document.addEventListener('submit', event => {
                const form = event.target.closest('.wishlist-toggle-form');
                if (!form) {
                    return;
                }
                event.preventDefault();
                const button = form.querySelector('button[type="submit"]');
                const productID = resolveWishlistProductID(form, button);
                if (!productID) {
                    showClientToast('Không tìm thấy sản phẩm cần cập nhật.', true);
                    return;
                }
                const formData = new URLSearchParams(new FormData(form));
                formData.set('productID', productID);
                formData.set('id', productID);
                if (button) {
                    button.disabled = true;
                }
                fetch(formActionUrl(form), {
                    method: 'POST',
                    credentials: 'include',
                    headers: {
                        'X-Requested-With': 'XMLHttpRequest',
                        'Accept': 'application/json'
                    },
                    body: formData
                })
                    .then(response => {
                        const contentType = response.headers.get('content-type') || '';
                        if (!contentType.includes('application/json')) {
                            if (response.redirected || response.url.includes('/login')) {
                                throw new Error('Vui lòng đăng nhập để sử dụng yêu thích.');
                            }
                            throw new Error('Vui lòng đăng nhập để sử dụng yêu thích.');
                        }
                        return response.json().then(data => {
                            if (!response.ok) {
                                throw new Error(data.message || 'Không cập nhật được yêu thích.');
                            }
                            return data;
                        });
                    })
                    .then(data => {
                        if (!data.success) {
                            throw new Error(data.message || 'Không cập nhật được yêu thích.');
                        }
                        if (productID) {
                            updateWishlistForms(productID, data.wishlisted);
                        } else {
                            updateWishlistButton(button, data.wishlisted);
                        }
                        if (form.dataset.removeOnUnwishlist === 'true' && !data.wishlisted) {
                            const row = form.closest('.client-wishlist-row');
                            const list = row ? row.closest('.client-wishlist-list') : null;
                            if (row) {
                                row.remove();
                            }
                            if (list && !list.querySelector('.client-wishlist-row')) {
                                list.classList.add('d-none');
                                document.querySelector('[data-wishlist-empty]')?.classList.remove('d-none');
                            }
                        }
                        showClientToast(data.message || (data.wishlisted ? 'Đã yêu thích sản phẩm.' : 'Đã bỏ khỏi yêu thích.'));
                    })
                    .catch(error => showClientToast(error.message, true))
                    .finally(() => {
                        if (button) {
                            button.disabled = false;
                        }
                    });
            });

            document.addEventListener('submit', event => {
                const form = event.target.closest('.client-add-cart-form');
                if (!form) {
                    return;
                }
                const submitter = event.submitter || document.activeElement;
                if (submitter && submitter.name === 'buyNow') {
                    return;
                }
                event.preventDefault();
                const button = form.querySelector('#addCartButton');
                const formData = new URLSearchParams(new FormData(form));
                if (button) {
                    button.disabled = true;
                }
                fetch(formActionUrl(form), {
                    method: 'POST',
                    credentials: 'include',
                    headers: {
                        'X-Requested-With': 'XMLHttpRequest',
                        'Accept': 'application/json'
                    },
                    body: formData
                })
                    .then(response => {
                        const contentType = response.headers.get('content-type') || '';
                        if (!contentType.includes('application/json')) {
                            if (response.redirected || response.url.includes('/login')) {
                                throw new Error('Vui lòng đăng nhập để thêm sản phẩm vào giỏ hàng.');
                            }
                            throw new Error(response.ok
                                ? 'Máy chủ không trả dữ liệu giỏ hàng hợp lệ.'
                                : 'Không thêm được sản phẩm vào giỏ hàng. Vui lòng thử lại.');
                        }
                        return response.json().then(data => {
                            if (!response.ok) {
                                throw new Error(data.message || 'Không thêm được sản phẩm vào giỏ hàng. Vui lòng thử lại.');
                            }
                            return data;
                        });
                    })
                    .then(data => {
                        if (!data.success) {
                            throw new Error(data.message || 'Không thêm được sản phẩm vào giỏ hàng.');
                        }
                        updateCartHeader(data.cartItemCount, data.cartTotalAmount);
                        showClientToast(data.message || 'Đã thêm sản phẩm vào giỏ hàng.', false, 'success');
                    })
                    .catch(error => showClientToast(error.message, true))
                    .finally(() => {
                        if (button) {
                            button.disabled = false;
                        }
                    });
            });

            const productDetailCompareSession = document.querySelector('[data-product-detail-page]');
            if (productDetailCompareSession) {
                if (sessionStorage.getItem(compareDetailFlowKey) !== 'true') {
                    localStorage.removeItem(compareStorageKey);
                    localStorage.removeItem(compareClosedStorageKey);
                }
                sessionStorage.setItem(compareDetailFlowKey, 'true');
            } else {
                localStorage.removeItem(compareStorageKey);
                localStorage.removeItem(compareClosedStorageKey);
                sessionStorage.removeItem(compareDetailFlowKey);
            }
            renderCompareTray();
            window.addEventListener('pageshow', event => {
                if (!event.persisted) {
                    return;
                }
                const restoredDetailPage = document.querySelector('[data-product-detail-page]');
                if (restoredDetailPage) {
                    if (sessionStorage.getItem(compareDetailFlowKey) !== 'true') {
                        localStorage.removeItem(compareStorageKey);
                        localStorage.removeItem(compareClosedStorageKey);
                    }
                    sessionStorage.setItem(compareDetailFlowKey, 'true');
                } else {
                    localStorage.removeItem(compareStorageKey);
                    localStorage.removeItem(compareClosedStorageKey);
                    sessionStorage.removeItem(compareDetailFlowKey);
                }
                renderCompareTray();
            });

            document.addEventListener('click', event => {
                const button = event.target.closest('[data-password-toggle]');
                if (!button) {
                    return;
                }
                const field = button.closest('.password-toggle-field');
                const input = field ? field.querySelector('input') : null;
                const icon = button.querySelector('i');
                if (!input) {
                    return;
                }
                const visible = input.type === 'text';
                input.type = visible ? 'password' : 'text';
                button.setAttribute('aria-label', visible ? 'Hiển thị mật khẩu' : 'Ẩn mật khẩu');
                if (icon) {
                    icon.classList.toggle('fa-eye', visible);
                    icon.classList.toggle('fa-eye-slash', !visible);
                }
            });

            document.querySelectorAll('.client-auth-otp').forEach(group => {
                const inputs = Array.from(group.querySelectorAll('.client-auth-otp-input'));
                if (!inputs.length) {
                    return;
                }
                inputs.forEach((input, index) => {
                    input.addEventListener('input', () => {
                        input.value = input.value.replace(/\D/g, '').slice(0, 1);
                        if (input.value && inputs[index + 1]) {
                            inputs[index + 1].focus();
                        }
                    });
                    input.addEventListener('keydown', event => {
                        if (event.key === 'Backspace' && !input.value && inputs[index - 1]) {
                            inputs[index - 1].focus();
                        }
                    });
                    input.addEventListener('paste', event => {
                        const pasted = (event.clipboardData || window.clipboardData).getData('text').replace(/\D/g, '');
                        if (!pasted) {
                            return;
                        }
                        event.preventDefault();
                        inputs.forEach((item, itemIndex) => {
                            item.value = pasted[itemIndex] || '';
                        });
                        const nextIndex = Math.min(pasted.length, inputs.length) - 1;
                        inputs[Math.max(nextIndex, 0)].focus();
                    });
                });
            });

            document.querySelectorAll('[data-resend-button]').forEach(button => {
                let remaining = parseInt(button.dataset.resendSeconds || '0', 10);
                const readyText = button.dataset.readyText || 'Gửi lại mã';
                const waitText = button.dataset.waitText || 'Nhận mã sau {seconds}s';
                const render = () => {
                    if (remaining > 0) {
                        button.disabled = true;
                        button.textContent = waitText.replace('{seconds}', remaining);
                        return;
                    }
                    button.disabled = false;
                    button.textContent = readyText;
                };
                render();
                if (remaining > 0) {
                    const timer = window.setInterval(() => {
                        remaining -= 1;
                        render();
                        if (remaining <= 0) {
                            window.clearInterval(timer);
                        }
                    }, 1000);
                }
            });
        })();
    </script>
</body>
</html>
