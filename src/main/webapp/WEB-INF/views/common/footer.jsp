<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
        </div> <!-- End of content -->
    </div> <!-- End of wrapper -->

    <!-- Bootstrap 5 Bundle JS (Includes Popper) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

    <!-- Theme, Sidebar, and Toast Scripts -->
    <script>
        document.addEventListener("DOMContentLoaded", function() {
            // ==========================================
            // 1. Sidebar Toggle Logic
            // ==========================================
            const sidebar = document.getElementById('sidebar');
            const content = document.getElementById('content');
            const sidebarCollapseBtn = document.getElementById('sidebarCollapse');
            
            if (sidebarCollapseBtn) {
                sidebarCollapseBtn.addEventListener('click', function () {
                    sidebar.classList.toggle('active');
                    content.classList.toggle('active');
                });
            }

            // ==========================================
            // 2. Light / Dark Theme Toggle
            // ==========================================
            const themeToggleBtn = document.getElementById('themeToggle');
            const themeIcon = document.getElementById('themeIcon');
            
            function updateThemeIcon(theme) {
                if (themeIcon) {
                    if (theme === 'dark') {
                        themeIcon.className = 'bi bi-sun-fill';
                        themeIcon.style.color = '#f59e0b'; // Amber sun
                    } else {
                        themeIcon.className = 'bi bi-moon-stars-fill';
                        themeIcon.style.color = '#475569'; // Slate moon
                    }
                }
            }

            // Initial icon state
            const currentTheme = document.documentElement.getAttribute('data-theme') || 'light';
            updateThemeIcon(currentTheme);

            if (themeToggleBtn) {
                themeToggleBtn.addEventListener('click', function() {
                    const theme = document.documentElement.getAttribute('data-theme');
                    const nextTheme = theme === 'dark' ? 'light' : 'dark';
                    
                    document.documentElement.setAttribute('data-theme', nextTheme);
                    localStorage.setItem('theme', nextTheme);
                    updateThemeIcon(nextTheme);
                });
            }

            // ==========================================
            // 3. Post-Redirect Toast Alerts (JSTL Session scope)
            // ==========================================
            <% 
                String toastMessage = (String) session.getAttribute("toastMessage");
                String toastType = (String) session.getAttribute("toastType");
                if (toastMessage != null) {
                    session.removeAttribute("toastMessage");
                    session.removeAttribute("toastType");
            %>
                showToast("<%= toastMessage %>", "<%= toastType != null ? toastType : "success" %>");
            <% 
                } 
            %>
        });

        // ==========================================
        // 4. Global Toast Notification Helper
        // ==========================================
        function showToast(message, type) {
            const toastEl = document.getElementById('appToast');
            if (!toastEl) return;

            const toastIcon = document.getElementById('toastIcon');
            const toastMessageEl = document.getElementById('toastMessage');

            // Reset classes
            toastIcon.className = '';
            toastEl.className = 'toast custom-toast align-items-center border-0';

            // Set color schemes and icons
            if (type === 'success') {
                toastIcon.className = 'bi bi-check-circle-fill text-success';
            } else if (type === 'danger' || type === 'error') {
                toastIcon.className = 'bi bi-exclamation-octagon-fill text-danger';
            } else if (type === 'warning') {
                toastIcon.className = 'bi bi-exclamation-triangle-fill text-warning';
            } else {
                toastIcon.className = 'bi bi-info-circle-fill text-info';
            }

            toastMessageEl.textContent = message;

            // Trigger Bootstrap Toast
            const toast = new bootstrap.Toast(toastEl);
            toast.show();
        }
    </script>
</body>
</html>
