<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/jsp/admin/layout/header.jsp">
    <jsp:param name="pageTitle" value="Báo cáo"/>
</jsp:include>
<jsp:include page="/jsp/admin/layout/sidebar.jsp">
    <jsp:param name="activeMenu" value="reports"/>
</jsp:include>

<main class="app-main">
    <div class="app-content-header">
        <div class="container-fluid">
            <div class="row align-items-center">
                <div class="col-sm-6">
                    <h3 class="mb-0">Báo cáo tổng quan</h3>
                </div>
                <div class="col-sm-6">
                    <ol class="breadcrumb float-sm-end">
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/dashboard">Bảng điều khiển</a></li>
                        <li class="breadcrumb-item active" aria-current="page">Báo cáo</li>
                    </ol>
                </div>
            </div>
        </div>
    </div>

    <div class="app-content">
        <div class="container-fluid">
            <jsp:include page="/jsp/admin/components/list-summary.jsp">
                <jsp:param name="title" value="Bức tranh vận hành"/>
                <jsp:param name="description" value="Theo dõi doanh thu, đơn hàng, tồn kho, nhập kho và khách hàng trong cùng một màn."/>
            </jsp:include>

            <form class="admin-filter-card mb-3" method="get" action="${pageContext.request.contextPath}/admin/reports">
                <div class="row g-3 align-items-end">
                    <div class="col-md-3">
                        <label class="form-label">Từ ngày</label>
                        <input class="form-control" type="date" name="fromDate" value="${fromDate}">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Đến ngày</label>
                        <input class="form-control" type="date" name="toDate" value="${toDate}">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Kiểu biểu đồ</label>
                        <select class="form-select" name="mode">
                            <option value="day" ${mode == 'day' ? 'selected' : ''}>Theo ngày</option>
                            <option value="month" ${mode == 'month' ? 'selected' : ''}>Theo tháng</option>
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label d-none d-md-block">&nbsp;</label>
                        <div class="d-flex flex-wrap gap-2">
                            <button class="btn btn-primary flex-fill" type="submit">
                                <i class="bi bi-funnel"></i> Xem báo cáo
                            </button>
                            <button class="btn btn-outline-success" type="submit" name="export" value="excel" title="Xuất Excel" data-no-loader="true">
                                <i class="bi bi-file-earmark-spreadsheet"></i>
                            </button>
                            <button class="btn btn-outline-danger" type="submit" name="export" value="pdf" title="Xuất PDF" data-no-loader="true">
                                <i class="bi bi-file-earmark-pdf"></i>
                            </button>
                        </div>
                    </div>
                </div>
            </form>

            <div class="row g-3 report-insight-row">
                <div class="col-md-6 col-xl-3">
                    <div class="report-metric-card">
                        <span>Giá trị đơn hoàn tất TB</span>
                        <strong><fmt:formatNumber value="${overviewMetrics.AverageOrderValue}" type="number" maxFractionDigits="0"/> ₫</strong>
                        <small>Tính trên các đơn đã hoàn tất</small>
                    </div>
                </div>
                <div class="col-md-6 col-xl-3">
                    <div class="report-metric-card success">
                        <span>Tỷ lệ hoàn tất</span>
                        <strong>${orderOutcomeSummary.CompletionRate}%</strong>
                        <small>${orderOutcomeSummary.CompletedOrders} / ${orderOutcomeSummary.TotalOrders} đơn</small>
                    </div>
                </div>
                <div class="col-md-6 col-xl-3">
                    <div class="report-metric-card danger">
                        <span>Tỷ lệ hủy</span>
                        <strong>${orderOutcomeSummary.CancellationRate}%</strong>
                        <small>${orderOutcomeSummary.CancelledOrders} đơn đã hủy</small>
                    </div>
                </div>
                <div class="col-md-6 col-xl-3">
                    <div class="report-metric-card info">
                        <span>Đơn đang xử lý</span>
                        <strong>${orderOutcomeSummary.ActiveOrders}</strong>
                        <small>Cần theo dõi trong vận hành</small>
                    </div>
                </div>
            </div>

            <div class="row g-3 mt-1">
                <div class="col-xl-8">
                    <div class="card content-card report-chart-card">
                        <div class="card-header d-flex justify-content-between align-items-center">
                            <h3 class="card-title mb-0"><i class="bi bi-bar-chart-line me-1"></i> Doanh thu và đơn hàng</h3>
                            <span class="badge text-bg-primary">${mode == 'month' ? 'Theo tháng' : 'Theo ngày'}</span>
                        </div>
                        <div class="card-body">
                            <div class="report-chart-wrap report-chart-wrap-lg">
                                <canvas id="revenueChart" class="report-chart-canvas"></canvas>
                            </div>
                            <div id="revenueChartData" class="report-data">
                                <c:forEach var="item" items="${revenueTrend}">
                                    <span data-value="${item.Revenue}" data-subvalue="${item.Orders}" data-revenue="${item.Revenue}" data-orders="${item.Orders}"><c:out value="${item.Label}"/></span>
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-xl-4">
                    <div class="card content-card report-chart-card">
                        <div class="card-header"><h3 class="card-title mb-0"><i class="bi bi-pie-chart me-1"></i> Đơn hàng theo trạng thái</h3></div>
                        <div class="card-body">
                            <div class="report-chart-wrap report-chart-wrap-sm">
                                <canvas id="statusChart" class="report-chart-canvas"></canvas>
                            </div>
                            <div id="statusChartData" class="report-data">
                                <c:forEach var="item" items="${orderStatusData}">
                                    <span data-value="${item.Total}" data-subvalue="${item.PercentValue}" data-amount="${item.Amount}"><c:out value="${item.Label}"/></span>
                                </c:forEach>
                            </div>
                            <div class="mt-3">
                                <c:forEach var="item" items="${orderStatusData}">
                                    <div class="d-flex justify-content-between align-items-center small mb-2">
                                        <span><jsp:include page="/jsp/common/status-label.jsp"><jsp:param name="value" value="${item.Label}"/></jsp:include></span>
                                        <span class="text-secondary">${item.Total} đơn</span>
                                    </div>
                                    <div class="progress report-progress mb-2" role="progressbar" aria-valuenow="${item.PercentValue}" aria-valuemin="0" aria-valuemax="100">
                                        <div class="progress-bar" style="width: ${item.PercentValue}%"></div>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-xl-7">
                    <div class="card content-card report-chart-card">
                        <div class="card-header"><h3 class="card-title mb-0"><i class="bi bi-trophy me-1"></i> Sản phẩm bán chạy</h3></div>
                        <div class="card-body">
                            <div class="report-chart-wrap">
                                <canvas id="topProductsChart" class="report-chart-canvas"></canvas>
                            </div>
                            <div id="topProductsChartData" class="report-data">
                                <c:forEach var="item" items="${topProducts}">
                                    <span data-value="${item.SoldQuantity}" data-subvalue="${item.Revenue}" data-revenue="${item.Revenue}"><c:out value="${item.ProductName}"/></span>
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-xl-5">
                    <div class="card content-card report-chart-card">
                        <div class="card-header"><h3 class="card-title mb-0"><i class="bi bi-gem me-1"></i> Top khách hàng theo chi tiêu</h3></div>
                        <div class="card-body">
                            <div class="report-chart-wrap">
                                <canvas id="customersChart" class="report-chart-canvas"></canvas>
                            </div>
                            <div id="customersChartData" class="report-data">
                                <c:forEach var="item" items="${vipCustomers}">
                                    <span data-value="${item.TotalSpent}" data-subvalue="${item.CompletedOrders}" data-email="${item.Email}"><c:out value="${item.FullName}"/></span>
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="row g-3 mt-1">
                <div class="col-xl-7">
                    <div class="card content-card report-chart-card">
                        <div class="card-header"><h3 class="card-title mb-0"><i class="bi bi-ticket-perforated me-1"></i> Hiệu quả voucher</h3></div>
                        <div class="card-body">
                            <div class="report-chart-wrap">
                                <canvas id="voucherPerformanceChart" class="report-chart-canvas"></canvas>
                            </div>
                            <div id="voucherPerformanceChartData" class="report-data">
                                <c:forEach var="item" items="${voucherPerformance}">
                                    <span data-value="${item.DiscountAmount}" data-subvalue="${item.UsedCount}" data-revenue="${item.Revenue}" data-rate="${item.DiscountRate}"><c:out value="${item.Label}"/></span>
                                </c:forEach>
                            </div>
                            <c:if test="${empty voucherPerformance}">
                                <div class="report-empty-note">Chưa có voucher nào được dùng trong khoảng thời gian này.</div>
                            </c:if>
                        </div>
                    </div>
                </div>
                <div class="col-xl-5">
                    <div class="card content-card report-chart-card">
                        <div class="card-header"><h3 class="card-title mb-0"><i class="bi bi-credit-card me-1"></i> Thanh toán theo phương thức</h3></div>
                        <div class="card-body">
                            <div class="report-chart-wrap report-chart-wrap-sm">
                                <canvas id="paymentMethodChart" class="report-chart-canvas"></canvas>
                            </div>
                            <div id="paymentMethodChartData" class="report-data">
                                <c:forEach var="item" items="${paymentMethodData}">
                                    <span data-value="${item.TotalOrders}" data-subvalue="${item.Amount}" data-paid="${item.PaidOrders}" data-pending="${item.PendingPayments}"><c:out value="${item.Label}"/></span>
                                </c:forEach>
                            </div>
                            <div class="mt-3">
                                <c:forEach var="item" items="${paymentMethodData}">
                                    <div class="report-payment-line">
                                        <div>
                                            <strong>${item.Label}</strong>
                                            <small>${item.PaidOrders} đã thanh toán, ${item.PendingPayments} chờ</small>
                                        </div>
                                        <span><fmt:formatNumber value="${item.Amount}" type="number" maxFractionDigits="0"/> ₫</span>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="row g-3 mt-1">
                <div class="col-xl-6">
                    <div class="card content-card">
                        <div class="card-header"><h3 class="card-title mb-0"><i class="bi bi-exclamation-triangle me-1"></i> Sản phẩm sắp hết hàng</h3></div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-striped align-middle mb-0">
                                    <thead><tr><th>Sản phẩm</th><th>SKU</th><th>Tồn</th><th>Ngưỡng</th></tr></thead>
                                    <tbody>
                                        <c:forEach var="item" items="${lowStockVariants}">
                                            <tr>
                                                <td><div class="fw-semibold">${item.ProductName}</div><small class="text-secondary">${item.VariantName}</small></td>
                                                <td>${item.SKU}</td>
                                                <td><span class="badge ${item.Stock <= 0 ? 'text-bg-danger' : 'text-bg-warning'}">${item.Stock}</span> <small class="text-secondary">giữ ${item.ReservedStock}</small></td>
                                                <td>${item.ReorderLevel}</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <c:if test="${empty lowStockVariants}">
                            <div class="card-body text-center text-secondary">Chưa có sản phẩm nào dưới ngưỡng cảnh báo.</div>
                        </c:if>
                    </div>
                </div>

                <div class="col-xl-6">
                    <div class="card content-card">
                        <div class="card-header"><h3 class="card-title mb-0"><i class="bi bi-box-seam me-1"></i> Tồn kho theo danh mục</h3></div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-striped align-middle mb-0">
                                    <thead><tr><th>Danh mục</th><th>Biến thể</th><th>Tồn kho</th><th>Giá trị vốn</th></tr></thead>
                                    <tbody>
                                        <c:forEach var="item" items="${inventoryByCategory}">
                                            <tr>
                                                <td>
                                                    <div class="fw-semibold">${item.CategoryName}</div>
                                                    <div class="progress report-progress mt-2">
                                                        <div class="progress-bar bg-info" style="width: ${item.StockPercent}%"></div>
                                                    </div>
                                                </td>
                                                <td>${item.VariantCount}</td>
                                                <td>${item.Stock} <small class="text-secondary">giữ ${item.ReservedStock}</small></td>
                                                <td><fmt:formatNumber value="${item.InventoryValue}" type="number" maxFractionDigits="0"/> ₫</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-xl-6">
                    <div class="card content-card">
                        <div class="card-header d-flex justify-content-between align-items-center">
                            <h3 class="card-title mb-0"><i class="bi bi-box-arrow-in-down me-1"></i> Lịch sử nhập kho</h3>
                            <span class="small text-secondary">Tổng nhập: <fmt:formatNumber value="${overviewMetrics.ImportAmount}" type="number" maxFractionDigits="0"/> ₫</span>
                        </div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-striped align-middle mb-0">
                                    <thead><tr><th>Thời gian</th><th>Sản phẩm / SKU</th><th>SL</th><th>Giá nhập</th><th>Thành tiền</th><th>Nguồn</th></tr></thead>
                                    <tbody>
                                        <c:forEach var="item" items="${importHistory}">
                                            <tr>
                                                <td>
                                                    <div class="fw-semibold"><fmt:formatDate value="${item.ImportDate}" pattern="dd/MM/yyyy"/></div>
                                                    <small class="text-secondary"><fmt:formatDate value="${item.ImportDate}" pattern="HH:mm"/></small>
                                                </td>
                                                <td>
                                                    <div class="fw-semibold">${item.ProductName}</div>
                                                    <small class="text-secondary">${item.SKU} - ${item.VariantName}</small>
                                                </td>
                                                <td>${item.TotalQuantity}</td>
                                                <td><fmt:formatNumber value="${item.UnitCost}" type="number" maxFractionDigits="0"/> ₫</td>
                                                <td><fmt:formatNumber value="${item.TotalAmount}" type="number" maxFractionDigits="0"/> ₫</td>
                                                <td>
                                                    <div>${item.SupplierName}</div>
                                                    <small class="text-secondary">${item.ReceiptCode}</small>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <c:if test="${empty importHistory}">
                            <div class="card-body text-center text-secondary">Chưa có giao dịch nhập kho trong khoảng thời gian này.</div>
                        </c:if>
                    </div>
                </div>

                <div class="col-xl-6">
                    <div class="card content-card">
                        <div class="card-header"><h3 class="card-title mb-0"><i class="bi bi-gem me-1"></i> Khách hàng VIP</h3></div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-striped align-middle mb-0">
                                    <thead><tr><th>Khách hàng</th><th>Liên hệ</th><th>Đơn HT</th><th>Tổng chi tiêu</th><th>Điểm tích lũy</th><th>Mua gần nhất</th></tr></thead>
                                    <tbody>
                                        <c:forEach var="item" items="${vipCustomers}">
                                            <tr>
                                                <td><div class="fw-semibold">${item.FullName}</div><small class="text-secondary">ID: ${item.AccountID}</small></td>
                                                <td><div>${item.Email}</div><small class="text-secondary">${empty item.Phone ? 'Chưa có SĐT' : item.Phone}</small></td>
                                                <td>${item.CompletedOrders}</td>
                                                <td><fmt:formatNumber value="${item.TotalSpent}" type="number" maxFractionDigits="0"/> ₫</td>
                                                <td>${item.LoyaltyPoint}</td>
                                                <td><small><fmt:formatDate value="${item.LastCompletedOrderAt}" pattern="dd/MM/yyyy HH:mm"/></small></td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <c:if test="${empty vipCustomers}">
                            <div class="card-body text-center text-secondary">Chưa có khách hàng VIP trong khoảng thời gian này.</div>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<script src="${pageContext.request.contextPath}/assets/vendor/chartjs/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/app/js/admin-reports.js?v=20260709-chartjs-1"></script>

<jsp:include page="/jsp/admin/layout/footer.jsp"/>
<jsp:include page="/jsp/admin/layout/scripts.jsp"/>
