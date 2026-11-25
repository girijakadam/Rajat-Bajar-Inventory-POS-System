<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rajat Bajar - Supermarket Inventory & POS</title>
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css" rel="stylesheet">
    <!-- Custom CSS -->
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
    
    <!-- Apply theme immediately before paint -->
    <script>
        (function () {
            const savedTheme = localStorage.getItem('theme') || 'light';
            document.documentElement.setAttribute('data-theme', savedTheme);
        })();
    </script>
</head>
<body>

    <div class="wrapper">
        <!-- Sidebar Navigation -->
        <%@ include file="sidebar.jsp" %>

        <!-- Main Page Content -->
        <div id="content">
            <!-- Top Navbar Header -->
            <nav class="navbar top-navbar d-flex align-items-center justify-content-between px-3 py-2 border-bottom shadow-sm">
                <!-- Sidebar Toggle and Title -->
                <div class="d-flex align-items-center">
                    <button type="button" id="sidebarCollapse" class="btn btn-outline-secondary border-0 me-3">
                        <i class="bi bi-list fs-4"></i>
                    </button>
                    <div>
                        <h5 class="fw-bold mb-0 text-truncate d-none d-sm-block" style="font-family: var(--font-heading);">
                            Rajat Bajar Supermarket Management
                        </h5>
                        <h5 class="fw-bold mb-0 text-truncate d-block d-sm-none" style="font-family: var(--font-heading);">
                            Rajat Bajar POS
                        </h5>
                    </div>
                </div>

                <!-- Action Toolbar -->
                <div class="d-flex align-items-center gap-2 gap-md-3">
                    
                    <!-- Distinct Role Badge Pill -->
                    <c:choose>
                        <c:when test="${sessionScope.role == 'SUPER_ADMIN'}">
                            <span class="badge bg-warning text-dark px-2 py-1 d-none d-md-inline-flex align-items-center gap-1 shadow-sm" style="font-size: 0.75rem;">
                                <i class="bi bi-shield-fill-check"></i> Super Administrator
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge bg-info text-dark px-2 py-1 d-none d-md-inline-flex align-items-center gap-1 shadow-sm" style="font-size: 0.75rem;">
                                <i class="bi bi-calculator-fill"></i> Cashier Staff
                            </span>
                        </c:otherwise>
                    </c:choose>

                    <!-- Light / Dark Mode Toggle -->
                    <button type="button" id="themeToggle" class="btn btn-outline-secondary border-0 rounded-circle p-2 d-flex align-items-center justify-content-center" style="width: 38px; height: 38px;" title="Toggle Theme">
                        <i class="bi bi-sun-fill" id="themeIcon"></i>
                    </button>

                    <!-- Notifications Dropdown (Active for Super Admin) -->
                    <c:if test="${sessionScope.role == 'SUPER_ADMIN'}">
                        <div class="dropdown">
                            <button class="btn btn-outline-secondary border-0 rounded-circle p-2 position-relative" type="button" id="notifDropdown" data-bs-toggle="dropdown" aria-expanded="false" style="width: 38px; height: 38px;">
                                <i class="bi bi-bell"></i>
                                <c:if test="${lowStockCount > 0}">
                                    <span class="position-absolute top-0 start-100 translate-middle p-1 bg-danger border border-light rounded-circle"></span>
                                </c:if>
                            </button>
                            <ul class="dropdown-menu dropdown-menu-end shadow border-0 mt-2 p-2" aria-labelledby="notifDropdown" style="width: 290px; border-radius: 12px; background: var(--bg-secondary); color: var(--text-primary);">
                                <li><h6 class="dropdown-header fw-bold text-uppercase pb-2 border-bottom border-secondary-subtle">Store Alerts</h6></li>
                                <c:choose>
                                    <c:when test="${lowStockCount > 0}">
                                        <li>
                                            <a class="dropdown-item py-2 d-flex align-items-center gap-2 text-danger" href="${pageContext.request.contextPath}/products?filter=low_stock" style="font-size: 0.85rem;">
                                                <i class="bi bi-exclamation-triangle-fill text-warning fs-5"></i> 
                                                <span><strong>${lowStockCount} items</strong> have low stock!</span>
                                            </a>
                                        </li>
                                    </c:when>
                                    <c:otherwise>
                                        <li><a class="dropdown-item text-secondary py-2 text-center" href="#" style="font-size: 0.85rem;">All systems operational</a></li>
                                    </c:otherwise>
                                </c:choose>
                            </ul>
                        </div>
                    </c:if>

                    <!-- Divider -->
                    <div class="vr d-none d-sm-block" style="height: 24px; color: var(--border-color);"></div>

                    <!-- User Profile Dropdown -->
                    <div class="dropdown">
                        <button class="btn border-0 d-flex align-items-center p-1 bg-transparent text-start gap-2" type="button" id="profileDropdown" data-bs-toggle="dropdown" aria-expanded="false">
                            <div class="rounded-circle text-white d-flex align-items-center justify-content-center shadow-sm" 
                                 style="width: 34px; height: 34px; background: ${sessionScope.role == 'SUPER_ADMIN' ? 'linear-gradient(135deg, #f59e0b, #d97706)' : 'linear-gradient(135deg, #3b82f6, #1d4ed8)'};">
                                <i class="bi ${sessionScope.role == 'SUPER_ADMIN' ? 'bi-shield-fill' : 'bi-calculator'}"></i>
                            </div>
                            <div class="d-none d-md-block">
                                <p class="fw-semibold mb-0" style="font-size: 0.85rem; line-height: 1.2;">
                                    <c:out value="${sessionScope.fullName}" default="User" />
                                </p>
                                <span class="text-secondary text-uppercase" style="font-size: 0.7rem; font-weight: 600;">
                                    ${sessionScope.role == 'SUPER_ADMIN' ? 'SUPER ADMIN' : 'CASHIER'}
                                </span>
                            </div>
                        </button>
                        <ul class="dropdown-menu dropdown-menu-end shadow border-0 mt-2 p-2" aria-labelledby="profileDropdown" style="border-radius: 12px; background: var(--bg-secondary); min-width: 220px;">
                            <li class="px-2 py-1 mb-1 border-bottom border-secondary-subtle">
                                <small class="text-secondary d-block">Signed in as</small>
                                <strong class="d-block text-truncate text-primary">${sessionScope.email}</strong>
                            </li>
                            <li><a class="dropdown-item py-2 d-flex align-items-center gap-2" href="${pageContext.request.contextPath}/profile"><i class="bi bi-person-gear"></i> Account Settings</a></li>
                            <c:if test="${sessionScope.role == 'SUPER_ADMIN'}">
                                <li><a class="dropdown-item py-2 d-flex align-items-center gap-2" href="${pageContext.request.contextPath}/accounts"><i class="bi bi-people"></i> Cashier Management</a></li>
                                <li><a class="dropdown-item py-2 d-flex align-items-center gap-2" href="${pageContext.request.contextPath}/settings"><i class="bi bi-gear"></i> System Settings</a></li>
                            </c:if>
                            <li><hr class="dropdown-divider my-1"></li>
                            <li><a class="dropdown-item py-2 d-flex align-items-center gap-2 text-danger" href="${pageContext.request.contextPath}/logout"><i class="bi bi-box-arrow-right"></i> Sign Out</a></li>
                        </ul>
                    </div>
                </div>
            </nav>
            
            <!-- Toast container injection -->
            <%@ include file="toasts.jsp" %>
