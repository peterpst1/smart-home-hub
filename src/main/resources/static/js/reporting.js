document.addEventListener("DOMContentLoaded", function () {

    // CHART.JS AVAILABILITY

    if (typeof Chart === "undefined") {

        document.querySelectorAll(".report-chart-container")
            .forEach(function (container) {
                container.hidden = true;
            });

        console.warn("Chart.js could not be loaded.");

        return;
    }

    // SHARED CHART CONFIGURATION

    Chart.defaults.font.family = "system-ui, sans-serif";
    Chart.defaults.font.size = 12;
    Chart.defaults.color = "#64748b";

    const colors = {
        blue: "#2563eb",
        green: "#16a34a",
        orange: "#f59e0b",
        purple: "#7c3aed",
        cyan: "#0891b2",
        red: "#dc2626"
    };

    const categoryColors = {
        CAMERA: colors.blue,
        LOCK: colors.green,
        THERMOSTAT: colors.orange
    };

    const currencyFormatter = new Intl.NumberFormat("en-US", {
        style: "currency",
        currency: "USD"
    });

    // MONTHLY EVENTS BY DEVICE CATEGORY

    function renderMonthlyEventsChart() {

        const canvas = document.getElementById("monthlyEventsChart");
        const table = document.getElementById("monthlyEventsTable");

        if (!canvas || !table) {
            return;
        }

        const records = Array.from(
            table.querySelectorAll("tbody tr")
        ).map(function (row) {

            return {
                month: row.cells[0].textContent.trim(),
                category: row.cells[1].textContent.trim(),
                count: Number(row.cells[2].textContent.trim())
            };

        });

        const months = [
            ...new Set(records.map(record => record.month))
        ].sort();

        const categories = [
            ...new Set(records.map(record => record.category))
        ].sort();

        const datasets = categories.map(function (category, index) {

            return {
                label: category,

                data: months.map(function (month) {

                    const record = records.find(function (record) {
                        return record.month === month
                            && record.category === category;
                    });

                    return record ? record.count : 0;

                }),

                backgroundColor: categoryColors[category]
                    || Object.values(colors)[index % Object.values(colors).length],

                borderRadius: 4,
                maxBarThickness: 40
            };

        });

        new Chart(canvas, {

            type: "bar",

            data: {
                labels: months,
                datasets: datasets
            },

            options: {

                responsive: true,
                maintainAspectRatio: false,

                interaction: {
                    mode: "index",
                    intersect: false
                },

                plugins: {

                    legend: {
                        position: "top",

                        labels: {
                            usePointStyle: true,
                            padding: 20
                        }
                    },

                    tooltip: {
                        callbacks: {
                            label: function (context) {
                                return context.dataset.label
                                    + ": "
                                    + context.parsed.y
                                    + " events";
                            }
                        }
                    }

                },

                scales: {

                    x: {

                        grid: {
                            display: false
                        },

                        title: {
                            display: true,
                            text: "Month"
                        }

                    },

                    y: {

                        beginAtZero: true,

                        ticks: {
                            precision: 0
                        },

                        grid: {
                            color: "#e2e8f0"
                        },

                        title: {
                            display: true,
                            text: "Number of Events"
                        }

                    }

                }

            }

        });

    }

    // SHARED HORIZONTAL BAR CHART

    function renderHorizontalChart(
        canvasId,
        labels,
        values,
        color,
        axisTitle,
        isCurrency = false
    ) {

        const canvas = document.getElementById(canvasId);

        if (!canvas || labels.length === 0) {
            return;
        }

        const container = canvas.parentElement;

        container.style.height =
            Math.max(280, labels.length * 36 + 60) + "px";

        new Chart(canvas, {

            type: "bar",

            data: {

                labels: labels,

                datasets: [
                    {
                        label: axisTitle,
                        data: values,
                        backgroundColor: color,
                        borderRadius: 4,
                        maxBarThickness: 24
                    }
                ]

            },

            options: {

                indexAxis: "y",
                responsive: true,
                maintainAspectRatio: false,

                plugins: {

                    legend: {
                        display: false
                    },

                    tooltip: {

                        callbacks: {

                            label: function (context) {

                                const value = context.parsed.x;

                                return axisTitle + ": "
                                    + (isCurrency
                                        ? currencyFormatter.format(value)
                                        : value);

                            }

                        }

                    }

                },

                scales: {

                    x: {

                        beginAtZero: true,

                        grid: {
                            color: "#e2e8f0"
                        },

                        ticks: {

                            precision: isCurrency ? 2 : 0,

                            callback: function (value) {

                                return isCurrency
                                    ? currencyFormatter.format(value)
                                    : value;

                            }

                        },

                        title: {
                            display: true,
                            text: axisTitle
                        }

                    },

                    y: {

                        grid: {
                            display: false
                        },

                        ticks: {
                            autoSkip: false
                        }

                    }

                }

            }

        });

    }

    // TOP 10 DEVICES BY NUMBER OF EVENTS

    function renderTopDevicesChart() {

        const table = document.getElementById("topDevicesTable");

        if (!table) {
            return;
        }

        const rows = Array.from(
            table.querySelectorAll("tbody tr")
        );

        const labels = rows.map(function (row) {

            const deviceId = row.cells[1].textContent.trim();
            const deviceName = row.cells[2].textContent.trim();

            return deviceName + " (" + deviceId + ")";

        });

        const values = rows.map(function (row) {
            return Number(row.cells[4].textContent.trim());
        });

        renderHorizontalChart(
            "topDevicesChart",
            labels,
            values,
            colors.blue,
            "Number of Events"
        );

    }

    // CUSTOMERS WITH HIGHEST MONTHLY COST

    function renderCustomerCostsChart() {

        const table = document.getElementById("customerCostsTable");

        if (!table) {
            return;
        }

        const rows = Array.from(
            table.querySelectorAll("tbody tr")
        );

        const labels = rows.map(function (row) {

            const customerId = row.cells[1].textContent.trim();
            const customerName = row.cells[2].textContent.trim();

            return customerName + " (" + customerId + ")";

        });

        const values = rows.map(function (row) {
            return Number(row.cells[4].dataset.value);
        });

        renderHorizontalChart(
            "customerCostsChart",
            labels,
            values,
            colors.green,
            "Monthly Cost",
            true
        );

    }

    // NUMBER OF RULES PER CUSTOMER

    function renderCustomerRulesChart() {

        const table = document.getElementById("customerRulesTable");

        if (!table) {
            return;
        }

        const rows = Array.from(
            table.querySelectorAll("tbody tr")
        );

        const labels = rows.map(function (row) {

            const customerId = row.cells[1].textContent.trim();
            const customerName = row.cells[2].textContent.trim();

            return customerName + " (" + customerId + ")";

        });

        const values = rows.map(function (row) {
            return Number(row.cells[3].textContent.trim());
        });

        renderHorizontalChart(
            "customerRulesChart",
            labels,
            values,
            colors.purple,
            "Number of Rules"
        );

    }

    // INITIALIZE REPORTING CHARTS

    renderMonthlyEventsChart();
    renderTopDevicesChart();
    renderCustomerCostsChart();
    renderCustomerRulesChart();

});