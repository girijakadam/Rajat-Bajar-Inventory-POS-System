<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<c:set var="activePage" value="customers" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Customer Title & Actions Section -->
<div class="row align-items-center mb-4">
    <div class="col-md-6 col-12">
        <h2 class="fw-bold" style="font-family: var(--font-heading); margin-bottom: 4px;">Customer Management</h2>
        <p class="text-secondary mb-0">Register and manage customer profiles and contact details.</p>
    </div>
    <div class="col-md-6 col-12 text-md-end text-start mt-3 mt-md-0">
        <button type="button" class="btn btn-primary d-inline-flex align-items-center gap-2" data-bs-toggle="modal" data-bs-target="#addCustomerModal">
            <i class="bi bi-plus-lg"></i> Register New Customer
        </button>
    </div>
</div>

<!-- Search Row -->
<div class="row mb-4">
    <div class="col-md-6 col-12">
        <div class="input-group">
            <span class="input-group-text" style="background-color: var(--bg-secondary); border-color: var(--border-color); color: var(--text-secondary);">
                <i class="bi bi-search"></i>
            </span>
            <input type="text" id="customerSearch" class="form-control" placeholder="Search customers by name, mobile, email..." style="border-left: none;">
        </div>
    </div>
</div>

<!-- Customers Table Card -->
<div class="card custom-table-card border-0 mb-5">
    <div class="table-responsive">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th style="width: 10%;">ID</th>
                    <th style="width: 35%;">Customer Name</th>
                    <th style="width: 25%;">Mobile Number</th>
                    <th style="width: 20%;">Email Address</th>
                    <th style="width: 10%;" class="text-end">Actions</th>
                </tr>
            </thead>
            <tbody id="customerTableBody">
                <c:choose>
                    <c:when test="${not empty customers}">
                        <c:forEach var="c" items="${customers}">
                            <tr class="customer-row">
                                <td class="fw-medium text-secondary">#<c:out value="${c.id}" /></td>
                                <td class="customer-name fw-bold" style="color: var(--primary);"><c:out value="${c.name}" /></td>
                                <td class="customer-mobile text-secondary">
                                    <i class="bi bi-telephone me-1" style="font-size: 0.85rem; color: var(--text-secondary);"></i> <c:out value="${c.mobile}" />
                                </td>
                                <td class="customer-email text-secondary">
                                    <c:choose>
                                        <c:when test="${not empty c.email}">
                                            <i class="bi bi-envelope me-1" style="font-size: 0.85rem; color: var(--text-secondary);"></i> <c:out value="${c.email}" />
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted">-</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end">
                                    <div class="d-inline-flex gap-1">
                                        <button type="button" class="btn btn-outline-primary border-0 btn-sm rounded-circle p-2 edit-btn" 
                                                data-id="${c.id}" 
                                                data-name="${c.name}" 
                                                data-mobile="${c.mobile}"
                                                data-email="${c.email}"
                                                onclick="openEditModal(this)"
                                                title="Edit Customer">
                                            <i class="bi bi-pencil-square" style="font-size: 1.05rem;"></i>
                                        </button>
                                        <c:if test="${sessionScope.role == 'SUPER_ADMIN'}">
                                            <button type="button" class="btn btn-outline-danger border-0 btn-sm rounded-circle p-2" 
                                                    data-id="${c.id}" 
                                                    data-name="${c.name}"
                                                    onclick="openDeleteModal(this)"
                                                    title="Delete Customer">
                                                <i class="bi bi-trash" style="font-size: 1.05rem;"></i>
                                            </button>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="5">
                                <div class="empty-state py-5">
                                    <i class="bi bi-people d-block mb-3"></i>
                                    <h5 class="fw-bold text-primary">No customers registered yet</h5>
                                    <p class="text-secondary small mb-0">Use the "Register New Customer" button above to add buyer profiles.</p>
                                </div>
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<!-- Modals Section -->
<!-- Add Customer Modal -->
<div class="modal fade" id="addCustomerModal" tabindex="-1" aria-labelledby="addCustomerModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="addCustomerModalLabel" style="font-family: var(--font-heading);">Register New Customer</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/customers" method="POST" onsubmit="return validateAddForm()">
                <input type="hidden" name="action" value="add">
                <div class="modal-body py-3">
                    <div id="add-error-alert" class="alert alert-danger d-none d-flex align-items-center mb-3" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div id="add-error-text"></div>
                    </div>
                    <div class="mb-3">
                        <label for="addCustomerName" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Customer Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="addCustomerName" name="name" placeholder="e.g. Rohan Malhotra" required>
                    </div>
                    <div class="mb-3">
                        <label for="addCustomerMobile" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Mobile Number</label>
                        <input type="text" class="form-control" id="addCustomerMobile" name="mobile" placeholder="e.g. 9876543201">
                    </div>
                    <div class="mb-2">
                        <label for="addCustomerEmail" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Email Address</label>
                        <input type="email" class="form-control" id="addCustomerEmail" name="email" placeholder="e.g. rohan@example.com">
                    </div>
                </div>
                <div class="modal-footer border-top-0 pt-0">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal" style="border-radius: 8px;">Cancel</button>
                    <button type="submit" class="btn btn-primary">Register Customer</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Edit Customer Modal -->
<div class="modal fade" id="editCustomerModal" tabindex="-1" aria-labelledby="editCustomerModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="editCustomerModalLabel" style="font-family: var(--font-heading);">Edit Customer</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/customers" method="POST" onsubmit="return validateEditForm()">
                <input type="hidden" name="action" value="update">
                <input type="hidden" id="editCustomerId" name="id">
                <div class="modal-body py-3">
                    <div id="edit-error-alert" class="alert alert-danger d-none d-flex align-items-center mb-3" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div id="edit-error-text"></div>
                    </div>
                    <div class="mb-3">
                        <label for="editCustomerName" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Customer Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="editCustomerName" name="name" required>
                    </div>
                    <div class="mb-3">
                        <label for="editCustomerMobile" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Mobile Number</label>
                        <input type="text" class="form-control" id="editCustomerMobile" name="mobile">
                    </div>
                    <div class="mb-2">
                        <label for="editCustomerEmail" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Email Address</label>
                        <input type="email" class="form-control" id="editCustomerEmail" name="email">
                    </div>
                </div>
                <div class="modal-footer border-top-0 pt-0">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal" style="border-radius: 8px;">Cancel</button>
                    <button type="submit" class="btn btn-primary">Save Changes</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Delete Customer Modal -->
<div class="modal fade" id="deleteCustomerModal" tabindex="-1" aria-labelledby="deleteCustomerModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="deleteCustomerModalLabel" style="font-family: var(--font-heading);">Delete Customer</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/customers" method="POST">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" id="deleteCustomerId" name="id">
                <div class="modal-body py-3">
                    <p class="mb-3">
                        Are you sure you want to delete Customer <strong class="text-danger" id="deleteCustomerNameDisplay"></strong>?
                    </p>
                </div>
                <div class="modal-footer border-top-0 pt-0">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal" style="border-radius: 8px;">Cancel</button>
                    <button type="submit" class="btn btn-danger" style="border-radius: 8px;">Delete Permanently</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    document.addEventListener("DOMContentLoaded", function() {
        const searchInput = document.getElementById('customerSearch');
        if (searchInput) {
            searchInput.addEventListener('keyup', function() {
                const query = this.value.toLowerCase().trim();
                const rows = document.querySelectorAll('.customer-row');
                rows.forEach(row => {
                    const name = row.querySelector('.customer-name').textContent.toLowerCase();
                    const mobile = row.querySelector('.customer-mobile').textContent.toLowerCase();
                    const email = row.querySelector('.customer-email').textContent.toLowerCase();
                    if (name.includes(query) || mobile.includes(query) || email.includes(query)) {
                        row.style.setProperty('display', '', 'important');
                    } else {
                        row.style.setProperty('display', 'none', 'important');
                    }
                });
            });
        }
    });

    function openEditModal(btn) {
        document.getElementById('editCustomerId').value = btn.getAttribute('data-id');
        document.getElementById('editCustomerName').value = btn.getAttribute('data-name');
        document.getElementById('editCustomerMobile').value = btn.getAttribute('data-mobile');
        document.getElementById('editCustomerEmail').value = btn.getAttribute('data-email');
        const modal = new bootstrap.Modal(document.getElementById('editCustomerModal'));
        modal.show();
    }

    function openDeleteModal(btn) {
        document.getElementById('deleteCustomerId').value = btn.getAttribute('data-id');
        document.getElementById('deleteCustomerNameDisplay').textContent = btn.getAttribute('data-name');
        const modal = new bootstrap.Modal(document.getElementById('deleteCustomerModal'));
        modal.show();
    }

    function validateAddForm() {
        const name = document.getElementById('addCustomerName').value.trim();
        if (!name) return false;
        return true;
    }

    function validateEditForm() {
        const name = document.getElementById('editCustomerName').value.trim();
        if (!name) return false;
        return true;
    }
</script>

<%@ include file="common/footer.jsp" %>
