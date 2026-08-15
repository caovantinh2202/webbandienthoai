const sidebarWrapper = document.querySelector(".sidebar-wrapper");

if (sidebarWrapper && window.OverlayScrollbarsGlobal?.OverlayScrollbars) {
    window.OverlayScrollbarsGlobal.OverlayScrollbars(sidebarWrapper, {
        scrollbars: {
            theme: "os-theme-light",
            autoHide: "leave",
            clickScroll: true
        }
    });
}

const themeToggle = document.getElementById("adminThemeToggle");
const themeIcon = themeToggle?.querySelector("i");

function applyAdminTheme(theme) {
    document.documentElement.setAttribute("data-bs-theme", theme);
    document.body.classList.add("theme-switching");
    if (themeIcon) {
        themeIcon.className = theme === "dark" ? "bi bi-sun" : "bi bi-moon-stars";
    }
    window.setTimeout(() => document.body.classList.remove("theme-switching"), 450);
}

const savedTheme = localStorage.getItem("adminTheme") || document.documentElement.getAttribute("data-bs-theme") || "light";
applyAdminTheme(savedTheme);

themeToggle?.addEventListener("click", () => {
    const currentTheme = document.documentElement.getAttribute("data-bs-theme") || "light";
    const nextTheme = currentTheme === "dark" ? "light" : "dark";
    localStorage.setItem("adminTheme", nextTheme);
    applyAdminTheme(nextTheme);
});

const adminLoader = document.getElementById("adminPageLoader");

function showAdminLoader() {
    adminLoader?.classList.add("show");
}

function hideAdminLoader() {
    adminLoader?.classList.remove("show");
}

document.querySelectorAll(".admin-flash-container .alert").forEach(alert => {
    window.setTimeout(() => {
        if (!document.body.contains(alert)) {
            return;
        }
        if (window.bootstrap?.Alert) {
            window.bootstrap.Alert.getOrCreateInstance(alert).close();
            return;
        }
        alert.classList.remove("show");
        window.setTimeout(() => alert.remove(), 180);
    }, 5000);
});

function hasNoLoaderFlag(element) {
    return element?.dataset?.noLoader === "true"
            || Boolean(element?.closest?.("[data-no-loader='true']"));
}

function submitterFromEvent(event, form) {
    if (event.submitter) {
        return event.submitter;
    }
    const active = document.activeElement;
    return active?.form === form ? active : null;
}

function isDownloadExport(value) {
    return ["excel", "pdf", "xlsx", "csv"].includes(String(value || "").toLowerCase());
}

function isDownloadUrl(url) {
    const exportType = url.searchParams.get("export");
    if (isDownloadExport(exportType)) {
        return true;
    }
    return /\.(pdf|xlsx?|csv)(?:$|[?#])/i.test(url.pathname + url.search);
}

function shouldSkipFormLoader(form, event) {
    const submitter = submitterFromEvent(event, form);
    if (
        event.defaultPrevented ||
        hasNoLoaderFlag(form) ||
        hasNoLoaderFlag(submitter) ||
        form.target === "_blank" ||
        submitter?.formTarget === "_blank" ||
        submitter?.name === "export" ||
        isDownloadExport(submitter?.value)
    ) {
        return true;
    }

    try {
        const action = submitter?.formAction || form.action || window.location.href;
        return isDownloadUrl(new URL(action, window.location.href));
    } catch (ignored) {
        return false;
    }
}

function adminValidationMessage(field) {
    const validity = field.validity;
    if (validity.valueMissing) {
        if (field.type === "file") {
            return "Vui lòng chọn tệp.";
        }
        if (field.tagName === "SELECT") {
            return "Vui lòng chọn thông tin này.";
        }
        return "Vui lòng nhập thông tin này.";
    }
    if (validity.typeMismatch) {
        if (field.type === "email") {
            return "Vui lòng nhập đúng định dạng email.";
        }
        if (field.type === "url") {
            return "Vui lòng nhập đúng định dạng đường dẫn.";
        }
        return "Dữ liệu nhập chưa đúng định dạng.";
    }
    if (validity.badInput) {
        return "Vui lòng nhập số hợp lệ.";
    }
    if (validity.rangeUnderflow) {
        return `Giá trị phải lớn hơn hoặc bằng ${field.min}.`;
    }
    if (validity.rangeOverflow) {
        return `Giá trị phải nhỏ hơn hoặc bằng ${field.max}.`;
    }
    if (validity.stepMismatch) {
        return "Vui lòng nhập đúng bước giá trị cho trường này.";
    }
    if (validity.tooShort) {
        return `Vui lòng nhập ít nhất ${field.minLength} ký tự.`;
    }
    if (validity.tooLong) {
        return `Vui lòng nhập tối đa ${field.maxLength} ký tự.`;
    }
    if (validity.patternMismatch) {
        return "Dữ liệu nhập chưa đúng định dạng yêu cầu.";
    }
    return "Vui lòng kiểm tra lại thông tin này.";
}

document.querySelectorAll(".app-main input, .app-main select, .app-main textarea").forEach(field => {
    field.addEventListener("invalid", () => {
        if (field.dataset.adminValidationMessage === "true") {
            field.setCustomValidity("");
            delete field.dataset.adminValidationMessage;
        } else if (field.validity.customError) {
            return;
        }
        if (!field.validity.valid) {
            field.setCustomValidity(adminValidationMessage(field));
            field.dataset.adminValidationMessage = "true";
        }
    });

    ["input", "change"].forEach(eventName => {
        field.addEventListener(eventName, () => {
            if (field.dataset.adminValidationMessage === "true") {
                field.setCustomValidity("");
                delete field.dataset.adminValidationMessage;
            }
        });
    });
});

function restoreAdminFormAfterValidation() {
    const holder = document.querySelector("[data-admin-form-restore]");
    if (!holder) {
        return;
    }

    const values = new Map();
    holder.querySelectorAll("[data-admin-form-value]").forEach(entry => {
        const name = entry.dataset.name || "";
        if (!name) {
            return;
        }
        if (!values.has(name)) {
            values.set(name, []);
        }
        values.get(name).push(entry.dataset.value || "");
    });

    const actionPath = holder.dataset.formAction || "";
    const submittedAction = values.get("action")?.[0] || "";
    const candidates = Array.from(document.querySelectorAll("form")).filter(form => {
        if ((form.method || "get").toLowerCase() !== "post") {
            return false;
        }
        try {
            return new URL(form.action, window.location.href).pathname === actionPath;
        } catch (ignored) {
            return false;
        }
    });
    if (!candidates.length) {
        return;
    }

    let form = null;
    let bestScore = -1;
    candidates.forEach(candidate => {
        const fields = Array.from(candidate.elements || []);
        const actionField = fields.find(field => field.name === "action");
        if (submittedAction && actionField && actionField.value !== submittedAction) {
            return;
        }
        const score = fields.reduce((total, field) => total + (values.has(field.name) ? 1 : 0), 0);
        if (score > bestScore) {
            form = candidate;
            bestScore = score;
        }
    });
    if (!form) {
        return;
    }

    const formFields = Array.from(form.elements || []);
    formFields.forEach(field => {
        if (!field.name || field.type === "file" || field.type === "password") {
            return;
        }
        if (field.type === "checkbox" || field.type === "radio") {
            field.checked = false;
        } else if (field.tagName === "SELECT" && field.multiple) {
            Array.from(field.options).forEach(option => {
                option.selected = false;
            });
        }
    });

    values.forEach((fieldValues, name) => {
        const matchingFields = formFields.filter(field => field.name === name
                && field.type !== "file" && field.type !== "password");
        matchingFields.forEach(field => {
            if (field.type === "checkbox" || field.type === "radio") {
                field.checked = fieldValues.includes(field.value);
            } else if (field.tagName === "SELECT" && field.multiple) {
                Array.from(field.options).forEach(option => {
                    option.selected = fieldValues.includes(option.value);
                });
            } else {
                field.value = fieldValues[0] || "";
            }
        });
    });

    formFields.forEach(field => {
        if (!field.name || field.type === "file" || field.type === "password") {
            return;
        }
        field.dispatchEvent(new Event("input", { bubbles: true }));
        field.dispatchEvent(new Event("change", { bubbles: true }));
    });

    const errors = Array.from(holder.querySelectorAll("[data-admin-form-error]"))
            .map(entry => entry.dataset.message || "")
            .filter(Boolean);
    const labeledFields = formFields.map(field => {
        if (!field.name || field.type === "hidden") {
            return null;
        }
        let label = null;
        if (field.id) {
            label = Array.from(form.querySelectorAll("label")).find(item => item.htmlFor === field.id);
        }
        if (!label) {
            label = field.closest(".mb-3, .form-group, [class*='col-']")?.querySelector("label");
        }
        const labelText = (label?.textContent || "")
                .replace(/\*/g, "")
                .replace(/\s+/g, " ")
                .trim()
                .toLowerCase();
        return labelText ? { field, labelText } : null;
    }).filter(Boolean);

    errors.forEach(message => {
        const normalizedMessage = message.toLowerCase();
        const match = labeledFields
                .filter(item => normalizedMessage.includes(item.labelText))
                .sort((left, right) => right.labelText.length - left.labelText.length)[0];
        if (!match) {
            return;
        }
        const field = match.field;
        field.classList.add("is-invalid");
        field.setAttribute("aria-invalid", "true");
        let feedback = field.parentElement?.querySelector(":scope > [data-admin-server-feedback]");
        if (!feedback) {
            feedback = document.createElement("div");
            feedback.className = "invalid-feedback d-block";
            feedback.dataset.adminServerFeedback = "true";
            const anchor = field.closest(".input-group") || field;
            anchor.insertAdjacentElement("afterend", feedback);
        }
        feedback.textContent = feedback.textContent
                ? feedback.textContent + " " + message
                : message;
        ["input", "change"].forEach(eventName => {
            field.addEventListener(eventName, () => {
                field.classList.remove("is-invalid");
                field.removeAttribute("aria-invalid");
                feedback.remove();
            }, { once: true });
        });
    });
}

restoreAdminFormAfterValidation();

document.querySelectorAll("a[href]").forEach(link => {
    link.addEventListener("click", event => {
        const href = link.getAttribute("href") || "";
        if (
            event.defaultPrevented ||
            link.target === "_blank" ||
            link.hasAttribute("download") ||
            link.dataset.noLoader === "true" ||
            link.dataset.bsToggle ||
            link.dataset.lteToggle ||
            href === "#" ||
            href.startsWith("#") ||
            href.startsWith("javascript:")
        ) {
            return;
        }

        try {
            const url = new URL(href, window.location.href);
            if (isDownloadUrl(url)) {
                return;
            }
            if (url.origin === window.location.origin && url.pathname.includes("/admin")) {
                showAdminLoader();
            }
        } catch (ignored) {
        }
    });
});

document.querySelectorAll(".app-main form").forEach(form => {
    form.addEventListener("submit", event => {
        if (shouldSkipFormLoader(form, event)) {
            hideAdminLoader();
            return;
        }
        window.setTimeout(() => {
            if (!event.defaultPrevented && !shouldSkipFormLoader(form, event)) {
                showAdminLoader();
            }
        }, 0);
    });
});

function adminPageTitle() {
    const heading = document.querySelector(".app-main .admin-page-heading h1, .app-main h1, .app-main h3");
    if (heading?.textContent?.trim()) {
        return heading.textContent.trim();
    }
    return (document.title || "Quản trị").split(" - ")[0].trim() || "Quản trị";
}

function adminPathSegments(pathname) {
    const adminIndex = pathname.indexOf("/admin/");
    if (adminIndex < 0) {
        return [];
    }
    return pathname.substring(adminIndex + 7).split("/").filter(Boolean);
}

function adminRouteInfo(pathname) {
    const segments = adminPathSegments(pathname);
    const first = segments[0] || "dashboard";
    const second = segments[1] || "";
    const routes = {
        "dashboard": {label: "Bảng điều khiển", href: "/admin/dashboard"},
        "products": {label: "Sản phẩm", href: "/admin/products"},
        "categories": {label: "Danh mục", href: "/admin/categories"},
        "brands": {label: "Thương hiệu", href: "/admin/brands"},
        "product-config": {label: "Cấu hình sản phẩm", href: "/admin/product-config"},
        "attributes": {label: "Thuộc tính", href: "/admin/attributes"},
        "attribute-values": {label: "Giá trị thuộc tính", href: "/admin/attribute-values"},
        "category-attributes": {label: "Gán thuộc tính", href: "/admin/category-attributes"},
        "variants": {label: "SKU", href: "/admin/variants"},
        "product-images": {label: "Ảnh sản phẩm", href: "/admin/product-images"},
        "specifications": {label: "Thông số", href: "/admin/specifications"},
        "suppliers": {label: "Nhà cung cấp", href: "/admin/suppliers"},
        "imports": {label: "Nhập kho", href: "/admin/imports"},
        "inventory-transactions": {label: "Lịch sử tồn kho", href: "/admin/inventory-transactions"},
        "orders": {label: "Đơn hàng", href: "/admin/orders"},
        "customers": {label: "Quản lý khách hàng", href: "/admin/customers"},
        "employees": {label: "Nhân viên", href: "/admin/employees"},
        "activity-logs": {label: "Nhật ký hệ thống", href: "/admin/activity-logs"},
        "banners": {label: "Banner", href: "/admin/banners"},
        "promotions": {label: "Khuyến mãi", href: "/admin/promotions"},
        "vouchers": {label: "Voucher", href: "/admin/vouchers"},
        "reviews": {label: "Đánh giá", href: "/admin/reviews"},
        "reports": {label: "Báo cáo", href: "/admin/reports"},
        "internal-chat": {label: "Chat nội bộ", href: "/admin/internal-chat"},
        "support-chat": {label: "Hỗ trợ khách hàng", href: "/admin/support-chat"},
        "profile": {label: "Hồ sơ", href: "/admin/profile"}
    };
    const route = routes[first] || {label: adminPageTitle(), href: "/admin/" + first};
    const actionLabels = {
        "new": "Thêm mới",
        "edit": "Chỉnh sửa",
        "detail": "Chi tiết",
        "values": "Giá trị",
        "categories": "Danh mục áp dụng"
    };
    let action = "";
    if (second) {
        action = actionLabels[second] || adminPageTitle();
    }
    if (first === "orders" && second === "detail") {
        action = "Chi tiết đơn hàng";
    } else if (first === "customers" && second === "detail") {
        action = "Chi tiết khách hàng";
    } else if (first === "employees" && second === "new") {
        action = "Thêm nhân viên";
    } else if (first === "employees" && second === "edit") {
        action = "Sửa nhân viên";
    } else if (["products", "categories", "brands", "banners", "promotions", "vouchers", "imports", "suppliers", "attributes", "attribute-values", "category-attributes", "variants", "product-images", "specifications"].includes(first)) {
        if (second === "new") {
            action = "Thêm " + route.label.toLowerCase();
        } else if (second === "edit") {
            action = "Sửa " + route.label.toLowerCase();
        }
    } else if (first === "product-config" && second === "attribute") {
        action = segments[2] === "edit" ? "Sửa thuộc tính" : "Thêm thuộc tính";
    }
    return {route, action};
}

function ensureAdminBreadcrumb() {
    const main = document.querySelector(".app-main");
    if (!main) {
        return;
    }

    let header = main.querySelector(".app-content-header");
    if (!header) {
        header = document.createElement("div");
        header.className = "app-content-header";
        main.prepend(header);
    }

    const actionControls = Array.from(header.querySelectorAll("a.btn, button.btn"))
            .filter(item => !item.closest(".breadcrumb"));
    const {route, action} = adminRouteInfo(window.location.pathname);
    const contextPath = document.body.dataset.contextPath || "";

    header.innerHTML = "";

    const container = document.createElement("div");
    container.className = "container-fluid";
    const row = document.createElement("div");
    row.className = "admin-breadcrumb-row";
    const breadcrumb = document.createElement("ol");
    breadcrumb.className = "breadcrumb admin-breadcrumb mb-0";

    const home = document.createElement("li");
    home.className = "breadcrumb-item";
    const homeLink = document.createElement("a");
    homeLink.href = contextPath + "/admin/dashboard";
    homeLink.textContent = "Bảng điều khiển";
    home.append(homeLink);
    breadcrumb.append(home);

    const section = document.createElement("li");
    section.className = "breadcrumb-item" + (action ? "" : " active");
    if (action) {
        const sectionLink = document.createElement("a");
        sectionLink.href = contextPath + route.href;
        sectionLink.textContent = route.label;
        section.append(sectionLink);
    } else {
        section.textContent = route.label;
    }
    if (route.href !== "/admin/dashboard") {
        breadcrumb.append(section);
    }

    if (action) {
        const actionItem = document.createElement("li");
        actionItem.className = "breadcrumb-item active";
        actionItem.textContent = action;
        breadcrumb.append(actionItem);
    }

    row.append(breadcrumb);
    if (actionControls.length) {
        const actions = document.createElement("div");
        actions.className = "admin-breadcrumb-actions";
        actionControls.forEach(control => actions.append(control));
        row.append(actions);
    }
    container.append(row);
    header.append(container);

    main.querySelectorAll(".breadcrumb").forEach(item => {
        if (!header.contains(item)) {
            item.remove();
        }
    });
}

ensureAdminBreadcrumb();

function showAdminImageModal(src, title) {
    let modal = document.getElementById("adminImagePreviewModal");
    if (!modal) {
        modal = document.createElement("div");
        modal.className = "modal fade admin-image-modal";
        modal.id = "adminImagePreviewModal";
        modal.tabIndex = -1;
        modal.setAttribute("aria-hidden", "true");
        modal.innerHTML =
                '<div class="modal-dialog modal-dialog-centered modal-xl">' +
                '<div class="modal-content">' +
                '<div class="modal-header">' +
                '<h5 class="modal-title"></h5>' +
                '<button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>' +
                '</div>' +
                '<div class="modal-body"><img alt=""></div>' +
                '</div></div>';
        document.body.append(modal);
    }
    modal.querySelector(".modal-title").textContent = title || "Xem trước ảnh";
    const image = modal.querySelector("img");
    image.src = src;
    image.alt = title || "Xem trước ảnh";
    window.bootstrap?.Modal.getOrCreateInstance(modal).show();
}

function setupAdminImagePreviews() {
    document.querySelectorAll("[data-admin-image-input]").forEach(input => {
        const wrapper = input.closest("form") || document;
        const preview = wrapper.querySelector("[data-admin-image-preview]");
        const image = wrapper.querySelector("[data-admin-image-preview-img]");
        const openButton = wrapper.querySelector("[data-admin-image-preview-open]");
        if (!preview || !image) {
            return;
        }

        let objectUrl = "";
        input.addEventListener("change", () => {
            if (objectUrl) {
                URL.revokeObjectURL(objectUrl);
                objectUrl = "";
            }
            const file = input.files?.[0];
            if (!file || !file.type.startsWith("image/")) {
                preview.classList.add("d-none");
                image.removeAttribute("src");
                return;
            }
            objectUrl = URL.createObjectURL(file);
            image.src = objectUrl;
            image.alt = file.name || "Xem trước ảnh";
            preview.classList.remove("d-none");
        });

        openButton?.addEventListener("click", () => {
            if (image.src) {
                showAdminImageModal(image.src, image.alt);
            }
        });
    });
}

setupAdminImagePreviews();

const accountLockModal = document.getElementById("accountLockModal");

if (accountLockModal) {
    const accountIDField = accountLockModal.querySelector("[data-lock-account-id-field]");
    const accountNameLabel = accountLockModal.querySelector("[data-lock-account-name]");
    const reasonField = accountLockModal.querySelector("[data-lock-reason-field]");

    accountLockModal.addEventListener("show.bs.modal", event => {
        const button = event.relatedTarget;
        const accountID = button?.dataset.lockAccountId || "";
        const accountName = button?.dataset.lockAccountName || "--";

        if (accountIDField) {
            accountIDField.value = accountID;
        }
        if (accountNameLabel) {
            accountNameLabel.textContent = accountName;
        }
        if (reasonField) {
            reasonField.value = "";
        }
    });

    accountLockModal.addEventListener("shown.bs.modal", () => {
        reasonField?.focus();
    });
}

window.addEventListener("pageshow", () => {
    hideAdminLoader();
});

const bannerTargetBuilder = document.querySelector(".banner-target-builder");

if (bannerTargetBuilder) {
    const linkInput = document.getElementById("bannerLinkUrl");
    const previewInput = document.getElementById("bannerLinkPreview");
    const scopeSelect = document.getElementById("bannerScope");
    const categorySelect = document.getElementById("bannerTargetCategory");
    const brandSelect = document.getElementById("bannerTargetBrand");
    const productSelect = document.getElementById("bannerTargetProduct");
    const variantSelect = document.getElementById("bannerTargetVariant");
    const variantProductInput = document.getElementById("bannerTargetVariantProduct");
    const resetButton = document.getElementById("bannerTargetReset");
    const openButton = document.getElementById("bannerTargetOpen");
    const contextPath = bannerTargetBuilder.dataset.contextPath || "";

    function setLinkValue(url) {
        if (linkInput) {
            linkInput.value = url || "";
        }
        if (previewInput) {
            previewInput.value = url || "";
        }
    }

    function updateLinkFromCurrentSelection() {
        const scope = scopeSelect?.value || "ALL";
        let url = "/products";
        if (scope === "CATEGORY" && categorySelect?.value) {
            url = categorySelect.selectedOptions[0]?.dataset?.url || "";
        } else if (scope === "BRAND" && brandSelect?.value) {
            url = brandSelect.selectedOptions[0]?.dataset?.url || "";
        } else if (scope === "PRODUCT" && productSelect?.value) {
            url = productSelect.selectedOptions[0]?.dataset?.url || "";
        } else if (scope === "VARIANT" && variantSelect?.value) {
            url = variantSelect.selectedOptions[0]?.dataset?.url || "";
        }
        if (variantProductInput) {
            variantProductInput.value = variantSelect?.selectedOptions[0]?.dataset?.product || "";
        }
        setLinkValue(url);
    }

    function clearSelect(select) {
        if (select) {
            select.value = "";
        }
    }

    function optionMatches(option, key, selectedValue) {
        return !selectedValue || !option.value || option.dataset[key] === selectedValue;
    }

    function syncScopeTargets() {
        const scope = scopeSelect?.value || "ALL";
        bannerTargetBuilder.querySelectorAll("[data-scope-target]").forEach(target => {
            const active = target.dataset.scopeTarget === scope;
            target.classList.toggle("d-none", !active);
            target.querySelectorAll("select").forEach(select => {
                select.disabled = !active;
            });
        });
        if (scope !== "CATEGORY") {
            clearSelect(categorySelect);
        }
        if (scope !== "BRAND") {
            clearSelect(brandSelect);
        }
        if (scope !== "PRODUCT") {
            clearSelect(productSelect);
        }
        if (scope !== "VARIANT") {
            clearSelect(variantSelect);
            if (variantProductInput) {
                variantProductInput.value = "";
            }
        }
    }

    function filterVariantTargets() {
        variantSelect?.querySelectorAll("option").forEach(option => {
            const visible = optionMatches(option, "product", productSelect?.value || "");
            option.hidden = !visible;
            option.disabled = !visible;
        });
        if (variantSelect?.selectedOptions[0]?.disabled) {
            variantSelect.value = "";
        }
    }

    function selectByCurrentLink() {
        const currentLink = linkInput?.value || "";
        if (!currentLink) {
            scopeSelect.value = "ALL";
            return false;
        }
        try {
            const url = new URL(currentLink, window.location.origin);
            const categoryID = url.searchParams.get("categoryID") || "";
            const brandID = url.searchParams.get("brandID") || "";
            const productID = url.searchParams.get("id") || "";
            const variantID = url.searchParams.get("variantID") || "";
            if (variantID) {
                scopeSelect.value = "VARIANT";
                variantSelect.value = variantID;
                if (variantProductInput) {
                    variantProductInput.value = variantSelect.selectedOptions[0]?.dataset?.product || productID;
                }
                return true;
            }
            if (productID) {
                scopeSelect.value = "PRODUCT";
                productSelect.value = productID;
                return true;
            }
            if (categoryID) {
                scopeSelect.value = "CATEGORY";
                categorySelect.value = categoryID;
                return true;
            }
            if (brandID) {
                scopeSelect.value = "BRAND";
                brandSelect.value = brandID;
                return true;
            }
            if (!currentLink.includes("/products")) {
                throw new Error("Không có tham số liên kết banner");
            }
            scopeSelect.value = "ALL";
            return true;
        } catch (ignored) {
        }
        const found = [variantSelect, productSelect, brandSelect, categorySelect].some(select => {
            const option = Array.from(select?.options || []).find(item => item.dataset.url === currentLink);
            if (option) {
                scopeSelect.value = select === variantSelect ? "VARIANT"
                        : select === productSelect ? "PRODUCT"
                        : select === brandSelect ? "BRAND" : "CATEGORY";
                select.value = option.value;
                return true;
            }
            return false;
        });
        return found;
    }

    scopeSelect?.addEventListener("change", () => {
        syncScopeTargets();
        updateLinkFromCurrentSelection();
    });
    categorySelect?.addEventListener("change", updateLinkFromCurrentSelection);
    brandSelect?.addEventListener("change", updateLinkFromCurrentSelection);
    productSelect?.addEventListener("change", () => {
        clearSelect(variantSelect);
        filterVariantTargets();
        updateLinkFromCurrentSelection();
    });
    variantSelect?.addEventListener("change", updateLinkFromCurrentSelection);
    resetButton?.addEventListener("click", () => {
        [categorySelect, brandSelect, productSelect, variantSelect].forEach(clearSelect);
        if (scopeSelect) {
            scopeSelect.value = "ALL";
        }
        syncScopeTargets();
        setLinkValue("/products");
    });
    openButton?.addEventListener("click", () => {
        const target = linkInput?.value || "";
        if (!target) {
            return;
        }
        const url = target.startsWith("http://") || target.startsWith("https://")
                ? target
                : `${contextPath}${target.startsWith("/") ? target : `/${target}`}`;
        window.open(url, "_blank", "noopener");
    });

    const shouldKeepSubmittedScope = bannerTargetBuilder.dataset.submittedScope === "true";
    const matchedExistingTarget = shouldKeepSubmittedScope ? false : selectByCurrentLink();
    syncScopeTargets();
    filterVariantTargets();
    if (shouldKeepSubmittedScope) {
        updateLinkFromCurrentSelection();
    } else if (matchedExistingTarget) {
        updateLinkFromCurrentSelection();
    } else if (previewInput && linkInput) {
        setLinkValue(linkInput.value || "/products");
    }
}

document.querySelectorAll("[data-marketing-discount-form]").forEach(form => {
    if (form.dataset.discountRulesReady === "true") {
        return;
    }
    form.dataset.discountRulesReady = "true";
    const typeSelect = form.querySelector("[data-discount-type]");
    const valueInput = form.querySelector("[data-discount-value]");
    const maxDiscountInput = form.querySelector("[data-max-discount]");
    if (!typeSelect || !valueInput) {
        return;
    }

    function isPercent() {
        return typeSelect.value === "PERCENT";
    }

    function isFreeship() {
        return typeSelect.value === "FREESHIP";
    }

    function syncRules() {
        valueInput.setCustomValidity("");
        if (isFreeship()) {
            valueInput.value = "0";
            valueInput.min = "0";
            valueInput.removeAttribute("max");
            valueInput.step = "1";
            valueInput.placeholder = "Tự động bằng phí vận chuyển";
            valueInput.title = "Voucher freeship sẽ giảm đúng phí vận chuyển khi khách đặt hàng.";
            valueInput.required = false;
            valueInput.disabled = true;
            if (maxDiscountInput) {
                maxDiscountInput.value = "";
                maxDiscountInput.disabled = true;
            }
        } else {
            valueInput.disabled = false;
            valueInput.required = true;
            if (maxDiscountInput) {
                maxDiscountInput.disabled = false;
            }
        }
        if (isPercent()) {
            valueInput.min = "1";
            valueInput.max = "100";
            valueInput.step = "0.01";
            valueInput.placeholder = "VD: 10, 20, 50";
            valueInput.title = "Nhập phần trăm giảm từ 1 đến 100%.";
        } else if (!isFreeship()) {
            valueInput.min = "1";
            valueInput.removeAttribute("max");
            valueInput.step = "1";
            valueInput.placeholder = "VD: 50000";
            valueInput.title = "Nhập số tiền giảm theo đơn vị đồng.";
        }
    }

    function validateDiscountValue() {
        valueInput.setCustomValidity("");
        if (isFreeship()) {
            return true;
        }
        if (valueInput.validity.valueMissing) {
            valueInput.setCustomValidity("Vui lòng nhập giá trị giảm.");
            return false;
        }
        if (valueInput.validity.badInput) {
            valueInput.setCustomValidity("Giá trị giảm phải là số hợp lệ.");
            return false;
        }
        if (valueInput.validity.stepMismatch && isPercent()) {
            valueInput.setCustomValidity("Phần trăm giảm chỉ được nhập tối đa 2 chữ số thập phân.");
            return false;
        }
        const value = Number(valueInput.value);
        if (isPercent()) {
            if (!Number.isFinite(value) || value < 1 || value > 100) {
                valueInput.setCustomValidity("Phần trăm giảm phải từ 1 đến 100%.");
                return false;
            }
        } else if (!Number.isFinite(value) || value <= 0) {
            valueInput.setCustomValidity("Số tiền giảm phải lớn hơn 0.");
            return false;
        } else if (!Number.isInteger(value)) {
            valueInput.setCustomValidity("Số tiền giảm phải là số nguyên theo đơn vị đồng.");
            return false;
        }
        return true;
    }

    typeSelect.addEventListener("change", () => {
        syncRules();
        validateDiscountValue();
    });
    valueInput.addEventListener("input", validateDiscountValue);
    valueInput.addEventListener("invalid", validateDiscountValue);
    form.addEventListener("submit", event => {
        syncRules();
        if (!validateDiscountValue()) {
            event.preventDefault();
            valueInput.reportValidity();
        }
    });
    syncRules();
});
