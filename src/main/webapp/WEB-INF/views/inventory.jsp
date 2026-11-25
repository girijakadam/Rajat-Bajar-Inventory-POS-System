<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>

<c:set var="activePage" value="inventory" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Inventory Header & Action Buttons Section -->
<div class="row align-items-center mb-4">
    <div class="col-md-6 col-12">
        <h2 class="fw-bold" style="font-family: var(--font-heading); margin-bottom: 4px;">Inventory Logs & Movement</h2>
        <p class="text-secondary mb-0">Track real-time stock updates, stock ins, stock outs, and physical audit adjustments.</p>
    </div>
    <div class="col-md-6 col-12 text-md-end text-start mt-3 mt-md-0 d-flex flex-wrap justify-md-content-end gap-2">
        <!-- Stock In Action -->
        <button type="button" class="btn btn-success d-inline-flex align-items-center gap-2" data-bs-toggle="modal" data-bs-target="#stockInModal">
            <i class="bi bi-box-arrow-in-down"></i> Record Stock In
        </button>
        <!-- Stock Out Action -->
        <button type="button" class="btn btn-danger d-inline-flex align-items-center gap-2" data-bs-toggle="modal" data-bs-target="#stockOutModal">
            <i class="bi bi-box-arrow-up-right"></i> Record Stock Out
        </button>
        <!-- Stock Adjustment Action -->
        <button type="button" class="btn btn-warning text-dark d-inline-flex align-items-center gap-2 fw-semibold" data-bs-toggle="modal" data-bs-target="#adjustmentModal">
            <i class="bi bi-sliders"></i> Stock Adjustment
        </button>
    </div>
</div>

<!-- KPI Cards Overview -->
<div class="row g-3 mb-4">
    <div class="col-xl-3 col-md-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 12px;">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <span class="text-secondary fw-semibold" style="font-size: 0.85rem;">Total Movements</span>
                    <h3 class="fw-bold mt-1 mb-0" style="color: var(--text-primary);"><c:out value="${totalMovements}" default="0" /></h3>
                </div>
                <div class="rounded-circle p-3 d-flex align-items-center justify-content-center" style="width: 48px; height: 48px; background: rgba(99, 102, 241, 0.12); color: var(--primary);">
                    <i class="bi bi-journal-text fs-4"></i>
                </div>
            </div>
        </div>
    </div>
    <div class="col-xl-3 col-md-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 12px;">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <span class="text-secondary fw-semibold" style="font-size: 0.85rem;">Stock-In Entries</span>
                    <h3 class="fw-bold mt-1 mb-0 text-success"><c:out value="${stockInCount}" default="0" /></h3>
                </div>
                <div class="rounded-circle p-3 d-flex align-items-center justify-content-center" style="width: 48px; height: 48px; background: rgba(16, 185, 129, 0.12); color: #10b981;">
                    <i class="bi bi-arrow-down-left-circle-fill fs-4"></i>
                </div>
            </div>
        </div>
    </div>
    <div class="col-xl-3 col-md-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 12px;">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <span class="text-secondary fw-semibold" style="font-size: 0.85rem;">Stock-Out & Sales</span>
                    <h3 class="fw-bold mt-1 mb-0 text-danger"><c:out value="${stockOutCount}" default="0" /></h3>
                </div>
                <div class="rounded-circle p-3 d-flex align-items-center justify-content-center" style="width: 48px; height: 48px; background: rgba(239, 68, 68, 0.12); color: #ef4444;">
                    <i class="bi bi-arrow-up-right-circle-fill fs-4"></i>
                </div>
            </div>
        </div>
    </div>
    <div class="col-xl-3 col-md-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 12px;">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <span class="text-secondary fw-semibold" style="font-size: 0.85rem;">Audit Adjustments</span>
                    <h3 class="fw-bold mt-1 mb-0 text-warning"><c:out value="${adjustmentCount}" default="0" /></h3>
                </div>
                <div class="rounded-circle p-3 d-flex align-items-center justify-content-center" style="width: 48px; height: 48px; background: rgba(245, 158, 11, 0.12); color: #f59e0b;">
                    <i class="bi bi-sliders fs-4"></i>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Search & Filter Card -->
<div class="card border-0 shadow-sm p-3 mb-4" style="background: var(--bg-secondary); border-radius: 12px;">
    <form method="GET" action="${pageContext.request.contextPath}/inventory" class="row g-3 align-items-end">
        <div class="col-lg-3 col-md-6 col-12">
            <label class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Product</label>
            <select name="productId" class="form-select">
                <option value="">-- All Products --</option>
                <c:forEach var="p" items="${products}">
                    <option value="${p.id}" ${selectedProductId == p.id ? 'selected' : ''}>
                        <c:out value="${p.name}" /> (${p.barcode})
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="col-lg-3 col-md-6 col-12">
            <label class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Movement Type</label>
            <select name="type" class="form-select">
                <option value="ALL" ${selectedType == 'ALL' ? 'selected' : ''}>All Types</option>
                <option value="STOCK_IN" ${selectedType == 'STOCK_IN' ? 'selected' : ''}>Stock In</option>
                <option value="STOCK_OUT" ${selectedType == 'STOCK_OUT' ? 'selected' : ''}>Stock Out</option>
                <option value="SALE" ${selectedType == 'SALE' ? 'selected' : ''}>Sale</option>
                <option value="ADJUSTMENT" ${selectedType == 'ADJUSTMENT' ? 'selected' : ''}>Adjustment</option>
            </select>
        </div>

        <div class="col-lg-2 col-md-4 col-6">
            <label class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Start Date</label>
            <input type="date" name="startDate" class="form-control" value="${startDate}">
        </div>

        <div class="col-lg-2 col-md-4 col-6">
            <label class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">End Date</label>
            <input type="date" name="endDate" class="form-control" value="${endDate}">
        </div>

        <div class="col-lg-2 col-md-4 col-12 d-flex gap-2">
            <button type="submit" class="btn btn-primary w-100 d-inline-flex align-items-center justify-content-center gap-1">
                <i class="bi bi-filter"></i> Filter
            </button>
            <a href="${pageContext.request.contextPath}/inventory" class="btn btn-outline-secondary d-inline-flex align-items-center justify-content-center" title="Reset Filters">
                <i class="bi bi-arrow-counterclockwise"></i>
            </a>
        </div>
    </form>
</div>

<!-- Logs Data Table Card -->
<div class="card custom-table-card border-0 mb-5">
    <div class="card-header bg-transparent border-0 p-3 d-flex align-items-center justify-content-between">
        <h5 class="fw-bold mb-0" style="color: var(--text-primary); font-family: var(--font-heading);">
            Transaction Logs History
        </h5>
        <div class="input-group style-search" style="max-width: 250px;">
            <span class="input-group-text bg-transparent border-end-0 text-secondary"><i class="bi bi-search"></i></span>
            <input type="text" id="tableQuickSearch" class="form-control border-start-0 ps-0" placeholder="Quick search logs...">
        </div>
    </div>

    <div class="table-responsive">
        <table class="table align-middle mb-0" id="logsTable">
            <thead>
                <tr>
                    <th style="width: 8%;">ID</th>
                    <th style="width: 17%;">Date & Time</th>
                    <th style="width: 25%;">Product Details</th>
                    <th style="width: 15%;">Movement Type</th>
                    <th style="width: 13%;" class="text-end">Qty Changed</th>
                    <th style="width: 22%;">Remarks</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty logs}">
                        <c:forEach var="log" items="${logs}">
                            <tr class="log-row">
                                <td class="fw-medium text-secondary">#<c:out value="${log.id}" /></td>
                                <td class="text-nowrap" style="font-size: 0.85rem;">
                                    <fmt:formatDate value="${log.createdAt}" pattern="yyyy-MM-dd HH:mm:ss" />
                                </td>
                                <td>
                                    <div class="fw-bold text-primary product-name"><c:out value="${log.productName}" default="Unknown Product" /></div>
                                    <span class="badge bg-secondary-subtle text-secondary font-monospace" style="font-size: 0.75rem;">
                                        <i class="bi bi-barcode"></i> <c:out value="${log.productBarcode}" default="N/A" />
                                    </span>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${log.type == 'STOCK_IN'}">
                                            <span class="badge bg-success-subtle text-success border border-success-subtle px-2 py-1">
                                                <i class="bi bi-arrow-down-left-circle me-1"></i> STOCK IN
                                            </span>
                                        </c:when>
                                        <c:when test="${log.type == 'STOCK_OUT'}">
                                            <span class="badge bg-danger-subtle text-danger border border-danger-subtle px-2 py-1">
                                                <i class="bi bi-arrow-up-right-circle me-1"></i> STOCK OUT
                                            </span>
                                        </c:when>
                                        <c:when test="${log.type == 'SALE'}">
                                            <span class="badge bg-primary-subtle text-primary border border-primary-subtle px-2 py-1">
                                                <i class="bi bi-cart-check me-1"></i> SALE
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-warning-subtle text-warning-emphasis border border-warning-subtle px-2 py-1">
                                                <i class="bi bi-sliders me-1"></i> ADJUSTMENT
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end fw-bold">
                                    <c:choose>
                                        <c:when test="${log.quantityChanged > 0}">
                                            <span class="text-success fs-6">+<c:out value="${log.quantityChanged}" /></span>
                                        </c:when>
                                        <c:when test="${log.quantityChanged < 0}">
                                            <span class="text-danger fs-6"><c:out value="${log.quantityChanged}" /></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-secondary fs-6">0</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-secondary log-remarks" style="font-size: 0.85rem;">
                                    <c:out value="${log.remarks}" default="-" />
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="6">
                                <div class="empty-state py-5">
                                    <i class="bi bi-journal-text d-block mb-3"></i>
                                    <h5 class="fw-bold text-primary">No inventory movement logs found</h5>
                                    <p class="text-secondary small mb-0">No records found matching the applied filter or date search range.</p>
                                </div>
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<!-- ======================================================= -->
<!-- MODAL 1: RECORD STOCK IN -->
<!-- ======================================================= -->
<div class="modal fade" id="stockInModal" tabindex="-1" aria-labelledby="stockInModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow" style="background: var(--bg-secondary); border-radius: 14px;">
            <div class="modal-header border-bottom border-secondary-subtle">
                <h5 class="modal-title fw-bold text-success" id="stockInModalLabel">
                    <i class="bi bi-box-arrow-in-down me-2"></i>Record Stock In
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/inventory" method="POST">
                <input type="hidden" name="action" value="stockIn">
                <div class="modal-body">
                    <div class="mb-3">
                        <label for="stockInProduct" class="form-label fw-semibold">Select Product <span class="text-danger">*</span></label>
                        <select name="productId" id="stockInProduct" class="form-select" required>
                            <option value="">-- Select Product --</option>
                            <c:forEach var="p" items="${products}">
                                <option value="${p.id}">
                                    <c:out value="${p.name}" /> (Current Stock: ${p.quantity})
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="stockInQuantity" class="form-label fw-semibold">Quantity to Add <span class="text-danger">*</span></label>
                        <input type="number" name="quantity" id="stockInQuantity" class="form-control" min="1" placeholder="e.g. 50" required>
                    </div>
                    <div class="mb-3">
                        <label for="stockInRemarks" class="form-label fw-semibold">Remarks / PO Reference</label>
                        <input type="text" name="remarks" id="stockInRemarks" class="form-control" placeholder="e.g. Received from Pristine Foods (PO #1042)">
                    </div>
                </div>
                <div class="modal-footer border-top border-secondary-subtle">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-success">Add Stock</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- ======================================================= -->
<!-- MODAL 2: RECORD STOCK OUT -->
<!-- ======================================================= -->
<div class="modal fade" id="stockOutModal" tabindex="-1" aria-labelledby="stockOutModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow" style="background: var(--bg-secondary); border-radius: 14px;">
            <div class="modal-header border-bottom border-secondary-subtle">
                <h5 class="modal-title fw-bold text-danger" id="stockOutModalLabel">
                    <i class="bi bi-box-arrow-up-right me-2"></i>Record Stock Out
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/inventory" method="POST">
                <input type="hidden" name="action" value="stockOut">
                <div class="modal-body">
                    <div class="mb-3">
                        <label for="stockOutProduct" class="form-label fw-semibold">Select Product <span class="text-danger">*</span></label>
                        <select name="productId" id="stockOutProduct" class="form-select" required>
                            <option value="">-- Select Product --</option>
                            <c:forEach var="p" items="${products}">
                                <option value="${p.id}">
                                    <c:out value="${p.name}" /> (Current Stock: ${p.quantity})
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="stockOutQuantity" class="form-label fw-semibold">Quantity to Remove <span class="text-danger">*</span></label>
                        <input type="number" name="quantity" id="stockOutQuantity" class="form-control" min="1" placeholder="e.g. 5" required>
                    </div>
                    <div class="mb-3">
                        <label for="stockOutReason" class="form-label fw-semibold">Reason for Removal</label>
                        <select name="reason" id="stockOutReason" class="form-select">
                            <option value="Damaged Stock">Damaged Stock</option>
                            <option value="Expired Product">Expired Product</option>
                            <option value="Internal Store Usage">Internal Store Usage</option>
                            <option value="Vendor Return">Vendor Return</option>
                            <option value="Stolen / Discrepancy">Stolen / Discrepancy</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="stockOutRemarks" class="form-label fw-semibold">Additional Remarks</label>
                        <input type="text" name="remarks" id="stockOutRemarks" class="form-control" placeholder="e.g. Water damage during storage">
                    </div>
                </div>
                <div class="modal-footer border-top border-secondary-subtle">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-danger">Deduct Stock</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- ======================================================= -->
<!-- MODAL 3: PHYSICAL STOCK ADJUSTMENT -->
<!-- ======================================================= -->
<div class="modal fade" id="adjustmentModal" tabindex="-1" aria-labelledby="adjustmentModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow" style="background: var(--bg-secondary); border-radius: 14px;">
            <div class="modal-header border-bottom border-secondary-subtle">
                <h5 class="modal-title fw-bold text-warning" id="adjustmentModalLabel">
                    <i class="bi bi-sliders me-2"></i>Physical Stock Audit Adjustment
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/inventory" method="POST">
                <input type="hidden" name="action" value="adjustment">
                <div class="modal-body">
                    <div class="mb-3">
                        <label for="adjProductSelect" class="form-label fw-semibold">Select Product <span class="text-danger">*</span></label>
                        <select name="productId" id="adjProductSelect" class="form-select" required onchange="updateCurrentStockDisplay()">
                            <option value="" data-stock="-">-- Select Product --</option>
                            <c:forEach var="p" items="${products}">
                                <option value="${p.id}" data-stock="${p.quantity}">
                                    <c:out value="${p.name}" /> (Barcode: ${p.barcode})
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-6">
                            <label class="form-label fw-semibold text-secondary" style="font-size: 0.85rem;">System Stock</label>
                            <input type="text" id="currentStockDisplay" class="form-control bg-body-tertiary fw-bold" value="-" readonly>
                        </div>
                        <div class="col-6">
                            <label for="adjNewQuantity" class="form-label fw-semibold">Actual Counted Stock <span class="text-danger">*</span></label>
                            <input type="number" name="newQuantity" id="adjNewQuantity" class="form-control" min="0" placeholder="e.g. 42" required>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="adjRemarks" class="form-label fw-semibold">Audit Remarks / Justification</label>
                        <textarea name="remarks" id="adjRemarks" class="form-control" rows="2" placeholder="e.g. Monthly physical stock count audit reconciliation"></textarea>
                    </div>
                </div>
                <div class="modal-footer border-top border-secondary-subtle">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-warning text-dark fw-semibold">Save Adjustment</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    // Update system stock input when selecting product in adjustment modal
    function updateCurrentStockDisplay() {
        const select = document.getElementById('adjProductSelect');
        const selectedOption = select.options[select.selectedIndex];
        const stock = selectedOption.getAttribute('data-stock') || '-';
        document.getElementById('currentStockDisplay').value = stock;
    }

    // Quick filter table client-side
    document.getElementById('tableQuickSearch').addEventListener('keyup', function () {
        const value = this.value.toLowerCase();
        const rows = document.querySelectorAll('#logsTable tbody tr.log-row');

        rows.forEach(row => {
            const text = row.textContent.toLowerCase();
            row.style.display = text.includes(value) ? '' : 'none';
        });
    });
</script>

<%@ include file="common/footer.jsp" %>
