<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Tiêu đề trang"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp">
    <jsp:param name="activeMenu" value="home"/>
</jsp:include>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Tiêu đề trang</h1>
</div>

<main class="container py-5 client-page-content">
    Đặt nội dung trang khách hàng tại đây.
</main>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
