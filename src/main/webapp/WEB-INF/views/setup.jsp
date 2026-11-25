<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rajat Bajar - First-Time Admin Setup</title>
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css" rel="stylesheet">
    <!-- Custom Style CSS -->
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body class="login-body d-flex align-items-center justify-content-center min-vh-100 py-5">

    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-6 col-lg-5">
                
                <!-- Rajat Bajar Branding -->
                <div class="text-center mb-4">
                    <div class="d-inline-flex align-items-center justify-content-center text-white rounded-circle mb-2" style="width: 65px; height: 65px; background-color: var(--primary);">
                        <i class="bi bi-cart4 fs-2"></i>
                    </div>
                    <h2 class="fw-bold mt-2" style="font-family: var(--font-heading);">RAJAT BAJAR</h2>
                    <span class="badge bg-primary-subtle px-3 py-1">
                        <i class="bi bi-shield-lock me-1"></i> First-Time Initial Setup
                    </span>
                </div>

                <!-- Setup Card -->
                <div class="card login-card p-4 shadow border-0" style="background: var(--bg-secondary); border-radius: 16px;">
                    <h4 class="fw-bold mb-1" style="font-family: var(--font-heading); color: var(--text-primary);">Create Administrator</h4>
                    <p class="text-secondary mb-4" style="font-size: 0.88rem;">No administrator accounts detected. Please create your primary system administrator account.</p>
                    
                    <!-- Server-side Error Display -->
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center" role="alert" style="border-radius: 10px; font-size: 0.88rem;">
                            <i class="bi bi-exclamation-triangle-fill me-2"></i>
                            <div>${error}</div>
                        </div>
                    </c:if>

                    <!-- Client-side Error Display -->
                    <div id="client-error" class="alert alert-danger d-none d-flex align-items-center" role="alert" style="border-radius: 10px; font-size: 0.88rem;">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div id="error-text"></div>
                    </div>

                    <form action="${pageContext.request.contextPath}/setup" method="POST" id="setupForm" onsubmit="return validateSetupForm()">
                        
                        <!-- Full Name -->
                        <div class="mb-3">
                            <label for="fullName" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Full Name <span class="text-danger">*</span></label>
                            <div class="input-group">
                                <span class="input-group-text bg-transparent text-secondary"><i class="bi bi-person"></i></span>
                                <input type="text" class="form-control" id="fullName" name="fullName" placeholder="e.g. System Administrator" required>
                            </div>
                        </div>

                        <!-- Username -->
                        <div class="mb-3">
                            <label for="username" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Username <span class="text-danger">*</span></label>
                            <div class="input-group">
                                <span class="input-group-text bg-transparent text-secondary"><i class="bi bi-at"></i></span>
                                <input type="text" class="form-control" id="username" name="username" placeholder="e.g. admin" required>
                            </div>
                        </div>

                        <!-- Password -->
                        <div class="mb-3">
                            <label for="password" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Password <span class="text-danger">*</span></label>
                            <div class="input-group">
                                <span class="input-group-text bg-transparent text-secondary"><i class="bi bi-lock"></i></span>
                                <input type="password" class="form-control" id="password" name="password" placeholder="Enter new password (min 6 chars)" required minlength="6">
                            </div>
                        </div>

                        <!-- Confirm Password -->
                        <div class="mb-4">
                            <label for="confirmPassword" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Confirm Password <span class="text-danger">*</span></label>
                            <div class="input-group">
                                <span class="input-group-text bg-transparent text-secondary"><i class="bi bi-shield-check"></i></span>
                                <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" placeholder="Re-enter password" required>
                            </div>
                        </div>

                        <!-- Submit Button -->
                        <button type="submit" class="btn btn-primary w-100 py-2 d-flex align-items-center justify-content-center gap-2 fw-semibold" style="border-radius: 10px;">
                            <i class="bi bi-person-check-fill"></i> Complete Setup & Proceed to Login
                        </button>
                    </form>
                </div>
                
                <div class="text-center mt-4">
                    <span class="text-secondary" style="font-size: 0.8rem;">&copy; 2026 Rajat Bajar. All rights reserved.</span>
                </div>
            </div>
        </div>
    </div>

    <!-- Bootstrap 5 Bundle JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        function validateSetupForm() {
            const fullNameInput = document.getElementById("fullName");
            const usernameInput = document.getElementById("username");
            const passwordInput = document.getElementById("password");
            const confirmInput = document.getElementById("confirmPassword");
            
            const errorDiv = document.getElementById("client-error");
            const errorText = document.getElementById("error-text");

            errorDiv.classList.add("d-none");
            [fullNameInput, usernameInput, passwordInput, confirmInput].forEach(el => el.classList.remove("is-invalid"));

            if (!fullNameInput.value.trim()) {
                showError("Full Name is required.", fullNameInput);
                return false;
            }

            if (!usernameInput.value.trim()) {
                showError("Username is required.", usernameInput);
                return false;
            }

            if (!passwordInput.value) {
                showError("Password is required.", passwordInput);
                return false;
            }

            if (passwordInput.value.length < 6) {
                showError("Password must be at least 6 characters long.", passwordInput);
                return false;
            }

            if (passwordInput.value !== confirmInput.value) {
                showError("Password and Confirm Password do not match.", confirmInput);
                return false;
            }

            return true;
        }

        function showError(message, element) {
            const errorDiv = document.getElementById("client-error");
            const errorText = document.getElementById("error-text");
            errorText.textContent = message;
            errorDiv.classList.remove("d-none");
            element.classList.add("is-invalid");
            element.focus();
        }
    </script>
</body>
</html>
