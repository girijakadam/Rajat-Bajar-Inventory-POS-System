<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>

<c:set var="activePage" value="audit" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Audit Header Section -->
<div class="row align-items-center mb-4">
    <div class="col-md-8 col-12">
        <h2 class="fw-bold" style="font-family: var(--font-heading); margin-bottom: 4px;">System Audit Logs</h2>
        <p class="text-secondary mb-0">Security trail and audit log of all administrative actions, data creations, modifications, and deletions.</p>
    </div>
</div>

<!-- KPI Cards Grid -->
<div class="row g-3 mb-4">
    <div class="col-xl-3 col-md-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 12px;">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <span class="text-secondary fw-semibold" style="font-size: 0.85rem;">Total Audit Events</span>
                    <h3 class="fw-bold mt-1 mb-0" style="color: var(--primary);"><c:out value="${totalLogsCount}" default="0" /></h3>
                </div>
                <div class="rounded-circle p-3 d-flex align-items-center justify-content-center" style="width: 48px; height: 48px; background: rgba(99, 102, 241, 0.12); color: var(--primary);">
                    <i class="bi bi-shield-check fs-4"></i>
                </div>
            </div>
        </div>
    </div>
    <div class="col-xl-3 col-md-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 12px;">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <span class="text-secondary fw-semibold" style="font-size: 0.85rem;">Records Created</span>
                    <h3 class="fw-bold mt-1 mb-0 text-success"><c:out value="${insertCount}" default="0" /></h3>
                </div>
                <div class="rounded-circle p-3 d-flex align-items-center justify-content-center" style="width: 48px; height: 48px; background: rgba(16, 185, 129, 0.12); color: #10b981;">
                    <i class="bi bi-plus-circle-fill fs-4"></i>
                </div>
            </div>
        </div>
    </div>
    <div class="col-xl-3 col-md-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 12px;">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <span class="text-secondary fw-semibold" style="font-size: 0.85rem;">Records Modified</span>
                    <h3 class="fw-bold mt-1 mb-0 text-primary"><c:out value="${updateCount}" default="0" /></h3>
                </div>
                <div class="rounded-circle p-3 d-flex align-items-center justify-content-center" style="width: 48px; height: 48px; background: rgba(59, 130, 246, 0.12); color: #3b82f6;">
                    <i class="bi bi-pencil-square fs-4"></i>
                </div>
            </div>
        </div>
    </div>
    <div class="col-xl-3 col-md-6 col-12">
        <div class="card border-0 shadow-sm p-3 h-100" style="background: var(--bg-secondary); border-radius: 12px;">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <span class="text-secondary fw-semibold" style="font-size: 0.85rem;">Records Deleted</span>
                    <h3 class="fw-bold mt-1 mb-0 text-danger"><c:out value="${deleteCount}" default="0" /></h3>
                </div>
                <div class="rounded-circle p-3 d-flex align-items-center justify-content-center" style="width: 48px; height: 48px; background: rgba(239, 68, 68, 0.12); color: #ef4444;">
                    <i class="bi bi-trash-fill fs-4"></i>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Filter Panel Card -->
<div class="card border-0 shadow-sm p-3 mb-4" style="background: var(--bg-secondary); border-radius: 12px;">
    <form method="GET" action="${pageContext.request.contextPath}/audit" class="row g-3 align-items-end">
        <div class="col-lg-3 col-md-6 col-12">
            <label class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Action Type</label>
            <select name="actionType" class="form-select">
                <option value="ALL" ${selectedActionType == 'ALL' ? 'selected' : ''}>All Actions</option>
                <option value="INSERT" ${selectedActionType == 'INSERT' ? 'selected' : ''}>INSERT (Create)</option>
                <option value="UPDATE" ${selectedActionType == 'UPDATE' ? 'selected' : ''}>UPDATE (Edit)</option>
                <option value="DELETE" ${selectedActionType == 'DELETE' ? 'selected' : ''}>DELETE (Remove)</option>
                <option value="LOGIN" ${selectedActionType == 'LOGIN' ? 'selected' : ''}>LOGIN (Authentication)</option>
            </select>
        </div>

        <div class="col-lg-3 col-md-6 col-12">
            <label class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Target Module / Table</label>
            <select name="targetTable" class="form-select">
                <option value="ALL" ${selectedTargetTable == 'ALL' ? 'selected' : ''}>All Modules</option>
                <option value="products" ${selectedTargetTable == 'products' ? 'selected' : ''}>Products</option>
                <option value="categories" ${selectedTargetTable == 'categories' ? 'selected' : ''}>Categories</option>
                <option value="suppliers" ${selectedTargetTable == 'suppliers' ? 'selected' : ''}>Suppliers</option>
                <option value="customers" ${selectedTargetTable == 'customers' ? 'selected' : ''}>Customers</option>
                <option value="sales" ${selectedTargetTable == 'sales' ? 'selected' : ''}>Sales & POS</option>
                <option value="admins" ${selectedTargetTable == 'admins' ? 'selected' : ''}>Admins & Users</option>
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
            <a href="${pageContext.request.contextPath}/audit" class="btn btn-outline-secondary d-inline-flex align-items-center justify-content-center" title="Reset Filters">
                <i class="bi bi-arrow-counterclockwise"></i>
            </a>
        </div>
    </form>
</div>

<!-- Audit Data Table Card -->
<div class="card custom-table-card border-0 mb-5">
    <div class="card-header bg-transparent border-0 p-3 d-flex align-items-center justify-content-between">
        <h5 class="fw-bold mb-0" style="color: var(--text-primary); font-family: var(--font-heading);">
            Audit Trail History
        </h5>
        <div class="input-group style-search" style="max-width: 250px;">
            <span class="input-group-text bg-transparent border-end-0 text-secondary"><i class="bi bi-search"></i></span>
            <input type="text" id="auditQuickSearch" class="form-control border-start-0 ps-0" placeholder="Search audit logs...">
        </div>
    </div>

    <div class="table-responsive">
        <table class="table align-middle mb-0" id="auditLogTable">
            <thead>
                <tr>
                    <th style="width: 8%;">ID</th>
                    <th style="width: 17%;">Date & Time</th>
                    <th style="width: 18%;">Performed By</th>
                    <th style="width: 12%;">Action</th>
                    <th style="width: 15%;">Target Table</th>
                    <th style="width: 22%;">Audit Details</th>
                    <th style="width: 8%;" class="text-end">Inspect</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty logs}">
                        <c:forEach var="log" items="${logs}">
                            <tr class="audit-row">
                                <td class="fw-medium text-secondary">#<c:out value="${log.id}" /></td>
                                <td class="text-nowrap" style="font-size: 0.85rem;">
                                    <fmt:formatDate value="${log.createdAt}" pattern="yyyy-MM-dd HH:mm:ss" />
                                </td>
                                <td>
                                    <div class="d-flex align-items-center gap-2">
                                        <div class="rounded-circle bg-primary text-white d-flex align-items-center justify-content-center" style="width: 28px; height: 28px; font-size: 0.75rem;">
                                            <i class="bi bi-person-fill"></i>
                                        </div>
                                        <div class="fw-semibold text-secondary" style="font-size: 0.85rem;">
                                            <c:out value="${log.adminName}" default="System Admin" />
                                        </div>
                                    </div>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${log.actionType == 'INSERT'}">
                                            <span class="badge bg-success-subtle text-success border border-success-subtle px-2 py-1">
                                                <i class="bi bi-plus-circle me-1"></i> INSERT
                                            </span>
                                        </c:when>
                                        <c:when test="${log.actionType == 'UPDATE'}">
                                            <span class="badge bg-primary-subtle text-primary border border-primary-subtle px-2 py-1">
                                                <i class="bi bi-pencil me-1"></i> UPDATE
                                            </span>
                                        </c:when>
                                        <c:when test="${log.actionType == 'DELETE'}">
                                            <span class="badge bg-danger-subtle text-danger border border-danger-subtle px-2 py-1">
                                                <i class="bi bi-trash me-1"></i> DELETE
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-primary-subtle px-2 py-1">
                                                <i class="bi bi-box-arrow-in-right me-1"></i> <c:out value="${log.actionType}" />
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <span class="badge bg-secondary-subtle text-secondary font-monospace" style="font-size: 0.8rem;">
                                        <c:out value="${log.targetTable}" /> #<c:out value="${log.recordId}" />
                                    </span>
                                </td>
                                <td class="text-secondary text-truncate" style="max-width: 250px; font-size: 0.85rem;">
                                    <c:out value="${log.details}" />
                                </td>
                                <td class="text-end">
                                    <button type="button" class="btn btn-outline-secondary border-0 btn-sm rounded-circle p-2"
                                            onclick='showAuditModal(${log.id}, "${log.adminName}", "${log.actionType}", "${log.targetTable}", ${log.recordId}, "${log.createdAt}", `<c:out value="${log.details}" />`)'
                                            title="Inspect Log">
                                        <i class="bi bi-eye"></i>
                                    </button>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="7">
                                <div class="empty-state py-5">
                                    <i class="bi bi-shield-check d-block mb-3"></i>
                                    <h5 class="fw-bold text-primary">No audit log records found</h5>
                                    <p class="text-secondary small mb-0">No security events or data actions are logged for the current filters.</p>
                                </div>
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<!-- Audit Detail Inspection Modal -->
<div class="modal fade" id="auditDetailModal" tabindex="-1" aria-labelledby="auditDetailModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow" style="background: var(--bg-secondary); border-radius: 14px;">
            <div class="modal-header border-bottom border-secondary-subtle">
                <h5 class="modal-title fw-bold text-primary" id="auditDetailModalLabel">
                    <i class="bi bi-shield-lock me-2"></i>Audit Log Entry #<span id="modalAuditId"></span>
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <span class="text-secondary d-block" style="font-size: 0.8rem;">Performed By</span>
                        <strong id="modalAdminName" class="text-primary"></strong>
                    </div>
                    <div class="col-6">
                        <span class="text-secondary d-block" style="font-size: 0.8rem;">Timestamp</span>
                        <strong id="modalTimestamp" class="text-dark" style="font-size: 0.85rem;"></strong>
                    </div>
                </div>
                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <span class="text-secondary d-block" style="font-size: 0.8rem;">Action Executed</span>
                        <span id="modalActionBadge" class="badge"></span>
                    </div>
                    <div class="col-6">
                        <span class="text-secondary d-block" style="font-size: 0.8rem;">Target Entity</span>
                        <span id="modalTargetTag" class="badge bg-secondary-subtle text-secondary font-monospace"></span>
                    </div>
                </div>
                <div class="mb-2">
                    <span class="text-secondary d-block mb-1" style="font-size: 0.8rem;">Full Audit Log Details</span>
                    <div id="modalDetailsText" class="p-3 rounded bg-body-tertiary text-dark font-monospace" style="font-size: 0.85rem; word-break: break-word; white-space: pre-wrap;"></div>
                </div>
            </div>
            <div class="modal-footer border-top border-secondary-subtle">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
            </div>
        </div>
    </div>
</div>

<script>
    function showAuditModal(id, adminName, actionType, targetTable, recordId, timestamp, details) {
        document.getElementById('modalAuditId').textContent = id;
        document.getElementById('modalAdminName').textContent = adminName || 'System Admin';
        document.getElementById('modalTimestamp').textContent = timestamp || '-';
        document.getElementById('modalTargetTag').textContent = targetTable + ' #' + recordId;
        document.getElementById('modalDetailsText').textContent = details || 'No additional details logged.';

        const actionBadge = document.getElementById('modalActionBadge');
        actionBadge.className = 'badge px-2 py-1 ';
        if (actionType === 'INSERT') {
            actionBadge.className += 'bg-success-subtle text-success border border-success-subtle';
            actionBadge.textContent = 'INSERT';
        } else if (actionType === 'UPDATE') {
            actionBadge.className += 'bg-primary-subtle text-primary border border-primary-subtle';
            actionBadge.textContent = 'UPDATE';
        } else if (actionType === 'DELETE') {
            actionBadge.className += 'bg-danger-subtle text-danger border border-danger-subtle';
            actionBadge.textContent = 'DELETE';
        } else {
            actionBadge.className += 'bg-secondary-subtle text-secondary border';
            actionBadge.textContent = actionType;
        }

        const modal = new bootstrap.Modal(document.getElementById('auditDetailModal'));
        modal.show();
    }

    // Quick filter audit table client-side
    document.getElementById('auditQuickSearch').addEventListener('keyup', function () {
        const value = this.value.toLowerCase();
        const rows = document.querySelectorAll('#auditLogTable tbody tr.audit-row');
        rows.forEach(row => {
            row.style.display = row.textContent.toLowerCase().includes(value) ? '' : 'none';
        });
    });
</script>

<%@ include file="common/footer.jsp" %>
