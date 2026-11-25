<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rajat Bajar - Staff & Administrator Login</title>
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css" rel="stylesheet">
    <!-- Custom Style CSS -->
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
    <style>
        .demo-card {
            background: var(--bg-secondary, #f8fafc);
            border: 1px dashed var(--border-color, #cbd5e1);
            border-radius: 12px;
            transition: all 0.2s ease-in-out;
        }
        .demo-card:hover {
            border-color: var(--primary, #4f46e5);
            box-shadow: 0 4px 12px rgba(79, 70, 229, 0.08);
        }
        .copy-btn {
            padding: 2px 8px;
            font-size: 0.72rem;
            border-radius: 6px;
        }
        .credential-pill {
            font-family: monospace;
            background: rgba(0, 0, 0, 0.04);
            padding: 2px 6px;
            border-radius: 4px;
            font-size: 0.8rem;
        }
    </style>
</head>
<body class="login-body d-flex align-items-center justify-content-center min-vh-100 py-4">

    <!-- Toast Notification Container -->
    <c:if test="${not empty sessionScope.toastMessage}">
        <div class="toast-container position-fixed top-0 end-0 p-3" style="z-index: 1080;">
            <div class="toast align-items-center text-bg-${sessionScope.toastType != null ? sessionScope.toastType : 'info'} border-0 show shadow-lg" role="alert" aria-live="assertive" aria-atomic="true">
                <div class="d-flex">
                    <div class="toast-body d-flex align-items-center gap-2">
                        <i class="bi bi-info-circle-fill fs-5"></i>
                        <span>${sessionScope.toastMessage}</span>
                    </div>
                    <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
                </div>
            </div>
        </div>
        <c:remove var="toastMessage" scope="session" />
        <c:remove var="toastType" scope="session" />
    </c:if>

    <!-- Clipboard Live Toast -->
    <div class="toast-container position-fixed bottom-0 end-0 p-3" style="z-index: 1090;">
        <div id="copyToast" class="toast align-items-center text-bg-dark border-0" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body d-flex align-items-center gap-2" style="font-size: 0.82rem;">
                    <i class="bi bi-clipboard-check-fill text-success"></i>
                    <span id="copyToastText">Copied to clipboard!</span>
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        </div>
    </div>

    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-8 col-lg-6 col-xl-5">
                
                <!-- Supermarket Branding & Header -->
                <div class="text-center mb-4">
                    <div class="d-inline-flex align-items-center justify-content-center text-white rounded-circle mb-2 shadow" 
                         style="width: 65px; height: 65px; background: linear-gradient(135deg, #4f46e5, #06b6d4);">
                        <i class="bi bi-cart4 fs-1"></i>
                    </div>
                    <h2 class="fw-bold mt-2 tracking-wide" style="font-family: var(--font-heading); color: var(--text-primary);">RAJAT BAJAR</h2>
                    <p class="text-secondary mb-0" style="font-size: 0.9rem;">Supermarket Inventory & POS Management System</p>
                    <span class="badge bg-secondary-subtle text-secondary px-2 py-1 mt-1" style="font-size: 0.72rem; letter-spacing: 0.5px;">
                        <i class="bi bi-shield-lock me-1"></i>Internal Staff & POS Portal
                    </span>
                </div>

                <!-- Main Authentication Card -->
                <div class="card login-card p-4 shadow-lg border-0 mb-4" style="border-radius: 16px;">
                    
                    <h5 class="fw-bold mb-3 text-center" style="font-family: var(--font-heading);">
                        <i class="bi bi-box-arrow-in-right text-primary me-2"></i>Sign In to Terminal
                    </h5>

                    <!-- Login Server-side Error Display -->
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center" role="alert" style="border-radius: 8px; font-size: 0.88rem;">
                            <i class="bi bi-exclamation-triangle-fill me-2 fs-5 flex-shrink-0"></i>
                            <div>${error}</div>
                        </div>
                    </c:if>

                    <!-- Client-side Validation Alert -->
                    <div id="login-client-error" class="alert alert-danger d-none d-flex align-items-center" role="alert" style="border-radius: 8px; font-size: 0.88rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2 fs-5 flex-shrink-0"></i>
                        <div id="login-error-text"></div>
                    </div>

                    <form action="${pageContext.request.contextPath}/login" method="POST" id="loginForm" onsubmit="return validateLoginForm()">
                        
                        <!-- Role Selection (Super Admin / Cashier) -->
                        <div class="mb-3">
                            <label for="role" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">
                                Select Role <span class="text-danger">*</span>
                            </label>
                            <div class="input-group">
                                <span class="input-group-text bg-transparent text-secondary border-end-0">
                                    <i class="bi bi-person-badge"></i>
                                </span>
                                <select class="form-select border-start-0 fw-semibold" id="role" name="role" required>
                                    <option value="SUPER_ADMIN" ${selectedRole != 'CASHIER' ? 'selected' : ''}>
                                        Super Admin (Full System Control)
                                    </option>
                                    <option value="CASHIER" ${selectedRole == 'CASHIER' ? 'selected' : ''}>
                                        Cashier (POS Billing & Invoicing)
                                    </option>
                                </select>
                            </div>
                            <small class="text-secondary" style="font-size: 0.75rem;">
                                The selected role is validated against your authenticated database privileges.
                            </small>
                        </div>

                        <!-- Email Address -->
                        <div class="mb-3">
                            <label for="email" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">
                                Email Address <span class="text-danger">*</span>
                            </label>
                            <div class="input-group">
                                <span class="input-group-text bg-transparent text-secondary border-end-0">
                                    <i class="bi bi-envelope"></i>
                                </span>
                                <input type="email" class="form-control border-start-0" id="email" name="email" 
                                       value="<c:out value='${enteredEmail}' />"
                                       placeholder="e.g. demo.admin@rajatbajar.com" autocomplete="email" required>
                            </div>
                        </div>

                        <!-- Password -->
                        <div class="mb-3">
                            <div class="d-flex justify-content-between align-items-center mb-1">
                                <label for="password" class="form-label text-secondary fw-semibold mb-0" style="font-size: 0.85rem;">
                                    Password <span class="text-danger">*</span>
                                </label>
                                <a href="#" data-bs-toggle="modal" data-bs-target="#forgotPasswordModal" 
                                   class="text-decoration-none text-primary fw-semibold" style="font-size: 0.8rem;">
                                    Forgot Password?
                                </a>
                            </div>
                            <div class="input-group">
                                <span class="input-group-text bg-transparent text-secondary border-end-0">
                                    <i class="bi bi-lock"></i>
                                </span>
                                <input type="password" class="form-control border-start-0 border-end-0" id="password" name="password" 
                                       placeholder="Enter password" autocomplete="current-password" required>
                                <button type="button" class="btn btn-outline-secondary border-start-0 bg-transparent text-secondary" 
                                        onclick="togglePasswordVisibility()" title="Show/Hide Password">
                                    <i class="bi bi-eye" id="togglePasswordIcon"></i>
                                </button>
                            </div>
                        </div>

                        <!-- Sign In Button -->
                        <button type="submit" class="btn btn-primary w-100 py-2 d-flex align-items-center justify-content-center fw-semibold mt-4 shadow-sm">
                            <i class="bi bi-box-arrow-in-right me-2 fs-5"></i> Sign In to Account
                        </button>
                    </form>
                </div>

                <!-- Recruiter & Evaluator Demo Credentials Section -->
                <div class="card p-3 shadow-sm border-0 mb-4" style="border-radius: 14px; background: var(--bg-card, #ffffff);">
                    <div class="d-flex align-items-center justify-content-between mb-2">
                        <span class="fw-bold text-uppercase" style="font-size: 0.78rem; letter-spacing: 0.5px; color: var(--primary);">
                            <i class="bi bi-stars text-warning me-1"></i> Demo Login Credentials (For Recruiters)
                        </span>
                        <span class="badge bg-success-subtle text-success" style="font-size: 0.7rem;">Ready to Test</span>
                    </div>
                    <p class="text-secondary mb-3" style="font-size: 0.78rem;">
                        Click <strong>Copy</strong> or use <strong>Auto Fill</strong> to immediately populate credentials for both roles:
                    </p>

                    <div class="row g-2">
                        <!-- Super Admin Demo Card -->
                        <div class="col-12">
                            <div class="demo-card p-2 p-sm-3">
                                <div class="d-flex align-items-center justify-content-between mb-2">
                                    <span class="badge bg-warning text-dark fw-bold">
                                        <i class="bi bi-shield-fill-check me-1"></i>Super Admin Demo
                                    </span>
                                    <button type="button" class="btn btn-sm btn-outline-primary copy-btn fw-bold" 
                                            onclick="autoFill('demo.admin@rajatbajar.com', 'DemoAdmin@123', 'SUPER_ADMIN')">
                                        <i class="bi bi-magic me-1"></i>Auto Fill
                                    </button>
                                </div>
                                <div class="row g-1 align-items-center" style="font-size: 0.8rem;">
                                    <div class="col-sm-7 d-flex align-items-center justify-content-between pe-sm-2">
                                        <span class="text-secondary">Email:</span>
                                        <span class="credential-pill text-truncate" id="demoAdminEmail">demo.admin@rajatbajar.com</span>
                                        <button type="button" class="btn btn-light btn-sm copy-btn ms-1" onclick="copyText('demo.admin@rajatbajar.com', 'Super Admin Email')">
                                            <i class="bi bi-clipboard"></i>
                                        </button>
                                    </div>
                                    <div class="col-sm-5 d-flex align-items-center justify-content-between">
                                        <span class="text-secondary">Pass:</span>
                                        <span class="credential-pill" id="demoAdminPass">DemoAdmin@123</span>
                                        <button type="button" class="btn btn-light btn-sm copy-btn ms-1" onclick="copyText('DemoAdmin@123', 'Super Admin Password')">
                                            <i class="bi bi-clipboard"></i>
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Cashier Demo Card -->
                        <div class="col-12">
                            <div class="demo-card p-2 p-sm-3">
                                <div class="d-flex align-items-center justify-content-between mb-2">
                                    <span class="badge bg-info-subtle text-info fw-bold">
                                        <i class="bi bi-calculator me-1"></i>Cashier Demo
                                    </span>
                                    <button type="button" class="btn btn-sm btn-outline-info copy-btn fw-bold" 
                                            onclick="autoFill('demo.cashier@rajatbajar.com', 'DemoCashier@123', 'CASHIER')">
                                        <i class="bi bi-magic me-1"></i>Auto Fill
                                    </button>
                                </div>
                                <div class="row g-1 align-items-center" style="font-size: 0.8rem;">
                                    <div class="col-sm-7 d-flex align-items-center justify-content-between pe-sm-2">
                                        <span class="text-secondary">Email:</span>
                                        <span class="credential-pill text-truncate" id="demoCashierEmail">demo.cashier@rajatbajar.com</span>
                                        <button type="button" class="btn btn-light btn-sm copy-btn ms-1" onclick="copyText('demo.cashier@rajatbajar.com', 'Cashier Email')">
                                            <i class="bi bi-clipboard"></i>
                                        </button>
                                    </div>
                                    <div class="col-sm-5 d-flex align-items-center justify-content-between">
                                        <span class="text-secondary">Pass:</span>
                                        <span class="credential-pill" id="demoCashierPass">DemoCashier@123</span>
                                        <button type="button" class="btn btn-light btn-sm copy-btn ms-1" onclick="copyText('DemoCashier@123', 'Cashier Password')">
                                            <i class="bi bi-clipboard"></i>
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Forgot Password Policy Modal -->
                <div class="modal fade" id="forgotPasswordModal" tabindex="-1" aria-labelledby="forgotPasswordModalLabel" aria-hidden="true">
                    <div class="modal-dialog modal-dialog-centered">
                        <div class="modal-content border-0 shadow-lg" style="border-radius: 16px;">
                            <div class="modal-header border-bottom border-secondary-subtle">
                                <h5 class="modal-title fw-bold text-primary" id="forgotPasswordModalLabel">
                                    <i class="bi bi-shield-lock-fill me-2"></i>Staff Password Recovery
                                </h5>
                                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                            </div>
                            <div class="modal-body p-4">
                                <div class="alert alert-info py-2 px-3 mb-3" style="font-size: 0.85rem; border-radius: 8px;">
                                    <i class="bi bi-info-circle-fill me-1"></i> Internal Supermarket Security Policy
                                </div>
                                <p class="text-secondary" style="font-size: 0.88rem; line-height: 1.5;">
                                    For store security and POS integrity, cashier and staff passwords are reset directly by the 
                                    <strong>Super Administrator</strong> using the <strong>Cashier Management</strong> console.
                                </p>
                                <div class="p-3 bg-light rounded text-secondary mb-3" style="font-size: 0.82rem;">
                                    <div><strong>Super Admin Contact:</strong> demo.admin@rajatbajar.com</div>
                                    <div><strong>Store Support:</strong> 9876543210</div>
                                </div>
                                <p class="text-muted mb-0" style="font-size: 0.78rem;">
                                    If evaluating in the demo environment, you may sign in as Super Admin and navigate to <em>Cashier Management</em> to reset any password.
                                </p>
                            </div>
                            <div class="modal-footer border-top border-secondary-subtle">
                                <button type="button" class="btn btn-primary" data-bs-dismiss="modal">Got it</button>
                            </div>
                        </div>
                    </div>
                </div>
                
                <div class="text-center mt-3">
                    <span class="text-secondary" style="font-size: 0.8rem;">&copy; 2026 Rajat Bajar Supermarket IMS. All rights reserved.</span>
                </div>

            </div>
        </div>
    </div>

    <!-- Bootstrap 5 Bundle JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    
    <script>
        function togglePasswordVisibility() {
            const passInput = document.getElementById("password");
            const icon = document.getElementById("togglePasswordIcon");
            if (passInput.type === "password") {
                passInput.type = "text";
                icon.classList.remove("bi-eye");
                icon.classList.add("bi-eye-slash");
            } else {
                passInput.type = "password";
                icon.classList.remove("bi-eye-slash");
                icon.classList.add("bi-eye");
            }
        }

        function validateLoginForm() {
            const emailInput = document.getElementById("email");
            const passwordInput = document.getElementById("password");
            const roleSelect = document.getElementById("role");
            const errorDiv = document.getElementById("login-client-error");
            const errorText = document.getElementById("login-error-text");

            errorDiv.classList.add("d-none");
            emailInput.classList.remove("is-invalid");
            passwordInput.classList.remove("is-invalid");

            if (!emailInput.value.trim()) {
                showLoginError("Email address is required.", emailInput);
                return false;
            }

            if (!passwordInput.value.trim()) {
                showLoginError("Password is required.", passwordInput);
                return false;
            }

            return true;
        }

        function showLoginError(msg, element) {
            const errorDiv = document.getElementById("login-client-error");
            const errorText = document.getElementById("login-error-text");
            errorText.textContent = msg;
            errorDiv.classList.remove("d-none");
            element.classList.add("is-invalid");
            element.focus();
        }

        function autoFill(email, password, role) {
            document.getElementById("email").value = email;
            document.getElementById("password").value = password;
            document.getElementById("role").value = role;
            showToast("Populated " + role + " credentials! Ready to sign in.");
        }

        function copyText(text, label) {
            navigator.clipboard.writeText(text).then(function() {
                showToast("Copied " + label + " to clipboard!");
            }).catch(function() {
                // Fallback for non-https contexts
                const temp = document.createElement("input");
                temp.value = text;
                document.body.appendChild(temp);
                temp.select();
                document.execCommand("copy");
                document.body.removeChild(temp);
                showToast("Copied " + label + " to clipboard!");
            });
        }

        function showToast(message) {
            document.getElementById("copyToastText").textContent = message;
            const toastEl = document.getElementById("copyToast");
            const toast = new bootstrap.Toast(toastEl, { delay: 2500 });
            toast.show();
        }
    </script>
</body>
</html>
