<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>403 - Access Forbidden | Rajat Bajar</title>
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css" rel="stylesheet">
    <!-- Custom Style CSS -->
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body class="login-body d-flex align-items-center justify-content-center min-vh-100">

    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-7 col-lg-6">
                <div class="card shadow-lg border-0 p-4 p-md-5 text-center" style="border-radius: 18px; background: var(--bg-card);">
                    
                    <div class="d-inline-flex align-items-center justify-content-center bg-danger-subtle text-danger rounded-circle mx-auto mb-3" style="width: 80px; height: 80px;">
                        <i class="bi bi-shield-lock-fill fs-1"></i>
                    </div>

                    <h1 class="display-6 fw-bold text-danger mb-1" style="font-family: var(--font-heading);">403 - Access Forbidden</h1>
                    <p class="text-secondary fw-semibold mb-3">Server-Side Authorization Policy Enforced</p>

                    <div class="alert alert-warning text-start py-3 px-4 mb-4" style="border-radius: 12px; font-size: 0.9rem;">
                        <div class="d-flex align-items-start gap-2">
                            <i class="bi bi-exclamation-triangle-fill fs-5 mt-1 text-warning"></i>
                            <div>
                                <strong>Permission Restricted:</strong>
                                <p class="mb-1 text-secondary">
                                    <c:out value="${errorMessage}" default="You do not have the required permissions to access this module." />
                                </p>
                                <c:if test="${not empty requestedUri}">
                                    <small class="text-muted font-monospace">Requested: ${requestedUri}</small>
                                </c:if>
                            </div>
                        </div>
                    </div>

                    <div class="card bg-body-tertiary border-0 p-3 mb-4 text-start" style="border-radius: 10px; font-size: 0.85rem;">
                        <div class="d-flex justify-content-between mb-1">
                            <span class="text-secondary">Logged in as:</span>
                            <span class="fw-bold"><c:out value="${sessionScope.username}" default="Anonymous" /></span>
                        </div>
                        <div class="d-flex justify-content-between">
                            <span class="text-secondary">Assigned Role:</span>
                            <span class="badge bg-primary text-uppercase"><c:out value="${sessionScope.role}" default="CASHIER" /></span>
                        </div>
                    </div>

                    <div class="d-flex flex-wrap gap-2 justify-content-center">
                        <a id="backToDashboardBtn" href="${pageContext.request.contextPath}/dashboard" 
                           onclick="return navigateClean('${pageContext.request.contextPath}/dashboard');" 
                           class="btn btn-primary px-4 py-2 d-inline-flex align-items-center gap-2">
                            <i class="bi bi-speedometer2"></i> Back to Dashboard
                        </a>
                        <c:if test="${sessionScope.role != 'SUPER_ADMIN'}">
                            <a id="openPosBillingBtn" href="${pageContext.request.contextPath}/sales" 
                               onclick="return navigateClean('${pageContext.request.contextPath}/sales');" 
                               class="btn btn-outline-success px-4 py-2 d-inline-flex align-items-center gap-2">
                                <i class="bi bi-receipt"></i> Open POS Billing
                            </a>
                        </c:if>
                        
                        <a id="signOutBtn" href="${pageContext.request.contextPath}/logout" 
                           class="btn btn-outline-danger px-4 py-2 d-inline-flex align-items-center gap-2">
                            <i class="bi bi-box-arrow-right"></i> Sign Out
                        </a>
                    </div>

                    <div class="text-center mt-4">
                        <span class="text-secondary" style="font-size: 0.8rem;">&copy; 2026 Rajat Bajar. Role-Based Access Control Active.</span>
                    </div>

                </div>
            </div>
        </div>
    </div>

    <!-- Bootstrap 5 JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    
    <!-- Safe Navigation & History Loop Prevention Script -->
    <script>
        const dashboardUrl = '${pageContext.request.contextPath}/dashboard';

        /**
         * Clean navigation using location.replace to eliminate the 403 restricted page
         * from the browser history stack, preventing repeated 403 back-navigation loops.
         */
        function navigateClean(targetUrl) {
            if (window.location && typeof window.location.replace === 'function') {
                window.location.replace(targetUrl);
            } else {
                window.location.href = targetUrl;
            }
            return false;
        }

        (function() {
            // Prevent repeated 403 error loop upon browser back button navigation:
            // When user is shown 403 page, replace the current history state
            if (window.history && window.history.replaceState) {
                window.history.replaceState({ accessForbidden: true }, document.title, window.location.href);
            }

            // If the user navigates back via browser back button while on the 403 page,
            // intercept popstate and direct to dashboard rather than re-requesting restricted URL
            window.addEventListener('popstate', function(event) {
                navigateClean(dashboardUrl);
            });
        })();
    </script>
</body>
</html>
