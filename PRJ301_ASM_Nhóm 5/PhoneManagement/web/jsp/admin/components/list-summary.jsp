<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="d-flex flex-column flex-md-row gap-2 justify-content-between align-items-md-center mb-3">
    <div>
        <h4 class="mb-1">${param.title}</h4>
        <div class="text-secondary small">${param.description}</div>
    </div>
    <c:if test="${not empty param.addUrl}">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}${param.addUrl}">
            <i class="bi bi-plus-circle"></i> ${empty param.addLabel ? 'Thêm mới' : param.addLabel}
        </a>
    </c:if>
</div>

<c:if test="${not empty summaryCards}">
    <div class="row g-3 admin-small-box-row mb-3">
        <c:forEach var="card" items="${summaryCards}">
            <div class="col-sm-6 col-xl-3">
                <div class="admin-small-box ${empty card.style ? 'bg-info' : card.style}">
                    <div class="admin-small-box-inner">
                        <h3>${card.value}</h3>
                        <p>${card.label}</p>
                    </div>
                    <div class="admin-small-box-icon">
                        <i class="bi ${empty card.icon ? 'bi-bar-chart-fill' : card.icon}"></i>
                    </div>
                    <c:if test="${not empty card.href}">
                        <a class="admin-small-box-footer" href="${pageContext.request.contextPath}${card.href}">
                            <c:choose>
                                <c:when test="${not empty card.footerLabel}">${card.footerLabel}</c:when>
                                <c:otherwise>Xem chi tiết</c:otherwise>
                            </c:choose>
                            <i class="bi bi-arrow-right-circle-fill"></i>
                        </a>
                    </c:if>
                </div>
            </div>
        </c:forEach>
    </div>
</c:if>
