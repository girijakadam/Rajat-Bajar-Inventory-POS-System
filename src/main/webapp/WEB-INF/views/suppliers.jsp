<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<c:set var="activePage" value="suppliers" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Supplier Title & Actions Section -->
<div class="row align-items-center mb-4">
    <div class="col-md-6 col-12">
        <h2 class="fw-bold" style="font-family: var(--font-heading); margin-bottom: 4px;">Supplier Management</h2>
        <p class="text-secondary mb-0">Manage details and contact records of your inventory suppliers.</p>
    </div>
    <div class="col-md-6 col-12 text-md-end text-start mt-3 mt-md-0">
        <button type="button" class="btn btn-primary d-inline-flex align-items-center gap-2" data-bs-toggle="modal" data-bs-target="#addSupplierModal">
            <i class="bi bi-plus-lg"></i> Add New Supplier
        </button>
    </div>
</div>

<!-- Search and Statistics Row -->
<div class="row mb-4">
    <div class="col-md-6 col-12">
        <div class="input-group">
            <span class="input-group-text" style="background-color: var(--bg-secondary); border-color: var(--border-color); color: var(--text-secondary);">
                <i class="bi bi-search"></i>
            </span>
            <input type="text" id="supplierSearch" class="form-control" placeholder="Search suppliers by name, contact, phone..." style="border-left: none;">
        </div>
    </div>
</div>

<!-- Suppliers Table Card -->
<div class="card custom-table-card border-0 mb-5">
    <div class="table-responsive">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th style="width: 8%;">ID</th>
                    <th style="width: 22%;">Supplier Name</th>
                    <th style="width: 18%;">Contact Person</th>
                    <th style="width: 15%;">Phone</th>
                    <th style="width: 17%;">Email</th>
                    <th style="width: 10%;">Address</th>
                    <th style="width: 10%;" class="text-end">Actions</th>
                </tr>
            </thead>
            <tbody id="supplierTableBody">
                <c:choose>
                    <c:when test="${not empty suppliers}">
                        <c:forEach var="sup" items="${suppliers}">
                            <tr class="supplier-row">
                                <td class="fw-medium text-secondary">#<c:out value="${sup.id}" /></td>
                                <td class="supplier-name fw-bold" style="color: var(--primary);"><c:out value="${sup.name}" /></td>
                                <td class="supplier-contact text-secondary"><c:out value="${sup.contactPerson}" default="-" /></td>
                                <td class="supplier-phone text-secondary">
                                    <c:choose>
                                        <c:when test="${not empty sup.phone}">
                                            <i class="bi bi-telephone me-1" style="font-size: 0.85rem; color: var(--text-secondary);"></i> <c:out value="${sup.phone}" />
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted">-</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="supplier-email text-secondary">
                                    <c:choose>
                                        <c:when test="${not empty sup.email}">
                                            <i class="bi bi-envelope me-1" style="font-size: 0.85rem; color: var(--text-secondary);"></i> <c:out value="${sup.email}" />
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted">-</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="supplier-address text-secondary"><c:out value="${sup.address}" default="-" /></td>
                                <td class="text-end">
                                    <div class="d-inline-flex gap-1">
                                        <!-- Edit Action Button -->
                                        <button type="button" class="btn btn-outline-primary border-0 btn-sm rounded-circle p-2 edit-btn" 
                                                data-id="${sup.id}" 
                                                data-name="${sup.name}" 
                                                data-contact="${sup.contactPerson}"
                                                data-phone="${sup.phone}"
                                                data-email="${sup.email}"
                                                data-address="${sup.address}"
                                                onclick="openEditModal(this)"
                                                title="Edit Supplier">
                                            <i class="bi bi-pencil-square" style="font-size: 1.05rem;"></i>
                                        </button>
                                        <!-- Delete Action Button -->
                                        <button type="button" class="btn btn-outline-danger border-0 btn-sm rounded-circle p-2" 
                                                data-id="${sup.id}" 
                                                data-name="${sup.name}"
                                                onclick="openDeleteModal(this)"
                                                title="Delete Supplier">
                                            <i class="bi bi-trash" style="font-size: 1.05rem;"></i>
                                        </button>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="7">
                                <div class="empty-state py-5">
                                    <i class="bi bi-truck d-block mb-3"></i>
                                    <h5 class="fw-bold text-primary">No suppliers registered yet</h5>
                                    <p class="text-secondary small mb-0">Use the "Add New Supplier" button above to add product sources.</p>
                                </div>
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<!-- ==========================================
     MODALS SECTION
     ========================================== -->

<!-- 1. Add Supplier Modal -->
<div class="modal fade" id="addSupplierModal" tabindex="-1" aria-labelledby="addSupplierModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="addSupplierModalLabel" style="font-family: var(--font-heading);">Add New Supplier</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/suppliers" method="POST" onsubmit="return validateAddForm()">
                <input type="hidden" name="action" value="add">
                
                <div class="modal-body py-3">
                    <div id="add-error-alert" class="alert alert-danger d-none d-flex align-items-center mb-3" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div id="add-error-text"></div>
                    </div>
                    
                    <div class="mb-3">
                        <label for="addSupplierName" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Supplier Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="addSupplierName" name="name" placeholder="e.g. Pristine Foods Ltd" required>
                    </div>
                    <div class="mb-3">
                        <label for="addSupplierContact" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Contact Person</label>
                        <input type="text" class="form-control" id="addSupplierContact" name="contactPerson" placeholder="e.g. Rajesh Kumar">
                    </div>
                    <div class="mb-3">
                        <label for="addSupplierPhone" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Phone Number</label>
                        <input type="text" class="form-control" id="addSupplierPhone" name="phone" placeholder="e.g. 9876543210">
                    </div>
                    <div class="mb-3">
                        <label for="addSupplierEmail" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Email Address</label>
                        <input type="email" class="form-control" id="addSupplierEmail" name="email" placeholder="e.g. contact@pristine.com">
                    </div>
                    <div class="mb-2">
                        <label for="addSupplierAddress" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Address</label>
                        <textarea class="form-control" id="addSupplierAddress" name="address" rows="2" placeholder="e.g. 12, Industrial Area, Sector 5, Delhi"></textarea>
                    </div>
                </div>
                <div class="modal-footer border-top-0 pt-0">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal" style="border-radius: 8px;">Cancel</button>
                    <button type="submit" class="btn btn-primary">Create Supplier</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- 2. Edit Supplier Modal -->
<div class="modal fade" id="editSupplierModal" tabindex="-1" aria-labelledby="editSupplierModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="editSupplierModalLabel" style="font-family: var(--font-heading);">Edit Supplier</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/suppliers" method="POST" onsubmit="return validateEditForm()">
                <input type="hidden" name="action" value="update">
                <input type="hidden" id="editSupplierId" name="id">
                
                <div class="modal-body py-3">
                    <div id="edit-error-alert" class="alert alert-danger d-none d-flex align-items-center mb-3" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div id="edit-error-text"></div>
                    </div>
                    
                    <div class="mb-3">
                        <label for="editSupplierName" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Supplier Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="editSupplierName" name="name" required>
                    </div>
                    <div class="mb-3">
                        <label for="editSupplierContact" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Contact Person</label>
                        <input type="text" class="form-control" id="editSupplierContact" name="contactPerson">
                    </div>
                    <div class="mb-3">
                        <label for="editSupplierPhone" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Phone Number</label>
                        <input type="text" class="form-control" id="editSupplierPhone" name="phone">
                    </div>
                    <div class="mb-3">
                        <label for="editSupplierEmail" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Email Address</label>
                        <input type="email" class="form-control" id="editSupplierEmail" name="email">
                    </div>
                    <div class="mb-2">
                        <label for="editSupplierAddress" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Address</label>
                        <textarea class="form-control" id="editSupplierAddress" name="address" rows="2"></textarea>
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

<!-- 3. Delete Supplier Confirmation Modal -->
<div class="modal fade" id="deleteSupplierModal" tabindex="-1" aria-labelledby="deleteSupplierModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="deleteSupplierModalLabel" style="font-family: var(--font-heading);">Delete Supplier</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/suppliers" method="POST">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" id="deleteSupplierId" name="id">
                
                <div class="modal-body py-3">
                    <p class="mb-3">
                        Are you sure you want to delete Supplier <strong class="text-danger" id="deleteSupplierNameDisplay"></strong>?
                    </p>
                    <div class="alert alert-warning d-flex align-items-start mb-0" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2 mt-0.5" style="font-size: 1.1rem;"></i>
                        <div>
                            <strong>Warning:</strong> This action cannot be undone. Any products linked to this supplier will have their supplier set to <em>Unspecified</em>.
                        </div>
                    </div>
                </div>
                <div class="modal-footer border-top-0 pt-0">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal" style="border-radius: 8px;">Cancel</button>
                    <button type="submit" class="btn btn-danger" style="border-radius: 8px;">Delete Permanently</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Client-side Javascript -->
<script>
    document.addEventListener("DOMContentLoaded", function() {
        // ==========================================
        // 1. Search Table Filter Logic
        // ==========================================
        const searchInput = document.getElementById('supplierSearch');
        if (searchInput) {
            searchInput.addEventListener('keyup', function() {
                const query = this.value.toLowerCase().trim();
                const rows = document.querySelectorAll('.supplier-row');

                rows.forEach(row => {
                    const name = row.querySelector('.supplier-name').textContent.toLowerCase();
                    const contact = row.querySelector('.supplier-contact').textContent.toLowerCase();
                    const phone = row.querySelector('.supplier-phone').textContent.toLowerCase();
                    const email = row.querySelector('.supplier-email').textContent.toLowerCase();
                    
                    if (name.includes(query) || contact.includes(query) || phone.includes(query) || email.includes(query)) {
                        row.style.setProperty('display', '', 'important');
                    } else {
                        row.style.setProperty('display', 'none', 'important');
                    }
                });
            });
        }
    });

    // ==========================================
    // 2. Edit Modal Initialization
    // ==========================================
    function openEditModal(button) {
        const id = button.getAttribute('data-id');
        const name = button.getAttribute('data-name');
        const contact = button.getAttribute('data-contact');
        const phone = button.getAttribute('data-phone');
        const email = button.getAttribute('data-email');
        const address = button.getAttribute('data-address');

        // Populate fields
        document.getElementById('editSupplierId').value = id;
        document.getElementById('editSupplierName').value = name;
        document.getElementById('editSupplierContact').value = contact;
        document.getElementById('editSupplierPhone').value = phone;
        document.getElementById('editSupplierEmail').value = email;
        document.getElementById('editSupplierAddress').value = address;

        // Reset errors
        document.getElementById('edit-error-alert').classList.add('d-none');
        document.getElementById('editSupplierName').classList.remove('is-invalid');

        // Show modal
        const editModal = new bootstrap.Modal(document.getElementById('editSupplierModal'));
        editModal.show();
    }

    // ==========================================
    // 3. Delete Modal Initialization
    // ==========================================
    function openDeleteModal(button) {
        const id = button.getAttribute('data-id');
        const name = button.getAttribute('data-name');

        // Populate details
        document.getElementById('deleteSupplierId').value = id;
        document.getElementById('deleteSupplierNameDisplay').textContent = name;

        // Show modal
        const deleteModal = new bootstrap.Modal(document.getElementById('deleteSupplierModal'));
        deleteModal.show();
    }

    // ==========================================
    // 4. Form Validation Handlers
    // ==========================================
    function validateAddForm() {
        const nameInput = document.getElementById('addSupplierName');
        const errorAlert = document.getElementById('add-error-alert');
        const errorText = document.getElementById('add-error-text');

        errorAlert.classList.add('d-none');
        nameInput.classList.remove('is-invalid');

        if (!nameInput.value.trim()) {
            errorText.textContent = "Supplier name is required.";
            errorAlert.classList.remove('d-none');
            nameInput.classList.add('is-invalid');
            nameInput.focus();
            return false;
        }

        return true;
    }

    function validateEditForm() {
        const nameInput = document.getElementById('editSupplierName');
        const errorAlert = document.getElementById('edit-error-alert');
        const errorText = document.getElementById('edit-error-text');

        errorAlert.classList.add('d-none');
        nameInput.classList.remove('is-invalid');

        if (!nameInput.value.trim()) {
            errorText.textContent = "Supplier name is required.";
            errorAlert.classList.remove('d-none');
            nameInput.classList.add('is-invalid');
            nameInput.focus();
            return false;
        }

        return true;
    }
</script>

<%@ include file="common/footer.jsp" %>
