<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:choose>
    <c:when test="${param.value == 'Pending'}">Chờ xác nhận</c:when>
    <c:when test="${param.value == 'PendingPayment'}">Chờ thanh toán</c:when>
    <c:when test="${param.value == 'Confirmed'}">Đã xác nhận</c:when>
    <c:when test="${param.value == 'Processing'}">Đang xử lý</c:when>
    <c:when test="${param.value == 'Shipping'}">Chờ lấy hàng</c:when>
    <c:when test="${param.value == 'Delivered'}">Đã giao hàng</c:when>
    <c:when test="${param.value == 'Completed'}">Hoàn thành</c:when>
    <c:when test="${param.value == 'Draft'}">Nháp</c:when>
    <c:when test="${param.value == 'Cancelled'}">Đã hủy</c:when>
    <c:when test="${param.value == 'Unpaid'}">Chưa thanh toán</c:when>
    <c:when test="${param.value == 'Paid'}">Đã thanh toán</c:when>
    <c:when test="${param.value == 'Failed'}">Thanh toán lỗi</c:when>
    <c:when test="${param.value == 'Refunded'}">Đã hoàn tiền</c:when>
    <c:when test="${param.value == 'Approved'}">Đã duyệt</c:when>
    <c:when test="${param.value == 'Rejected'}">Từ chối</c:when>
    <c:otherwise>${param.value}</c:otherwise>
</c:choose>
