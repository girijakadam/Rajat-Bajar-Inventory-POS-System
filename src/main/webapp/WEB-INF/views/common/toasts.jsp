<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!-- Bootstrap Toast Container -->
<div class="toast-container">
    <div id="appToast" class="toast custom-toast align-items-center border-0" role="alert" aria-live="assertive" aria-atomic="true" data-bs-delay="4000">
        <div class="d-flex">
            <div class="toast-body d-flex align-items-center gap-2">
                <i class="" id="toastIcon" style="font-size: 1.15rem;"></i>
                <span id="toastMessage" class="fw-medium">Notification message</span>
            </div>
            <button type="button" class="btn-close me-2 m-auto" data-bs-dismiss="toast" aria-label="Close" style="filter: var(--text-primary);"></button>
        </div>
    </div>
</div>
