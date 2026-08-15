(function () {
    "use strict";

    if (!window.Chart) {
        return;
    }

    const palette = ["#2563eb", "#16a34a", "#f59e0b", "#ef4444", "#06b6d4", "#8b5cf6", "#f97316", "#14b8a6"];
    const numberFormatter = new Intl.NumberFormat("vi-VN");

    function number(value) {
        const parsed = Number(value || 0);
        return Number.isFinite(parsed) ? parsed : 0;
    }

    function compactMoney(value) {
        const amount = number(value);
        const abs = Math.abs(amount);
        if (abs >= 1000000000) {
            return numberFormatter.format(Math.round(amount / 100000000) / 10) + " tỷ";
        }
        if (abs >= 1000000) {
            return numberFormatter.format(Math.round(amount / 100000) / 10) + " tr";
        }
        if (abs >= 1000) {
            return numberFormatter.format(Math.round(amount / 100) / 10) + "k";
        }
        return numberFormatter.format(amount);
    }

    function money(value) {
        return numberFormatter.format(number(value)) + " ₫";
    }

    function tokens() {
        const styles = getComputedStyle(document.documentElement);
        const dark = document.documentElement.getAttribute("data-bs-theme") === "dark";
        return {
            text: styles.getPropertyValue("--bs-body-color").trim() || (dark ? "#f8fafc" : "#212529"),
            muted: styles.getPropertyValue("--bs-secondary-color").trim() || (dark ? "#94a3b8" : "#6c757d"),
            grid: dark ? "rgba(148, 163, 184, 0.24)" : "rgba(100, 116, 139, 0.2)",
            border: dark ? "#1f2937" : "#ffffff",
            tooltipBg: dark ? "#0f172a" : "#111827"
        };
    }

    function readData(id) {
        return Array.from(document.querySelectorAll("#" + id + " span")).map(node => ({
            label: node.textContent.trim(),
            value: number(node.dataset.value),
            subvalue: number(node.dataset.subvalue)
        }));
    }

    function setEmpty(canvas, data, text) {
        const wrapper = canvas.closest(".report-chart-wrap");
        const empty = !data.some(item => item.value > 0 || item.subvalue > 0);
        if (!wrapper) {
            return empty;
        }
        let note = wrapper.querySelector(".report-chart-empty");
        if (empty) {
            if (!note) {
                note = document.createElement("div");
                note.className = "report-chart-empty";
                wrapper.appendChild(note);
            }
            note.textContent = text;
        } else if (note) {
            note.remove();
        }
        canvas.classList.toggle("d-none", empty);
        return empty;
    }

    function baseOptions(theme) {
        return {
            responsive: true,
            maintainAspectRatio: false,
            animation: {duration: 420},
            plugins: {
                legend: {
                    display: true,
                    position: "top",
                    align: "end",
                    labels: {
                        color: theme.text,
                        boxWidth: 10,
                        boxHeight: 10,
                        usePointStyle: true,
                        padding: 12,
                        font: {size: 12, weight: "600"}
                    }
                },
                tooltip: {
                    backgroundColor: theme.tooltipBg,
                    titleColor: "#fff",
                    bodyColor: "#fff",
                    padding: 12
                }
            },
            scales: {
                x: {
                    ticks: {color: theme.muted, maxRotation: 0},
                    grid: {color: theme.grid, drawTicks: false}
                },
                y: {
                    beginAtZero: true,
                    ticks: {color: theme.muted},
                    grid: {color: theme.grid, drawTicks: false}
                }
            }
        };
    }

    function renderTrend() {
        const canvas = document.getElementById("dashboardTrendChart");
        if (!canvas) return;
        const data = readData("dashboardTrendData");
        if (setEmpty(canvas, data, "Chưa có đơn hàng trong 7 ngày gần đây")) return;
        const theme = tokens();
        const options = baseOptions(theme);
        options.scales.y.ticks.callback = value => compactMoney(value);
        options.scales.y1 = {
            position: "right",
            beginAtZero: true,
            ticks: {color: theme.muted, precision: 0},
            grid: {drawOnChartArea: false, color: theme.grid}
        };
        options.plugins.tooltip.callbacks = {
            label: context => context.dataset.yAxisID === "y1"
                ? " Số đơn: " + numberFormatter.format(context.parsed.y)
                : " Doanh thu: " + money(context.parsed.y)
        };
        new Chart(canvas, {
            data: {
                labels: data.map(item => item.label),
                datasets: [
                    {
                        type: "bar",
                        label: "Doanh thu",
                        yAxisID: "y",
                        data: data.map(item => item.value),
                        borderRadius: 7,
                        maxBarThickness: 34,
                        backgroundColor: "rgba(22, 163, 74, 0.78)",
                        borderColor: "#16a34a",
                        borderWidth: 1
                    },
                    {
                        type: "line",
                        label: "Số đơn",
                        yAxisID: "y1",
                        data: data.map(item => item.subvalue),
                        tension: 0.32,
                        borderColor: "#f59e0b",
                        backgroundColor: "rgba(245, 158, 11, 0.16)",
                        pointBackgroundColor: "#f59e0b",
                        pointBorderColor: theme.border,
                        pointBorderWidth: 2,
                        pointRadius: 4
                    }
                ]
            },
            options
        });
    }

    function renderDoughnut(canvasId, dataId, emptyText) {
        const canvas = document.getElementById(canvasId);
        if (!canvas) return;
        const data = readData(dataId);
        if (setEmpty(canvas, data, emptyText)) return;
        const theme = tokens();
        new Chart(canvas, {
            type: "doughnut",
            data: {
                labels: data.map(item => item.label),
                datasets: [{
                    data: data.map(item => item.value),
                    backgroundColor: data.map((_, index) => palette[index % palette.length]),
                    borderColor: theme.border,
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
                        position: "bottom",
                        labels: {
                            color: theme.text,
                            boxWidth: 10,
                            boxHeight: 10,
                            usePointStyle: true,
                            padding: 12,
                            font: {size: 12, weight: "600"}
                        }
                    },
                    tooltip: {
                        backgroundColor: theme.tooltipBg,
                        titleColor: "#fff",
                        bodyColor: "#fff",
                        padding: 12,
                        callbacks: {
                            label: context => " " + numberFormatter.format(context.parsed) + " mục"
                        }
                    }
                }
            }
        });
    }

    renderTrend();
    renderDoughnut("dashboardStatusChart", "dashboardStatusData", "Chưa có dữ liệu trạng thái");
    renderDoughnut("dashboardMarketingChart", "dashboardMarketingData", "Chưa có dữ liệu marketing");
    renderDoughnut("dashboardAdminHealthChart", "dashboardAdminHealthData", "Chưa có dữ liệu hệ thống");
})();
