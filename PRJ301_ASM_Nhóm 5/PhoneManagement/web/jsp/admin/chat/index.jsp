<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="${chatTitle}"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="${chatMode == 'support' ? 'support-chat' : 'internal-chat'}"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid">
            <div class="row align-items-center">
                <div class="col-sm-6">
                    <h3 class="mb-0">${chatTitle}</h3>
                </div>
                <div class="col-sm-6">
                    <ol class="breadcrumb float-sm-end">
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/dashboard">Home</a></li>
                        <li class="breadcrumb-item">Chat</li>
                        <li class="breadcrumb-item active">${chatTitle}</li>
                    </ol>
                </div>
            </div>
        </div>
    </div>
    <div class="app-content">
        <div class="container-fluid">
            <section class="admin-chat-page"
                     data-admin-chat
                     data-chat-mode="${chatMode}"
                     data-current-account-id="${sessionScope.account.accountID}"
                     data-context-path="${pageContext.request.contextPath}">
                <aside class="admin-chat-contacts">
                    <div class="admin-chat-search">
                        <i class="bi bi-search"></i>
                        <input type="search" class="form-control form-control-sm" data-chat-search placeholder="Tìm hội thoại">
                        <button type="button" class="btn btn-sm btn-outline-primary" data-chat-refresh title="Tải lại hội thoại" aria-label="Tải lại hội thoại">
                            <i class="bi bi-arrow-clockwise"></i>
                        </button>
                    </div>

                    <c:if test="${chatMode == 'internal'}">
                        <div class="admin-chat-contact-picker">
                            <div class="admin-chat-section-label">Bắt đầu chat</div>
                            <div data-chat-contact-list class="admin-chat-contact-list"></div>
                        </div>
                    </c:if>

                    <div class="admin-chat-section-label">Hội thoại</div>
                    <div class="admin-chat-thread-list" data-chat-thread-list>
                        <div class="admin-chat-empty-small">Đang tải hội thoại...</div>
                    </div>
                </aside>

                <section class="admin-chat-conversation">
                    <header class="admin-chat-conversation-head">
                        <div class="admin-chat-peer-avatar" data-chat-active-avatar>AM</div>
                        <div class="admin-chat-peer-info">
                            <h2 data-chat-active-name>Chọn một hội thoại</h2>
                            <p data-chat-active-status>Danh sách hội thoại nằm ở bên trái</p>
                        </div>
                        <div class="admin-chat-head-actions">
                            <button type="button" class="btn btn-outline-secondary btn-sm d-none" data-chat-take>
                                <i class="bi bi-person-check"></i> Nhận hỗ trợ
                            </button>
                            <button type="button" class="btn btn-outline-danger btn-sm d-none" data-chat-close>
                                <i class="bi bi-check2-circle"></i> Đóng hỗ trợ
                            </button>
                        </div>
                    </header>

                    <div class="admin-chat-messages" data-chat-messages>
                        <div class="admin-chat-empty-state">
                            <i class="bi bi-chat-dots"></i>
                            <strong>Chọn hội thoại để bắt đầu</strong>
                            <span>Tin nhắn sẽ được cập nhật realtime bằng WebSocket.</span>
                        </div>
                    </div>

                    <div class="admin-chat-typing" data-chat-typing></div>

                    <form class="admin-chat-composer" data-chat-composer data-no-loader="true">
                        <div class="admin-chat-emoji-panel d-none" data-chat-emoji-panel></div>
                        <div class="input-group">
                            <button class="btn btn-outline-secondary" type="button" title="Emoji" disabled data-chat-emoji-toggle>
                                <i class="bi bi-emoji-smile"></i>
                            </button>
                            <input type="text" class="form-control" data-chat-input placeholder="Nhập tin nhắn..." maxlength="1000" disabled>
                            <button class="btn btn-primary" type="submit" title="Gửi tin nhắn" disabled data-chat-send>
                                <i class="bi bi-send"></i>
                            </button>
                        </div>
                    </form>
                </section>
            </section>
        </div>
    </div>
</main>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
