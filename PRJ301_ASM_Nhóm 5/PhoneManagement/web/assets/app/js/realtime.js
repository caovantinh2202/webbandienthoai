(function () {
    const body = document.body;
    const contextPath = body?.dataset.contextPath || "";
    const accountID = body?.dataset.accountId || "";
    const roleName = body?.dataset.roleName || "";
    const listeners = new Map();
    let socket;
    let reconnectTimer;
    let reconnectAttempts = 0;
    let summaryTimer;

    function subscribe(type, handler) {
        if (!listeners.has(type)) {
            listeners.set(type, new Set());
        }
        listeners.get(type).add(handler);
        return () => listeners.get(type)?.delete(handler);
    }

    function emit(type, payload) {
        listeners.get(type)?.forEach(handler => handler(payload));
        listeners.get("*")?.forEach(handler => handler(payload));
    }

    function wsUrl() {
        const protocol = window.location.protocol === "https:" ? "wss:" : "ws:";
        return protocol + "//" + window.location.host + contextPath + "/ws/realtime";
    }

    function connect() {
        if (!accountID || socket?.readyState === WebSocket.OPEN || socket?.readyState === WebSocket.CONNECTING) {
            return socket;
        }
        socket = new WebSocket(wsUrl());
        socket.addEventListener("open", () => {
            reconnectAttempts = 0;
            emit("socket_open", {});
        });
        socket.addEventListener("message", event => {
            try {
                const payload = JSON.parse(event.data);
                emit(payload.type || "message", payload);
                if (["message_new", "message_delivered", "message_read", "support_started", "support_assigned", "support_closed", "notification_new"].includes(payload.type)) {
                    scheduleSummaryRefresh();
                }
            } catch (ignored) {
            }
        });
        socket.addEventListener("close", () => {
            emit("socket_close", {});
            if (reconnectTimer) {
                window.clearTimeout(reconnectTimer);
            }
            reconnectAttempts += 1;
            reconnectTimer = window.setTimeout(connect, Math.min(12000, 1000 + reconnectAttempts * 1400));
        });
        return socket;
    }

    function send(payload) {
        connect();
        const message = JSON.stringify(payload);
        if (socket?.readyState === WebSocket.OPEN) {
            socket.send(message);
            return true;
        }
        window.setTimeout(() => {
            if (socket?.readyState === WebSocket.OPEN) {
                socket.send(message);
            }
        }, 500);
        return false;
    }

    function scheduleSummaryRefresh() {
        if (summaryTimer) {
            window.clearTimeout(summaryTimer);
        }
        summaryTimer = window.setTimeout(refreshSummary, 250);
    }

    function refreshSummary() {
        if (!document.querySelector("[data-admin-chat-badge], [data-admin-notification-badge]")) {
            return;
        }
        fetch(contextPath + "/admin/realtime/summary", {
            credentials: "include",
            headers: {"Accept": "application/json"}
        })
            .then(response => response.ok ? response.json() : null)
            .then(data => {
                if (!data || !data.success) {
                    return;
                }
                renderChatSummary(data);
                renderNotificationSummary(data);
            })
            .catch(() => {});
    }

    function renderBadge(selector, count) {
        const badge = document.querySelector(selector);
        if (!badge) {
            return;
        }
        const total = Number(count || 0);
        badge.textContent = total > 99 ? "99+" : String(total);
        badge.classList.toggle("d-none", total <= 0);
    }

    function renderChatSummary(data) {
        renderBadge("[data-admin-chat-badge]", data.chatUnreadCount);
        const header = document.querySelector("[data-admin-chat-header]");
        if (header) {
            const unread = Number(data.chatUnreadCount || 0);
            header.textContent = unread > 0 ? unread + " tin nội bộ chưa xem" : "Chat nội bộ gần đây";
        }
        const holder = document.querySelector("[data-admin-chat-items]");
        if (!holder) {
            return;
        }
        holder.innerHTML = "";
        const items = Array.isArray(data.chatItems) ? data.chatItems : [];
        if (!items.length) {
            holder.append(emptyDropdownItem("Chưa có hội thoại nội bộ"));
            return;
        }
        items.forEach(item => holder.append(chatDropdownItem(item)));
    }

    function renderNotificationSummary(data) {
        renderBadge("[data-admin-notification-badge]", data.notificationUnreadCount);
        const header = document.querySelector("[data-admin-notification-header]");
        if (header) {
            const unread = Number(data.notificationUnreadCount || 0);
            header.textContent = unread > 0 ? unread + " thông báo chưa xem" : "Thông báo gần đây";
        }
        const holder = document.querySelector("[data-admin-notification-items]");
        if (!holder) {
            return;
        }
        holder.innerHTML = "";
        const items = Array.isArray(data.notificationItems) ? data.notificationItems : [];
        if (!items.length) {
            holder.append(emptyDropdownItem("Không có thông báo gần đây"));
            return;
        }
        items.forEach(item => holder.append(notificationDropdownItem(item)));
    }

    function emptyDropdownItem(text) {
        const item = document.createElement("div");
        item.className = "dropdown-item text-secondary";
        item.textContent = text;
        return item;
    }

    function chatDropdownItem(item) {
        const link = document.createElement("a");
        const conversationID = item.ConversationID || "";
        const unread = Number(item.UnreadCount || 0);
        link.href = contextPath + "/admin/internal-chat?conversationID=" + encodeURIComponent(conversationID);
        link.className = "dropdown-item admin-header-chat-item";
        link.classList.toggle("is-unread", unread > 0);

        const avatar = document.createElement("span");
        avatar.className = "admin-header-avatar";
        renderHeaderAvatar(avatar, item.DisplayName || "AM", valueText(item.AvatarUrl));
        const body = document.createElement("span");
        body.className = "admin-header-item-body";

        const title = document.createElement("strong");
        title.textContent = item.DisplayName || "Cuộc trò chuyện";
        const message = document.createElement("small");
        message.textContent = chatPreview(item);
        const meta = document.createElement("em");
        const time = relativeTime(item.LastMessageCreatedAt);
        meta.textContent = unread > 0
                ? (time ? time + " · " : "") + unread + " chưa xem"
                : (time || "Đã xem");

        body.append(title, message, meta);
        link.append(avatar, body);
        return link;
    }

    function notificationDropdownItem(item) {
        const link = document.createElement("a");
        const notificationID = valueText(item.NotificationID);
        link.href = contextPath + "/admin/realtime/notifications/open?id=" + encodeURIComponent(notificationID);
        link.className = "dropdown-item admin-header-notification-item";
        link.classList.toggle("is-unread", String(item.IsRead) === "false" || String(item.IsRead) === "0");

        const icon = document.createElement("i");
        icon.className = iconForNotification(item.NotificationType);
        const body = document.createElement("span");
        body.className = "admin-header-item-body";
        const title = document.createElement("strong");
        title.textContent = item.Title || "Thông báo";
        const message = document.createElement("small");
        message.textContent = item.Message || "";
        const meta = document.createElement("em");
        meta.textContent = notificationMeta(item);
        body.append(title, message, meta);
        link.append(icon, body);
        return link;
    }

    function iconForNotification(type) {
        if (type === "ORDER_NEW") {
            return "bi bi-receipt";
        }
        if (type === "ORDER_READY_PICKUP") {
            return "bi bi-truck";
        }
        if (type === "REVIEW_NEW") {
            return "bi bi-star";
        }
        if (type === "SUPPORT_WAITING" || type === "SUPPORT_ASSIGNED" || type === "SUPPORT_MESSAGE") {
            return "bi bi-headset";
        }
        return "bi bi-bell";
    }

    function chatPreview(item) {
        let text = valueText(item.LastMessage);
        if (!text) {
            text = item.LastMessageType === "Product" ? "Đã gửi sản phẩm" : "Tin nhắn nội bộ";
        }
        if (String(item.LastSenderID || "") === String(accountID || "")) {
            return "Bạn: " + text;
        }
        return text;
    }

    function notificationMeta(item) {
        const type = valueText(item.NotificationType);
        const time = relativeTime(item.CreatedAt);
        let label = "Hệ thống";
        if (type === "ORDER_NEW") {
            label = "Đơn hàng";
        } else if (type === "ORDER_READY_PICKUP") {
            label = "Vận chuyển";
        } else if (type === "REVIEW_NEW") {
            label = "Đánh giá";
        } else if (type === "SUPPORT_WAITING" || type === "SUPPORT_ASSIGNED" || type === "SUPPORT_MESSAGE") {
            label = "Hỗ trợ";
        }
        return time ? label + " · " + time : label;
    }

    function valueText(value) {
        if (value === undefined || value === null) {
            return "";
        }
        const text = String(value);
        return text === "null" ? "" : text;
    }

    function relativeTime(value) {
        const raw = valueText(value);
        if (!raw) {
            return "";
        }
        const normalized = raw.replace(" ", "T").replace(/\.\d+$/, "");
        const date = new Date(normalized);
        if (Number.isNaN(date.getTime())) {
            return "";
        }
        const diffMs = Date.now() - date.getTime();
        const minute = 60 * 1000;
        const hour = 60 * minute;
        const day = 24 * hour;
        if (diffMs < minute) {
            return "Vừa xong";
        }
        if (diffMs < hour) {
            return Math.max(1, Math.floor(diffMs / minute)) + "p trước";
        }
        if (diffMs < day) {
            return Math.floor(diffMs / hour) + " giờ trước";
        }
        if (diffMs < 2 * day) {
            return "Hôm qua";
        }
        if (diffMs < 7 * day) {
            return Math.floor(diffMs / day) + " ngày trước";
        }
        return date.toLocaleDateString("vi-VN", {day: "2-digit", month: "2-digit"});
    }

    function initials(name) {
        return String(name || "AM")
            .trim()
            .split(/\s+/)
            .slice(0, 2)
            .map(part => part.charAt(0).toUpperCase())
            .join("") || "AM";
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

    function renderHeaderAvatar(container, name, avatarUrl) {
        container.textContent = "";
        const fallback = document.createElement("span");
        fallback.textContent = initials(name);
        container.append(fallback);
        const src = avatarSrc(avatarUrl);
        if (!src) {
            return;
        }
        const image = document.createElement("img");
        image.src = src;
        image.alt = name || "Avatar";
        image.loading = "lazy";
        image.onerror = () => image.remove();
        container.append(image);
    }

    document.querySelector("[data-admin-notification-read]")?.addEventListener("click", () => {
        fetch(contextPath + "/admin/realtime/notifications/read", {
            method: "POST",
            credentials: "include",
            headers: {"Accept": "application/json"}
        })
            .then(() => refreshSummary())
            .catch(() => {});
    });

    window.AuraRealtime = {
        connect,
        send,
        subscribe,
        refreshSummary,
        accountID,
        roleName,
        contextPath
    };

    connect();
    refreshSummary();
})();
