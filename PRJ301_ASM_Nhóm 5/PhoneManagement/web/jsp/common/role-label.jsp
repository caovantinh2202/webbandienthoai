<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:choose>
    <c:when test="${param.value == 'Admin'}">Quản trị viên</c:when>
    <c:when test="${param.value == 'Staff'}">Nhân viên bán hàng</c:when>
    <c:when test="${param.value == 'Marketer'}">Nhân viên marketing</c:when>
    <c:when test="${param.value == 'Shipper'}">Nhân viên giao hàng</c:when>
    <c:when test="${param.value == 'Customer'}">Khách hàng</c:when>
    <c:otherwise>${param.value}</c:otherwise>
</c:choose>
