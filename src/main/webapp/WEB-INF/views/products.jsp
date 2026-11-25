<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>

<c:set var="activePage" value="products" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Product Title & Actions Section -->
<div class="row align-items-center mb-4">
    <div class="col-md-6 col-12">
        <h2 class="fw-bold" style="font-family: var(--font-heading); margin-bottom: 4px;">
            Product Management
            <c:if test="${isLowStockFilter}">
                <span class="badge bg-danger ms-2 fs-6">Low Stock Alerts</span>
            </c:if>
        </h2>
        <p class="text-secondary mb-0">Manage inventory items, pricing, categories, and stock quantities.</p>
    </div>
    <div class="col-md-6 col-12 text-md-end text-start mt-3 mt-md-0">
        <c:if test="${isLowStockFilter}">
            <a href="${pageContext.request.contextPath}/products" class="btn btn-outline-secondary me-2">
                <i class="bi bi-card-list"></i> View All Products
            </a>
        </c:if>
        <button type="button" class="btn btn-primary d-inline-flex align-items-center gap-2" data-bs-toggle="modal" data-bs-target="#addProductModal">
            <i class="bi bi-plus-lg"></i> Add New Product
        </button>
    </div>
</div>

<!-- Search and Filters Row -->
<div class="row mb-4">
    <div class="col-md-6 col-12">
        <div class="input-group">
            <span class="input-group-text" style="background-color: var(--bg-secondary); border-color: var(--border-color); color: var(--text-secondary);">
                <i class="bi bi-search"></i>
            </span>
            <input type="text" id="productSearch" class="form-control" placeholder="Search by barcode, product name, brand, category, supplier..." style="border-left: none;">
        </div>
    </div>
</div>

<!-- Products Table Card -->
<div class="card custom-table-card border-0 mb-5">
    <div class="table-responsive">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th style="width: 12%;">Barcode</th>
                    <th style="width: 22%;">Product Name</th>
                    <th style="width: 12%;">Category</th>
                    <th style="width: 10%;">Brand</th>
                    <th style="width: 10%;">Buy Price</th>
                    <th style="width: 10%;">Sell Price</th>
                    <th style="width: 8%;">Stock</th>
                    <th style="width: 10%;">Supplier</th>
                    <th style="width: 6%;" class="text-end">Actions</th>
                </tr>
            </thead>
            <tbody id="productTableBody">
                <c:choose>
                    <c:when test="${not empty products}">
                        <c:forEach var="p" items="${products}">
                            <tr class="product-row">
                                <td><code class="fw-bold product-barcode" style="color: var(--primary);"><c:out value="${p.barcode}" /></code></td>
                                <td class="product-name fw-bold" style="color: var(--text-primary);"><c:out value="${p.name}" /></td>
                                <td>
                                    <span class="badge bg-secondary-subtle text-secondary-emphasis product-category">
                                        <c:out value="${p.categoryName}" default="Uncategorized" />
                                    </span>
                                </td>
                                <td class="product-brand text-secondary"><c:out value="${p.brand}" default="-" /></td>
                                <td class="text-secondary">&#8377;<fmt:formatNumber type="number" maxFractionDigits="2" minFractionDigits="2" value="${p.purchasePrice}" /></td>
                                <td class="fw-semibold text-success">&#8377;<fmt:formatNumber type="number" maxFractionDigits="2" minFractionDigits="2" value="${p.sellingPrice}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${p.quantity < 10}">
                                            <span class="badge bg-danger-subtle text-danger fw-bold border border-danger-subtle">
                                                <i class="bi bi-exclamation-triangle me-1"></i><c:out value="${p.quantity}" />
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-success-subtle text-success fw-bold">
                                                <c:out value="${p.quantity}" />
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="product-supplier text-secondary"><c:out value="${p.supplierName}" default="-" /></td>
                                <td class="text-end">
                                    <div class="d-inline-flex gap-1">
                                        <!-- Barcode Generator Button -->
                                        <button type="button" class="btn btn-outline-secondary border-0 btn-sm rounded-circle p-2" 
                                                onclick="generateBarcodeSticker('${p.barcode}', '<c:out value="${p.name}" />', '${p.sellingPrice}')"
                                                title="Generate Barcode Sticker">
                                            <i class="bi bi-barcode" style="font-size: 1.05rem;"></i>
                                        </button>
                                        <!-- Edit Action Button -->
                                        <button type="button" class="btn btn-outline-primary border-0 btn-sm rounded-circle p-2 edit-btn" 
                                                data-id="${p.id}" 
                                                data-barcode="${p.barcode}" 
                                                data-name="${p.name}"
                                                data-category="${p.categoryId}"
                                                data-brand="${p.brand}"
                                                data-purchase="${p.purchasePrice}"
                                                data-selling="${p.sellingPrice}"
                                                data-quantity="${p.quantity}"
                                                data-expiry="${p.expiryDate}"
                                                data-supplier="${p.supplierId}"
                                                data-description="${p.description}"
                                                onclick="openEditModal(this)"
                                                title="Edit Product">
                                            <i class="bi bi-pencil-square" style="font-size: 1.05rem;"></i>
                                        </button>
                                        <!-- Delete Action Button -->
                                        <button type="button" class="btn btn-outline-danger border-0 btn-sm rounded-circle p-2" 
                                                data-id="${p.id}" 
                                                data-name="${p.name}"
                                                onclick="openDeleteModal(this)"
                                                title="Delete Product">
                                            <i class="bi bi-trash" style="font-size: 1.05rem;"></i>
                                        </button>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="9">
                                <div class="empty-state py-5">
                                    <i class="bi bi-box-seam d-block mb-3"></i>
                                    <h5 class="fw-bold text-primary">No products found</h5>
                                    <p class="text-secondary small mb-0">Use the "Add New Product" button above to populate the product inventory.</p>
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

<!-- 1. Add Product Modal -->
<div class="modal fade" id="addProductModal" tabindex="-1" aria-labelledby="addProductModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="addProductModalLabel" style="font-family: var(--font-heading);">Add New Product</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/products" method="POST" onsubmit="return validateAddForm()">
                <input type="hidden" name="action" value="add">
                
                <div class="modal-body py-3">
                    <div id="add-error-alert" class="alert alert-danger d-none d-flex align-items-center mb-3" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div id="add-error-text"></div>
                    </div>

                    <div class="row g-3">
                        <div class="col-md-6">
                            <label for="addProductBarcode" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Barcode <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="addProductBarcode" name="barcode" placeholder="e.g. 8901001" required>
                        </div>
                        <div class="col-md-6">
                            <label for="addProductName" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Product Name <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="addProductName" name="name" placeholder="e.g. Basmati Rice 5kg" required>
                        </div>

                        <div class="col-md-6">
                            <label for="addProductCategory" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Category</label>
                            <select class="form-select" id="addProductCategory" name="categoryId">
                                <option value="">-- Select Category --</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat.id}"><c:out value="${cat.name}" /></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label for="addProductBrand" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Brand</label>
                            <input type="text" class="form-control" id="addProductBrand" name="brand" placeholder="e.g. Daawat">
                        </div>

                        <div class="col-md-4">
                            <label for="addProductPurchasePrice" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Purchase Price (&#8377;) <span class="text-danger">*</span></label>
                            <input type="number" step="0.01" min="0" class="form-control" id="addProductPurchasePrice" name="purchasePrice" placeholder="0.00" required>
                        </div>
                        <div class="col-md-4">
                            <label for="addProductSellingPrice" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Selling Price (&#8377;) <span class="text-danger">*</span></label>
                            <input type="number" step="0.01" min="0" class="form-control" id="addProductSellingPrice" name="sellingPrice" placeholder="0.00" required>
                        </div>
                        <div class="col-md-4">
                            <label for="addProductQuantity" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Quantity <span class="text-danger">*</span></label>
                            <input type="number" min="0" class="form-control" id="addProductQuantity" name="quantity" placeholder="0" required>
                        </div>

                        <div class="col-md-6">
                            <label for="addProductSupplier" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Supplier</label>
                            <select class="form-select" id="addProductSupplier" name="supplierId">
                                <option value="">-- Select Supplier --</option>
                                <c:forEach var="sup" items="${suppliers}">
                                    <option value="${sup.id}"><c:out value="${sup.name}" /></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label for="addProductExpiry" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Expiry Date</label>
                            <input type="date" class="form-control" id="addProductExpiry" name="expiryDate">
                        </div>

                        <div class="col-12">
                            <label for="addProductDesc" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Description</label>
                            <textarea class="form-control" id="addProductDesc" name="description" rows="2" placeholder="Item description, weight, specifications..."></textarea>
                        </div>
                    </div>
                </div>
                <div class="modal-footer border-top-0 pt-0">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal" style="border-radius: 8px;">Cancel</button>
                    <button type="submit" class="btn btn-primary">Create Product</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- 2. Edit Product Modal -->
<div class="modal fade" id="editProductModal" tabindex="-1" aria-labelledby="editProductModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="editProductModalLabel" style="font-family: var(--font-heading);">Edit Product</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/products" method="POST" onsubmit="return validateEditForm()">
                <input type="hidden" name="action" value="update">
                <input type="hidden" id="editProductId" name="id">
                
                <div class="modal-body py-3">
                    <div id="edit-error-alert" class="alert alert-danger d-none d-flex align-items-center mb-3" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div id="edit-error-text"></div>
                    </div>

                    <div class="row g-3">
                        <div class="col-md-6">
                            <label for="editProductBarcode" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Barcode <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="editProductBarcode" name="barcode" required>
                        </div>
                        <div class="col-md-6">
                            <label for="editProductName" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Product Name <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="editProductName" name="name" required>
                        </div>

                        <div class="col-md-6">
                            <label for="editProductCategory" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Category</label>
                            <select class="form-select" id="editProductCategory" name="categoryId">
                                <option value="">-- Select Category --</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat.id}"><c:out value="${cat.name}" /></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label for="editProductBrand" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Brand</label>
                            <input type="text" class="form-control" id="editProductBrand" name="brand">
                        </div>

                        <div class="col-md-4">
                            <label for="editProductPurchasePrice" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Purchase Price (&#8377;) <span class="text-danger">*</span></label>
                            <input type="number" step="0.01" min="0" class="form-control" id="editProductPurchasePrice" name="purchasePrice" required>
                        </div>
                        <div class="col-md-4">
                            <label for="editProductSellingPrice" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Selling Price (&#8377;) <span class="text-danger">*</span></label>
                            <input type="number" step="0.01" min="0" class="form-control" id="editProductSellingPrice" name="sellingPrice" required>
                        </div>
                        <div class="col-md-4">
                            <label for="editProductQuantity" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Quantity <span class="text-danger">*</span></label>
                            <input type="number" min="0" class="form-control" id="editProductQuantity" name="quantity" required>
                        </div>

                        <div class="col-md-6">
                            <label for="editProductSupplier" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Supplier</label>
                            <select class="form-select" id="editProductSupplier" name="supplierId">
                                <option value="">-- Select Supplier --</option>
                                <c:forEach var="sup" items="${suppliers}">
                                    <option value="${sup.id}"><c:out value="${sup.name}" /></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label for="editProductExpiry" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Expiry Date</label>
                            <input type="date" class="form-control" id="editProductExpiry" name="expiryDate">
                        </div>

                        <div class="col-12">
                            <label for="editProductDesc" class="form-label text-secondary" style="font-size: 0.85rem; font-weight: 500;">Description</label>
                            <textarea class="form-control" id="editProductDesc" name="description" rows="2"></textarea>
                        </div>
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

<!-- 3. Delete Product Confirmation Modal -->
<div class="modal fade" id="deleteProductModal" tabindex="-1" aria-labelledby="deleteProductModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" id="deleteProductModalLabel" style="font-family: var(--font-heading);">Delete Product</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/products" method="POST">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" id="deleteProductId" name="id">
                
                <div class="modal-body py-3">
                    <p class="mb-3">
                        Are you sure you want to delete Product <strong class="text-danger" id="deleteProductNameDisplay"></strong>?
                    </p>
                    <div class="alert alert-warning d-flex align-items-start mb-0" role="alert" style="border-radius: 8px; font-size: 0.85rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2 mt-0.5" style="font-size: 1.1rem;"></i>
                        <div>
                            <strong>Warning:</strong> This action cannot be undone. Associated inventory logs will also be removed.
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
        const searchInput = document.getElementById('productSearch');
        if (searchInput) {
            searchInput.addEventListener('keyup', function() {
                const query = this.value.toLowerCase().trim();
                const rows = document.querySelectorAll('.product-row');

                rows.forEach(row => {
                    const barcode = row.querySelector('.product-barcode').textContent.toLowerCase();
                    const name = row.querySelector('.product-name').textContent.toLowerCase();
                    const category = row.querySelector('.product-category').textContent.toLowerCase();
                    const brand = row.querySelector('.product-brand').textContent.toLowerCase();
                    const supplier = row.querySelector('.product-supplier').textContent.toLowerCase();
                    
                    if (barcode.includes(query) || name.includes(query) || category.includes(query) || brand.includes(query) || supplier.includes(query)) {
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
        const barcode = button.getAttribute('data-barcode');
        const name = button.getAttribute('data-name');
        const category = button.getAttribute('data-category');
        const brand = button.getAttribute('data-brand');
        const purchase = button.getAttribute('data-purchase');
        const selling = button.getAttribute('data-selling');
        const quantity = button.getAttribute('data-quantity');
        const expiry = button.getAttribute('data-expiry');
        const supplier = button.getAttribute('data-supplier');
        const description = button.getAttribute('data-description');

        // Populate fields
        document.getElementById('editProductId').value = id;
        document.getElementById('editProductBarcode').value = barcode;
        document.getElementById('editProductName').value = name;
        document.getElementById('editProductCategory').value = category || "";
        document.getElementById('editProductBrand').value = brand;
        document.getElementById('editProductPurchasePrice').value = purchase;
        document.getElementById('editProductSellingPrice').value = selling;
        document.getElementById('editProductQuantity').value = quantity;
        document.getElementById('editProductExpiry').value = expiry || "";
        document.getElementById('editProductSupplier').value = supplier || "";
        document.getElementById('editProductDesc').value = description;

        // Reset errors
        document.getElementById('edit-error-alert').classList.add('d-none');
        document.getElementById('editProductBarcode').classList.remove('is-invalid');
        document.getElementById('editProductName').classList.remove('is-invalid');

        // Show modal
        const editModal = new bootstrap.Modal(document.getElementById('editProductModal'));
        editModal.show();
    }

    // ==========================================
    // 3. Delete Modal Initialization
    // ==========================================
    function openDeleteModal(button) {
        const id = button.getAttribute('data-id');
        const name = button.getAttribute('data-name');

        // Populate details
        document.getElementById('deleteProductId').value = id;
        document.getElementById('deleteProductNameDisplay').textContent = name;

        // Show modal
        const deleteModal = new bootstrap.Modal(document.getElementById('deleteProductModal'));
        deleteModal.show();
    }

    // ==========================================
    // 4. Form Validation Handlers
    // ==========================================
    function validateAddForm() {
        const barcodeInput = document.getElementById('addProductBarcode');
        const nameInput = document.getElementById('addProductName');
        const errorAlert = document.getElementById('add-error-alert');
        const errorText = document.getElementById('add-error-text');

        errorAlert.classList.add('d-none');
        barcodeInput.classList.remove('is-invalid');
        nameInput.classList.remove('is-invalid');

        if (!barcodeInput.value.trim()) {
            errorText.textContent = "Product barcode is required.";
            errorAlert.classList.remove('d-none');
            barcodeInput.classList.add('is-invalid');
            barcodeInput.focus();
            return false;
        }

        if (!nameInput.value.trim()) {
            errorText.textContent = "Product name is required.";
            errorAlert.classList.remove('d-none');
            nameInput.classList.add('is-invalid');
            nameInput.focus();
            return false;
        }

        return true;
    }

    function validateEditForm() {
        const barcodeInput = document.getElementById('editProductBarcode');
        const nameInput = document.getElementById('editProductName');
        const errorAlert = document.getElementById('edit-error-alert');
        const errorText = document.getElementById('edit-error-text');

        errorAlert.classList.add('d-none');
        barcodeInput.classList.remove('is-invalid');
        nameInput.classList.remove('is-invalid');

        if (!barcodeInput.value.trim()) {
            errorText.textContent = "Product barcode is required.";
            errorAlert.classList.remove('d-none');
            barcodeInput.classList.add('is-invalid');
            barcodeInput.focus();
            return false;
        }

        if (!nameInput.value.trim()) {
            errorText.textContent = "Product name is required.";
            errorAlert.classList.remove('d-none');
            nameInput.classList.add('is-invalid');
            nameInput.focus();
            return false;
        }

        return true;
    }
</script>

<!-- ======================================================= -->
<!-- MODAL: BARCODE GENERATOR & PRINT STICKER -->
<!-- ======================================================= -->
<div class="modal fade" id="barcodeModal" tabindex="-1" aria-labelledby="barcodeModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-sm">
        <div class="modal-content border-0 shadow text-center" style="background: var(--bg-secondary); border-radius: 14px;">
            <div class="modal-header border-bottom border-secondary-subtle">
                <h5 class="modal-title fw-bold text-primary" id="barcodeModalLabel">
                    <i class="bi bi-barcode me-2"></i>Product Barcode
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body p-4" id="barcodePrintArea">
                <div class="fw-bold text-dark mb-1" id="barcodeProdName" style="font-size: 0.95rem;"></div>
                <div class="fw-semibold text-success mb-2" id="barcodeProdPrice" style="font-size: 0.9rem;"></div>
                <svg id="barcodeCanvas" class="w-100"></svg>
            </div>
            <div class="modal-footer border-top border-secondary-subtle justify-content-center">
                <button type="button" class="btn btn-primary d-inline-flex align-items-center gap-2" onclick="printBarcodeSticker()">
                    <i class="bi bi-printer"></i> Print Sticker
                </button>
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Close</button>
            </div>
        </div>
    </div>
</div>

<!-- JsBarcode Script CDN -->
<script src="https://cdn.jsdelivr.net/npm/jsbarcode@3.11.5/dist/JsBarcode.all.min.js"></script>

<script>
    function generateBarcodeSticker(barcode, name, price) {
        document.getElementById('barcodeProdName').textContent = name;
        document.getElementById('barcodeProdPrice').textContent = 'Price: ₹' + parseFloat(price).toFixed(2);
        
        JsBarcode("#barcodeCanvas", barcode, {
            format: "CODE128",
            lineColor: "#0f172a",
            width: 2,
            height: 50,
            displayValue: true,
            fontSize: 14,
            font: "monospace"
        });

        const modal = new bootstrap.Modal(document.getElementById('barcodeModal'));
        modal.show();
    }

    function printBarcodeSticker() {
        const printContent = document.getElementById('barcodePrintArea').innerHTML;
        const printWindow = window.open('', '', 'width=400,height=400');
        printWindow.document.write('<html><head><title>Print Barcode</title>');
        printWindow.document.write('<style>body{font-family:sans-serif;text-align:center;padding:20px;} svg{max-width:100%;height:auto;}</style>');
        printWindow.document.write('</head><body>');
        printWindow.document.write(printContent);
        printWindow.document.write('</body></html>');
        printWindow.document.close();
        printWindow.focus();
        setTimeout(() => { printWindow.print(); printWindow.close(); }, 300);
    }
</script>

<%@ include file="common/footer.jsp" %>
