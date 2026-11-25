<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>

<c:set var="activePage" value="reports" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Chart.js Library -->
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<!-- Header & Export Action Buttons -->
<div class="row align-items-center mb-4">
    <div class="col-md-6 col-12">
        <h2 class="fw-bold" style="font-family: var(--font-heading); margin-bottom: 4px;">Sales Reports & Analytics</h2>
        <p class="text-secondary mb-0">Executive financial dashboard, sales performance metrics, and downloadable reports.</p>
    </div>
    <div class="col-md-6 col-12 text-md-end text-start mt-3 mt-md-0 d-flex flex-wrap justify-content-md-end gap-2">
        <!-- PDF Export Button -->
        <a href="${pageContext.request.contextPath}/reports/export?format=pdf&startDate=${startDate}&endDate=${endDate}&paymentMode=${selectedPaymentMode}&customerId=${selectedCustomerId}" 
           class="btn btn-danger d-inline-flex align-items-center gap-2 shadow-sm" target="_blank">
            <i class="bi bi-file-earmark-pdf-fill"></i> Export PDF
        </a>
        <!-- Excel Export Button -->
        <a href="${pageContext.request.contextPath}/reports/export?format=excel&startDate=${startDate}&endDate=${endDate}&paymentMode=${selectedPaymentMode}&customerId=${selectedCustomerId}" 
           class="btn btn-success d-inline-flex align-items-center gap-2 shadow-sm">
            <i class="bi bi-file-earmark-excel-fill"></i> Export Excel
        </a>
    </div>
</div>

<!-- Filter Panel Card -->
<div class="card border-0 shadow-sm p-3 mb-4" style="background: var(--bg-secondary); border-radius: 14px;">
    <form method="GET" action="${pageContext.request.contextPath}/reports" id="reportFilterForm" class="row g-3 align-items-end">
        <div class="col-lg-3 col-md-6 col-12">
            <label class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Date Range Preset</label>
            <div class="btn-group w-100" role="group" aria-label="Date Presets">
                <button type="button" class="btn btn-outline-secondary btn-sm" onclick="setPreset('today')">Today</button>
                <button type="button" class="btn btn-outline-secondary btn-sm" onclick="setPreset('7days')">7 Days</button>
                <button type="button" class="btn btn-outline-secondary btn-sm" onclick="setPreset('thisMonth')">This Month</button>
            </div>
        </div>

        <div class="col-lg-2 col-md-3 col-6">
            <label class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">From Date</label>
            <input type="date" id="startDate" name="startDate" class="form-control" value="${startDate}">
        </div>

        <div class="col-lg-2 col-md-3 col-6">
            <label class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">To Date</label>
            <input type="date" id="endDate" name="endDate" class="form-control" value="${endDate}">
        </div>

        <div class="col-lg-2 col-md-6 col-6">
            <label class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Payment Mode</label>
            <select name="paymentMode" class="form-select">
                <option value="ALL" ${selectedPaymentMode == 'ALL' ? 'selected' : ''}>All Modes</option>
                <option value="Cash" ${selectedPaymentMode == 'Cash' ? 'selected' : ''}>Cash</option>
                <option value="Card" ${selectedPaymentMode == 'Card' ? 'selected' : ''}>Card</option>
                <option value="UPI" ${selectedPaymentMode == 'UPI' ? 'selected' : ''}>UPI</option>
            </select>
        </div>

        <div class="col-lg-3 col-md-6 col-6 d-flex gap-2">
            <button type="submit" class="btn btn-primary w-100 d-inline-flex align-items-center justify-content-center gap-1">
                <i class="bi bi-filter"></i> Apply Filters
            </button>
            <a href="${pageContext.request.contextPath}/reports" class="btn btn-outline-secondary d-inline-flex align-items-center justify-content-center" title="Reset Filters">
                <i class="bi bi-arrow-counterclockwise"></i>
            </a>
        </div>
    </form>
</div>

<!-- Executive Summary Metric Cards -->
<div class="row g-3 mb-4">
    <!-- Total Revenue -->
    <div class="col-xl-2-4 col-md-4 col-sm-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 14px;">
            <span class="text-secondary fw-semibold" style="font-size: 0.8rem;">Total Revenue</span>
            <h3 class="fw-bold text-indigo mt-1 mb-0" style="color: #4f46e5 !important;">
                ₹<fmt:formatNumber value="${summary.totalRevenue}" pattern="#,##0.00" />
            </h3>
        </div>
    </div>
    <!-- Total Orders -->
    <div class="col-xl-2-4 col-md-4 col-sm-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 14px;">
            <span class="text-secondary fw-semibold" style="font-size: 0.8rem;">Total Orders</span>
            <h3 class="fw-bold text-success mt-1 mb-0">
                <c:out value="${summary.totalOrders}" default="0" />
            </h3>
        </div>
    </div>
    <!-- Avg Order Value -->
    <div class="col-xl-2-4 col-md-4 col-sm-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 14px;">
            <span class="text-secondary fw-semibold" style="font-size: 0.8rem;">Avg Order Value</span>
            <h3 class="fw-bold text-info mt-1 mb-0">
                ₹<fmt:formatNumber value="${summary.avgOrderValue}" pattern="#,##0.00" />
            </h3>
        </div>
    </div>
    <!-- Total Discount -->
    <div class="col-xl-2-4 col-md-4 col-sm-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 14px;">
            <span class="text-secondary fw-semibold" style="font-size: 0.8rem;">Discounts Given</span>
            <h3 class="fw-bold text-warning mt-1 mb-0">
                ₹<fmt:formatNumber value="${summary.totalDiscount}" pattern="#,##0.00" />
            </h3>
        </div>
    </div>
    <!-- Total GST -->
    <div class="col-xl-2-4 col-md-4 col-sm-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 14px;">
            <span class="text-secondary fw-semibold" style="font-size: 0.8rem;">Total Tax (GST)</span>
            <h3 class="fw-bold text-primary mt-1 mb-0">
                ₹<fmt:formatNumber value="${summary.totalGst}" pattern="#,##0.00" />
            </h3>
        </div>
    </div>
</div>

<!-- Charts Row -->
<div class="row g-4 mb-4">
    <!-- Daily Revenue Trend Line Chart -->
    <div class="col-lg-8 col-12">
        <div class="card border-0 shadow-sm p-4 h-100" style="background: var(--bg-secondary); border-radius: 14px;">
            <h5 class="fw-bold mb-3" style="color: var(--text-primary); font-family: var(--font-heading);">
                <i class="bi bi-graph-up-arrow text-primary me-2"></i>Daily Revenue Trend
            </h5>
            <div style="position: relative; height: 280px; width: 100%;">
                <canvas id="revenueTrendChart"></canvas>
            </div>
        </div>
    </div>

    <!-- Payment Mode Breakdown Doughnut Chart -->
    <div class="col-lg-4 col-12">
        <div class="card border-0 shadow-sm p-4 h-100" style="background: var(--bg-secondary); border-radius: 14px;">
            <h5 class="fw-bold mb-3" style="color: var(--text-primary); font-family: var(--font-heading);">
                <i class="bi bi-pie-chart-fill text-success me-2"></i>Payment Mode Mix
            </h5>
            <div style="position: relative; height: 280px; width: 100%;" class="d-flex align-items-center justify-content-center">
                <canvas id="paymentModeChart"></canvas>
            </div>
        </div>
    </div>
</div>

<!-- Top Selling Products Row -->
<div class="row mb-4">
    <div class="col-12">
        <div class="card border-0 shadow-sm p-4" style="background: var(--bg-secondary); border-radius: 14px;">
            <h5 class="fw-bold mb-3" style="color: var(--text-primary); font-family: var(--font-heading);">
                <i class="bi bi-trophy-fill text-warning me-2"></i>Top 5 Selling Products
            </h5>
            <div style="position: relative; height: 250px; width: 100%;">
                <canvas id="topProductsChart"></canvas>
            </div>
        </div>
    </div>
</div>

<!-- Sales Transactions Log Table Card -->
<div class="card custom-table-card border-0 mb-5">
    <div class="card-header bg-transparent border-0 p-3 d-flex align-items-center justify-content-between">
        <h5 class="fw-bold mb-0" style="color: var(--text-primary); font-family: var(--font-heading);">
            Itemized Sales Transactions
        </h5>
        <div class="input-group style-search" style="max-width: 250px;">
            <span class="input-group-text bg-transparent border-end-0 text-secondary"><i class="bi bi-search"></i></span>
            <input type="text" id="salesTableSearch" class="form-control border-start-0 ps-0" placeholder="Filter invoices...">
        </div>
    </div>

    <div class="table-responsive">
        <table class="table align-middle mb-0" id="salesReportTable">
            <thead>
                <tr>
                    <th style="width: 12%;">Invoice #</th>
                    <th style="width: 16%;">Date & Time</th>
                    <th style="width: 20%;">Customer</th>
                    <th style="width: 12%;">Payment</th>
                    <th style="width: 10%;" class="text-end">Discount</th>
                    <th style="width: 10%;" class="text-end">GST</th>
                    <th style="width: 12%;" class="text-end">Total Amount</th>
                    <th style="width: 8%;" class="text-end">Details</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty sales}">
                        <c:forEach var="s" items="${sales}">
                            <tr class="sale-row">
                                <td class="fw-bold text-primary">
                                    <c:out value="${s.invoiceNumber}" />
                                </td>
                                <td class="text-nowrap" style="font-size: 0.85rem;">
                                    <fmt:formatDate value="${s.saleDate}" pattern="yyyy-MM-dd HH:mm:ss" />
                                </td>
                                <td>
                                    <div class="fw-bold text-secondary"><c:out value="${s.customerName}" default="Walk-in Customer" /></div>
                                    <c:if test="${not empty s.customerMobile}">
                                        <small class="text-muted"><i class="bi bi-telephone"></i> <c:out value="${s.customerMobile}" /></small>
                                    </c:if>
                                </td>
                                <td>
                                    <span class="badge bg-secondary-subtle text-secondary border px-2 py-1">
                                        <c:out value="${s.paymentMode}" />
                                    </span>
                                </td>
                                <td class="text-end text-secondary" style="font-size: 0.85rem;">
                                    ₹<fmt:formatNumber value="${s.discount}" pattern="#,##0.00" />
                                </td>
                                <td class="text-end text-secondary" style="font-size: 0.85rem;">
                                    ₹<fmt:formatNumber value="${s.gst}" pattern="#,##0.00" />
                                </td>
                                <td class="text-end fw-bold text-success" style="font-size: 0.95rem;">
                                    ₹<fmt:formatNumber value="${s.totalAmount}" pattern="#,##0.00" />
                                </td>
                                <td class="text-end">
                                    <button type="button" class="btn btn-outline-primary border-0 btn-sm rounded-circle p-2"
                                            onclick='showItemsModal(${s.id}, "${s.invoiceNumber}")'
                                            title="View Items">
                                        <i class="bi bi-eye"></i>
                                    </button>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="8">
                                <div class="empty-state py-5">
                                    <i class="bi bi-inbox d-block mb-3"></i>
                                    <h5 class="fw-bold text-primary">No sales transactions recorded</h5>
                                    <p class="text-secondary small mb-0">No records found matching the applied date ranges and filter parameters.</p>
                                </div>
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<!-- Invoice Items Details Modal -->
<div class="modal fade" id="invoiceDetailsModal" tabindex="-1" aria-labelledby="invoiceDetailsModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content border-0 shadow" style="background: var(--bg-secondary); border-radius: 14px;">
            <div class="modal-header border-bottom border-secondary-subtle">
                <h5 class="modal-title fw-bold text-primary" id="invoiceDetailsModalLabel">
                    <i class="bi bi-receipt me-2"></i>Invoice Breakdown: <span id="modalInvoiceNum"></span>
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body p-0">
                <div class="table-responsive">
                    <table class="table align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Product Name</th>
                                <th>Barcode</th>
                                <th class="text-end">Price (₹)</th>
                                <th class="text-end">Qty</th>
                                <th class="text-end">Subtotal (₹)</th>
                            </tr>
                        </thead>
                        <tbody id="modalItemsBody">
                            <!-- Populated via JavaScript -->
                        </tbody>
                    </table>
                </div>
            </div>
            <div class="modal-footer border-top border-secondary-subtle">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
            </div>
        </div>
    </div>
</div>

<!-- Inline JavaScript for Presets & Chart.js -->
<script>
    // Quick Date Range Presets
    function setPreset(type) {
        const startDateInput = document.getElementById('startDate');
        const endDateInput = document.getElementById('endDate');
        const now = new Date();

        function formatDate(d) {
            return d.toISOString().split('T')[0];
        }

        if (type === 'today') {
            startDateInput.value = formatDate(now);
            endDateInput.value = formatDate(now);
        } else if (type === '7days') {
            const past7 = new Date();
            past7.setDate(now.getDate() - 6);
            startDateInput.value = formatDate(past7);
            endDateInput.value = formatDate(now);
        } else if (type === 'thisMonth') {
            const firstDay = new Date(now.getFullYear(), now.getMonth(), 1);
            startDateInput.value = formatDate(firstDay);
            endDateInput.value = formatDate(now);
        }

        document.getElementById('reportFilterForm').submit();
    }

    const salesItemsMap = ${not empty salesItemsJson ? salesItemsJson : '{}'};

    // Modal display for sale items
    function showItemsModal(saleId, invoiceNum) {
        document.getElementById('modalInvoiceNum').textContent = invoiceNum;
        const tbody = document.getElementById('modalItemsBody');
        tbody.innerHTML = '';

        const items = salesItemsMap[saleId] || [];

        if (items && items.length > 0) {
            items.forEach(item => {
                const subtotal = item.quantity * item.sellingPrice;
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td class="fw-semibold text-primary">\${item.productName || 'Product'}</td>
                    <td class="font-monospace text-secondary" style="font-size:0.85rem;"><i class="bi bi-barcode"></i> \${item.barcode || 'N/A'}</td>
                    <td class="text-end">₹\${item.sellingPrice.toFixed(2)}</td>
                    <td class="text-end fw-bold">\${item.quantity}</td>
                    <td class="text-end fw-bold text-success">₹\${subtotal.toFixed(2)}</td>
                `;
                tbody.appendChild(tr);
            });
        } else {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center py-3 text-secondary">No items found for this invoice.</td></tr>';
        }

        const modal = new bootstrap.Modal(document.getElementById('invoiceDetailsModal'));
        modal.show();
    }

    // Quick filter table client-side
    document.getElementById('salesTableSearch').addEventListener('keyup', function () {
        const value = this.value.toLowerCase();
        const rows = document.querySelectorAll('#salesReportTable tbody tr.sale-row');
        rows.forEach(row => {
            row.style.display = row.textContent.toLowerCase().includes(value) ? '' : 'none';
        });
    });

    // -------------------------------------------------------------
    // CHART.JS INITIALIZATION
    // -------------------------------------------------------------
    document.addEventListener("DOMContentLoaded", function () {
        const rawTrends = ${dailyTrendsJson};
        const rawPayments = ${paymentBreakdownJson};
        const rawTopProds = ${topProductsJson};

        // 1. Daily Revenue Trend Line Chart
        const trendCtx = document.getElementById('revenueTrendChart').getContext('2d');
        const trendLabels = rawTrends.map(t => t.date);
        const trendData = rawTrends.map(t => t.totalRevenue);

        new Chart(trendCtx, {
            type: 'line',
            data: {
                labels: trendLabels,
                datasets: [{
                    label: 'Daily Revenue (₹)',
                    data: trendData,
                    borderColor: '#4f46e5',
                    backgroundColor: 'rgba(79, 70, 229, 0.1)',
                    fill: true,
                    tension: 0.35,
                    pointRadius: 4,
                    pointBackgroundColor: '#4f46e5'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    y: { beginAtZero: true, grid: { color: 'rgba(0,0,0,0.05)' } },
                    x: { grid: { display: false } }
                }
            }
        });

        // 2. Payment Mode Mix Doughnut Chart
        const payCtx = document.getElementById('paymentModeChart').getContext('2d');
        const payLabels = rawPayments.map(p => p.paymentMode);
        const payData = rawPayments.map(p => p.totalAmount);

        new Chart(payCtx, {
            type: 'doughnut',
            data: {
                labels: payLabels,
                datasets: [{
                    data: payData,
                    backgroundColor: ['#10b981', '#3b82f6', '#f59e0b', '#8b5cf6', '#ec4899']
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { position: 'bottom' } }
            }
        });

        // 3. Top Products Bar Chart
        const topCtx = document.getElementById('topProductsChart').getContext('2d');
        const topLabels = rawTopProds.map(p => p.productName);
        const topQty = rawTopProds.map(p => p.totalQuantitySold);

        new Chart(topCtx, {
            type: 'bar',
            data: {
                labels: topLabels,
                datasets: [{
                    label: 'Units Sold',
                    data: topQty,
                    backgroundColor: '#10b981',
                    borderRadius: 6
                }]
            },
            options: {
                indexAxis: 'y',
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    x: { beginAtZero: true, grid: { color: 'rgba(0,0,0,0.05)' } },
                    y: { grid: { display: false } }
                }
            }
        });
    });
</script>

<style>
    /* CSS for 5-column grid on XL screens */
    @media (min-width: 1200px) {
        .col-xl-2-4 {
            flex: 0 0 auto;
            width: 20%;
        }
    }
</style>

<%@ include file="common/footer.jsp" %>
