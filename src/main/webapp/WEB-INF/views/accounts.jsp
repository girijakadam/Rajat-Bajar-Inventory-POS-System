<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>

<c:set var="activePage" value="accounts" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Page Title & Header Actions -->
<div class="row mb-4 align-items-center">
    <div class="col-md-7">
        <h2 class="fw-bold mb-1" style="font-family: var(--font-heading);">
            <i class="bi bi-people-fill text-primary me-2"></i>Cashier & Staff Management
        </h2>
        <p class="text-secondary mb-0">Super Administrator portal to manage cashier accounts, credentials, and access permissions.</p>
    </div>
    <div class="col-md-5 text-md-end mt-3 mt-md-0">
        <button type="button" class="btn btn-primary d-inline-flex align-items-center gap-2 shadow-sm" data-bs-toggle="modal" data-bs-target="#createCashierModal">
            <i class="bi bi-person-plus-fill"></i> Create Cashier Account
        </button>
    </div>
</div>

<!-- Account KPI Stats -->
<div class="row g-3 mb-4">
    <!-- Total Staff Accounts -->
    <div class="col-md-4">
        <div class="stat-card p-3 shadow-sm border-0 d-flex align-items-center justify-content-between">
            <div>
                <span class="text-secondary fw-semibold" style="font-size: 0.8rem;">Total Accounts</span>
                <h3 class="fw-bold mt-1 mb-0"><c:out value="${totalAccounts}" /></h3>
            </div>
            <div class="card-icon text-indigo" style="color: var(--primary);">
                <i class="bi bi-person-vcard fs-2"></i>
            </div>
        </div>
    </div>

    <!-- Super Admins -->
    <div class="col-md-4">
        <div class="stat-card p-3 shadow-sm border-0 d-flex align-items-center justify-content-between">
            <div>
                <span class="text-secondary fw-semibold" style="font-size: 0.8rem;">Super Admins</span>
                <h3 class="fw-bold mt-1 mb-0 text-warning"><c:out value="${superAdminCount}" /></h3>
            </div>
            <div class="card-icon text-warning">
                <i class="bi bi-shield-fill-check fs-2"></i>
            </div>
        </div>
    </div>

    <!-- Cashiers -->
    <div class="col-md-4">
        <div class="stat-card p-3 shadow-sm border-0 d-flex align-items-center justify-content-between">
            <div>
                <span class="text-secondary fw-semibold" style="font-size: 0.8rem;">Cashiers</span>
                <h3 class="fw-bold mt-1 mb-0 text-info"><c:out value="${cashierCount}" /></h3>
            </div>
            <div class="card-icon text-info">
                <i class="bi bi-calculator fs-2"></i>
            </div>
        </div>
    </div>
</div>

<!-- Filter Tabs & Search -->
<div class="card custom-table-card shadow-sm border-0 mb-4 p-3">
    <div class="d-flex flex-wrap align-items-center justify-content-between gap-2">
        <div class="btn-group" role="group" aria-label="Role Filters">
            <a href="${pageContext.request.contextPath}/accounts?roleFilter=ALL" 
               class="btn btn-sm ${selectedFilter == 'ALL' ? 'btn-primary' : 'btn-outline-secondary'}">
                All Accounts (${totalAccounts})
            </a>
            <a href="${pageContext.request.contextPath}/accounts?roleFilter=SUPER_ADMIN" 
               class="btn btn-sm ${selectedFilter == 'SUPER_ADMIN' ? 'btn-primary' : 'btn-outline-secondary'}">
                Super Admins (${superAdminCount})
            </a>
            <a href="${pageContext.request.contextPath}/accounts?roleFilter=CASHIER" 
               class="btn btn-sm ${selectedFilter == 'CASHIER' ? 'btn-primary' : 'btn-outline-secondary'}">
                Cashiers (${cashierCount})
            </a>
        </div>
        
        <div class="input-group" style="max-width: 260px;">
            <span class="input-group-text bg-transparent text-secondary"><i class="bi bi-search"></i></span>
            <input type="text" id="accountSearchInput" class="form-control form-control-sm" placeholder="Filter cashiers..." onkeyup="filterAccountTable()">
        </div>
    </div>
</div>

<!-- Accounts Table -->
<div class="card custom-table-card shadow-sm border-0 p-0 overflow-hidden mb-4">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0" id="accountsTable" style="font-size: 0.88rem;">
            <thead class="table-light">
                <tr>
                    <th style="width: 50px;">#</th>
                    <th>Staff / Full Name</th>
                    <th>Login Email</th>
                    <th>Mobile</th>
                    <th>Role</th>
                    <th>Status</th>
                    <th>Last Active</th>
                    <th class="text-end" style="min-width: 160px;">Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty accounts}">
                        <c:forEach var="acc" items="${accounts}" varStatus="status">
                            <tr>
                                <td class="text-secondary">${status.count}</td>
                                <td>
                                    <div class="d-flex align-items-center gap-2">
                                        <div class="rounded-circle text-white d-flex align-items-center justify-content-center shadow-sm"
                                             style="width: 34px; height: 34px; background: ${acc.role == 'SUPER_ADMIN' ? '#f59e0b' : '#3b82f6'};">
                                            <i class="bi ${acc.role == 'SUPER_ADMIN' ? 'bi-shield-fill' : 'bi-calculator'}"></i>
                                        </div>
                                        <div>
                                            <span class="fw-bold d-block"><c:out value="${acc.fullName}" /></span>
                                            <small class="text-secondary">Added: <fmt:formatDate value="${acc.createdAt}" pattern="dd MMM yyyy" /></small>
                                        </div>
                                    </div>
                                </td>
                                <td>
                                    <span class="fw-semibold text-primary">
                                        <i class="bi bi-envelope-at me-1 text-secondary"></i>
                                        <c:out value="${not empty acc.email ? acc.email : acc.username}" />
                                    </span>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty acc.phone}">
                                            <span><i class="bi bi-phone text-secondary me-1"></i><c:out value="${acc.phone}" /></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted">--</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${acc.role == 'SUPER_ADMIN'}">
                                            <span class="badge bg-warning text-dark"><i class="bi bi-shield-fill-check me-1"></i>SUPER ADMIN</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-info-subtle text-info"><i class="bi bi-calculator me-1"></i>CASHIER</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${acc.status == 'ACTIVE'}">
                                            <span class="badge bg-success"><i class="bi bi-check-circle me-1"></i>ACTIVE</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-danger"><i class="bi bi-slash-circle me-1"></i>INACTIVE</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty acc.lastLogin}">
                                            <small class="text-secondary"><fmt:formatDate value="${acc.lastLogin}" pattern="dd MMM yyyy, HH:mm" /></small>
                                        </c:when>
                                        <c:otherwise>
                                            <small class="text-muted">Never</small>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end">
                                    <div class="dropdown d-inline-block">
                                        <button class="btn btn-sm btn-outline-secondary dropdown-toggle" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                                            Manage
                                        </button>
                                        <ul class="dropdown-menu dropdown-menu-end shadow border-0" style="font-size: 0.85rem; border-radius: 10px;">
                                            <!-- Edit Account Details -->
                                            <li>
                                                <a class="dropdown-item py-2" href="#" onclick="openEditModal(${acc.id}, '${acc.fullName}', '${acc.email}', '${acc.phone}', '${acc.role}')">
                                                    <i class="bi bi-pencil-square me-2 text-primary"></i> Edit Details
                                                </a>
                                            </li>
                                            <!-- Reset Password -->
                                            <li>
                                                <a class="dropdown-item py-2" href="#" onclick="openResetModal(${acc.id}, '${acc.email}')">
                                                    <i class="bi bi-key-fill me-2 text-warning"></i> Reset Password
                                                </a>
                                            </li>
                                            <!-- Role Assignment -->
                                            <c:if test="${acc.id != sessionScope.admin.id}">
                                                <li>
                                                    <a class="dropdown-item py-2" href="#" onclick="openRoleModal(${acc.id}, '${acc.email}', '${acc.role}')">
                                                        <i class="bi bi-person-gear me-2 text-info"></i> Change Role
                                                    </a>
                                                </li>
                                                <li><hr class="dropdown-divider my-1"></li>
                                                <!-- Toggle Status (Activate / Deactivate) -->
                                                <li>
                                                    <form action="${pageContext.request.contextPath}/accounts" method="POST" onsubmit="return confirm('Change active status for: ${acc.email}?');">
                                                        <input type="hidden" name="action" value="toggleStatus">
                                                        <input type="hidden" name="id" value="${acc.id}">
                                                        <input type="hidden" name="status" value="${acc.status == 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'}">
                                                        <button type="submit" class="dropdown-item py-2 ${acc.status == 'ACTIVE' ? 'text-warning' : 'text-success'}">
                                                            <i class="bi ${acc.status == 'ACTIVE' ? 'bi-pause-circle text-warning' : 'bi-play-circle text-success'} me-2"></i>
                                                            ${acc.status == 'ACTIVE' ? 'Deactivate Account' : 'Activate Account'}
                                                        </button>
                                                    </form>
                                                </li>
                                                <!-- Delete Account -->
                                                <li>
                                                    <form action="${pageContext.request.contextPath}/accounts" method="POST" onsubmit="return confirm('CAUTION: Are you sure you want to permanently delete cashier account: ${acc.email}?');">
                                                        <input type="hidden" name="action" value="deleteAccount">
                                                        <input type="hidden" name="id" value="${acc.id}">
                                                        <button type="submit" class="dropdown-item py-2 text-danger">
                                                            <i class="bi bi-trash3 text-danger me-2"></i> Delete Account
                                                        </button>
                                                    </form>
                                                </li>
                                            </c:if>
                                        </ul>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="8" class="text-center py-5 text-secondary">
                                <i class="bi bi-people fs-1 d-block mb-2 text-secondary"></i>
                                No accounts matching this filter.
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<!-- ========================================== -->
<!-- MODAL 1: CREATE CASHIER ACCOUNT            -->
<!-- ========================================== -->
<div class="modal fade" id="createCashierModal" tabindex="-1" aria-labelledby="createCashierModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg" style="border-radius: 16px;">
            <div class="modal-header border-bottom border-secondary-subtle">
                <h5 class="modal-title fw-bold text-primary" id="createCashierModalLabel">
                    <i class="bi bi-person-plus-fill me-2"></i>Create New Cashier Account
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/accounts" method="POST">
                <input type="hidden" name="action" value="createCashier">
                <div class="modal-body p-4">
                    
                    <div class="mb-3">
                        <label for="createFullName" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Full Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="createFullName" name="fullName" placeholder="e.g. Ramesh Sharma" required>
                    </div>

                    <div class="mb-3">
                        <label for="createEmail" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Login Email Address <span class="text-danger">*</span></label>
                        <div class="input-group">
                            <span class="input-group-text bg-transparent text-secondary"><i class="bi bi-envelope"></i></span>
                            <input type="email" class="form-control" id="createEmail" name="email" placeholder="e.g. ramesh.cashier@rajatbajar.com" required>
                        </div>
                        <small class="text-secondary" style="font-size: 0.75rem;">Cashiers log in using this email address.</small>
                    </div>

                    <div class="mb-3">
                        <label for="createPhone" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Mobile Phone Number</label>
                        <div class="input-group">
                            <span class="input-group-text bg-transparent text-secondary"><i class="bi bi-phone"></i></span>
                            <input type="tel" class="form-control" id="createPhone" name="phone" placeholder="10-digit mobile" maxlength="10">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="createRole" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Assigned Role <span class="text-danger">*</span></label>
                        <select class="form-select" id="createRole" name="role" required>
                            <option value="CASHIER" selected>Cashier (POS Billing & Invoicing Only)</option>
                            <option value="SUPER_ADMIN">Super Admin (Full System Control)</option>
                        </select>
                    </div>

                    <div class="mb-3">
                        <label for="createPassword" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Initial Password <span class="text-danger">*</span></label>
                        <div class="input-group">
                            <span class="input-group-text bg-transparent text-secondary"><i class="bi bi-lock"></i></span>
                            <input type="password" class="form-control" id="createPassword" name="password" placeholder="Min 6 characters" minlength="6" required>
                        </div>
                    </div>

                </div>
                <div class="modal-footer border-top border-secondary-subtle">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary d-inline-flex align-items-center gap-1">
                        <i class="bi bi-check-circle-fill"></i> Create Cashier Account
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- ========================================== -->
<!-- MODAL 2: EDIT ACCOUNT DETAILS              -->
<!-- ========================================== -->
<div class="modal fade" id="editAccountModal" tabindex="-1" aria-labelledby="editAccountModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg" style="border-radius: 16px;">
            <div class="modal-header border-bottom border-secondary-subtle">
                <h5 class="modal-title fw-bold text-primary" id="editAccountModalLabel">
                    <i class="bi bi-pencil-square me-2"></i>Edit Cashier Details
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/accounts" method="POST">
                <input type="hidden" name="action" value="editAccount">
                <input type="hidden" id="editAccountId" name="id">
                <div class="modal-body p-4">
                    
                    <div class="mb-3">
                        <label for="editFullName" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Full Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="editFullName" name="fullName" required>
                    </div>

                    <div class="mb-3">
                        <label for="editEmail" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Email Address <span class="text-danger">*</span></label>
                        <input type="email" class="form-control" id="editEmail" name="email" required>
                    </div>

                    <div class="mb-3">
                        <label for="editPhone" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Phone Number</label>
                        <input type="tel" class="form-control" id="editPhone" name="phone">
                    </div>

                </div>
                <div class="modal-footer border-top border-secondary-subtle">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary d-inline-flex align-items-center gap-1">
                        <i class="bi bi-save"></i> Save Changes
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- ========================================== -->
<!-- MODAL 3: SECURE PASSWORD RESET MODAL       -->
<!-- ========================================== -->
<div class="modal fade" id="resetPasswordModal" tabindex="-1" aria-labelledby="resetPasswordModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg" style="border-radius: 16px;">
            <div class="modal-header border-bottom border-secondary-subtle">
                <h5 class="modal-title fw-bold text-warning" id="resetPasswordModalLabel">
                    <i class="bi bi-key-fill me-2"></i>Reset Cashier Password
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/accounts" method="POST" onsubmit="return validateSuperAdminReset()">
                <input type="hidden" name="action" value="resetPassword">
                <input type="hidden" id="resetAccountId" name="id">
                <div class="modal-body p-4">
                    
                    <p class="text-secondary mb-3" style="font-size: 0.85rem;">
                        Setting a new password for cashier: <strong id="resetTargetUser" class="text-primary font-monospace"></strong>.
                    </p>

                    <div id="sa-reset-error" class="alert alert-danger d-none py-2 px-3 mb-3" style="font-size: 0.85rem;"></div>

                    <div class="mb-3">
                        <label for="saNewPass" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">New Password <span class="text-danger">*</span></label>
                        <input type="password" class="form-control" id="saNewPass" name="newPassword" placeholder="Min 6 characters" minlength="6" required>
                    </div>

                    <div class="mb-3">
                        <label for="saConfirmPass" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Confirm New Password <span class="text-danger">*</span></label>
                        <input type="password" class="form-control" id="saConfirmPass" name="confirmPassword" placeholder="Re-enter new password" required>
                    </div>

                    <small class="text-muted d-block" style="font-size: 0.75rem;">
                        <i class="bi bi-shield-check text-success me-1"></i> Passwords are encrypted with BCrypt immediately and never stored in plain text.
                    </small>

                </div>
                <div class="modal-footer border-top border-secondary-subtle">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-warning text-dark fw-bold d-inline-flex align-items-center gap-1">
                        <i class="bi bi-check-circle-fill"></i> Update Password
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- ========================================== -->
<!-- MODAL 4: ROLE ASSIGNMENT MODAL             -->
<!-- ========================================== -->
<div class="modal fade" id="roleChangeModal" tabindex="-1" aria-labelledby="roleChangeModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg" style="border-radius: 16px;">
            <div class="modal-header border-bottom border-secondary-subtle">
                <h5 class="modal-title fw-bold text-info" id="roleChangeModalLabel">
                    <i class="bi bi-person-gear me-2"></i>Change Account Role
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/accounts" method="POST">
                <input type="hidden" name="action" value="changeRole">
                <input type="hidden" id="roleAccountId" name="id">
                <div class="modal-body p-4">
                    
                    <p class="text-secondary mb-3" style="font-size: 0.85rem;">
                        Change role for: <strong id="roleTargetUser" class="text-primary font-monospace"></strong>.
                    </p>

                    <div class="mb-3">
                        <label for="selectRole" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Select Role <span class="text-danger">*</span></label>
                        <select class="form-select" id="selectRole" name="role" required>
                            <option value="CASHIER">Cashier (POS billing & invoicing only)</option>
                            <option value="SUPER_ADMIN">Super Admin (Full system control)</option>
                        </select>
                    </div>

                </div>
                <div class="modal-footer border-top border-secondary-subtle">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-info text-dark fw-bold d-inline-flex align-items-center gap-1">
                        <i class="bi bi-check-circle-fill"></i> Update Role
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    function openEditModal(id, fullName, email, phone, role) {
        document.getElementById('editAccountId').value = id;
        document.getElementById('editFullName').value = fullName;
        document.getElementById('editEmail').value = (email !== 'null' && email !== '') ? email : '';
        document.getElementById('editPhone').value = (phone !== 'null' && phone !== '') ? phone : '';
        new bootstrap.Modal(document.getElementById('editAccountModal')).show();
    }

    function openResetModal(id, email) {
        document.getElementById('resetAccountId').value = id;
        document.getElementById('resetTargetUser').textContent = email;
        document.getElementById('saNewPass').value = '';
        document.getElementById('saConfirmPass').value = '';
        document.getElementById('sa-reset-error').classList.add('d-none');
        new bootstrap.Modal(document.getElementById('resetPasswordModal')).show();
    }

    function openRoleModal(id, email, currentRole) {
        document.getElementById('roleAccountId').value = id;
        document.getElementById('roleTargetUser').textContent = email;
        document.getElementById('selectRole').value = currentRole;
        new bootstrap.Modal(document.getElementById('roleChangeModal')).show();
    }

    function validateSuperAdminReset() {
        const p1 = document.getElementById('saNewPass');
        const p2 = document.getElementById('saConfirmPass');
        const err = document.getElementById('sa-reset-error');

        err.classList.add('d-none');
        if (p1.value.length < 6) {
            err.textContent = 'Password must be at least 6 characters.';
            err.classList.remove('d-none');
            p1.focus();
            return false;
        }

        if (p1.value !== p2.value) {
            err.textContent = 'Password and Confirm Password do not match.';
            err.classList.remove('d-none');
            p2.focus();
            return false;
        }
        return true;
    }

    function filterAccountTable() {
        const input = document.getElementById('accountSearchInput').value.toLowerCase();
        const rows = document.querySelectorAll('#accountsTable tbody tr');

        rows.forEach(row => {
            const text = row.textContent.toLowerCase();
            row.style.display = text.includes(input) ? '' : 'none';
        });
    }
</script>

<%@ include file="common/footer.jsp" %>
