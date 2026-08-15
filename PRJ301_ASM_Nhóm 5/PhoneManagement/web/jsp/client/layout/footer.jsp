<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="container-fluid footer py-5 wow fadeIn" data-wow-delay="0.2s">
    <div class="container py-5">
        <div class="row g-4 rounded mb-5" style="background: rgba(255, 255, 255, .03);">
            <div class="col-md-6 col-lg-6 col-xl-3">
                <div class="rounded p-4">
                    <div class="rounded-circle bg-secondary d-flex align-items-center justify-content-center mb-4" style="width: 70px; height: 70px;">
                        <i class="fas fa-map-marker-alt fa-2x text-primary"></i>
                    </div>
                    <h4 class="text-white">Địa chỉ</h4>
                    <p class="mb-2">Đại học FPT, Việt Nam</p>
                </div>
            </div>
            <div class="col-md-6 col-lg-6 col-xl-3">
                <div class="rounded p-4">
                    <div class="rounded-circle bg-secondary d-flex align-items-center justify-content-center mb-4" style="width: 70px; height: 70px;">
                        <i class="fas fa-envelope fa-2x text-primary"></i>
                    </div>
                    <h4 class="text-white">Email</h4>
                    <p class="mb-2">support@phonestore.local</p>
                </div>
            </div>
            <div class="col-md-6 col-lg-6 col-xl-3">
                <div class="rounded p-4">
                    <div class="rounded-circle bg-secondary d-flex align-items-center justify-content-center mb-4" style="width: 70px; height: 70px;">
                        <i class="fa fa-phone-alt fa-2x text-primary"></i>
                    </div>
                    <h4 class="text-white">Điện thoại</h4>
                    <p class="mb-2">0123 456 789</p>
                </div>
            </div>
            <div class="col-md-6 col-lg-6 col-xl-3">
                <div class="rounded p-4">
                    <div class="rounded-circle bg-secondary d-flex align-items-center justify-content-center mb-4" style="width: 70px; height: 70px;">
                        <i class="fas fa-shield-alt fa-2x text-primary"></i>
                    </div>
                    <h4 class="text-white">Bảo hành</h4>
                    <p class="mb-2">Hỗ trợ bảo hành chính hãng</p>
                </div>
            </div>
        </div>

        <div class="row g-5">
            <div class="col-md-6 col-lg-6 col-xl-3">
                <div class="footer-item d-flex flex-column">
                    <h4 class="text-primary mb-4">Aura Mobile</h4>
                    <p class="mb-3">Hệ thống quản lý và bán hàng điện thoại, phụ kiện.</p>
                </div>
            </div>
            <div class="col-md-6 col-lg-6 col-xl-3">
                <div class="footer-item d-flex flex-column">
                    <h4 class="text-primary mb-4">Chăm sóc khách hàng</h4>
                    <a href="${pageContext.request.contextPath}/contact"><i class="fas fa-angle-right me-2"></i>Liên hệ</a>
                    <a href="#"><i class="fas fa-angle-right me-2"></i>Đổi trả</a>
                    <a href="#"><i class="fas fa-angle-right me-2"></i>Hỗ trợ</a>
                    <a href="#"><i class="fas fa-angle-right me-2"></i>Bảo hành</a>
                </div>
            </div>
            <div class="col-md-6 col-lg-6 col-xl-3">
                <div class="footer-item d-flex flex-column">
                    <h4 class="text-primary mb-4">Thông tin</h4>
                    <a href="#"><i class="fas fa-angle-right me-2"></i>Về chúng tôi</a>
                    <a href="#"><i class="fas fa-angle-right me-2"></i>Thông tin giao hàng</a>
                    <a href="#"><i class="fas fa-angle-right me-2"></i>Chính sách bảo mật</a>
                    <a href="#"><i class="fas fa-angle-right me-2"></i>Điều khoản sử dụng</a>
                </div>
            </div>
            <div class="col-md-6 col-lg-6 col-xl-3">
                <div class="footer-item d-flex flex-column">
                    <h4 class="text-primary mb-4">Mua sắm</h4>
                    <a href="${pageContext.request.contextPath}/products"><i class="fas fa-angle-right me-2"></i>Sản phẩm</a>
                    <a href="${pageContext.request.contextPath}/wishlist"><i class="fas fa-angle-right me-2"></i>Yêu thích</a>
                    <a href="${pageContext.request.contextPath}/cart"><i class="fas fa-angle-right me-2"></i>Giỏ hàng</a>
                    <a href="${pageContext.request.contextPath}/orders"><i class="fas fa-angle-right me-2"></i>Theo dõi đơn hàng</a>
                </div>
            </div>
        </div>
    </div>
</div>

<div class="container-fluid copyright py-4">
    <div class="container">
        <div class="row g-4 align-items-center">
            <div class="col-md-6 text-center text-md-start mb-md-0">
                <span class="text-white">
                    <a href="${pageContext.request.contextPath}/jsp/client/home/index.jsp" class="border-bottom text-white">
                        <i class="fas fa-copyright text-light me-2"></i>Aura Mobile
                    </a>, giữ toàn quyền.
                </span>
            </div>
            <div class="col-md-6 text-center text-md-end text-white footer-credit">
                Giao diện tham khảo từ <a class="border-bottom text-white" href="https://htmlcodex.com">HTML Codex</a>
                và <a class="border-bottom text-white" href="https://themewagon.com">ThemeWagon</a>
            </div>
        </div>
    </div>
</div>

<div class="support-widget"
     data-support-widget
     data-context-path="${pageContext.request.contextPath}"
     data-logged-in="${not empty sessionScope.account and sessionScope.account.customer}">
    <div class="support-menu" data-support-menu>
        <button type="button" class="support-menu-item" data-support-start>
            <span class="support-menu-icon"><i class="fa fa-comments"></i></span>
            <span>Chat với nhân viên</span>
        </button>
    </div>

    <section class="support-chat-panel" data-support-panel aria-live="polite">
        <header class="support-chat-head">
            <div>
                <strong>Chat với nhân viên tư vấn</strong>
                <span data-support-status>Em ở đây để hỗ trợ mình ạ</span>
            </div>
            <button type="button" data-support-close title="Thu gọn">
                <i class="fa fa-times"></i>
            </button>
        </header>
        <div class="support-chat-messages" data-support-messages>
            <div class="support-chat-welcome">
                <i class="fa fa-headset"></i>
                <p>Hãy gửi câu hỏi đầu tiên để Aura Mobile kết nối bạn với Staff phù hợp.</p>
            </div>
        </div>
        <form class="support-chat-prechat d-none" data-support-prechat novalidate>
            <label for="supportInitialMessage">Tin nhắn</label>
            <textarea id="supportInitialMessage"
                      data-support-prechat-input
                      maxlength="1000"
                      placeholder="Nhập tin nhắn bạn cần hỗ trợ"></textarea>
            <div class="support-prechat-error" data-support-prechat-error></div>
            <button type="submit" data-support-prechat-submit>
                <i class="fa fa-paper-plane"></i>
                <span>Bắt đầu trò chuyện</span>
            </button>
        </form>
        <form class="support-chat-composer d-none" data-support-composer>
            <div class="support-emoji-panel d-none" data-support-emoji-panel></div>
            <div class="support-product-panel d-none" data-support-product-panel>
                <div class="support-product-search">
                    <i class="fa fa-search"></i>
                    <input type="search" data-support-product-search placeholder="Tìm sản phẩm">
                </div>
                <div class="support-product-list" data-support-product-list></div>
                <div class="support-product-footer">
                    <span data-support-product-count>0/4 sản phẩm</span>
                    <button type="button" data-support-product-send disabled>Gửi sản phẩm</button>
                </div>
            </div>
            <button type="button" data-support-emoji-toggle disabled title="Emoji">
                <i class="fa fa-smile"></i>
            </button>
            <button type="button" data-support-product-toggle disabled title="Gửi sản phẩm">
                <i class="fa fa-box-open"></i>
            </button>
            <input type="text" data-support-input placeholder="Tin nhắn" maxlength="1000" disabled>
            <button type="submit" data-support-send disabled title="Gửi">
                <i class="fa fa-paper-plane"></i>
            </button>
        </form>
    </section>

    <button type="button" class="support-launcher" data-support-toggle>
        <span>Liên hệ</span>
        <i class="fa fa-headset"></i>
    </button>
</div>

<a href="#" class="btn btn-primary btn-lg-square back-to-top"><i class="fa fa-arrow-up"></i></a>
