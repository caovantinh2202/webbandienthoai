<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${not empty pageData}">
    <c:set var="fromItem" value="${pageData.totalItems == 0 ? 0 : ((pageData.page - 1) * pageData.pageSize + 1)}"/>
    <c:set var="toItem" value="${pageData.page * pageData.pageSize}"/>
    <c:if test="${toItem > pageData.totalItems}">
        <c:set var="toItem" value="${pageData.totalItems}"/>
    </c:if>
    <c:set var="totalPages" value="${pageData.totalPages}"/>
    <c:set var="currentPage" value="${pageData.page}"/>
    <div class="admin-pagination d-flex flex-column flex-lg-row gap-3 justify-content-between align-items-lg-center">
        <div class="admin-pagination-info text-secondary small">
            Hiển thị ${fromItem} - ${toItem} trong ${pageData.totalItems} dòng dữ liệu
        </div>
        <c:set var="startPage" value="${currentPage - 2}"/>
        <c:set var="endPage" value="${currentPage + 2}"/>

        <c:if test="${startPage lt 2}">
            <c:set var="startPage" value="2"/>
            <c:set var="endPage" value="5"/>
        </c:if>
        <c:if test="${endPage gt totalPages - 1}">
            <c:set var="endPage" value="${totalPages - 1}"/>
            <c:set var="startPage" value="${totalPages - 4}"/>
        </c:if>
        <c:if test="${startPage lt 2}">
            <c:set var="startPage" value="2"/>
        </c:if>
        <c:if test="${endPage gt totalPages - 1}">
            <c:set var="endPage" value="${totalPages - 1}"/>
        </c:if>

        <nav aria-label="Phân trang">
            <ul class="pagination admin-compact-pagination pagination-sm mb-0">
                <li class="page-item ${pageData.hasPrevious ? '' : 'disabled'}">
                    <c:choose>
                        <c:when test="${pageData.hasPrevious}">
                            <a class="page-link admin-page-icon" href="${baseUrl}?page=${currentPage - 1}${baseQuery}" aria-label="Trang trước">
                                <i class="bi bi-chevron-left"></i>
                            </a>
                        </c:when>
                        <c:otherwise>
                            <span class="page-link admin-page-icon" aria-hidden="true"><i class="bi bi-chevron-left"></i></span>
                        </c:otherwise>
                    </c:choose>
                </li>

                <c:choose>
                    <c:when test="${totalPages le 7}">
                        <c:forEach var="i" begin="1" end="${totalPages}">
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                                <a class="page-link" href="${baseUrl}?page=${i}${baseQuery}">${i}</a>
                            </li>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <li class="page-item ${currentPage == 1 ? 'active' : ''}">
                            <a class="page-link" href="${baseUrl}?page=1${baseQuery}">1</a>
                        </li>
                        <c:if test="${startPage gt 2}">
                            <li class="page-item disabled admin-pagination-ellipsis">
                                <span class="page-link">...</span>
                            </li>
                        </c:if>
                        <c:if test="${startPage le endPage}">
                            <c:forEach var="i" begin="${startPage}" end="${endPage}">
                                <li class="page-item ${i == currentPage ? 'active' : ''}">
                                    <a class="page-link" href="${baseUrl}?page=${i}${baseQuery}">${i}</a>
                                </li>
                            </c:forEach>
                        </c:if>
                        <c:if test="${endPage lt totalPages - 1}">
                            <li class="page-item disabled admin-pagination-ellipsis">
                                <span class="page-link">...</span>
                            </li>
                        </c:if>
                        <li class="page-item ${currentPage == totalPages ? 'active' : ''}">
                            <a class="page-link" href="${baseUrl}?page=${totalPages}${baseQuery}">${totalPages}</a>
                        </li>
                    </c:otherwise>
                </c:choose>

                <li class="page-item ${pageData.hasNext ? '' : 'disabled'}">
                    <c:choose>
                        <c:when test="${pageData.hasNext}">
                            <a class="page-link admin-page-icon" href="${baseUrl}?page=${currentPage + 1}${baseQuery}" aria-label="Trang sau">
                                <i class="bi bi-chevron-right"></i>
                            </a>
                        </c:when>
                        <c:otherwise>
                            <span class="page-link admin-page-icon" aria-hidden="true"><i class="bi bi-chevron-right"></i></span>
                        </c:otherwise>
                    </c:choose>
                </li>
            </ul>
        </nav>
    </div>
</c:if>
