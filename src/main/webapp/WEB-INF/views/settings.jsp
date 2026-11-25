<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<c:set var="activePage" value="settings" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Page Title & Overview -->
<div class="row mb-4 align-items-center">
    <div class="col-md-8">
        <h2 class="fw-bold mb-1" style="font-family: var(--font-heading);">
            <i class="bi bi-gear-fill text-primary me-2"></i>System & Privacy Settings
        </h2>
        <p class="text-secondary mb-0">Application configuration, store profile, tax rules, and privacy security policies.</p>
    </div>
    <div class="col-md-4 text-md-end mt-3 mt-md-0">
        <span class="badge bg-warning text-dark px-3 py-2 fw-bold">
            <i class="bi bi-shield-lock-fill me-1"></i>SUPER ADMIN ONLY
        </span>
    </div>
</div>

<form action="${pageContext.request.contextPath}/settings" method="POST">
    <input type="hidden" name="action" value="saveSettings">

    <div class="row g-4">
        
        <!-- SECTION 1: STORE & BUSINESS INFORMATION -->
        <div class="col-lg-6">
            <div class="card custom-table-card shadow-sm border-0 p-4 h-100">
                <div class="d-flex align-items-center gap-2 mb-3 pb-2 border-bottom">
                    <i class="bi bi-shop fs-4 text-primary"></i>
                    <h5 class="fw-bold mb-0" style="font-family: var(--font-heading);">Store Profile & Invoicing</h5>
                </div>

                <!-- Store Name -->
                <div class="mb-3">
                    <label for="store_name" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Store / Business Name <span class="text-danger">*</span></label>
                    <input type="text" class="form-control" id="store_name" name="store_name" 
                           value="<c:out value='${settings.store_name}' default='Rajat Bajar Supermarket' />" required>
                    <small class="text-muted" style="font-size: 0.75rem;">Displayed at top of printed customer invoices.</small>
                </div>

                <!-- Store Address -->
                <div class="mb-3">
                    <label for="store_address" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Store Physical Address</label>
                    <textarea class="form-control" id="store_address" name="store_address" rows="2"><c:out value='${settings.store_address}' default='Main Road, Market Yard, Central Plaza' /></textarea>
                </div>

                <!-- Contact Phone & Email -->
                <div class="row g-2 mb-3">
                    <div class="col-md-6">
                        <label for="store_phone" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Store Phone</label>
                        <input type="text" class="form-control" id="store_phone" name="store_phone" 
                               value="<c:out value='${settings.store_phone}' default='9876543210' />">
                    </div>
                    <div class="col-md-6">
                        <label for="store_email" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Store Email</label>
                        <input type="email" class="form-control" id="store_email" name="store_email" 
                               value="<c:out value='${settings.store_email}' default='contact@rajatbajar.com' />">
                    </div>
                </div>

                <!-- GST Number -->
                <div class="mb-3">
                    <label for="store_gst_number" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">GSTIN / Tax Identification</label>
                    <input type="text" class="form-control font-monospace" id="store_gst_number" name="store_gst_number" 
                           value="<c:out value='${settings.store_gst_number}' default='27AABCR1234F1Z5' />">
                </div>

            </div>
        </div>

        <!-- SECTION 2: FINANCIAL, TAXES & CURRENCY -->
        <div class="col-lg-6">
            <div class="card custom-table-card shadow-sm border-0 p-4 h-100">
                <div class="d-flex align-items-center gap-2 mb-3 pb-2 border-bottom">
                    <i class="bi bi-cash-coin fs-4 text-success"></i>
                    <h5 class="fw-bold mb-0" style="font-family: var(--font-heading);">Financial & Tax Rules</h5>
                </div>

                <!-- Default GST Rate -->
                <div class="mb-3">
                    <label for="default_gst_rate" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Default GST Rate (%)</label>
                    <div class="input-group">
                        <input type="number" step="0.1" class="form-control" id="default_gst_rate" name="default_gst_rate" 
                               value="<c:out value='${settings.default_gst_rate}' default='18.0' />">
                        <span class="input-group-text">%</span>
                    </div>
                    <small class="text-muted" style="font-size: 0.75rem;">Applied automatically at POS checkout when calculating tax.</small>
                </div>

                <!-- Currency Symbol -->
                <div class="mb-3">
                    <label for="currency_symbol" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Currency Symbol</label>
                    <input type="text" class="form-control" id="currency_symbol" name="currency_symbol" 
                           value="<c:out value='${settings.currency_symbol}' default='₹' />">
                </div>

                <div class="p-3 bg-body-tertiary rounded mt-4" style="font-size: 0.82rem;">
                    <h6 class="fw-bold text-secondary mb-2"><i class="bi bi-info-circle me-1"></i>Financial Operations Note:</h6>
                    <p class="mb-0 text-muted">
                        Administrators and cashiers will calculate totals and taxes using these rates during checkout. Cashiers are not permitted to change these parameters.
                    </p>
                </div>
            </div>
        </div>

        <!-- SECTION 3: PRIVACY, ACCESS CONTROL & SESSIONS -->
        <div class="col-12">
            <div class="card custom-table-card shadow-sm border-0 p-4">
                <div class="d-flex align-items-center gap-2 mb-3 pb-2 border-bottom">
                    <i class="bi bi-shield-check fs-4 text-warning"></i>
                    <h5 class="fw-bold mb-0" style="font-family: var(--font-heading);">Privacy, Security & Role Access Policies</h5>
                </div>

                <div class="row g-4">
                    <!-- Customer Registration Toggle -->
                    <div class="col-md-6">
                        <div class="d-flex align-items-center justify-content-between p-3 border rounded">
                            <div>
                                <h6 class="fw-bold mb-1">Public Customer Registration</h6>
                                <p class="text-muted mb-0" style="font-size: 0.8rem;">Allow customers to register accounts on the login portal.</p>
                            </div>
                            <div class="form-check form-switch fs-4">
                                <input class="form-check-input" type="checkbox" id="allow_customer_registration" 
                                       name="allow_customer_registration" value="true" 
                                       ${settings.allow_customer_registration != 'false' ? 'checked' : ''}>
                            </div>
                        </div>
                    </div>

                    <!-- Session Inactive Timeout -->
                    <div class="col-md-6">
                        <div class="p-3 border rounded">
                            <label for="session_timeout_minutes" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">
                                Inactive Session Timeout (Minutes)
                            </label>
                            <input type="number" class="form-control form-control-sm" id="session_timeout_minutes" name="session_timeout_minutes" 
                                   value="<c:out value='${settings.session_timeout_minutes}' default='30' />" min="5" max="1440">
                            <small class="text-muted" style="font-size: 0.75rem;">Automatically logs out inactive staff and customer sessions.</small>
                        </div>
                    </div>

                    <!-- Password Policy -->
                    <div class="col-md-6">
                        <div class="p-3 border rounded">
                            <label for="password_min_length" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">
                                Minimum Password Length
                            </label>
                            <input type="number" class="form-control form-control-sm" id="password_min_length" name="password_min_length" 
                                   value="<c:out value='${settings.password_min_length}' default='6' />" min="6" max="32">
                            <small class="text-muted" style="font-size: 0.75rem;">Enforced on all staff and customer account creation and password resets.</small>
                        </div>
                    </div>

                    <!-- Role Matrix Overview -->
                    <div class="col-md-6">
                        <div class="p-3 border rounded bg-body-tertiary">
                            <h6 class="fw-bold mb-2 text-secondary" style="font-size: 0.85rem;">Active Role Permissions Matrix</h6>
                            <ul class="list-unstyled mb-0" style="font-size: 0.78rem;">
                                <li><i class="bi bi-check-circle-fill text-success me-1"></i> <strong>SUPER ADMIN:</strong> Complete catalog, inventory, accounts, backups, audit, and settings.</li>
                                <li><i class="bi bi-check-circle-fill text-primary me-1"></i> <strong>ADMIN:</strong> POS billing, cashier invoices, payment capture, and accounting reports only.</li>
                                <li><i class="bi bi-check-circle-fill text-info me-1"></i> <strong>CUSTOMER:</strong> Customer portal, order and purchase invoice history, and personal profile.</li>
                            </ul>
                        </div>
                    </div>
                </div>

                <div class="text-end mt-4 pt-3 border-top">
                    <button type="submit" class="btn btn-primary px-4 py-2 fw-semibold shadow-sm">
                        <i class="bi bi-save me-1"></i> Save All Settings
                    </button>
                </div>

            </div>
        </div>

    </div>
</form>

<%@ include file="common/footer.jsp" %>
