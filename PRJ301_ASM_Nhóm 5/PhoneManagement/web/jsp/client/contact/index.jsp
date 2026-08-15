<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Liên hệ"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="contact"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Liên hệ ${shopName}</h1>
    <ol class="breadcrumb justify-content-center mb-0 wow fadeInUp" data-wow-delay="0.2s">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
        <li class="breadcrumb-item active text-white">Liên hệ</li>
    </ol>
</div>

<main class="contact-page">
    <section class="contact-intro">
        <div class="container">
            <div class="contact-intro-copy wow fadeInUp" data-wow-delay="0.1s">
                <span class="contact-kicker">Chúng tôi luôn sẵn sàng</span>
                <h2>Hỗ trợ bạn chọn đúng thiết bị và an tâm sau mua</h2>
                <p>Liên hệ cửa hàng để được tư vấn sản phẩm, đơn hàng, giao nhận, đổi trả hoặc bảo hành.</p>
            </div>
            <div class="contact-channel-grid">
                <a class="contact-channel wow fadeInUp" data-wow-delay="0.1s" href="tel:${fn:replace(shopPhone, ' ', '')}">
                    <i class="fa fa-phone-alt"></i>
                    <span><small>Hotline</small><strong>${shopPhone}</strong></span>
                </a>
                <a class="contact-channel wow fadeInUp" data-wow-delay="0.2s" href="mailto:${shopEmail}">
                    <i class="fa fa-envelope"></i>
                    <span><small>Email</small><strong>${shopEmail}</strong></span>
                </a>
                <a class="contact-channel wow fadeInUp" data-wow-delay="0.3s" href="${fn:escapeXml(mapDirectionsUrl)}" target="_blank" rel="noopener">
                    <i class="fa fa-map-marker-alt"></i>
                    <span><small>Địa chỉ</small><strong>${shopAddress}</strong></span>
                </a>
                <div class="contact-channel wow fadeInUp" data-wow-delay="0.4s">
                    <i class="fa fa-clock"></i>
                    <span><small>Giờ làm việc</small><strong>${shopHours}</strong></span>
                </div>
            </div>
        </div>
    </section>

    <section class="contact-main-section">
        <div class="container">
            <div class="row g-5 align-items-stretch">
                <div class="col-lg-6 wow fadeInLeft" data-wow-delay="0.1s">
                    <div class="contact-form-panel">
                        <span class="contact-kicker">Gửi lời nhắn</span>
                        <h2>Chúng tôi có thể giúp gì cho bạn?</h2>
                        <p>Nội dung sẽ được mở trong ứng dụng email trên thiết bị của bạn.</p>
                        <form id="contactEmailForm" data-contact-email="${fn:escapeXml(shopEmail)}">
                            <div class="row g-3">
                                <div class="col-md-6">
                                    <label class="form-label" for="contactName">Họ và tên</label>
                                    <input class="form-control" id="contactName" name="name" maxlength="100" required>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label" for="contactPhone">Số điện thoại</label>
                                    <input class="form-control" id="contactPhone" name="phone" type="tel" maxlength="20" required>
                                </div>
                                <div class="col-12">
                                    <label class="form-label" for="contactTopic">Nội dung cần hỗ trợ</label>
                                    <select class="form-select" id="contactTopic" name="topic">
                                        <option>Tư vấn sản phẩm</option>
                                        <option>Đơn hàng và thanh toán</option>
                                        <option>Giao hàng</option>
                                        <option>Đổi trả và bảo hành</option>
                                        <option>Vấn đề khác</option>
                                    </select>
                                </div>
                                <div class="col-12">
                                    <label class="form-label" for="contactOrderCode">Mã đơn hàng <span>(không bắt buộc)</span></label>
                                    <input class="form-control" id="contactOrderCode" name="orderCode" maxlength="30">
                                </div>
                                <div class="col-12">
                                    <label class="form-label" for="contactMessage">Lời nhắn</label>
                                    <textarea class="form-control" id="contactMessage" name="message" rows="5" maxlength="1000" required></textarea>
                                </div>
                                <div class="col-12">
                                    <button class="btn btn-primary contact-email-button" type="submit">
                                        <i class="fa fa-paper-plane"></i>Soạn email
                                    </button>
                                </div>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-6 wow fadeInRight" data-wow-delay="0.2s">
                    <div class="contact-map-panel">
                        <iframe title="Bản đồ ${fn:escapeXml(shopName)}" src="${fn:escapeXml(mapEmbedUrl)}" loading="lazy" allowfullscreen
                                referrerpolicy="strict-origin-when-cross-origin"></iframe>
                        <div class="contact-map-caption">
                            <span><strong>${shopName}</strong><small>${shopAddress}</small></span>
                            <a class="btn btn-outline-primary" href="${fn:escapeXml(mapDirectionsUrl)}" target="_blank" rel="noopener">
                                <i class="fa fa-directions"></i>Chỉ đường
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>
</main>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
<script>
document.getElementById('contactEmailForm')?.addEventListener('submit', function (event) {
    event.preventDefault();
    if (!this.reportValidity()) {
        return;
    }
    const value = id => document.getElementById(id)?.value.trim() || '';
    const subject = '[' + value('contactTopic') + '] ' + value('contactName');
    const body = [
        'Họ và tên: ' + value('contactName'),
        'Số điện thoại: ' + value('contactPhone'),
        'Mã đơn hàng: ' + (value('contactOrderCode') || 'Không có'),
        '',
        value('contactMessage')
    ].join('\n');
    window.location.href = 'mailto:' + encodeURIComponent(this.dataset.contactEmail)
            + '?subject=' + encodeURIComponent(subject)
            + '&body=' + encodeURIComponent(body);
});
</script>
