<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="/jsp/client/layout/header.jsp">
    <jsp:param name="pageTitle" value="Không có quyền truy cập"/>
</jsp:include>
<jsp:include page="/jsp/client/layout/navbar.jsp"/>

<div class="container-fluid page-header py-5">
    <h1 class="text-center text-white display-6 wow fadeInUp" data-wow-delay="0.1s">Không có quyền truy cập</h1>
</div>

<div class="container py-5 client-page-content">
    <div class="row justify-content-center">
        <div class="col-lg-7 text-center wow fadeInUp" data-wow-delay="0.1s">
            <i class="fas fa-lock fa-4x text-primary mb-4"></i>
            <h2 class="mb-3">Bạn không có quyền truy cập trang này</h2>
            <p class="text-muted mb-4">Vui lòng đăng nhập bằng tài khoản có quyền phù hợp.</p>
            <a href="${pageContext.request.contextPath}/home" class="btn btn-primary rounded-pill px-4 py-3">Về trang chủ</a>
        </div>
    </div>
</div>

<jsp:include page="/jsp/client/layout/footer.jsp"/>
<jsp:include page="/jsp/client/layout/scripts.jsp"/>
