package com.example.inventory_service.controller;

import com.example.inventory_service.dto.SubscriptionCountResponse;
import com.example.inventory_service.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin REST controller
 * Requires ROLE_GLOBAL_ADMIN authentication
 * 
 * Note: The counts returned are overall (across all tenants), not per-tenant
 */
@RestController
@RequestMapping("/admin/dealers")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    /**
     * Get dealer counts by subscription type (overall, across all tenants)
     * GET /admin/dealers/countBySubscription
     * 
     * Returns: {BASIC: n, PREMIUM: n}
     */
    @GetMapping("/countBySubscription")
    public ResponseEntity<SubscriptionCountResponse> getDealerCountsBySubscription() {
        SubscriptionCountResponse response = adminService.getDealerCountsBySubscription();
        return ResponseEntity.ok(response);
    }
}

