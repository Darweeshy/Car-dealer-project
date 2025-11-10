package com.example.inventory_service.config;

import com.example.inventory_service.service.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor to extract and validate X-Tenant-Id header
 * Sets tenant context for the current request
 */
@Component
@Slf4j
public class TenantInterceptor implements HandlerInterceptor {

    private static final String TENANT_HEADER = "X-Tenant-Id";

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        // Skip tenant validation for admin endpoints (they have their own security)
        String path = request.getRequestURI();
        if (path.startsWith("/admin/")) {
            return true;
        }

        String tenantId = request.getHeader(TENANT_HEADER);
        
        if (tenantId == null || tenantId.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            try {
                response.getWriter().write("{\"error\":\"Missing X-Tenant-Id header\"}");
                response.setContentType("application/json");
            } catch (Exception e) {
                log.error("Error writing response", e);
            }
            return false;
        }

        // Set tenant context
        TenantContext.setTenantId(tenantId.trim());
        log.debug("Set tenant context: {}", tenantId);
        
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, @Nullable Exception ex) {
        // Clear tenant context after request completion
        TenantContext.clear();
    }
}

