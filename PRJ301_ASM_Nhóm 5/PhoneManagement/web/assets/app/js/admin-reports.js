(function () {
    "use strict";

    if (!window.Chart) {
        return;
    }

    const charts = [];
    const palette = ["#2563eb", "#16a34a", "#f59e0b", "#ef4444", "#06b6d4", "#8b5cf6", "#f97316", "#14b8a6"];
    const moneyFormatter = new Intl.NumberFormat("vi-VN");
    const percentFormatter = new Intl.NumberFormat("vi-VN", { maximumFractionDigits: 2 });

    function number(value) {
        const parsed = Number(value || 0);
        return Number.isFinite(parsed) ? parsed : 0;
    }

    function money(value) {
        return moneyFormatter.format(number(value)) + " ₫";
    }

    function compactMoney(value) {
        const amount = number(value);
        const abs = Math.abs(amount);
        if (abs >= 1000000000) {
            return percentFormatter.format(amount / 1000000000) + " tỷ";
        }
        if (abs >= 1000000) {
            return percentFormatter.format(amount / 1000000) + " tr";
        }
        if (abs >= 1000) {
            return percentFormatter.format(amount / 1000) + "k";
        }
        return percentFormatter.format(amount);
    }

    function themeTokens() {
        const root = document.documentElement;
        const styles = getComputedStyle(root);
        const dark = root.getAttribute("data-bs-theme") === "dark";
        return {
            text: styles.getPropertyValue("--bs-body-color").trim() || (dark ? "#f8fafc" : "#212529"),
            muted: styles.getPropertyValue("--bs-secondary-color").trim() || (dark ? "#94a3b8" : "#6c757d"),
            grid: dark ? "rgba(148, 163, 184, 0.24)" : "rgba(100, 116, 139, 0.2)",
            border: dark ? "#1f2937" : "#ffffff",
            tooltipBg: dark ? "#0f172a" : "#111827",
            emptyBg: dark ? "rgba(15, 23, 42, 0.72)" : "rgba(248, 250, 252, 0.86)"
        };
    }

    function readSeries(id) {
        return Array.from(document.querySelectorAll("#" + id + " span")).map((node) => ({
            label: node.textContent.trim(),
            value: number(node.dataset.value),
            subvalue: number(node.dataset.subvalue),
            revenue: number(node.dataset.revenue),
            amount: number(node.dataset.amount),
            orders: number(node.dataset.orders),
            paid: number(node.dataset.paid),
            pending: number(node.dataset.pending),
            rate: number(node.dataset.rate),
            email: node.dataset.email || ""
        }));
    }

    function chartCanvas(id) {
        const canvas = document.getElementById(id);
        if (!canvas) {
            return null;
        }
        return canvas;
    }

    function setEmpty(canvas, show, text) {
        const wrapper = canvas ? canvas.closest(".report-chart-wrap") : null;
        if (!wrapper) {
            return;
        }
        let note = wrapper.querySelector(".report-chart-empty");
        if (show) {
            if (!note) {
                note = document.createElement("div");
                note.className = "report-chart-empty";
                wrapper.appendChild(note);
            }
            note.textContent = text || "Chưa có dữ liệu";
        } else if (note) {
            note.remove();
        }
        canvas.classList.toggle("d-none", show);
    }

    function hasUsefulData(data, key) {
        return data.some((item) => number(item[key || "value"]) > 0);
    }

    function baseOptions(tokens) {
        return {
            responsive: true,
            maintainAspectRatio: false,
            animation: { duration: 450 },
            interaction: { mode: "index", intersect: false },
            plugins: {
                legend: {
                    display: true,
                    position: "top",
                    align: "end",
                    labels: {
                        color: tokens.text,
                        boxWidth: 10,
                        boxHeight: 10,
                        usePointStyle: true,
                        pointStyle: "circle",
                        padding: 14,
                        font: { size: 12, weight: "600" }
                    }
                },
                tooltip: {
                    backgroundColor: tokens.tooltipBg,
                    titleColor: "#fff",
                    bodyColor: "#fff",
                    borderColor: "rgba(255, 255, 255, 0.12)",
                    borderWidth: 1,
                    padding: 12,
                    displayColors: true
                }
            },
            scales: {
                x: {
                    ticks: { color: tokens.muted, maxRotation: 0, autoSkip: true },
                    grid: { color: tokens.grid, drawTicks: false }
                },
                y: {
                    ticks: { color: tokens.muted },
                    grid: { color: tokens.grid, drawTicks: false },
                    beginAtZero: true
                }
            }
        };
    }

    function destroyCharts() {
        while (charts.length) {
            charts.pop().destroy();
        }
    }

    function createChart(canvas, config) {
        const chart = new Chart(canvas, config);
        charts.push(chart);
        return chart;
    }

    function renderRevenue(tokens) {
        const canvas = chartCanvas("revenueChart");
        const data = readSeries("revenueChartData");
        if (!canvas) return;
        setEmpty(canvas, !hasUsefulData(data), "Chưa có doanh thu trong khoảng này");
        if (!hasUsefulData(data)) return;

        const options = baseOptions(tokens);
        options.scales.y.ticks.callback = (value) => compactMoney(value);
        options.scales.y.title = { display: true, text: "Doanh thu", color: tokens.muted, font: { weight: "700" } };
        options.scales.y1 = {
            position: "right",
            beginAtZero: true,
            ticks: { color: tokens.muted, precision: 0 },
            grid: { drawOnChartArea: false, color: tokens.grid },
            title: { display: true, text: "Số đơn", color: tokens.muted, font: { weight: "700" } }
        };
        options.plugins.tooltip.callbacks = {
            label: (context) => {
                const item = data[context.dataIndex];
                if (context.dataset.yAxisID === "y1") {
                    return " Số đơn: " + item.orders;
                }
                const average = item.orders > 0 ? item.value / item.orders : 0;
                return [" Doanh thu: " + money(item.value), " Giá trị đơn TB: " + money(average)];
            }
        };

        createChart(canvas, {
            data: {
                labels: data.map((item) => item.label),
                datasets: [
                    {
                        type: "bar",
                        label: "Doanh thu",
                        data: data.map((item) => item.value),
                        yAxisID: "y",
                        borderRadius: 7,
                        maxBarThickness: 38,
                        backgroundColor: "rgba(22, 163, 74, 0.78)",
                        borderColor: "#16a34a",
                        borderWidth: 1
                    },
                    {
                        type: "line",
                        label: "Số đơn",
                        data: data.map((item) => item.orders),
                        yAxisID: "y1",
                        tension: 0.32,
                        borderColor: "#f59e0b",
                        backgroundColor: "rgba(245, 158, 11, 0.18)",
                        pointBackgroundColor: "#f59e0b",
                        pointBorderColor: tokens.border,
                        pointBorderWidth: 2,
                        pointRadius: 4,
                        fill: false
                    }
                ]
            },
            options
        });
    }

    function renderDoughnut(canvasId, dataId, emptyText, tooltipBuilder) {
        const tokens = themeTokens();
        const canvas = chartCanvas(canvasId);
        const data = readSeries(dataId);
        if (!canvas) return;
        setEmpty(canvas, !hasUsefulData(data), emptyText);
        if (!hasUsefulData(data)) return;

        createChart(canvas, {
            type: "doughnut",
            data: {
                labels: data.map((item) => item.label),
                datasets: [{
                    data: data.map((item) => item.value),
                    backgroundColor: data.map((_, index) => palette[index % palette.length]),
                    borderColor: tokens.border,
                    borderWidth: 2,
                    hoverOffset: 8
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: "62%",
                plugins: {
                    legend: {
                        display: true,
                        position: "bottom",
                        labels: {
                            color: tokens.text,
                            boxWidth: 10,
                            boxHeight: 10,
                            usePointStyle: true,
                            padding: 12,
                            font: { size: 12, weight: "600" }
                        }
                    },
                    tooltip: {
                        backgroundColor: tokens.tooltipBg,
                        titleColor: "#fff",
                        bodyColor: "#fff",
                        padding: 12,
                        callbacks: {
                            label: (context) => tooltipBuilder(data[context.dataIndex])
                        }
                    }
                }
            }
        });
    }

    function renderHorizontal(canvasId, dataId, options) {
        const tokens = themeTokens();
        const canvas = chartCanvas(canvasId);
        const data = readSeries(dataId);
        if (!canvas) return;
        setEmpty(canvas, !hasUsefulData(data), options.emptyText);
        if (!hasUsefulData(data)) return;

        const chartOptions = baseOptions(tokens);
        chartOptions.indexAxis = "y";
        chartOptions.plugins.legend.display = false;
        chartOptions.plugins.tooltip.callbacks = {
            label: (context) => options.tooltip(data[context.dataIndex])
        };
        chartOptions.scales.x.ticks.callback = options.tick || ((value) => value);
        chartOptions.scales.y.ticks.callback = function (value) {
            const label = this.getLabelForValue(value);
            return label.length > 24 ? label.substring(0, 23) + "..." : label;
        };

        createChart(canvas, {
            type: "bar",
            data: {
                labels: data.map((item) => item.label),
                datasets: [{
                    label: options.label,
                    data: data.map((item) => item.value),
                    backgroundColor: data.map((_, index) => palette[index % palette.length] + "cc"),
                    borderColor: data.map((_, index) => palette[index % palette.length]),
                    borderWidth: 1,
                    borderRadius: 7,
                    maxBarThickness: 24
                }]
            },
            options: chartOptions
        });
    }

    function renderAll() {
        destroyCharts();
        const tokens = themeTokens();

        renderRevenue(tokens);
        renderDoughnut("statusChart", "statusChartData", "Chưa có đơn hàng trong khoảng này", (item) => [
            " Số đơn: " + item.value,
            " Tỷ lệ: " + percentFormatter.format(item.subvalue) + "%",
            " Giá trị: " + money(item.amount)
        ]);
        renderHorizontal("topProductsChart", "topProductsChartData", {
            label: "Số lượng bán",
            emptyText: "Chưa có sản phẩm bán ra",
            tooltip: (item) => [" Số lượng bán: " + item.value, " Doanh thu: " + money(item.revenue)]
        });
        renderHorizontal("customersChart", "customersChartData", {
            label: "Tổng chi tiêu",
            emptyText: "Chưa có khách hàng VIP trong khoảng này",
            tick: (value) => compactMoney(value),
            tooltip: (item) => {
                const lines = [" Tổng chi tiêu: " + money(item.value), " Đơn hoàn tất: " + item.subvalue];
                if (item.email) {
                    lines.push(" Email: " + item.email);
                }
                return lines;
            }
        });
        renderHorizontal("voucherPerformanceChart", "voucherPerformanceChartData", {
            label: "Tổng giảm",
            emptyText: "Chưa có voucher được dùng",
            tick: (value) => compactMoney(value),
            tooltip: (item) => [
                " Tổng giảm: " + money(item.value),
                " Lượt dùng: " + item.subvalue,
                " Doanh thu sau giảm: " + money(item.revenue),
                " Tỷ lệ giảm: " + percentFormatter.format(item.rate) + "%"
            ]
        });
        renderDoughnut("paymentMethodChart", "paymentMethodChartData", "Chưa có dữ liệu thanh toán", (item) => [
            " Số đơn: " + item.value,
            " Giá trị: " + money(item.subvalue),
            " Đã thanh toán: " + item.paid,
            " Chờ thanh toán: " + item.pending
        ]);
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", renderAll);
    } else {
        renderAll();
    }

    const observer = new MutationObserver((mutations) => {
        if (mutations.some((mutation) => mutation.attributeName === "data-bs-theme")) {
            renderAll();
        }
    });
    observer.observe(document.documentElement, { attributes: true });
})();
