<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<c:set var="activePage" value="categories" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Category Title & Actions Section -->
<div class="row align-items-center mb-4">
    <div class="col-md-6 col-12">
        <h2 class="fw-bold" style="font-family: var(--font-heading); margin-bottom: 4px;">Category Management</h2>
        <p class="text-secondary mb-0">Organize and structure the product catalog taxonomies.</p>
    </div>
    <div class="col-md-6 col-12 text-md-end text-start mt-3 mt-md-0">
        <button type="button" class="btn btn-primary d-inline-flex align-items-center gap-2" data-bs-toggle="modal" data-bs-target="#addCategoryModal">
            <i class="bi bi-plus-lg"></i> Add New Category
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
            <input type="text" id="categorySearch" class="form-control" placeholder="Search categories by name or description..." style="border-left: none;">
        </div>
    </div>
</div>

<!-- Categories Table Card -->
<div class="card custom-table-card border-0 mb-5">
    <div class="table-responsive">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th style="width: 10%;">ID</th>
                    <th style="width: 30%;">Name</th>
                    <th style="width: 45%;">Description</th>
                    <th style="width: 15%;" class="text-end">Actions</th>
                </tr>
            </thead>
            <tbody id="categoryTableBody">
                <c:choose>
                    <c:when test="${not empty categories}">
                        <c:forEach var="cat" items="${categories}">
                            <tr class="category-row">
                                <td class="fw-medium text-secondary">#<c:out value="${cat.id}" /></td>
                                <td class="category-name fw-bold" style="color: var(--primary);"><c:out value="${cat.name}" /></td>
                                <td class="category-desc text-secondary"><c:out value="${cat.description}" default="No description provided." /></td>
                                <td class="text-end">
                                    <div class="d-inline-flex gap-1">
                                        <!-- Edit Action Button -->
                                        <button type="button" class="btn btn-outline-primary border-0 btn-sm rounded-circle p-2 edit-btn" 
                                                data-id="${cat.id}" 
                                                data-name="${cat.name}" 
                                                data-description="${cat.description}"
                                                onclick="openEditModal(this)"
                                                title="Edit Category">
                                            <i class="bi bi-pencil-square" style="font-size: 1.05rem;"></i>
                                        </button>
                                        <!-- Delete Action Button -->
                                        <button type="button" class="btn btn-outline-danger border-0 btn-sm rounded-circle p-2" 
                                                data-id="${cat.id}" 
                                                data-name="${cat.name}"
                                                onclick="openDeleteModal(this)"
                                                title="Delete Category">
                                            <i class="bi bi-trash" style="font-size: 1.05rem;"></i>
                                        </button>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="4">
                                <div class="empty-state py-5">
                                    <i class="bi bi-tags d-block mb-3"></i>
                                    <h5 class="fw-bold text-primary">No categories registered yet</h5>
                                    <p class="text-secondary small mb-0">Use the "Add New Category" button above to start grouping your products.</p>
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

<!-- 1. Add Category Modal -->
<div class="modal fade" id="addCategoryModal" tabindex="-1" aria-labelledby="addCategoryModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="addCategoryModalLabel" style="font-family: var(--font-heading);">Add New Category</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/categories" method="POST" onsubmit="return validateAddForm()">
                <input type="hidden" name="action" value="add">
                
                <div class="modal-body py-3">
                    <div id="add-error-alert" class="alert alert-danger d-none d-flex align-items-center mb-3" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div id="add-error-text"></div>
                    </div>
                    
                    <div class="mb-3">
                        <label for="addCategoryName" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Category Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="addCategoryName" name="name" placeholder="e.g. Beverages" required>
                    </div>
                    <div class="mb-2">
                        <label for="addCategoryDesc" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Description</label>
                        <textarea class="form-control" id="addCategoryDesc" name="description" rows="3" placeholder="Brief details about items in this category..."></textarea>
                    </div>
                </div>
                <div class="modal-footer border-top-0 pt-0">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal" style="border-radius: 8px;">Cancel</button>
                    <button type="submit" class="btn btn-primary">Create Category</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- 2. Edit Category Modal -->
<div class="modal fade" id="editCategoryModal" tabindex="-1" aria-labelledby="editCategoryModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="editCategoryModalLabel" style="font-family: var(--font-heading);">Edit Category</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/categories" method="POST" onsubmit="return validateEditForm()">
                <input type="hidden" name="action" value="update">
                <input type="hidden" id="editCategoryId" name="id">
                
                <div class="modal-body py-3">
                    <div id="edit-error-alert" class="alert alert-danger d-none d-flex align-items-center mb-3" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div id="edit-error-text"></div>
                    </div>
                    
                    <div class="mb-3">
                        <label for="editCategoryName" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Category Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="editCategoryName" name="name" required>
                    </div>
                    <div class="mb-2">
                        <label for="editCategoryDesc" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Description</label>
                        <textarea class="form-control" id="editCategoryDesc" name="description" rows="3"></textarea>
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

<!-- 3. Delete Category Confirmation Modal -->
<div class="modal fade" id="deleteCategoryModal" tabindex="-1" aria-labelledby="deleteCategoryModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="deleteCategoryModalLabel" style="font-family: var(--font-heading);">Delete Category</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/categories" method="POST">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" id="deleteCategoryId" name="id">
                
                <div class="modal-body py-3">
                    <p class="mb-3">
                        Are you sure you want to delete Category <strong class="text-danger" id="deleteCategoryNameDisplay"></strong>?
                    </p>
                    <div class="alert alert-warning d-flex align-items-start mb-0" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2 mt-0.5" style="font-size: 1.1rem;"></i>
                        <div>
                            <strong>Warning:</strong> This action cannot be undone. Any products currently assigned to this category will have their category set to <em>Uncategorized</em>.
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
        const searchInput = document.getElementById('categorySearch');
        if (searchInput) {
            searchInput.addEventListener('keyup', function() {
                const query = this.value.toLowerCase().trim();
                const rows = document.querySelectorAll('.category-row');
                let visibleCount = 0;

                rows.forEach(row => {
                    const name = row.querySelector('.category-name').textContent.toLowerCase();
                    const desc = row.querySelector('.category-desc').textContent.toLowerCase();
                    
                    if (name.includes(query) || desc.includes(query)) {
                        row.style.setProperty('display', '', 'important');
                        visibleCount++;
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
        const description = button.getAttribute('data-description');

        // Populate fields
        document.getElementById('editCategoryId').value = id;
        document.getElementById('editCategoryName').value = name;
        document.getElementById('editCategoryDesc').value = description;

        // Reset errors
        document.getElementById('edit-error-alert').classList.add('d-none');
        document.getElementById('editCategoryName').classList.remove('is-invalid');

        // Show modal
        const editModal = new bootstrap.Modal(document.getElementById('editCategoryModal'));
        editModal.show();
    }

    // ==========================================
    // 3. Delete Modal Initialization
    // ==========================================
    function openDeleteModal(button) {
        const id = button.getAttribute('data-id');
        const name = button.getAttribute('data-name');

        // Populate details
        document.getElementById('deleteCategoryId').value = id;
        document.getElementById('deleteCategoryNameDisplay').textContent = name;

        // Show modal
        const deleteModal = new bootstrap.Modal(document.getElementById('deleteCategoryModal'));
        deleteModal.show();
    }

    // ==========================================
    // 4. Form Validation Handlers
    // ==========================================
    function validateAddForm() {
        const nameInput = document.getElementById('addCategoryName');
        const errorAlert = document.getElementById('add-error-alert');
        const errorText = document.getElementById('add-error-text');

        errorAlert.classList.add('d-none');
        nameInput.classList.remove('is-invalid');

        if (!nameInput.value.trim()) {
            errorText.textContent = "Category name is required.";
            errorAlert.classList.remove('d-none');
            nameInput.classList.add('is-invalid');
            nameInput.focus();
            return false;
        }

        return true;
    }

    function validateEditForm() {
        const nameInput = document.getElementById('editCategoryName');
        const errorAlert = document.getElementById('edit-error-alert');
        const errorText = document.getElementById('edit-error-text');

        errorAlert.classList.add('d-none');
        nameInput.classList.remove('is-invalid');

        if (!nameInput.value.trim()) {
            errorText.textContent = "Category name is required.";
            errorAlert.classList.remove('d-none');
            nameInput.classList.add('is-invalid');
            nameInput.focus();
            return false;
        }

        return true;
    }
</script>

<%@ include file="common/footer.jsp" %>
