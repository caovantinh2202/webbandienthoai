package controller;

import dao.AdminReportDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.Account;
import utils.SimplePdfReportWriter;

@WebServlet(name = "AdminReportServlet", urlPatterns = {"/admin/reports"})
public class AdminReportServlet extends AdminServletSupport {

    private static final Locale VIETNAM = new Locale("vi", "VN");

    private final AdminReportDAO reportDAO = new AdminReportDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireRoles(request, response, "Admin")) {
            return;
        }

        ReportRange range = resolveRange(request);
        boolean monthly = "month".equalsIgnoreCase(param(request, "mode"));
        Account account = currentAccount(request);
        ReportData data = loadReportData(range, monthly);

        String export = param(request, "export");
        if ("excel".equalsIgnoreCase(export)) {
            exportExcel(response, range, monthly, data);
            return;
        }
        if ("pdf".equalsIgnoreCase(export)) {
            exportPdf(response, range, monthly, data);
            return;
        }

        request.setAttribute("fromDate", range.fromDate.toString());
        request.setAttribute("toDate", range.toDate.toString());
        request.setAttribute("mode", monthly ? "month" : "day");
        request.setAttribute("account", account);
        request.setAttribute("summaryCards", data.summaryCards);
        request.setAttribute("overviewMetrics", data.overviewMetrics);
        request.setAttribute("orderOutcomeSummary", data.orderOutcomeSummary);
        request.setAttribute("revenueTrend", data.revenueTrend);
        request.setAttribute("vipCustomerTrend", data.vipCustomerTrend);
        request.setAttribute("orderStatusData", data.orderStatusData);
        request.setAttribute("paymentMethodData", data.paymentMethodData);
        request.setAttribute("voucherPerformance", data.voucherPerformance);
        request.setAttribute("topProducts", data.topProducts);
        request.setAttribute("lowStockVariants", data.lowStockVariants);
        request.setAttribute("inventoryByCategory", data.inventoryByCategory);
        request.setAttribute("importHistory", data.importHistory);
        request.setAttribute("vipCustomers", data.vipCustomers);
        request.getRequestDispatcher("/jsp/admin/report/index.jsp").forward(request, response);
    }

    private ReportData loadReportData(ReportRange range, boolean monthly) {
        String fromDate = range.fromDate.toString();
        String toDate = range.toDate.toString();
        return new ReportData(
                reportDAO.overviewCards(fromDate, toDate),
                reportDAO.overviewMetrics(fromDate, toDate),
                reportDAO.orderOutcomeSummary(fromDate, toDate),
                reportDAO.revenueTrend(fromDate, toDate, monthly),
                reportDAO.vipCustomerTrend(fromDate, toDate, monthly),
                reportDAO.orderStatusDistribution(fromDate, toDate),
                reportDAO.paymentMethodDistribution(fromDate, toDate),
                reportDAO.voucherPerformance(fromDate, toDate),
                reportDAO.topSellingProducts(fromDate, toDate),
                reportDAO.lowStockVariants(),
                reportDAO.inventoryByCategory(),
                reportDAO.importHistory(fromDate, toDate),
                reportDAO.vipCustomers(fromDate, toDate)
        );
    }

    private void exportExcel(HttpServletResponse response, ReportRange range, boolean monthly, ReportData data)
            throws IOException {
        String fileName = "bao-cao-tong-quan-" + range.fromDate + "_" + range.toDate + ".xls";
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodeFileName(fileName));

        try (PrintWriter writer = response.getWriter()) {
            writer.write('\ufeff');
            writer.println("<html><head><meta charset=\"UTF-8\"><style>");
            writer.println("body{font-family:Arial,sans-serif} table{border-collapse:collapse;margin-bottom:18px;width:100%}"
                    + "th,td{border:1px solid #999;padding:6px;text-align:left} th{background:#e9eef7}"
                    + ".money{text-align:right}.title{font-size:20px;font-weight:bold;margin-bottom:6px}");
            writer.println("</style></head><body>");
            writer.println("<div class=\"title\">Báo cáo tổng quan</div>");
            writer.println("<p>Khoảng thời gian: " + escapeHtml(range.fromDate.toString()) + " - "
                    + escapeHtml(range.toDate.toString()) + " | Kiểu: " + (monthly ? "Theo tháng" : "Theo ngày") + "</p>");

            writer.println("<table><tr><th>Chỉ số</th><th>Giá trị</th></tr>");
            writeMetricRow(writer, "Doanh thu hoàn tất", money(data.overviewMetrics.get("Revenue")));
            writeMetricRow(writer, "Đơn hàng", text(data.overviewMetrics.get("TotalOrders")));
            writeMetricRow(writer, "Giá trị đơn hoàn tất trung bình", money(data.overviewMetrics.get("AverageOrderValue")));
            writeMetricRow(writer, "Tỷ lệ hoàn tất", text(data.orderOutcomeSummary.get("CompletionRate")) + "%");
            writeMetricRow(writer, "Tỷ lệ hủy", text(data.orderOutcomeSummary.get("CancellationRate")) + "%");
            writeMetricRow(writer, "Khách hàng VIP", text(data.overviewMetrics.get("VipCustomers")));
            writeMetricRow(writer, "Sản phẩm sắp hết hàng", text(data.overviewMetrics.get("LowStock")));
            writeMetricRow(writer, "Giá trị nhập kho", money(data.overviewMetrics.get("ImportAmount")));
            writer.println("</table>");

            writeTable(writer, "Doanh thu và đơn hàng", new String[]{"Mốc thời gian", "Doanh thu", "Đơn hàng"},
                    data.revenueTrend, new String[]{"Label", "Revenue", "Orders"}, new boolean[]{false, true, false});
            writeTable(writer, "Đơn hàng theo trạng thái", new String[]{"Trạng thái", "Số đơn", "Giá trị", "Tỷ lệ"},
                    data.orderStatusData, new String[]{"Label", "Total", "Amount", "PercentValue"}, new boolean[]{false, false, true, false});
            writeTable(writer, "Thanh toán theo phương thức", new String[]{"Phương thức", "Số đơn", "Đã thanh toán", "Chờ thanh toán", "Giá trị"},
                    data.paymentMethodData, new String[]{"Label", "TotalOrders", "PaidOrders", "PendingPayments", "Amount"},
                    new boolean[]{false, false, false, false, true});
            writeTable(writer, "Hiệu quả voucher", new String[]{"Mã voucher", "Tên voucher", "Lượt dùng", "Tổng giảm", "Doanh thu sau giảm", "Tỷ lệ giảm"},
                    data.voucherPerformance, new String[]{"Label", "VoucherName", "UsedCount", "DiscountAmount", "Revenue", "DiscountRate"},
                    new boolean[]{false, false, false, true, true, false});
            writeTable(writer, "Sản phẩm bán chạy", new String[]{"Sản phẩm", "Số lượng bán", "Doanh thu"},
                    data.topProducts, new String[]{"ProductName", "SoldQuantity", "Revenue"}, new boolean[]{false, false, true});
            writeTable(writer, "Sản phẩm sắp hết hàng", new String[]{"Sản phẩm", "Phiên bản", "SKU", "Tồn", "Đã giữ", "Ngưỡng"},
                    data.lowStockVariants, new String[]{"ProductName", "VariantName", "SKU", "Stock", "ReservedStock", "ReorderLevel"},
                    new boolean[]{false, false, false, false, false, false});
            writeTable(writer, "Tồn kho theo danh mục", new String[]{"Danh mục", "Biến thể", "Tồn", "Đã giữ", "Giá trị vốn"},
                    data.inventoryByCategory, new String[]{"CategoryName", "VariantCount", "Stock", "ReservedStock", "InventoryValue"},
                    new boolean[]{false, false, false, false, true});
            writeTable(writer, "Lịch sử nhập kho", new String[]{"Thời gian", "Sản phẩm", "SKU", "Số lượng", "Giá nhập", "Thành tiền", "Nguồn"},
                    data.importHistory, new String[]{"ImportDate", "ProductName", "SKU", "TotalQuantity", "UnitCost", "TotalAmount", "SupplierName"},
                    new boolean[]{false, false, false, false, true, true, false});
            writeTable(writer, "Khách hàng VIP", new String[]{"Khách hàng", "Email", "Số điện thoại", "Đơn hoàn tất", "Tổng chi tiêu", "Điểm tích lũy", "Mua gần nhất"},
                    data.vipCustomers, new String[]{"FullName", "Email", "Phone", "CompletedOrders", "TotalSpent", "LoyaltyPoint", "LastCompletedOrderAt"},
                    new boolean[]{false, false, false, false, true, false, false});

            writer.println("</body></html>");
        }
    }

    private void exportPdf(HttpServletResponse response, ReportRange range, boolean monthly, ReportData data)
            throws IOException {
        String fileName = "bao-cao-tong-quan-" + range.fromDate + "_" + range.toDate + ".pdf";
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodeFileName(fileName));
        SimplePdfReportWriter.write(response.getOutputStream(), buildPdfLines(range, monthly, data));
    }

    private List<String> buildPdfLines(ReportRange range, boolean monthly, ReportData data) {
        List<String> lines = new java.util.ArrayList<>();
        lines.add("BÁO CÁO TỔNG QUAN");
        lines.add("Khoảng thời gian: " + range.fromDate + " - " + range.toDate
                + " | Kiểu: " + (monthly ? "Theo tháng" : "Theo ngày"));
        lines.add("");
        lines.add("Tổng quan");
        lines.add("Doanh thu hoàn tất: " + money(data.overviewMetrics.get("Revenue")));
        lines.add("Đơn hàng: " + text(data.overviewMetrics.get("TotalOrders")));
        lines.add("Giá trị đơn hoàn tất trung bình: " + money(data.overviewMetrics.get("AverageOrderValue")));
        lines.add("Tỷ lệ hoàn tất: " + text(data.orderOutcomeSummary.get("CompletionRate")) + "%");
        lines.add("Tỷ lệ hủy: " + text(data.orderOutcomeSummary.get("CancellationRate")) + "%");
        lines.add("Khách hàng VIP: " + text(data.overviewMetrics.get("VipCustomers")));
        lines.add("Sản phẩm sắp hết hàng: " + text(data.overviewMetrics.get("LowStock")));
        lines.add("Giá trị nhập kho: " + money(data.overviewMetrics.get("ImportAmount")));

        appendSection(lines, "Doanh thu và đơn hàng", data.revenueTrend, row ->
                row.get("Label") + " | Doanh thu " + money(row.get("Revenue")) + " | " + row.get("Orders") + " đơn", 14);
        appendSection(lines, "Đơn hàng theo trạng thái", data.orderStatusData, row ->
                row.get("Label") + " | " + row.get("Total") + " đơn | " + money(row.get("Amount"))
                        + " | " + row.get("PercentValue") + "%", 10);
        appendSection(lines, "Thanh toán theo phương thức", data.paymentMethodData, row ->
                row.get("Label") + " | " + row.get("TotalOrders") + " đơn | đã thanh toán "
                        + row.get("PaidOrders") + " | " + money(row.get("Amount")), 10);
        appendSection(lines, "Hiệu quả voucher", data.voucherPerformance, row ->
                row.get("Label") + " | lượt dùng " + row.get("UsedCount") + " | giảm "
                        + money(row.get("DiscountAmount")) + " | doanh thu " + money(row.get("Revenue")), 10);
        appendSection(lines, "Sản phẩm bán chạy", data.topProducts, row ->
                row.get("ProductName") + " | SL " + row.get("SoldQuantity") + " | " + money(row.get("Revenue")), 10);
        appendSection(lines, "Sản phẩm sắp hết hàng", data.lowStockVariants, row ->
                row.get("ProductName") + " - " + row.get("VariantName") + " | Tồn " + row.get("Stock")
                        + " | Ngưỡng " + row.get("ReorderLevel"), 10);
        appendSection(lines, "Tồn kho theo danh mục", data.inventoryByCategory, row ->
                row.get("CategoryName") + " | Biến thể " + row.get("VariantCount") + " | Tồn " + row.get("Stock")
                        + " | Vốn " + money(row.get("InventoryValue")), 10);
        appendSection(lines, "Lịch sử nhập kho", data.importHistory, row ->
                row.get("ProductName") + " - " + row.get("SKU") + " | SL " + row.get("TotalQuantity")
                        + " | " + money(row.get("TotalAmount")) + " | " + row.get("SupplierName"), 10);
        appendSection(lines, "Khách hàng VIP", data.vipCustomers, row ->
                row.get("FullName") + " | " + row.get("CompletedOrders") + " đơn hoàn tất | "
                        + money(row.get("TotalSpent")) + " | " + row.get("LoyaltyPoint") + " điểm", 10);
        return lines;
    }

    private interface RowFormatter {
        String format(Map<String, Object> row);
    }

    private void appendSection(List<String> lines, String title, List<Map<String, Object>> rows,
                               RowFormatter formatter, int limit) {
        lines.add("");
        lines.add(title);
        if (rows == null || rows.isEmpty()) {
            lines.add("Không có dữ liệu.");
            return;
        }
        int count = Math.min(rows.size(), limit);
        for (int i = 0; i < count; i++) {
            lines.add((i + 1) + ". " + formatter.format(rows.get(i)));
        }
        if (rows.size() > limit) {
            lines.add("... còn " + (rows.size() - limit) + " dòng trong file Excel.");
        }
    }

    private void writeMetricRow(PrintWriter writer, String label, String value) {
        writer.println("<tr><td>" + escapeHtml(label) + "</td><td>" + escapeHtml(value) + "</td></tr>");
    }

    private void writeTable(PrintWriter writer, String title, String[] headers, List<Map<String, Object>> rows,
                            String[] keys, boolean[] moneyColumns) {
        writer.println("<h3>" + escapeHtml(title) + "</h3>");
        writer.println("<table><thead><tr>");
        for (String header : headers) {
            writer.println("<th>" + escapeHtml(header) + "</th>");
        }
        writer.println("</tr></thead><tbody>");
        if (rows == null || rows.isEmpty()) {
            writer.println("<tr><td colspan=\"" + headers.length + "\">Không có dữ liệu</td></tr>");
        } else {
            for (Map<String, Object> row : rows) {
                writer.println("<tr>");
                for (int i = 0; i < keys.length; i++) {
                    String value = moneyColumns[i] ? money(row.get(keys[i])) : text(row.get(keys[i]));
                    writer.println("<td" + (moneyColumns[i] ? " class=\"money\"" : "") + ">" + escapeHtml(value) + "</td>");
                }
                writer.println("</tr>");
            }
        }
        writer.println("</tbody></table>");
    }

    private String encodeFileName(String fileName) {
        return URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private String money(Object value) {
        BigDecimal amount;
        try {
            amount = value instanceof BigDecimal
                    ? (BigDecimal) value
                    : new BigDecimal(value == null ? "0" : value.toString());
        } catch (NumberFormatException ex) {
            amount = BigDecimal.ZERO;
        }
        return NumberFormat.getInstance(VIETNAM).format(amount) + " ₫";
    }

    private String text(Object value) {
        return value == null ? "" : value.toString();
    }

    private String escapeHtml(String value) {
        return value == null ? "" : value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private ReportRange resolveRange(HttpServletRequest request) {
        LocalDate today = LocalDate.now();
        LocalDate fromDate = parseDate(param(request, "fromDate"), today.minusDays(29));
        LocalDate toDate = parseDate(param(request, "toDate"), today);
        if (fromDate.isAfter(toDate)) {
            LocalDate temp = fromDate;
            fromDate = toDate;
            toDate = temp;
        }
        return new ReportRange(fromDate, toDate);
    }

    private LocalDate parseDate(String value, LocalDate fallback) {
        try {
            return value == null || value.trim().isEmpty() ? fallback : LocalDate.parse(value.trim());
        } catch (RuntimeException ex) {
            return fallback;
        }
    }

    private static class ReportRange {

        private final LocalDate fromDate;
        private final LocalDate toDate;

        private ReportRange(LocalDate fromDate, LocalDate toDate) {
            this.fromDate = fromDate;
            this.toDate = toDate;
        }
    }

    private static class ReportData {

        private final List<Map<String, Object>> summaryCards;
        private final Map<String, Object> overviewMetrics;
        private final Map<String, Object> orderOutcomeSummary;
        private final List<Map<String, Object>> revenueTrend;
        private final List<Map<String, Object>> vipCustomerTrend;
        private final List<Map<String, Object>> orderStatusData;
        private final List<Map<String, Object>> paymentMethodData;
        private final List<Map<String, Object>> voucherPerformance;
        private final List<Map<String, Object>> topProducts;
        private final List<Map<String, Object>> lowStockVariants;
        private final List<Map<String, Object>> inventoryByCategory;
        private final List<Map<String, Object>> importHistory;
        private final List<Map<String, Object>> vipCustomers;

        private ReportData(List<Map<String, Object>> summaryCards,
                           Map<String, Object> overviewMetrics,
                           Map<String, Object> orderOutcomeSummary,
                           List<Map<String, Object>> revenueTrend,
                           List<Map<String, Object>> vipCustomerTrend,
                           List<Map<String, Object>> orderStatusData,
                           List<Map<String, Object>> paymentMethodData,
                           List<Map<String, Object>> voucherPerformance,
                           List<Map<String, Object>> topProducts,
                           List<Map<String, Object>> lowStockVariants,
                           List<Map<String, Object>> inventoryByCategory,
                           List<Map<String, Object>> importHistory,
                           List<Map<String, Object>> vipCustomers) {
            this.summaryCards = summaryCards;
            this.overviewMetrics = overviewMetrics;
            this.orderOutcomeSummary = orderOutcomeSummary;
            this.revenueTrend = revenueTrend;
            this.vipCustomerTrend = vipCustomerTrend;
            this.orderStatusData = orderStatusData;
            this.paymentMethodData = paymentMethodData;
            this.voucherPerformance = voucherPerformance;
            this.topProducts = topProducts;
            this.lowStockVariants = lowStockVariants;
            this.inventoryByCategory = inventoryByCategory;
            this.importHistory = importHistory;
            this.vipCustomers = vipCustomers;
        }
    }
}
