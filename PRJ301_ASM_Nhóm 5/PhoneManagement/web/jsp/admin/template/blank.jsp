<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Tiêu đề trang"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="dashboard"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid">
            <div class="row">
                <div class="col-sm-6">
                    <h3 class="mb-0">Tiêu đề trang</h3>
                </div>
                <div class="col-sm-6">
                    <ol class="breadcrumb float-sm-end">
                        <li class="breadcrumb-item">
                            <a href="${pageContext.request.contextPath}/admin/dashboard">Bảng điều khiển</a>
                        </li>
                        <li class="breadcrumb-item active" aria-current="page">Tiêu đề trang</li>
                    </ol>
                </div>
            </div>
        </div>
    </div>

    <div class="app-content">
        <div class="container-fluid">
            <div class="card content-card">
                <div class="card-header">
                    <h3 class="card-title">Nội dung</h3>
                </div>
                <div class="card-body">
                    Đặt nội dung module tại đây.
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
