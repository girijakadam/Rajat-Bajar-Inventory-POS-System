<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<c:set var="activePage" value="profile" scope="request" />
<%@ include file="common/header.jsp" %>

<!-- Profile Header -->
<div class="row align-items-center mb-4">
    <div class="col-12">
        <h2 class="fw-bold" style="font-family: var(--font-heading); margin-bottom: 4px;">Account Settings</h2>
        <p class="text-secondary mb-0">Manage your profile details, contact preferences, and account password.</p>
    </div>
</div>

<div class="row g-4 mb-5">
    <!-- Left Column: User Overview & Profile Details -->
    <div class="col-lg-5 col-12">
        <!-- Overview Card -->
        <div class="card border-0 shadow-sm p-4 text-center mb-4" style="background: var(--bg-secondary); border-radius: 14px;">
            <div class="mx-auto rounded-circle text-white d-flex align-items-center justify-content-center mb-3 shadow" 
                 style="width: 80px; height: 80px; font-size: 2.2rem; background: ${admin.role == 'SUPER_ADMIN' ? 'linear-gradient(135deg, #f59e0b, #d97706)' : (admin.role == 'ADMIN' ? 'linear-gradient(135deg, #3b82f6, #1d4ed8)' : 'linear-gradient(135deg, #10b981, #059669)')} !important;">
                <i class="bi ${admin.role == 'SUPER_ADMIN' ? 'bi-shield-fill' : (admin.role == 'ADMIN' ? 'bi-calculator' : 'bi-person-fill')}"></i>
            </div>
            <h4 class="fw-bold mb-1" style="color: var(--text-primary);"><c:out value="${admin.fullName}" default="User" /></h4>
            <p class="text-secondary mb-2" style="font-size: 0.9rem;">@<c:out value="${admin.username}" default="user" /></p>
            <div>
                <c:choose>
                    <c:when test="${admin.role == 'SUPER_ADMIN'}">
                        <span class="badge bg-warning text-dark px-3 py-1 fw-bold">
                            <i class="bi bi-shield-fill-check me-1"></i> Super Administrator
                        </span>
                    </c:when>
                    <c:when test="${admin.role == 'ADMIN'}">
                        <span class="badge bg-info-subtle text-info px-3 py-1 fw-bold">
                            <i class="bi bi-calculator me-1"></i> Administrator / Cashier
                        </span>
                    </c:when>
                    <c:otherwise>
                        <span class="badge bg-success-subtle text-success px-3 py-1 fw-bold">
                            <i class="bi bi-person me-1"></i> Customer Account
                        </span>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <!-- Personal Info Form Card -->
        <div class="card border-0 shadow-sm p-4" style="background: var(--bg-secondary); border-radius: 14px;">
            <h5 class="fw-bold mb-3" style="color: var(--text-primary); font-family: var(--font-heading);">
                <i class="bi bi-person-gear text-primary me-2"></i>Personal Details
            </h5>
            <form action="${pageContext.request.contextPath}/profile" method="POST">
                <input type="hidden" name="action" value="updateProfile">
                
                <div class="mb-3">
                    <label for="fullName" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Full Name <span class="text-danger">*</span></label>
                    <div class="input-group">
                        <span class="input-group-text bg-transparent border-end-0 text-secondary"><i class="bi bi-person"></i></span>
                        <input type="text" name="fullName" id="fullName" class="form-control border-start-0 ps-0" value="${admin.fullName}" required>
                    </div>
                </div>

                <div class="mb-3">
                    <label for="username" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Username <span class="text-danger">*</span></label>
                    <div class="input-group">
                        <span class="input-group-text bg-transparent border-end-0 text-secondary"><i class="bi bi-at"></i></span>
                        <input type="text" name="username" id="username" class="form-control border-start-0 ps-0" value="${admin.username}" required>
                    </div>
                </div>

                <div class="mb-3">
                    <label for="email" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Email Address</label>
                    <div class="input-group">
                        <span class="input-group-text bg-transparent border-end-0 text-secondary"><i class="bi bi-envelope"></i></span>
                        <input type="email" name="email" id="email" class="form-control border-start-0 ps-0" value="${admin.email}">
                    </div>
                </div>

                <div class="mb-4">
                    <label for="phone" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Phone Number</label>
                    <div class="input-group">
                        <span class="input-group-text bg-transparent border-end-0 text-secondary"><i class="bi bi-phone"></i></span>
                        <input type="tel" name="phone" id="phone" class="form-control border-start-0 ps-0" value="${admin.phone}" maxlength="10">
                    </div>
                </div>

                <button type="submit" class="btn btn-primary w-100 d-inline-flex align-items-center justify-content-center gap-2">
                    <i class="bi bi-check-circle"></i> Save Changes
                </button>
            </form>
        </div>
    </div>

    <!-- Right Column: Change Password Card -->
    <div class="col-lg-7 col-12">
        <div class="card border-0 shadow-sm p-4" style="background: var(--bg-secondary); border-radius: 14px;">
            <h5 class="fw-bold mb-3" style="color: var(--text-primary); font-family: var(--font-heading);">
                <i class="bi bi-lock-fill text-warning me-2"></i>Security & Password Change
            </h5>
            <p class="text-secondary mb-4" style="font-size: 0.88rem;">
                Keep your account secure by using a strong password with at least 6 characters. Passwords are securely encrypted using enterprise BCrypt hashing.
            </p>

            <form action="${pageContext.request.contextPath}/profile" method="POST" onsubmit="return validatePasswordForm()">
                <input type="hidden" name="action" value="changePassword">

                <div class="mb-3">
                    <label for="currentPassword" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Current Password <span class="text-danger">*</span></label>
                    <div class="input-group">
                        <span class="input-group-text bg-transparent border-end-0 text-secondary"><i class="bi bi-key"></i></span>
                        <input type="password" name="currentPassword" id="currentPassword" class="form-control border-start-0 ps-0" placeholder="Enter current password" required>
                    </div>
                </div>

                <div class="mb-3">
                    <label for="newPassword" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">New Password <span class="text-danger">*</span></label>
                    <div class="input-group">
                        <span class="input-group-text bg-transparent border-end-0 text-secondary"><i class="bi bi-shield-lock"></i></span>
                        <input type="password" name="newPassword" id="newPassword" class="form-control border-start-0 ps-0" placeholder="Enter new password (min 6 chars)" required minlength="6">
                    </div>
                </div>

                <div class="mb-4">
                    <label for="confirmPassword" class="form-label text-secondary fw-semibold" style="font-size: 0.85rem;">Confirm New Password <span class="text-danger">*</span></label>
                    <div class="input-group">
                        <span class="input-group-text bg-transparent border-end-0 text-secondary"><i class="bi bi-shield-check"></i></span>
                        <input type="password" name="confirmPassword" id="confirmPassword" class="form-control border-start-0 ps-0" placeholder="Re-enter new password" required>
                    </div>
                </div>

                <button type="submit" class="btn btn-warning text-dark fw-bold w-100 d-inline-flex align-items-center justify-content-center gap-2">
                    <i class="bi bi-key-fill"></i> Update Password
                </button>
            </form>
        </div>
    </div>
</div>

<script>
    function validatePasswordForm() {
        const newPass = document.getElementById('newPassword').value;
        const confirmPass = document.getElementById('confirmPassword').value;

        if (newPass !== confirmPass) {
            alert("New password and confirm password do not match.");
            return false;
        }
        return true;
    }
</script>

<%@ include file="common/footer.jsp" %>
