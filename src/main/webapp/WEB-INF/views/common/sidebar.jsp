<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<div id="sidebar">
    <div class="sidebar-header d-flex align-items-center justify-content-center flex-column gap-1">
        <div class="rounded-circle bg-white text-indigo d-flex align-items-center justify-content-center mb-2 shadow-sm" style="width: 48px; height: 48px; background: #ffffff !important; color: var(--primary) !important;">
            <i class="bi bi-cart4 fs-2"></i>
        </div>
        <h5 class="mb-0 fw-bold tracking-wide text-white" style="font-family: var(--font-heading);">RAJAT BAJAR</h5>
        
        <!-- Distinct Role Badge in Sidebar Header -->
        <c:choose>
            <c:when test="${sessionScope.role == 'SUPER_ADMIN'}">
                <span class="badge bg-warning text-dark fw-bold px-2 py-1 mt-1" style="font-size: 0.7rem; letter-spacing: 0.5px;">
                    <i class="bi bi-shield-fill-check me-1"></i>SUPER ADMIN
                </span>
            </c:when>
            <c:otherwise>
                <span class="badge bg-info-subtle text-info fw-bold px-2 py-1 mt-1" style="font-size: 0.7rem; letter-spacing: 0.5px;">
                    <i class="bi bi-calculator me-1"></i>CASHIER
                </span>
            </c:otherwise>
        </c:choose>
    </div>

    <ul class="list-unstyled components">
        
        <c:choose>
            <%-- ======================================================== --%>
            <%-- 1. SUPER ADMIN NAVIGATION (UNRESTRICTED SYSTEM CONTROL)  --%>
            <%-- ======================================================== --%>
            <c:when test="${sessionScope.role == 'SUPER_ADMIN'}">
                
                <li class="sidebar-section-title px-3 pt-2 pb-1 text-uppercase text-secondary fw-bold" style="font-size: 0.68rem; letter-spacing: 1px;">Overview</li>
                
                <!-- Dashboard -->
                <li class="${activePage == 'dashboard' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/dashboard">
                        <i class="bi bi-speedometer2"></i>
                        <span>System Dashboard</span>
                    </a>
                </li>

                <li class="sidebar-section-title px-3 pt-3 pb-1 text-uppercase text-secondary fw-bold" style="font-size: 0.68rem; letter-spacing: 1px;">Product & Inventory</li>

                <!-- Products -->
                <li class="${activePage == 'products' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/products">
                        <i class="bi bi-box-seam"></i>
                        <span>Products Catalog</span>
                    </a>
                </li>

                <!-- Categories -->
                <li class="${activePage == 'categories' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/categories">
                        <i class="bi bi-tags"></i>
                        <span>Categories</span>
                    </a>
                </li>

                <!-- Suppliers -->
                <li class="${activePage == 'suppliers' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/suppliers">
                        <i class="bi bi-truck"></i>
                        <span>Suppliers</span>
                    </a>
                </li>

                <!-- Inventory Log -->
                <li class="${activePage == 'inventory' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/inventory">
                        <i class="bi bi-journal-text"></i>
                        <span>Stock & Inventory</span>
                    </a>
                </li>

                <li class="sidebar-section-title px-3 pt-3 pb-1 text-uppercase text-secondary fw-bold" style="font-size: 0.68rem; letter-spacing: 1px;">Sales & Billing</li>

                <!-- POS Billing / Sales -->
                <li class="${activePage == 'sales' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/sales">
                        <i class="bi bi-receipt"></i>
                        <span>POS Billing Terminal</span>
                    </a>
                </li>

                <!-- Reports -->
                <li class="${activePage == 'reports' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/reports">
                        <i class="bi bi-bar-chart-line"></i>
                        <span>Sales Analytics</span>
                    </a>
                </li>

                <!-- Customers -->
                <li class="${activePage == 'customers' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/customers">
                        <i class="bi bi-people"></i>
                        <span>Customers</span>
                    </a>
                </li>

                <li class="sidebar-section-title px-3 pt-3 pb-1 text-uppercase text-secondary fw-bold" style="font-size: 0.68rem; letter-spacing: 1px;">Administration & Security</li>

                <!-- Cashier Management -->
                <li class="${activePage == 'accounts' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/accounts">
                        <i class="bi bi-person-lines-fill"></i>
                        <span>Cashier Management</span>
                    </a>
                </li>

                <!-- System and Privacy Settings -->
                <li class="${activePage == 'settings' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/settings">
                        <i class="bi bi-gear-fill"></i>
                        <span>System & Privacy</span>
                    </a>
                </li>

                <!-- Audit Logs -->
                <li class="${activePage == 'audit' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/audit">
                        <i class="bi bi-shield-check"></i>
                        <span>Audit & Security Logs</span>
                    </a>
                </li>

                <!-- Database Backup -->
                <li class="${activePage == 'backup' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/backup">
                        <i class="bi bi-database-gear"></i>
                        <span>Database Backup</span>
                    </a>
                </li>

                <!-- Account Settings -->
                <li class="${activePage == 'profile' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/profile">
                        <i class="bi bi-person-gear"></i>
                        <span>My Profile</span>
                    </a>
                </li>

            </c:when>

            <%-- ======================================================== --%>
            <%-- 2. CASHIER NAVIGATION (RESTRICTED TO POS BILLING & INVOICING) --%>
            <%-- ======================================================== --%>
            <c:otherwise>
                
                <li class="sidebar-section-title px-3 pt-2 pb-1 text-uppercase text-secondary fw-bold" style="font-size: 0.68rem; letter-spacing: 1px;">Cashier Operations</li>

                <!-- Cashier Dashboard -->
                <li class="${activePage == 'dashboard' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/dashboard">
                        <i class="bi bi-speedometer2"></i>
                        <span>Cashier Dashboard</span>
                    </a>
                </li>

                <!-- POS Billing / Sales Terminal -->
                <li class="${activePage == 'sales' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/sales">
                        <i class="bi bi-receipt"></i>
                        <span>POS Billing Terminal</span>
                    </a>
                </li>

                <!-- Customers Directory -->
                <li class="${activePage == 'customers' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/customers">
                        <i class="bi bi-people"></i>
                        <span>Customer Directory</span>
                    </a>
                </li>

                <li class="sidebar-section-title px-3 pt-3 pb-1 text-uppercase text-secondary fw-bold" style="font-size: 0.68rem; letter-spacing: 1px;">Account</li>

                <!-- Cashier Profile -->
                <li class="${activePage == 'profile' ? 'active' : ''}">
                    <a href="${pageContext.request.contextPath}/profile">
                        <i class="bi bi-person-gear"></i>
                        <span>My Profile & Password</span>
                    </a>
                </li>

            </c:otherwise>
        </c:choose>

        <hr style="border-color: rgba(255,255,255,0.1); margin: 15px 15px;" />

        <!-- Logout -->
        <li>
            <a href="${pageContext.request.contextPath}/logout" class="text-danger-emphasis">
                <i class="bi bi-box-arrow-left text-danger"></i>
                <span class="text-danger fw-semibold">Sign Out</span>
            </a>
        </li>
    </ul>
</div>
