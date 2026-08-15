(function () {
    const root = document.querySelector("[data-admin-chat]");
    if (!root) {
        return;
    }

    const contextPath = root.dataset.contextPath || window.AuraRealtime?.contextPath || "";
    const mode = root.dataset.chatMode || "internal";
    const currentAccountID = Number(root.dataset.currentAccountId || window.AuraRealtime?.accountID || 0);
    const threadList = root.querySelector("[data-chat-thread-list]");
    const contactList = root.querySelector("[data-chat-contact-list]");
    const messagesEl = root.querySelector("[data-chat-messages]");
    const activeName = root.querySelector("[data-chat-active-name]");
    const activeStatus = root.querySelector("[data-chat-active-status]");
    const activeAvatar = root.querySelector("[data-chat-active-avatar]");
    const input = root.querySelector("[data-chat-input]");
    const sendButton = root.querySelector("[data-chat-send]");
    const composer = root.querySelector("[data-chat-composer]");
    const takeButton = root.querySelector("[data-chat-take]");
    const closeButton = root.querySelector("[data-chat-close]");
    const refreshButton = root.querySelector("[data-chat-refresh]");
    const searchInput = root.querySelector("[data-chat-search]");
    const typingEl = root.querySelector("[data-chat-typing]");
    const emojiButton = root.querySelector("[data-chat-emoji-toggle]");
    const emojiPanel = root.querySelector("[data-chat-emoji-panel]");

    const state = {
        threads: [],
        contacts: [],
        activeConversationID: Number(new URLSearchParams(window.location.search).get("conversationID") || 0),
        activeConversation: null,
        search: "",
        lastMessageDateKey: "",
        openRequestSeq: 0,
        openController: null
    };

    function fetchJson(url, options = {}) {
        return fetch(url, options).then(response => {
            if (!response.ok) {
                throw new Error("HTTP " + response.status);
            }
            return response.json();
        });
    }

    function findThread(conversationID) {
        const id = Number(conversationID || 0);
        return state.threads.find(thread => Number(thread.ConversationID) === id) || null;
    }

    function activateThread(thread) {
        if (!thread || !thread.ConversationID) {
            return;
        }
        const conversationID = Number(thread.ConversationID);
        if (mode === "support" && thread.Status === "Waiting") {
            state.activeConversation = thread;
            state.activeConversationID = conversationID;
            renderWaitingPreview(thread);
            renderThreads();
            return;
        }
        openConversation(conversationID);
    }

    function loadData(openAfterLoad, options = {}) {
        const shouldOpen = options.openConversation !== false;
        const quiet = options.quiet === true;
        fetch(contextPath + "/admin/chat/data?mode=" + encodeURIComponent(mode), {
            credentials: "include",
            headers: {"Accept": "application/json"}
        })
            .then(response => response.json())
            .then(data => {
                if (!data.success) {
                    showEmpty(data.message || "Không tải được dữ liệu chat.");
                    return;
                }
                state.threads = data.threads || [];
                state.contacts = data.contacts || [];
                renderContacts();
                renderThreads();
                if (!shouldOpen) {
                    return;
                }
                const requestedID = Number(openAfterLoad || state.activeConversationID || 0);
                const requestedThread = requestedID ? findThread(requestedID) : null;
                if (requestedThread) {
                    activateThread(requestedThread);
                } else if (state.threads.length) {
                    activateThread(state.threads[0]);
                } else {
                    clearActive(mode === "support" ? "Chưa có yêu cầu hỗ trợ đang mở." : "Chưa có hội thoại.");
                }
            })
            .catch(() => {
                if (!quiet) {
                    showEmpty("Không kết nối được máy chủ chat.");
                }
            });
    }

    function renderContacts() {
        if (!contactList) {
            return;
        }
        contactList.innerHTML = "";
        if (!state.contacts.length) {
            contactList.append(smallEmpty("Chưa có liên hệ phù hợp"));
            return;
        }
        state.contacts.forEach(contact => {
            const button = document.createElement("button");
            button.type = "button";
            button.className = "admin-chat-contact-pill";
            button.dataset.name = contact.FullName || "";
            button.innerHTML = '<span class="admin-chat-contact-avatar"></span><strong></strong><small></small>';
            renderAvatar(button.querySelector(".admin-chat-contact-avatar"), contact.FullName || contact.Email, contact.AvatarUrl, isOnline(contact));
            button.querySelector("strong").textContent = contact.FullName || contact.Email || "Nhân viên";
            button.querySelector("small").textContent = contact.RoleName || "";
            button.addEventListener("click", () => startInternalChat(contact.AccountID));
            contactList.append(button);
        });
    }

    function renderThreads() {
        threadList.innerHTML = "";
        const threads = state.threads.filter(matchesSearch);
        if (!threads.length) {
            threadList.append(smallEmpty(mode === "support" ? "Chưa có yêu cầu hỗ trợ" : "Chưa có hội thoại"));
            return;
        }
        threads.forEach(thread => threadList.append(threadButton(thread)));
    }

    function threadButton(thread) {
        const button = document.createElement("button");
        button.type = "button";
        button.className = "admin-chat-thread";
        if (Number(thread.ConversationID) === Number(state.activeConversationID)) {
            button.classList.add("active");
        }
        const name = displayName(thread);
        button.innerHTML =
            '<span class="admin-chat-thread-avatar"></span>' +
            '<span class="admin-chat-thread-main"><strong></strong><small></small></span>' +
            '<span class="admin-chat-thread-meta"><em></em><b class="d-none"></b></span>';
        renderAvatar(button.querySelector(".admin-chat-thread-avatar"), name, avatarValue(thread), isOnline(thread));
        button.querySelector("strong").textContent = name;
        button.querySelector("small").textContent = previewText(thread);
        button.querySelector("em").textContent = shortStatus(thread);
        const unread = Number(thread.UnreadCount || 0);
        const badge = button.querySelector("b");
        if (unread > 0) {
            badge.textContent = unread > 99 ? "99+" : unread;
            badge.classList.remove("d-none");
        }
        button.addEventListener("click", () => {
            activateThread(thread);
        });
        return button;
    }

    function matchesSearch(thread) {
        const keyword = state.search.trim().toLowerCase();
        if (!keyword) {
            return true;
        }
        return [displayName(thread), thread.LastMessage, thread.CustomerEmail, thread.CustomerPhone, thread.OtherEmail]
            .filter(Boolean)
            .some(value => String(value).toLowerCase().includes(keyword));
    }

    function openConversation(conversationID) {
        if (!conversationID) {
            return;
        }
        const requestedConversationID = Number(conversationID);
        const requestSeq = ++state.openRequestSeq;
        if (state.openController) {
            state.openController.abort();
            state.openController = null;
        }
        const requestOptions = {
            credentials: "include",
            headers: {"Accept": "application/json"}
        };
        if (window.AbortController) {
            state.openController = new AbortController();
            requestOptions.signal = state.openController.signal;
        }
        fetchJson(contextPath + "/admin/chat/messages?conversationID=" + encodeURIComponent(requestedConversationID), requestOptions)
            .then(data => {
                if (requestSeq !== state.openRequestSeq) {
                    return;
                }
                if (!data.success || !data.conversation || !data.conversation.ConversationID) {
                    showEmpty("Không mở được hội thoại.");
                    return;
                }
                state.activeConversationID = Number(data.conversation.ConversationID);
                state.activeConversation = data.conversation;
                renderActiveHead(data.conversation);
                renderMessages(data.messages || []);
                renderThreads();
                markRead();
            })
            .catch(error => {
                if (error.name === "AbortError" || requestSeq !== state.openRequestSeq) {
                    return;
                }
                if (!state.activeConversation || Number(state.activeConversationID) !== requestedConversationID) {
                    showEmpty("Không tải được tin nhắn.");
                }
            });
    }

    function renderActiveHead(conversation) {
        const name = displayName(conversation);
        activeName.textContent = name;
        activeStatus.textContent = statusText(conversation);
        renderAvatar(activeAvatar, name, avatarValue(conversation), isOnline(conversation));
        const isWaiting = mode === "support" && conversation.Status === "Waiting";
        const isClosed = conversation.Status === "Closed";
        takeButton?.classList.toggle("d-none", !isWaiting);
        closeButton?.classList.toggle("d-none", !(mode === "support" && !isWaiting && !isClosed));
        input.disabled = isWaiting || isClosed;
        sendButton.disabled = isWaiting || isClosed;
        if (emojiButton) {
            emojiButton.disabled = isWaiting || isClosed;
        }
        input.placeholder = isClosed ? "Cuộc trò chuyện đã đóng" : (isWaiting ? "Hãy nhận hỗ trợ trước khi nhắn" : "Nhập tin nhắn...");
    }

    function clearActive(message) {
        state.activeConversationID = 0;
        state.activeConversation = null;
        state.lastMessageDateKey = "";
        activeName.textContent = mode === "support" ? "Hỗ trợ khách hàng" : "Chọn một hội thoại";
        activeStatus.textContent = mode === "support" ? "Chưa có yêu cầu hỗ trợ đang mở" : "Danh sách hội thoại nằm ở bên trái";
        renderAvatar(activeAvatar, "Aura Mobile", "", false);
        takeButton?.classList.add("d-none");
        closeButton?.classList.add("d-none");
        input.disabled = true;
        sendButton.disabled = true;
        if (emojiButton) {
            emojiButton.disabled = true;
        }
        input.placeholder = mode === "support" ? "Chưa có cuộc hỗ trợ" : "Chọn hội thoại để nhắn";
        showEmpty(message);
    }

    function renderWaitingPreview(conversation) {
        messagesEl.innerHTML = "";
        const box = document.createElement("div");
        box.className = "admin-chat-empty-state";
        box.innerHTML = '<i class="bi bi-hourglass-split"></i><strong></strong><span></span>';
        box.querySelector("strong").textContent = "Khách đang chờ Staff rảnh";
        box.querySelector("span").textContent = "Nếu bạn không có cuộc hỗ trợ đang mở, hãy bấm Nhận hỗ trợ.";
        messagesEl.append(box);
        renderActiveHead(conversation);
    }

    function renderMessages(messages) {
        messagesEl.innerHTML = "";
        state.lastMessageDateKey = "";
        if (!messages.length) {
            const box = document.createElement("div");
            box.className = "admin-chat-empty-state";
            box.innerHTML = '<i class="bi bi-chat-dots"></i><strong>Chưa có tin nhắn</strong><span>Hãy gửi lời chào đầu tiên.</span>';
            messagesEl.append(box);
            return;
        }
        messages.forEach(message => appendMessage(message));
        scrollToBottom();
    }

    function appendMessage(message) {
        if (message.MessageID && messagesEl.querySelector('[data-message-id="' + message.MessageID + '"]')) {
            return;
        }
        if (!messagesEl.querySelector(".admin-chat-message")) {
            messagesEl.querySelector(".admin-chat-empty-state")?.remove();
        }
        appendInternalDateDivider(message);
        const mine = Number(message.SenderID) === currentAccountID;
        const row = document.createElement("div");
        row.className = "admin-chat-message " + (mine ? "me" : "them");
        row.dataset.messageId = message.MessageID || "";
        if (!mine) {
            const avatar = document.createElement("span");
            avatar.className = "admin-chat-message-avatar";
            renderAvatar(avatar, message.SenderName || displayName(state.activeConversation || {}), message.SenderAvatarUrl || avatarValue(state.activeConversation), false);
            row.append(avatar);
        }
        const bubble = document.createElement("div");
        bubble.className = "admin-chat-bubble";
        const type = String(message.MessageType || "Text").toLowerCase();
        if (type === "product") {
            bubble.classList.add("admin-chat-product-bubble");
            bubble.append(renderProductMessage(message, false));
        } else {
            const text = document.createElement("div");
            text.textContent = message.MessageBody || "";
            bubble.append(text);
        }
        const meta = document.createElement("span");
        meta.className = "admin-chat-time";
        meta.textContent = formatTime(message.CreatedAt);
        if (mine) {
            const status = document.createElement("em");
            status.className = "admin-chat-message-status";
            status.textContent = statusLabel(message.MessageStatus);
            meta.append(" · ", status);
        }
        bubble.append(meta);
        row.append(bubble);
        messagesEl.append(row);
    }

    function startInternalChat(targetID) {
        const body = new URLSearchParams();
        body.set("targetID", targetID);
        fetch(contextPath + "/admin/chat/internal/start", {
            method: "POST",
            credentials: "include",
            headers: {"Accept": "application/json", "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8"},
            body
        })
            .then(response => response.json())
            .then(data => {
                if (!data.success) {
                    showEmpty(data.message || "Không tạo được chat nội bộ.");
                    return;
                }
                loadData(Number(data.conversation.ConversationID));
            })
            .catch(() => showEmpty("Không tạo được chat nội bộ."));
    }

    function takeSupport() {
        if (!state.activeConversationID) {
            return;
        }
        const body = new URLSearchParams();
        body.set("conversationID", state.activeConversationID);
        fetch(contextPath + "/admin/chat/support/take", {
            method: "POST",
            credentials: "include",
            headers: {"Accept": "application/json", "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8"},
            body
        })
            .then(response => response.json())
            .then(data => {
                if (!data.success) {
                    showEmpty(data.message || "Không nhận được hỗ trợ.");
                    return;
                }
                loadData(Number(data.conversation.ConversationID));
            })
            .catch(() => showEmpty("Không nhận được hỗ trợ."));
    }

    function closeSupport() {
        if (!state.activeConversationID || !window.confirm("Đóng cuộc hỗ trợ này?")) {
            return;
        }
        window.AuraRealtime?.send({type: "support_close", conversationID: state.activeConversationID});
    }

    function sendMessage(text) {
        const body = text.trim();
        if (!body || !state.activeConversationID) {
            return;
        }
        window.AuraRealtime?.send({
            type: "message_send",
            conversationID: state.activeConversationID,
            body
        });
        input.value = "";
    }

    function markRead() {
        if (!state.activeConversationID) {
            return;
        }
        window.AuraRealtime?.send({type: "message_read", conversationID: state.activeConversationID});
    }

    function updateMessageStatuses(status) {
        messagesEl.querySelectorAll(".admin-chat-message.me .admin-chat-message-status")
            .forEach(item => item.textContent = statusLabel(status));
    }

    function showEmpty(message) {
        messagesEl.innerHTML = "";
        const box = document.createElement("div");
        box.className = "admin-chat-empty-state";
        box.innerHTML = '<i class="bi bi-exclamation-circle"></i><strong></strong><span></span>';
        box.querySelector("strong").textContent = "Thông báo";
        box.querySelector("span").textContent = message;
        messagesEl.append(box);
    }

    function smallEmpty(message) {
        const item = document.createElement("div");
        item.className = "admin-chat-empty-small";
        item.textContent = message;
        return item;
    }

    function displayName(conversation) {
        if (mode === "support" || conversation.ConversationType === "Support") {
            return conversation.CustomerName || conversation.CustomerEmail || "Khách hàng";
        }
        return conversation.OtherName || conversation.OtherEmail || "Nhân viên";
    }

    function statusText(conversation) {
        if (conversation.Status === "Waiting") {
            return "Đang chờ Staff rảnh";
        }
        if (conversation.Status === "Closed") {
            return "Đã đóng cuộc trò chuyện";
        }
        if (conversation.ConversationType === "Support" || mode === "support") {
            return conversation.StaffName ? "Đang hỗ trợ bởi " + conversation.StaffName : "Đang hỗ trợ";
        }
        if (isOnline(conversation)) {
            return "Online";
        }
        if (conversation.OtherLastSeenAt) {
            return "Hoạt động " + relativeTime(conversation.OtherLastSeenAt).toLowerCase();
        }
        return conversation.OtherRoleName || "Chat nội bộ";
    }

    function previewText(thread) {
        let text;
        if (String(thread.LastMessageType || "").toLowerCase() === "product") {
            text = thread.LastMessage || "Đã gửi sản phẩm";
        } else {
            text = thread.LastMessage || statusText(thread);
        }
        if (thread.LastMessage && Number(thread.LastSenderID || 0) === currentAccountID) {
            return "Bạn: " + text;
        }
        return text;
    }

    function shortStatus(conversation) {
        if (conversation.Status === "Waiting") {
            return "Chờ";
        }
        if (conversation.Status === "Closed") {
            return "Đóng";
        }
        return relativeTime(conversation.LastMessageCreatedAt || conversation.LastMessageAt || conversation.CreatedAt);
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

    function formatTime(value) {
        const date = parseDate(value);
        if (!date) {
            return value && value !== "null" ? String(value).slice(0, 16) : "";
        }
        return date.toLocaleTimeString("vi-VN", {hour: "2-digit", minute: "2-digit"});
    }

    function appendInternalDateDivider(message) {
        if (mode !== "internal") {
            return;
        }
        const date = parseDate(message.CreatedAt);
        if (!date) {
            return;
        }
        const key = date.getFullYear() + "-" + String(date.getMonth() + 1).padStart(2, "0") + "-" + String(date.getDate()).padStart(2, "0");
        if (key === state.lastMessageDateKey) {
            return;
        }
        state.lastMessageDateKey = key;
        const divider = document.createElement("div");
        divider.className = "admin-chat-date-divider";
        divider.textContent = formatInternalDateLabel(date);
        messagesEl.append(divider);
    }

    function formatInternalDateLabel(date) {
        const time = date.toLocaleTimeString("vi-VN", {hour: "2-digit", minute: "2-digit"});
        const now = new Date();
        const weekStart = startOfWeek(now);
        const dayStart = new Date(date.getFullYear(), date.getMonth(), date.getDate());
        if (dayStart >= weekStart) {
            const weekday = date.toLocaleDateString("vi-VN", {weekday: "long"});
            return capitalize(weekday) + " " + time;
        }
        return time + " " + date.toLocaleDateString("vi-VN", {
            day: "numeric",
            month: "long",
            year: "numeric"
        });
    }

    function startOfWeek(value) {
        const date = new Date(value.getFullYear(), value.getMonth(), value.getDate());
        const day = date.getDay() || 7;
        date.setDate(date.getDate() - day + 1);
        return date;
    }

    function capitalize(value) {
        const text = String(value || "");
        return text.charAt(0).toUpperCase() + text.slice(1);
    }

    function renderProductMessage(message, includeCustomerActions) {
        const products = normalizeProducts(message.Products);
        const wrap = document.createElement("div");
        wrap.className = "admin-chat-products";
        if (!products.length) {
            const empty = document.createElement("span");
            empty.textContent = message.MessageBody || "Đã gửi sản phẩm";
            wrap.append(empty);
            return wrap;
        }
        products.forEach(product => {
            const card = document.createElement("article");
            card.className = "admin-chat-product-card";
            const detailUrl = productDetailUrl(product);
            card.innerHTML =
                '<a class="admin-chat-product-thumb" href="' + detailUrl + '" target="_blank" rel="noopener">' +
                '  <img alt="">' +
                '</a>' +
                '<div class="admin-chat-product-info">' +
                '  <a class="admin-chat-product-name" target="_blank" rel="noopener"></a>' +
                '  <span class="admin-chat-product-category"></span>' +
                '  <strong></strong>' +
                '</div>';
            const image = card.querySelector("img");
            image.src = productImageUrl(product.ImageUrl);
            image.alt = product.ProductName || "Sản phẩm";
            image.onerror = () => image.src = contextPath + "/assets/client/img/product-1.png";
            card.querySelector(".admin-chat-product-name").href = detailUrl;
            card.querySelector(".admin-chat-product-name").textContent = product.ProductName || "Sản phẩm";
            card.querySelector(".admin-chat-product-category").textContent = product.CategoryName || "";
            card.querySelector("strong").textContent = formatCurrency(product.Price);
            wrap.append(card);
        });
        return wrap;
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
        const productID = product.ProductID || 0;
        const variantID = product.VariantID || 0;
        return contextPath + "/product-detail?id=" + encodeURIComponent(productID) + "&variantID=" + encodeURIComponent(variantID);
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
        const number = Number(value || 0);
        return new Intl.NumberFormat("vi-VN").format(number) + " ₫";
    }

    function relativeTime(value) {
        const date = parseDate(value);
        if (!date) {
            return "";
        }
        const now = new Date();
        const diffMs = now.getTime() - date.getTime();
        if (diffMs >= 0 && diffMs < 60 * 1000) {
            return "Vừa xong";
        }
        if (diffMs >= 0 && diffMs < 60 * 60 * 1000) {
            return Math.max(1, Math.floor(diffMs / 60000)) + "p trước";
        }
        if (diffMs >= 0 && diffMs < 24 * 60 * 60 * 1000) {
            return Math.floor(diffMs / 3600000) + " giờ trước";
        }

        const startToday = new Date(now.getFullYear(), now.getMonth(), now.getDate());
        const startDate = new Date(date.getFullYear(), date.getMonth(), date.getDate());
        const dayDiff = Math.round((startToday - startDate) / 86400000);
        if (dayDiff === 1) {
            return "Hôm qua";
        }
        if (dayDiff === 2) {
            return "Hôm kia";
        }
        const options = date.getFullYear() === now.getFullYear()
                ? {day: "numeric", month: "short"}
                : {day: "numeric", month: "short", year: "numeric"};
        return date.toLocaleDateString("vi-VN", options).replace(/\./g, "");
    }

    function parseDate(value) {
        if (!value || value === "null") {
            return null;
        }
        const normalized = String(value).replace(" ", "T");
        const date = new Date(normalized);
        if (Number.isNaN(date.getTime())) {
            return null;
        }
        return date;
    }

    function initials(name) {
        return String(name || "AM")
            .trim()
            .split(/\s+/)
            .slice(0, 2)
            .map(part => part.charAt(0).toUpperCase())
            .join("") || "AM";
    }

    function avatarValue(item) {
        if (!item) {
            return "";
        }
        if (mode === "support" || item.ConversationType === "Support") {
            return item.CustomerAvatarUrl || item.AvatarUrl || "";
        }
        return item.OtherAvatarUrl || item.AvatarUrl || item.SenderAvatarUrl || "";
    }

    function avatarSrc(value) {
        const raw = String(value || "").trim();
        if (!raw) {
            return "";
        }
        if (/^(https?:|data:|blob:)/i.test(raw)) {
            return raw;
        }
        if (raw.startsWith("app/")) {
            return contextPath + "/assets/app/img/" + raw.slice(4);
        }
        if (raw.startsWith("/")) {
            return contextPath + raw;
        }
        return contextPath + "/assets/client/img/" + raw;
    }

    function renderAvatar(container, name, avatarUrl, online) {
        if (!container) {
            return;
        }
        container.innerHTML = "";
        container.classList.add("admin-chat-avatar-frame");

        const fallback = document.createElement("span");
        fallback.className = "admin-chat-avatar-initial";
        fallback.textContent = initials(name);
        container.append(fallback);

        const src = avatarSrc(avatarUrl);
        if (src) {
            const image = document.createElement("img");
            image.src = src;
            image.alt = name || "Avatar";
            image.loading = "lazy";
            image.onerror = () => image.remove();
            container.append(image);
        }

        if (online) {
            const dot = document.createElement("i");
            dot.className = "admin-chat-online-dot";
            container.append(dot);
        }
    }

    function isOnline(item) {
        if (!item) {
            return false;
        }
        if (mode === "support" || item.ConversationType === "Support") {
            return false;
        }
        return ["true", "1", "yes"].includes(String(item.OtherIsOnline ?? item.IsOnline ?? item.StaffIsOnline ?? "").toLowerCase());
    }

    function scrollToBottom() {
        messagesEl.scrollTop = messagesEl.scrollHeight;
    }

    function setupEmojiPicker() {
        if (!emojiButton || !emojiPanel) {
            return;
        }
        const emojis = ["😀", "😊", "😂", "😍", "👍", "👌", "👏", "🙏", "🔥", "🎉", "❤️", "✅", "📌", "⭐", "💬", "😅", "😎", "🤝"];
        emojiPanel.innerHTML = "";
        emojis.forEach(emoji => {
            const button = document.createElement("button");
            button.type = "button";
            button.textContent = emoji;
            button.addEventListener("click", () => {
                insertEmoji(emoji);
                emojiPanel.classList.add("d-none");
            });
            emojiPanel.append(button);
        });
    }

    function insertEmoji(emoji) {
        if (!input || input.disabled) {
            return;
        }
        const start = input.selectionStart ?? input.value.length;
        const end = input.selectionEnd ?? input.value.length;
        input.value = input.value.slice(0, start) + emoji + input.value.slice(end);
        const next = start + emoji.length;
        input.focus();
        input.setSelectionRange(next, next);
    }

    composer.addEventListener("submit", event => {
        event.preventDefault();
        sendMessage(input.value);
    });

    input.addEventListener("input", () => {
        if (state.activeConversationID && input.value.trim()) {
            window.AuraRealtime?.send({type: "typing", conversationID: state.activeConversationID});
        }
    });

    takeButton?.addEventListener("click", takeSupport);
    closeButton?.addEventListener("click", closeSupport);
    refreshButton?.addEventListener("click", () => loadData(state.activeConversationID));
    emojiButton?.addEventListener("click", event => {
        event.preventDefault();
        if (!input.disabled) {
            emojiPanel?.classList.toggle("d-none");
        }
    });
    document.addEventListener("click", event => {
        if (!emojiPanel || emojiPanel.classList.contains("d-none")) {
            return;
        }
        if (!composer.contains(event.target)) {
            emojiPanel.classList.add("d-none");
        }
    });
    searchInput?.addEventListener("input", () => {
        state.search = searchInput.value || "";
        renderThreads();
    });

    window.AuraRealtime?.subscribe("message_new", payload => {
        if (Number(payload.conversationID) === Number(state.activeConversationID)) {
            appendMessage(payload.message || {});
            scrollToBottom();
            if (Number(payload.message?.SenderID || 0) !== currentAccountID) {
                window.AuraRealtime?.send({type: "message_delivered", conversationID: state.activeConversationID});
                window.AuraRealtime?.send({type: "message_read", conversationID: state.activeConversationID});
            }
        }
        loadData(0, {openConversation: false, quiet: true});
    });

    window.AuraRealtime?.subscribe("message_delivered", payload => {
        if (Number(payload.accountID || 0) === currentAccountID) {
            return;
        }
        if (Number(payload.conversationID) === Number(state.activeConversationID)) {
            updateMessageStatuses("Delivered");
        }
    });

    window.AuraRealtime?.subscribe("message_read", payload => {
        if (Number(payload.accountID || 0) === currentAccountID) {
            return;
        }
        if (Number(payload.conversationID) === Number(state.activeConversationID)) {
            updateMessageStatuses("Read");
        }
    });

    window.AuraRealtime?.subscribe("support_assigned", payload => {
        loadData(Number(payload.conversationID || state.activeConversationID));
    });

    window.AuraRealtime?.subscribe("support_closed", payload => {
        const closedID = Number(payload.conversationID || 0);
        if (closedID && closedID === Number(state.activeConversationID)) {
            clearActive("Cuộc hỗ trợ đã đóng và đã được ẩn khỏi danh sách.");
        }
        loadData(0);
    });

    let typingTimer;
    window.AuraRealtime?.subscribe("typing", payload => {
        if (Number(payload.conversationID) !== Number(state.activeConversationID)) {
            return;
        }
        typingEl.textContent = (payload.fullName || "Người dùng") + " đang nhập...";
        window.clearTimeout(typingTimer);
        typingTimer = window.setTimeout(() => typingEl.textContent = "", 1400);
    });

    setupEmojiPicker();
    loadData(state.activeConversationID);
})();
