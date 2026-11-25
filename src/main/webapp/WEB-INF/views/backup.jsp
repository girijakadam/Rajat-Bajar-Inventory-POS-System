<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<c:set var="activePage" value="backup" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Backup Header -->
<div class="row align-items-center mb-4">
    <div class="col-12">
        <h2 class="fw-bold" style="font-family: var(--font-heading); margin-bottom: 4px;">Database Maintenance</h2>
        <p class="text-secondary mb-0">Download complete SQL data dumps, inspect database table metrics, or restore records from SQL backup scripts.</p>
    </div>
</div>

<div class="row g-4 mb-4">
    <!-- Export Database Card -->
    <div class="col-md-6 col-12">
        <div class="card border-0 shadow-sm p-4 h-100" style="background: var(--bg-secondary); border-radius: 14px;">
            <div class="d-flex align-items-center gap-3 mb-3">
                <div class="rounded-circle p-3 d-flex align-items-center justify-content-center text-success" style="width: 54px; height: 54px; background: rgba(16, 185, 129, 0.12);">
                    <i class="bi bi-database-fill-down fs-3"></i>
                </div>
                <div>
                    <h5 class="fw-bold mb-0" style="color: var(--text-primary);">Export Database Backup</h5>
                    <span class="text-secondary" style="font-size: 0.85rem;">Generate full SQL dump file</span>
                </div>
            </div>
            <p class="text-secondary mb-4" style="font-size: 0.88rem;">
                Creates a standalone <code>.sql</code> script containing standard DDL and <code>INSERT INTO</code> data statements for all 9 database tables (Products, Categories, Suppliers, Sales, Audit Logs, etc.).
            </p>
            <div class="mt-auto">
                <a href="${pageContext.request.contextPath}/backup/export" class="btn btn-success w-100 d-inline-flex align-items-center justify-content-center gap-2 shadow-sm py-2">
                    <i class="bi bi-download"></i> Download SQL Backup File
                </a>
            </div>
        </div>
    </div>

    <!-- Restore Database Card -->
    <div class="col-md-6 col-12">
        <div class="card border-0 shadow-sm p-4 h-100" style="background: var(--bg-secondary); border-radius: 14px;">
            <div class="d-flex align-items-center gap-3 mb-3">
                <div class="rounded-circle p-3 d-flex align-items-center justify-content-center text-danger" style="width: 54px; height: 54px; background: rgba(239, 68, 68, 0.12);">
                    <i class="bi bi-database-fill-up fs-3"></i>
                </div>
                <div>
                    <h5 class="fw-bold mb-0" style="color: var(--text-primary);">Restore Database</h5>
                    <span class="text-secondary" style="font-size: 0.85rem;">Execute SQL script dump</span>
                </div>
            </div>
            <form action="${pageContext.request.contextPath}/backup" method="POST" enctype="multipart/form-data" onsubmit="return confirm('CAUTION: Restoring database will execute all SQL statements in the file. Are you sure you want to proceed?');">
                <div class="mb-3">
                    <label for="sqlFile" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Upload Backup Script (.sql)</label>
                    <input type="file" name="sqlFile" id="sqlFile" class="form-control" accept=".sql" required>
                </div>
                <button type="submit" class="btn btn-danger w-100 d-inline-flex align-items-center justify-content-center gap-2 py-2">
                    <i class="bi bi-upload"></i> Execute Database Restore
                </button>
            </form>
        </div>
    </div>
</div>

<!-- Database Table Statistics Card -->
<div class="card custom-table-card border-0 mb-5">
    <div class="card-header bg-transparent border-0 p-3">
        <h5 class="fw-bold mb-0" style="color: var(--text-primary); font-family: var(--font-heading);">
            <i class="bi bi-hdd-stack-fill text-primary me-2"></i>Database Tables Summary
        </h5>
    </div>

    <div class="table-responsive">
        <table class="table align-middle mb-0">
            <thead>
                <tr>
                    <th style="width: 35%;">Table Name</th>
                    <th style="width: 35%;">Description</th>
                    <th style="width: 30%;" class="text-end">Record Count</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty tableCounts}">
                        <c:forEach var="entry" items="${tableCounts}">
                            <tr>
                                <td>
                                    <code class="fw-bold text-primary" style="font-size: 0.95rem;">
                                        <i class="bi bi-table me-1"></i><c:out value="${entry.key}" />
                                    </code>
                                </td>
                                <td class="text-secondary" style="font-size: 0.85rem;">
                                    <c:choose>
                                        <c:when test="${entry.key == 'products'}">Master catalog items, stock quantities, and barcodes</c:when>
                                        <c:when test="${entry.key == 'categories'}">Product taxonomies and categories</c:when>
                                        <c:when test="${entry.key == 'suppliers'}">Vendor contact records and addresses</c:when>
                                        <c:when test="${entry.key == 'customers'}">Customer mobile numbers and purchase profiles</c:when>
                                        <c:when test="${entry.key == 'sales'}">POS sale transactions and invoice headers</c:when>
                                        <c:when test="${entry.key == 'sale_items'}">Line items attached to checkout invoices</c:when>
                                        <c:when test="${entry.key == 'inventory_logs'}">Stock In, Stock Out, and Adjustment transaction logs</c:when>
                                        <c:when test="${entry.key == 'audit_logs'}">Administrative mutation security log entries</c:when>
                                        <c:when test="${entry.key == 'admins'}">User authentication credentials and roles</c:when>
                                        <c:otherwise>Database storage table</c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end">
                                    <span class="badge bg-secondary-subtle text-secondary font-monospace px-3 py-2" style="font-size: 0.85rem;">
                                        <c:out value="${entry.value}" default="0" /> rows
                                    </span>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="3" class="text-center py-4 text-secondary">No table count information available.</td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="common/footer.jsp" %>
