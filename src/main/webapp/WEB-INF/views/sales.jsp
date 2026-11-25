<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>

<c:set var="activePage" value="sales" scope="request" />
<%@ include file="common/header.jsp" %>

<style>
    .pos-product-card {
        background: var(--bg-secondary);
        border: 1px solid var(--border-color);
        border-radius: 12px;
        padding: 12px;
        cursor: pointer;
        transition: all 0.2s ease-in-out;
    }
    .pos-product-card:hover {
        border-color: var(--primary);
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(79, 70, 229, 0.15);
    }
    .pos-cart-container {
        background: var(--bg-secondary);
        border: 1px solid var(--border-color);
        border-radius: 16px;
        padding: 20px;
    }
    @media print {
        body * {
            visibility: hidden;
        }
        #printableInvoiceArea, #printableInvoiceArea * {
            visibility: visible;
        }
        #printableInvoiceArea {
            position: absolute;
            left: 0;
            top: 0;
            width: 100%;
        }
        .no-print {
            display: none !important;
        }
    }
</style>

<!-- POS Billing Header Section -->
<div class="row align-items-center mb-4 no-print">
    <div class="col-md-6 col-12">
        <h2 class="fw-bold" style="font-family: var(--font-heading); margin-bottom: 4px;">POS Billing Terminal</h2>
        <p class="text-secondary mb-0">Scan barcodes, manage cart, checkout sales, and print invoices.</p>
    </div>
    <div class="col-md-6 col-12 text-md-end text-start mt-3 mt-md-0">
        <ul class="nav nav-pills d-inline-flex p-1 bg-secondary-subtle rounded-3" id="posTab" role="tablist">
            <li class="nav-item" role="presentation">
                <button class="nav-link active rounded-2 fw-semibold" id="terminal-tab" data-bs-toggle="tab" data-bs-target="#terminal-pane" type="button" role="tab">
                    <i class="bi bi-cart-check me-1"></i> POS Terminal
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link rounded-2 fw-semibold" id="history-tab" data-bs-toggle="tab" data-bs-target="#history-pane" type="button" role="tab">
                    <i class="bi bi-clock-history me-1"></i> Sales History
                </button>
            </li>
        </ul>
    </div>
</div>

<div class="tab-content" id="posTabContent">
    <!-- TAB 1: POS TERMINAL -->
    <div class="tab-pane fade show active" id="terminal-pane" role="tabpanel" tabindex="0">
        <form id="checkoutForm" action="${pageContext.request.contextPath}/sales" method="POST">
            <input type="hidden" name="action" value="checkout">
            <input type="hidden" id="formTotalAmount" name="totalAmount" value="0.00">

            <div class="row g-4">
                <!-- Left Column: Product Search & Quick Grid -->
                <div class="col-lg-7 col-12">
                    <div class="card border-0 p-3 mb-3" style="background: var(--bg-secondary); border-radius: 16px;">
                        <div class="input-group input-group-lg">
                            <span class="input-group-text border-end-0 bg-transparent text-secondary">
                                <i class="bi bi-upc-scan fs-4"></i>
                            </span>
                            <input type="text" id="posSearch" class="form-control border-start-0" placeholder="Scan barcode or type product name/brand..." autofocus>
                        </div>
                    </div>

                    <!-- Products Grid -->
                    <div class="row g-3" id="posProductsGrid" style="max-height: 550px; overflow-y: auto;">
                        <c:forEach var="p" items="${products}">
                            <div class="col-sm-6 col-md-4 pos-product-item" 
                                 data-id="${p.id}" 
                                 data-name="${p.name}" 
                                 data-barcode="${p.barcode}"
                                 data-price="${p.sellingPrice}" 
                                 data-stock="${p.quantity}">
                                <div class="pos-product-card d-flex flex-column justify-content-between h-100" onclick="addToCartFromElement(this.parentElement)">
                                    <div>
                                        <div class="d-flex justify-content-between align-items-start mb-1">
                                            <code class="small text-secondary"><c:out value="${p.barcode}" /></code>
                                            <span class="badge ${p.quantity < 10 ? 'bg-danger-subtle text-danger' : 'bg-success-subtle text-success'}">
                                                Stock: <c:out value="${p.quantity}" />
                                            </span>
                                        </div>
                                        <h6 class="fw-bold mb-1 text-truncate" style="color: var(--text-primary);" title="${p.name}"><c:out value="${p.name}" /></h6>
                                        <span class="text-secondary small d-block mb-2"><c:out value="${p.categoryName}" default="General" /></span>
                                    </div>
                                    <div class="d-flex justify-content-between align-items-center mt-2 pt-2 border-top border-secondary-subtle">
                                        <span class="fw-bold fs-5 text-indigo" style="color: var(--primary);">
                                            &#8377;<fmt:formatNumber type="number" maxFractionDigits="2" minFractionDigits="2" value="${p.sellingPrice}" />
                                        </span>
                                        <button type="button" class="btn btn-sm btn-primary rounded-circle px-2 py-1">
                                            <i class="bi bi-plus-lg"></i>
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </div>

                <!-- Right Column: Cart & Summary -->
                <div class="col-lg-5 col-12">
                    <div class="pos-cart-container">
                        <!-- Customer Selection Header -->
                        <div class="mb-3">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <label for="selectCustomer" class="form-label fw-bold mb-0 text-secondary" style="font-size: 0.85rem;">Customer Details</label>
                                <button type="button" class="btn btn-link btn-sm p-0 text-decoration-none" data-bs-toggle="modal" data-bs-target="#quickCustomerModal">
                                    <i class="bi bi-person-plus-fill me-1"></i> New Customer
                                </button>
                            </div>
                            <select class="form-select" id="selectCustomer" name="customerId">
                                <option value="0">-- Walk-in Customer --</option>
                                <c:forEach var="cust" items="${customers}">
                                    <option value="${cust.id}"><c:out value="${cust.name}" /> (<c:out value="${cust.mobile}" />)</option>
                                </c:forEach>
                            </select>
                        </div>

                        <!-- Cart Items Table -->
                        <div class="table-responsive mb-3" style="max-height: 260px; min-height: 200px; overflow-y: auto;">
                            <table class="table align-middle table-sm">
                                <thead>
                                    <tr class="text-secondary" style="font-size: 0.8rem;">
                                        <th style="width: 45%;">Item</th>
                                        <th style="width: 25%;">Qty</th>
                                        <th style="width: 20%;" class="text-end">Price</th>
                                        <th style="width: 10%;"></th>
                                    </tr>
                                </thead>
                                <tbody id="cartTableBody">
                                    <tr id="emptyCartRow">
                                        <td colspan="4" class="text-center py-4 text-secondary">
                                            <i class="bi bi-cart3 fs-2 d-block mb-1"></i>
                                            Cart is empty. Select products to begin.
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>

                        <!-- Billing Breakdown -->
                        <div class="border-top pt-3 mb-3">
                            <div class="d-flex justify-content-between mb-2">
                                <span class="text-secondary">Subtotal</span>
                                <span class="fw-semibold" id="displaySubtotal">&#8377;0.00</span>
                            </div>
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <span class="text-secondary">Discount (&#8377;)</span>
                                <input type="number" step="0.01" min="0" class="form-control form-control-sm text-end" id="inputDiscount" name="discount" value="0.00" style="width: 100px;" oninput="calculateTotals()">
                            </div>
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <span class="text-secondary">GST (%)</span>
                                <input type="number" step="0.01" min="0" class="form-control form-control-sm text-end" id="inputGst" name="gst" value="0.00" style="width: 100px;" oninput="calculateTotals()">
                            </div>
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <span class="text-secondary">Payment Method</span>
                                <select class="form-select form-select-sm" name="paymentMode" style="width: 130px;">
                                    <option value="Cash">Cash</option>
                                    <option value="Card">Card</option>
                                    <option value="UPI">UPI / QR</option>
                                </select>
                            </div>
                            <div class="d-flex justify-content-between align-items-center pt-2 border-top">
                                <h5 class="fw-bold mb-0">Total Payable</h5>
                                <h3 class="fw-bold mb-0 text-primary" id="displayTotal">&#8377;0.00</h3>
                            </div>
                        </div>

                        <!-- Checkout Action Button -->
                        <button type="submit" class="btn btn-primary w-100 py-3 fw-bold fs-5 d-flex align-items-center justify-content-center gap-2" id="checkoutBtn" disabled>
                            <i class="bi bi-credit-card-2-front"></i> Complete Checkout
                        </button>
                    </div>
                </div>
            </div>
        </form>
    </div>

    <!-- TAB 2: SALES HISTORY -->
    <div class="tab-pane fade" id="history-pane" role="tabpanel" tabindex="0">
        <div class="card custom-table-card border-0 mb-5">
            <div class="table-responsive">
                <table class="table align-middle">
                    <thead>
                        <tr>
                            <th>Invoice #</th>
                            <th>Date & Time</th>
                            <th>Customer</th>
                            <th>Payment Mode</th>
                            <th>Total Amount</th>
                            <th class="text-end">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty salesHistory}">
                                <c:forEach var="s" items="${salesHistory}">
                                    <tr>
                                        <td><code class="fw-bold" style="color: var(--primary);"><c:out value="${s.invoiceNumber}" /></code></td>
                                        <td class="text-secondary"><fmt:formatDate value="${s.saleDate}" pattern="dd MMM yyyy, hh:mm a" /></td>
                                        <td class="fw-medium"><c:out value="${s.customerName}" default="Walk-in Customer" /></td>
                                        <td><span class="badge bg-secondary-subtle text-secondary-emphasis"><c:out value="${s.paymentMode}" /></span></td>
                                        <td class="fw-bold text-success">&#8377;<fmt:formatNumber type="number" maxFractionDigits="2" minFractionDigits="2" value="${s.totalAmount}" /></td>
                                        <td class="text-end">
                                            <a href="${pageContext.request.contextPath}/sales?invoiceId=${s.id}" class="btn btn-outline-primary btn-sm rounded-circle p-2" title="View / Print Invoice">
                                                <i class="bi bi-printer" style="font-size: 1.05rem;"></i>
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="6" class="text-center py-5 text-secondary">
                                        <i class="bi bi-receipt fs-1 d-block mb-2"></i>
                                        No sales records found.
                                    </td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<!-- ==========================================
     MODALS SECTION
     ========================================== -->

<!-- Quick Register Customer Modal -->
<div class="modal fade" id="quickCustomerModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 16px;">
            <div class="modal-header border-bottom-0 pb-0">
                <h5 class="modal-title fw-bold" style="font-family: var(--font-heading);">Quick Add Customer</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" style="filter: var(--text-primary);"></button>
            </div>
            <form action="${pageContext.request.contextPath}/sales" method="POST">
                <input type="hidden" name="action" value="addCustomer">
                <div class="modal-body py-3">
                    <div class="mb-3">
                        <label class="form-label text-secondary" style="font-size: 0.85rem;">Customer Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" name="name" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label text-secondary" style="font-size: 0.85rem;">Mobile Number</label>
                        <input type="text" class="form-control" name="mobile">
                    </div>
                    <div class="mb-2">
                        <label class="form-label text-secondary" style="font-size: 0.85rem;">Email Address</label>
                        <input type="email" class="form-control" name="email">
                    </div>
                </div>
                <div class="modal-footer border-top-0 pt-0">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary">Save Customer</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Printable Invoice Receipt Modal -->
<c:if test="${not empty completedSale}">
    <div class="modal fade" id="invoiceModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered modal-md">
            <div class="modal-content" style="background: #ffffff; color: #1f2937; border-radius: 16px;">
                <div class="modal-header border-bottom-0 pb-0 no-print">
                    <h5 class="modal-title fw-bold">Receipt / Invoice</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body p-4" id="printableInvoiceArea">
                    <div class="text-center mb-3">
                        <h3 class="fw-bold mb-0">RAJAT BAJAR</h3>
                        <p class="text-muted small mb-0">Store POS System & Inventory</p>
                        <p class="text-muted small">Invoice #: <strong><c:out value="${completedSale.invoiceNumber}" /></strong></p>
                    </div>
                    <hr>
                    <div class="row small mb-3">
                        <div class="col-6">
                            <strong>Date:</strong> <fmt:formatDate value="${completedSale.saleDate}" pattern="dd/MM/yyyy hh:mm a" /><br>
                            <strong>Customer:</strong> <c:out value="${completedSale.customerName}" default="Walk-in" /><br>
                            <strong>Mobile:</strong> <c:out value="${completedSale.customerMobile}" default="-" />
                        </div>
                        <div class="col-6 text-end">
                            <strong>Payment:</strong> <c:out value="${completedSale.paymentMode}" /><br>
                            <strong>Cashier:</strong> <c:out value="${completedSale.cashierName}" default="System Admin" />
                        </div>
                    </div>
                    
                    <table class="table table-sm small mb-3">
                        <thead>
                            <tr class="table-light">
                                <th>Item</th>
                                <th class="text-center">Qty</th>
                                <th class="text-end">Price</th>
                                <th class="text-end">Total</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${completedSale.items}">
                                <tr>
                                    <td><c:out value="${item.productName}" /></td>
                                    <td class="text-center"><c:out value="${item.quantity}" /></td>
                                    <td class="text-end">&#8377;<fmt:formatNumber type="number" maxFractionDigits="2" minFractionDigits="2" value="${item.sellingPrice}" /></td>
                                    <td class="text-end">&#8377;<fmt:formatNumber type="number" maxFractionDigits="2" minFractionDigits="2" value="${item.subtotal}" /></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>

                    <div class="border-top pt-2 small">
                        <div class="d-flex justify-content-between">
                            <span>Discount</span>
                            <span>- &#8377;<fmt:formatNumber type="number" maxFractionDigits="2" minFractionDigits="2" value="${completedSale.discount}" /></span>
                        </div>
                        <div class="d-flex justify-content-between">
                            <span>GST</span>
                            <span>+ <c:out value="${completedSale.gst}" />%</span>
                        </div>
                        <div class="d-flex justify-content-between fw-bold fs-5 mt-2 pt-2 border-top">
                            <span>Net Total</span>
                            <span>&#8377;<fmt:formatNumber type="number" maxFractionDigits="2" minFractionDigits="2" value="${completedSale.totalAmount}" /></span>
                        </div>
                    </div>

                    <div class="text-center mt-4 pt-3 border-top small text-muted">
                        <p class="mb-0">Thank you for shopping at Rajat Bajar!</p>
                        <p class="mb-0">Please visit again.</p>
                    </div>
                </div>
                <div class="modal-footer border-top-0 pt-0 no-print">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Close</button>
                    <button type="button" class="btn btn-primary" onclick="window.print()"><i class="bi bi-printer me-1"></i> Print Invoice</button>
                </div>
            </div>
        </div>
    </div>
</c:if>

<!-- POS Interactive Logic -->
<script>
    let cart = [];

    document.addEventListener("DOMContentLoaded", function() {
        // Search Product Filter Logic
        const searchInput = document.getElementById('posSearch');
        if (searchInput) {
            searchInput.addEventListener('keyup', function() {
                const query = this.value.toLowerCase().trim();
                const items = document.querySelectorAll('.pos-product-item');

                items.forEach(item => {
                    const name = item.getAttribute('data-name').toLowerCase();
                    const barcode = item.getAttribute('data-barcode').toLowerCase();
                    if (name.includes(query) || barcode.includes(query)) {
                        item.style.setProperty('display', '', 'important');
                    } else {
                        item.style.setProperty('display', 'none', 'important');
                    }
                });
            });

            // Enter key auto-adds single barcode match
            searchInput.addEventListener('keydown', function(e) {
                if (e.key === 'Enter') {
                    e.preventDefault();
                    const query = this.value.toLowerCase().trim();
                    const items = Array.from(document.querySelectorAll('.pos-product-item')).filter(i => i.style.display !== 'none');
                    if (items.length === 1) {
                        addToCartFromElement(items[0]);
                        this.value = '';
                    }
                }
            });
        }

        // Show Invoice Modal automatically if completed sale is returned
        <c:if test="${not empty completedSale}">
            const invModal = new bootstrap.Modal(document.getElementById('invoiceModal'));
            invModal.show();
        </c:if>
    });

    function addToCartFromElement(el) {
        const id = parseInt(el.getAttribute('data-id'));
        const name = el.getAttribute('data-name');
        const price = parseFloat(el.getAttribute('data-price'));
        const maxStock = parseInt(el.getAttribute('data-stock'));

        if (maxStock <= 0) {
            alert("This product is currently out of stock!");
            return;
        }

        const existing = cart.find(item => item.id === id);
        if (existing) {
            if (existing.quantity >= maxStock) {
                alert("Cannot add more than available stock (" + maxStock + ")");
                return;
            }
            existing.quantity += 1;
        } else {
            cart.push({ id: id, name: name, price: price, quantity: 1, maxStock: maxStock });
        }

        renderCart();
    }

    function updateCartQuantity(id, delta) {
        const item = cart.find(i => i.id === id);
        if (!item) return;

        item.quantity += delta;
        if (item.quantity > item.maxStock) {
            item.quantity = item.maxStock;
            alert("Maximum stock reached (" + item.maxStock + ")");
        }

        if (item.quantity <= 0) {
            cart = cart.filter(i => i.id !== id);
        }

        renderCart();
    }

    function removeFromCart(id) {
        cart = cart.filter(i => i.id !== id);
        renderCart();
    }

    function renderCart() {
        const tbody = document.getElementById('cartTableBody');
        tbody.innerHTML = '';

        if (cart.length === 0) {
            tbody.innerHTML = `
                <tr id="emptyCartRow">
                    <td colspan="4" class="text-center py-4 text-secondary">
                        <i class="bi bi-cart3 fs-2 d-block mb-1"></i>
                        Cart is empty. Select products to begin.
                    </td>
                </tr>`;
            document.getElementById('checkoutBtn').disabled = true;
        } else {
            document.getElementById('checkoutBtn').disabled = false;
            cart.forEach(item => {
                const subtotal = (item.price * item.quantity).toFixed(2);
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>
                        <input type="hidden" name="productId[]" value="\${item.id}">
                        <input type="hidden" name="quantity[]" value="\${item.quantity}">
                        <input type="hidden" name="sellingPrice[]" value="\${item.price}">
                        <span class="fw-bold text-truncate d-block" style="max-width: 140px;" title="\${item.name}">\${item.name}</span>
                        <small class="text-secondary">&#8377;\${item.price.toFixed(2)}</small>
                    </td>
                    <td>
                        <div class="d-flex align-items-center gap-1">
                            <button type="button" class="btn btn-outline-secondary btn-sm px-1 py-0" onclick="updateCartQuantity(\${item.id}, -1)">-</button>
                            <span class="fw-bold px-1" style="font-size: 0.85rem;">\${item.quantity}</span>
                            <button type="button" class="btn btn-outline-secondary btn-sm px-1 py-0" onclick="updateCartQuantity(\${item.id}, 1)">+</button>
                        </div>
                    </td>
                    <td class="text-end fw-bold">&#8377;\${subtotal}</td>
                    <td class="text-end">
                        <button type="button" class="btn btn-link text-danger p-0 border-0" onclick="removeFromCart(\${item.id})">
                            <i class="bi bi-x-circle"></i>
                        </button>
                    </td>
                `;
                tbody.appendChild(tr);
            });
        }

        calculateTotals();
    }

    function calculateTotals() {
        let subtotal = 0;
        cart.forEach(item => {
            subtotal += item.price * item.quantity;
        });

        const discount = parseFloat(document.getElementById('inputDiscount').value) || 0;
        const gstPct = parseFloat(document.getElementById('inputGst').value) || 0;

        let afterDiscount = Math.max(0, subtotal - discount);
        let gstAmount = (afterDiscount * gstPct) / 100;
        let total = afterDiscount + gstAmount;

        document.getElementById('displaySubtotal').textContent = '₹' + subtotal.toFixed(2);
        document.getElementById('displayTotal').textContent = '₹' + total.toFixed(2);
        document.getElementById('formTotalAmount').value = total.toFixed(2);
    }
</script>

<%@ include file="common/footer.jsp" %>
