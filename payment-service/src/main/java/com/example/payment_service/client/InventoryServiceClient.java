package com.example.payment_service.client;

import com.example.payment_service.dto.DealerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Feign client for Inventory Service
 * Used to validate dealer existence before creating payment transactions
 * Headers (Authorization and X-Tenant-Id) are automatically forwarded by FeignConfig
 */
@FeignClient(name = "inventory-service", path = "/dealers")
public interface InventoryServiceClient {

    /**
    * Get dealer by ID
     * JWT token and X-Tenant-Id header are automatically forwarded by FeignConfig interceptor
     */ 
    @GetMapping("/{id}")
    DealerResponse getDealerById(@PathVariable("id") UUID dealerId);
}

