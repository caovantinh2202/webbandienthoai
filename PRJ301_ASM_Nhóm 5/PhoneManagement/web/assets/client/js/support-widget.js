(function () {
    const root = document.querySelector("[data-support-widget]");
    if (!root) {
        return;
    }

    const contextPath = root.dataset.contextPath || "";
    const loggedIn = root.dataset.loggedIn === "true";
    const currentAccountID = String(document.body.dataset.accountId || "");
    const toggle = root.querySelector("[data-support-toggle]");
    const startButton = root.querySelector("[data-support-start]");
    const panel = root.querySelector("[data-support-panel]");
    const closeButton = root.querySelector("[data-support-close]");
    const messagesEl = root.querySelector("[data-support-messages]");
    const composer = root.querySelector("[data-support-composer]");
    const input = root.querySelector("[data-support-input]");
    const sendButton = root.querySelector("[data-support-send]");
    const statusEl = root.querySelector("[data-support-status]");
    const emojiButton = root.querySelector("[data-support-emoji-toggle]");
    const emojiPanel = root.querySelector("[data-support-emoji-panel]");
    const productButton = root.querySelector("[data-support-product-toggle]");
    const productPanel = root.querySelector("[data-support-product-panel]");
    const productSearch = root.querySelector("[data-support-product-search]");
    const productList = root.querySelector("[data-support-product-list]");
    const productSend = root.querySelector("[data-support-product-send]");
    const productCount = root.querySelector("[data-support-product-count]");
    const prechatForm = root.querySelector("[data-support-prechat]");
    const prechatInput = root.querySelector("[data-support-prechat-input]");
    const prechatError = root.querySelector("[data-support-prechat-error]");
    const prechatSubmit = root.querySelector("[data-support-prechat-submit]");
    const WAITING_TEXT_MESSAGE_LIMIT = 5;

    let conversationID = 0;
    let conversationStatus = "";
    let conversationMessageCount = 0;
    let waitingTextCount = 0;
    let socket;
    let reconnectTimer;
    let startPromise;
    let restorePromise;
    let productSearchTimer;
    let statusSyncTimer;
    let selectedProductIDs = [];

    function wsUrl() {
        const protocol = window.location.protocol === "https:" ? "wss:" : "ws:";
        return protocol + "//" + window.location.host + contextPath + "/ws/realtime";
    }

    function connect() {
        if (!loggedIn || socket?.readyState === WebSocket.OPEN || socket?.readyState === WebSocket.CONNECTING) {
            return;
        }
        socket = new WebSocket(wsUrl());
        socket.addEventListener("message", event => {
            try {
                handleRealtime(JSON.parse(event.data));
            } catch (ignored) {
            }
        });
        socket.addEventListener("close", () => {
            window.clearTimeout(reconnectTimer);
            reconnectTimer = window.setTimeout(connect, 1800);
        });
    }

    function send(payload) {
        connect();
        const message = JSON.stringify(payload);
        if (socket?.readyState === WebSocket.OPEN) {
            socket.send(message);
            return;
        }
        window.setTimeout(() => {
            if (socket?.readyState === WebSocket.OPEN) {
                socket.send(message);
            }
        }, 500);
    }

    function normalizeStatus(conversation) {
        return String(conversation?.Status || "").trim();
    }

    function isWaitingConversation() {
        return conversationStatus === "Waiting";
    }

    function isOwnTextMessage(message) {
        return String(message?.SenderID || "") === currentAccountID
            && String(message?.MessageType || "Text").toLowerCase() === "text";
    }

    function updateConversationCounters(messages) {
        const rows = Array.isArray(messages) ? messages : [];
        conversationMessageCount = rows.length;
        waitingTextCount = rows.filter(isOwnTextMessage).length;
    }

    function canSendWaitingText() {
        return !isWaitingConversation() || waitingTextCount < WAITING_TEXT_MESSAGE_LIMIT;
    }

    function canSendProducts() {
        return !isWaitingConversation() || conversationMessageCount === 0;
    }

    function sendReadIfAllowed() {
        if (conversationID && !isWaitingConversation()) {
            send({type: "message_read", conversationID});
        }
    }

    function handleRealtime(payload) {
        if (Number(payload.conversationID || 0) !== Number(conversationID)) {
            if (payload.type === "error") {
                appendSystem(payload.message || "Không xử lý được thao tác chat.");
            }
            return;
        }
        if (payload.type === "message_new") {
            const message = payload.message || {};
            if (appendMessage(message)) {
                conversationMessageCount++;
                if (isOwnTextMessage(message)) {
                    waitingTextCount++;
                }
            }
            syncComposerAvailability();
            scrollToBottom();
            if (String(message?.SenderID || "") !== currentAccountID && !isWaitingConversation()) {
                send({type: "message_delivered", conversationID});
                sendReadIfAllowed();
            }
        } else if (payload.type === "support_assigned") {
            conversationStatus = normalizeStatus(payload.conversation) || "Assigned";
            setStatus("Đã kết nối với nhân viên tư vấn");
            enableComposer(true);
            startStatusSync();
        } else if (payload.type === "support_closed") {
            finishClosedConversation(payload.conversation || {});
        } else if (payload.type === "message_read") {
            const accountID = String(payload.accountID || "");
            if (accountID && accountID !== currentAccountID) {
                updateMyMessageStatuses("Read");
            }
        } else if (payload.type === "message_delivered") {
            const accountID = String(payload.accountID || "");
            if (accountID && accountID !== currentAccountID) {
                updateMyMessageStatuses("Delivered");
            }
        } else if (payload.type === "error") {
            appendSystem(payload.message || "Không xử lý được thao tác chat.");
        }
    }

    function ensureChatStarted(options = {}) {
        if (!loggedIn) {
            window.location.href = contextPath + "/login";
            return Promise.reject(new Error("login required"));
        }
        openPanel();
        connect();
        if (conversationID) {
            return refreshActiveConversation().then(active => {
                if (active) {
                    return Promise.resolve();
                }
                return ensureChatStarted({...options, skipRefresh: true});
            });
        }
        if (startPromise) {
            return startPromise;
        }
        const initialMessage = String(options.initialMessage || "").trim();
        const startMode = options.startMode || "";
        if (options.requireInitialMessage && !initialMessage) {
            return Promise.reject(new Error("Hãy nhập tin nhắn để chat!"));
        }
        setStatus("Đang kết nối với Staff...");
        showPrechat(false);
        enableComposer(false);
        const body = new URLSearchParams();
        if (initialMessage) {
            body.set("initialMessage", initialMessage);
        }
        if (startMode) {
            body.set("startMode", startMode);
        }
        startPromise = fetch(contextPath + "/support-chat/start", {
            method: "POST",
            credentials: "include",
            headers: {"Accept": "application/json", "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8"},
            body
        })
            .then(response => {
                if (response.status === 401) {
                    window.location.href = contextPath + "/login";
                    return null;
                }
                return response.json();
            })
            .then(data => {
                if (!data) {
                    throw new Error("Không mở được chat hỗ trợ.");
                }
                if (!data.success) {
                    if (data.loginRequired) {
                        window.location.href = data.loginUrl || (contextPath + "/login");
                        throw new Error("login required");
                    }
                    throw new Error(data.message || "Không mở được chat hỗ trợ.");
                }
                conversationID = Number(data.conversation.ConversationID || 0);
                renderConversation(data.conversation, data.messages || []);
                sendReadIfAllowed();
            })
            .catch(error => {
                if (error.message !== "login required") {
                    appendSystem(error.message || "Không kết nối được hệ thống hỗ trợ.");
                    if (!conversationID && startMode !== "product") {
                        showPrechat(true);
                    }
                }
                throw error;
            })
            .finally(() => {
                startPromise = null;
            });
        return startPromise;
    }

    function loadActiveConversation() {
        if (!loggedIn) {
            return Promise.resolve(false);
        }
        if (conversationID) {
            return refreshActiveConversation(true);
        }
        if (restorePromise) {
            return restorePromise;
        }
        restorePromise = fetch(contextPath + "/support-chat/messages", {
            credentials: "include",
            headers: {"Accept": "application/json"}
        })
            .then(response => response.json())
            .then(data => {
                if (!data.success) {
                    return false;
                }
                const conversation = data.conversation || {};
                const activeID = Number(conversation.ConversationID || 0);
                if (!activeID) {
                    return false;
                }
                conversationID = activeID;
                renderConversation(conversation, data.messages || []);
                sendReadIfAllowed();
                return true;
            })
            .catch(() => false)
            .finally(() => {
                restorePromise = null;
            });
        return restorePromise;
    }

    function startChat() {
        if (!loggedIn) {
            window.location.href = contextPath + "/login";
            return;
        }
        openPanel();
        showPrechat(false);
        enableComposer(false);
        connect();
        if (conversationID) {
            showPrechat(false);
            enableComposer(true);
            syncComposerAvailability();
            return;
        }
        loadActiveConversation().then(found => {
            if (found) {
                return;
            }
            renderPrechatWelcome();
            showPrechat(true);
            setStatus("Em ở đây để hỗ trợ mình ạ");
            window.setTimeout(() => prechatInput?.focus(), 80);
        });
    }

    function renderConversation(conversation, messages) {
        showPrechat(false);
        messagesEl.innerHTML = "";
        conversationStatus = normalizeStatus(conversation);
        updateConversationCounters(messages);
        if (!messages.length) {
            appendSystem("Chào bạn, Aura Mobile sẵn sàng hỗ trợ. Bạn hãy gửi câu hỏi nhé.");
        } else {
            messages.forEach(appendMessage);
        }
        const waiting = conversationStatus === "Waiting";
        const closed = conversationStatus === "Closed";
        if (waiting) {
            setStatus("Tất cả Staff đang bận, bạn đang ở hàng chờ");
        } else if (closed) {
            finishClosedConversation(conversation);
            return;
        } else {
            setStatus("Đã kết nối với nhân viên tư vấn");
        }
        enableComposer(!closed);
        syncComposerAvailability();
        startStatusSync();
        scrollToBottom();
    }

    function refreshActiveConversation(closedIsHandled = false) {
        if (!loggedIn || !conversationID) {
            stopStatusSync();
            return Promise.resolve(false);
        }
        const activeConversationID = conversationID;
        return fetch(contextPath + "/support-chat/messages?conversationID=" + encodeURIComponent(activeConversationID), {
            credentials: "include",
            headers: {"Accept": "application/json"}
        })
            .then(response => response.json())
            .then(data => {
                if (!data.success) {
                    return Boolean(conversationID);
                }
                const conversation = data.conversation || {};
                if (Number(conversation.ConversationID || 0) !== Number(activeConversationID)) {
                    return Boolean(conversationID);
                }
                conversationStatus = normalizeStatus(conversation);
                if (conversationStatus === "Closed") {
                    finishClosedConversation(conversation, data.messages || []);
                    return Boolean(closedIsHandled);
                }
                if (conversationStatus === "Waiting") {
                    setStatus("Tất cả Staff đang bận, bạn đang ở hàng chờ");
                } else {
                    setStatus("Đã kết nối với nhân viên tư vấn");
                    enableComposer(true);
                }
                syncComposerAvailability();
                return true;
            })
            .catch(() => Boolean(conversationID));
    }

    function finishClosedConversation(conversation, messages) {
        if (Array.isArray(messages)) {
            showPrechat(false);
            messagesEl.innerHTML = "";
            messages.forEach(appendMessage);
        }
        setStatus("Cuộc trò chuyện đã kết thúc");
        conversationID = 0;
        conversationStatus = "Closed";
        conversationMessageCount = 0;
        waitingTextCount = 0;
        enableComposer(false);
        appendSystem(closeNoteText(conversation), "close-note");
        showPrechat(true);
        stopStatusSync();
        scrollToBottom();
    }

    function closeNoteText(conversation) {
        const note = String(conversation?.CloseNote || "").trim();
        return note || "Nhân viên đã đóng cuộc trò chuyện. Cảm ơn bạn đã liên hệ.";
    }

    function renderPrechatWelcome() {
        messagesEl.innerHTML =
            '<div class="support-chat-welcome">' +
            '  <i class="fa fa-headset"></i>' +
            '  <p>Hãy gửi câu hỏi đầu tiên để Aura Mobile kết nối bạn với Staff phù hợp.</p>' +
            '</div>';
    }

    function appendMessage(message) {
        if (message.MessageID && messagesEl.querySelector('[data-message-id="' + message.MessageID + '"]')) {
            return false;
        }
        messagesEl.querySelector(".support-chat-welcome")?.remove();
        const mine = String(message.SenderID || "") === currentAccountID;
        const row = document.createElement("div");
        row.className = "support-message " + (mine ? "me" : "them");
        row.dataset.messageId = message.MessageID || "";

        const bubble = document.createElement("div");
        bubble.className = "support-bubble";
        const type = String(message.MessageType || "Text").toLowerCase();
        if (type === "product") {
            bubble.classList.add("support-product-bubble");
            bubble.append(renderProductMessage(message));
        } else {
            const text = document.createElement("div");
            text.textContent = message.MessageBody || "";
            bubble.append(text);
        }

        const meta = document.createElement("span");
        meta.className = "support-message-time";
        meta.textContent = formatTime(message.CreatedAt);
        if (mine) {
            const status = document.createElement("em");
            status.className = "support-message-status";
            status.textContent = statusLabel(message.MessageStatus);
            meta.append(" · ", status);
        }
        bubble.append(meta);
        row.append(bubble);
        messagesEl.append(row);
        return true;
    }

    function renderProductMessage(message) {
        const products = normalizeProducts(message.Products);
        const wrap = document.createElement("div");
        wrap.className = "support-product-message";
        if (!products.length) {
            const text = document.createElement("span");
            text.textContent = message.MessageBody || "Đã gửi sản phẩm";
            wrap.append(text);
            return wrap;
        }
        products.forEach(product => wrap.append(productCard(product)));
        return wrap;
    }

    function productCard(product) {
        const detailUrl = productDetailUrl(product);
        const card = document.createElement("article");
        card.className = "support-product-card";
        card.innerHTML =
            '<a class="support-product-card-image" href="' + detailUrl + '">' +
            '  <img alt="">' +
            '</a>' +
            '<div class="support-product-card-body">' +
            '  <a class="support-product-card-name"></a>' +
            '  <span></span>' +
            '  <strong></strong>' +
            '  <div class="support-product-card-actions">' +
            '    <form method="post" action="' + contextPath + '/cart" class="client-add-cart-form support-product-cart-form">' +
            '      <input type="hidden" name="action" value="add">' +
            '      <input type="hidden" name="variantID">' +
            '      <input type="hidden" name="quantity" value="1">' +
            '      <button type="submit" title="Thêm vào giỏ hàng"><i class="fa fa-shopping-cart"></i></button>' +
            '    </form>' +
            '    <form method="post" action="' + contextPath + '/cart" class="support-product-cart-form">' +
            '      <input type="hidden" name="action" value="add">' +
            '      <input type="hidden" name="variantID">' +
            '      <input type="hidden" name="quantity" value="1">' +
            '      <button type="submit" name="buyNow" value="true" class="support-product-buy-now" title="Mua nhanh">Mua nhanh</button>' +
            '    </form>' +
            '  </div>' +
            '</div>';
        const image = card.querySelector("img");
        image.src = productImageUrl(product.ImageUrl);
        image.alt = product.ProductName || "Sản phẩm";
        image.onerror = () => image.src = contextPath + "/assets/client/img/product-1.png";
        card.querySelector(".support-product-card-name").href = detailUrl;
        card.querySelector(".support-product-card-name").textContent = product.ProductName || "Sản phẩm";
        card.querySelector("span").textContent = product.CategoryName || "";
        card.querySelector("strong").textContent = formatCurrency(product.Price);
        card.querySelectorAll('input[name="variantID"]').forEach(input => input.value = product.VariantID || "");
        return card;
    }

    function appendSystem(text, kind) {
        if (kind && messagesEl.querySelector('[data-support-system-kind="' + kind + '"]')) {
            return;
        }
        const item = document.createElement("div");
        item.className = "support-system-message";
        if (kind) {
            item.dataset.supportSystemKind = kind;
        }
        item.textContent = text;
        messagesEl.append(item);
        scrollToBottom();
    }

    function setStatus(text) {
        statusEl.textContent = text;
    }

    function enableComposer(enabled) {
        composer.classList.toggle("d-none", !enabled);
        input.disabled = !enabled;
        sendButton.disabled = !enabled;
        emojiButton.disabled = !enabled;
        productButton.disabled = !enabled;
        if (!enabled) {
            hideFloatingPanels();
        }
        syncComposerAvailability();
    }

    function syncComposerAvailability() {
        const composerVisible = !composer.classList.contains("d-none");
        const textAllowed = composerVisible && canSendWaitingText();
        const productAllowed = composerVisible && canSendProducts();
        input.disabled = !textAllowed;
        sendButton.disabled = !textAllowed;
        emojiButton.disabled = !textAllowed;
        productButton.disabled = !productAllowed;
        input.placeholder = textAllowed
            ? "Tin nhắn"
            : "Bạn đã gửi tối đa 5 tin nhắn trong lúc chờ Staff.";
        if (!productAllowed) {
            productPanel?.classList.add("d-none");
        }
        syncProductSelection();
    }

    function showPrechat(show) {
        if (!prechatForm) {
            return;
        }
        prechatForm.classList.toggle("d-none", !show);
        if (show) {
            enableComposer(false);
            clearPrechatError();
        }
    }

    function setPrechatError(message) {
        if (!prechatForm || !prechatError) {
            return;
        }
        prechatForm.classList.toggle("has-error", Boolean(message));
        prechatError.textContent = message || "";
    }

    function clearPrechatError() {
        setPrechatError("");
    }

    function openPanel() {
        root.classList.remove("menu-open");
        root.classList.add("panel-open");
        if (conversationID) {
            startStatusSync();
        }
    }

    function closePanel() {
        root.classList.remove("panel-open");
        showPrechat(false);
        enableComposer(false);
        hideFloatingPanels();
        stopStatusSync();
    }

    function openMenu() {
        closePanel();
        root.classList.add("menu-open");
    }

    function closeMenu() {
        root.classList.remove("menu-open");
    }

    function closeWidget() {
        closePanel();
        closeMenu();
    }

    function hideFloatingPanels() {
        emojiPanel?.classList.add("d-none");
        productPanel?.classList.add("d-none");
    }

    function scrollToBottom() {
        messagesEl.scrollTop = messagesEl.scrollHeight;
    }

    function formatTime(value) {
        if (!value || value === "null") {
            return "";
        }
        const date = new Date(String(value).replace(" ", "T"));
        if (Number.isNaN(date.getTime())) {
            return String(value).slice(0, 16);
        }
        return date.toLocaleTimeString("vi-VN", {hour: "2-digit", minute: "2-digit"});
    }

    function statusLabel(status) {
        if (status === "Read") {
            return "Đã xem";
        }
        if (status === "Delivered") {
            return "Đã nhận";
        }
        return "Đã gửi";
    }

    function updateMyMessageStatuses(status) {
        messagesEl.querySelectorAll(".support-message.me .support-message-status").forEach(item => {
            item.textContent = statusLabel(status);
        });
    }

    function setupEmojiPicker() {
        const emojis = ["😀", "😊", "😂", "😍", "👍", "👌", "👏", "🙏", "🔥", "🎉", "❤️", "✅", "📌", "⭐", "💬", "😅", "😎", "🤝"];
        emojiPanel.innerHTML = "";
        emojis.forEach(emoji => {
            const button = document.createElement("button");
            button.type = "button";
            button.textContent = emoji;
            button.addEventListener("click", () => {
                insertAtCursor(emoji);
                emojiPanel.classList.add("d-none");
            });
            emojiPanel.append(button);
        });
    }

    function insertAtCursor(text) {
        if (!input || input.disabled) {
            return;
        }
        const start = input.selectionStart ?? input.value.length;
        const end = input.selectionEnd ?? input.value.length;
        input.value = input.value.slice(0, start) + text + input.value.slice(end);
        const next = start + text.length;
        input.focus();
        input.setSelectionRange(next, next);
    }

    function loadProducts(keyword) {
        productList.innerHTML = '<div class="support-product-empty">Đang tải sản phẩm...</div>';
        fetch(contextPath + "/support-chat/products?q=" + encodeURIComponent(keyword || ""), {
            credentials: "include",
            headers: {"Accept": "application/json"}
        })
            .then(response => response.json())
            .then(data => {
                if (!data.success) {
                    throw new Error(data.message || "Không tải được sản phẩm.");
                }
                renderProductOptions(data.products || []);
            })
            .catch(error => {
                productList.innerHTML = "";
                const item = document.createElement("div");
                item.className = "support-product-empty";
                item.textContent = error.message || "Không tải được sản phẩm.";
                productList.append(item);
            });
    }

    function renderProductOptions(products) {
        productList.innerHTML = "";
        if (!products.length) {
            const empty = document.createElement("div");
            empty.className = "support-product-empty";
            empty.textContent = "Không tìm thấy sản phẩm phù hợp.";
            productList.append(empty);
            syncProductSelection();
            return;
        }
        products.forEach(product => {
            const productID = String(product.ProductID || "");
            const option = document.createElement("label");
            option.className = "support-product-option";
            option.innerHTML =
                '<input type="checkbox">' +
                '<img alt="">' +
                '<span><strong></strong><small></small><b></b></span>';
            const checkbox = option.querySelector("input");
            checkbox.checked = selectedProductIDs.includes(productID);
            checkbox.addEventListener("change", () => {
                if (checkbox.checked) {
                    if (selectedProductIDs.length >= 4) {
                        checkbox.checked = false;
                        appendSystem("Bạn chỉ có thể gửi tối đa 4 sản phẩm cùng lúc.");
                        return;
                    }
                    selectedProductIDs.push(productID);
                } else {
                    selectedProductIDs = selectedProductIDs.filter(id => id !== productID);
                }
                syncProductSelection();
            });
            const image = option.querySelector("img");
            image.src = productImageUrl(product.ImageUrl);
            image.alt = product.ProductName || "Sản phẩm";
            image.onerror = () => image.src = contextPath + "/assets/client/img/product-1.png";
            option.querySelector("strong").textContent = product.ProductName || "Sản phẩm";
            option.querySelector("small").textContent = product.CategoryName || "";
            option.querySelector("b").textContent = formatCurrency(product.Price);
            productList.append(option);
        });
        syncProductSelection();
    }

    function syncProductSelection() {
        productCount.textContent = selectedProductIDs.length + "/4 sản phẩm";
        const productAllowed = canSendProducts();
        productSend.disabled = selectedProductIDs.length === 0 || !productAllowed;
        productList.querySelectorAll(".support-product-option input").forEach(input => {
            input.disabled = !productAllowed || (!input.checked && selectedProductIDs.length >= 4);
        });
    }

    function sendProductIDs(productIDs) {
        const ids = (productIDs || []).map(id => Number(id)).filter(id => id > 0);
        if (!ids.length) {
            return;
        }
        ensureChatStarted({startMode: "product"})
            .then(() => {
                if (!canSendProducts()) {
                    appendSystem("Bạn đang ở hàng chờ. Vui lòng chờ Staff nhận hỗ trợ trước khi gửi thêm sản phẩm.", "waiting-product-limit");
                    syncComposerAvailability();
                    return;
                }
                send({type: "message_product_send", conversationID, productIDs: ids.slice(0, 4)});
                selectedProductIDs = [];
                productList.querySelectorAll(".support-product-option input").forEach(input => {
                    input.checked = false;
                });
                syncProductSelection();
                productPanel?.classList.add("d-none");
            })
            .catch(() => {});
    }

    function normalizeProducts(products) {
        if (Array.isArray(products)) {
            return products;
        }
        if (typeof products === "string" && products.trim()) {
            try {
                const parsed = JSON.parse(products);
                return Array.isArray(parsed) ? parsed : [];
            } catch (ignored) {
                return [];
            }
        }
        return [];
    }

    function productDetailUrl(product) {
        const raw = String(product.DetailUrl || "").trim();
        if (raw.startsWith("http")) {
            return raw;
        }
        if (raw.startsWith("/")) {
            return contextPath + raw;
        }
        return contextPath + "/product-detail?id=" + encodeURIComponent(product.ProductID || 0)
            + "&variantID=" + encodeURIComponent(product.VariantID || 0);
    }

    function productImageUrl(value) {
        const raw = String(value || "product-1.png").trim();
        if (/^(https?:|data:|blob:)/i.test(raw)) {
            return raw;
        }
        if (raw.startsWith("/")) {
            return contextPath + raw;
        }
        return contextPath + "/assets/client/img/" + raw;
    }

    function formatCurrency(value) {
        return new Intl.NumberFormat("vi-VN").format(Number(value || 0)) + " ₫";
    }

    function startStatusSync() {
        if (!loggedIn || !conversationID || statusSyncTimer) {
            return;
        }
        statusSyncTimer = window.setInterval(refreshActiveConversation, 30000);
    }

    function stopStatusSync() {
        window.clearInterval(statusSyncTimer);
        statusSyncTimer = null;
    }

    toggle.addEventListener("click", () => {
        if (root.classList.contains("panel-open")) {
            closePanel();
            return;
        }
        if (root.classList.contains("menu-open")) {
            closeMenu();
            return;
        }
        if (loggedIn) {
            showPrechat(false);
            enableComposer(false);
            setStatus("Đang kiểm tra cuộc trò chuyện...");
            loadActiveConversation().then(found => {
                if (found) {
                    openPanel();
                } else {
                    openMenu();
                }
            });
            return;
        }
        openMenu();
    });

    startButton.addEventListener("click", startChat);
    closeButton.addEventListener("click", closePanel);
    prechatForm?.addEventListener("submit", event => {
        event.preventDefault();
        const initialMessage = String(prechatInput?.value || "").trim();
        if (!initialMessage) {
            setPrechatError("Hãy nhập tin nhắn để chat!");
            prechatInput?.focus();
            return;
        }
        clearPrechatError();
        prechatSubmit.disabled = true;
        ensureChatStarted({initialMessage, requireInitialMessage: true})
            .then(() => {
                if (prechatInput) {
                    prechatInput.value = "";
                }
            })
            .catch(error => {
                if (error.message && error.message !== "login required") {
                    setPrechatError(error.message);
                }
            })
            .finally(() => {
                prechatSubmit.disabled = false;
            });
    });
    prechatInput?.addEventListener("input", () => {
        if (prechatInput.value.trim()) {
            clearPrechatError();
        }
    });

    emojiButton.addEventListener("click", event => {
        event.preventDefault();
        if (input.disabled) {
            return;
        }
        productPanel?.classList.add("d-none");
        emojiPanel?.classList.toggle("d-none");
    });

    productButton.addEventListener("click", event => {
        event.preventDefault();
        if (!canSendProducts()) {
            appendSystem("Bạn đang ở hàng chờ. Vui lòng chờ Staff nhận hỗ trợ trước khi gửi thêm sản phẩm.", "waiting-product-limit");
            syncComposerAvailability();
            return;
        }
        if (productButton.disabled) {
            return;
        }
        emojiPanel?.classList.add("d-none");
        productPanel?.classList.toggle("d-none");
        if (!productPanel.classList.contains("d-none") && !productList.dataset.loaded) {
            productList.dataset.loaded = "true";
            loadProducts("");
        }
    });

    productSearch.addEventListener("input", () => {
        window.clearTimeout(productSearchTimer);
        productSearchTimer = window.setTimeout(() => loadProducts(productSearch.value || ""), 260);
    });

    productSend.addEventListener("click", () => sendProductIDs(selectedProductIDs));

    composer.addEventListener("submit", event => {
        event.preventDefault();
        const body = input.value.trim();
        if (!body || !conversationID) {
            return;
        }
        if (!canSendWaitingText()) {
            appendSystem("Bạn đã gửi tối đa 5 tin nhắn trong lúc chờ Staff. Vui lòng chờ nhân viên phản hồi.", "waiting-text-limit");
            syncComposerAvailability();
            return;
        }
        send({type: "message_send", conversationID, body});
        input.value = "";
        emojiPanel?.classList.add("d-none");
    });

    input.addEventListener("input", () => {
        if (conversationID && input.value.trim()) {
            send({type: "typing", conversationID});
        }
    });

    document.addEventListener("click", event => {
        const quickButton = event.target.closest("[data-support-product-button]");
        if (quickButton) {
            event.preventDefault();
            sendProductIDs([quickButton.dataset.productId]);
            return;
        }
        if (!root.contains(event.target)) {
            closeWidget();
            return;
        }
        if (!composer.contains(event.target) && !root.contains(event.target.closest(".support-chat-panel"))) {
            hideFloatingPanels();
        }
    });

    document.addEventListener("keydown", event => {
        if (event.key === "Escape") {
            closeWidget();
        }
    });

    setupEmojiPicker();
    syncProductSelection();

    window.AuraSupportChat = {
        start: startChat,
        sendProductIDs
    };
})();
