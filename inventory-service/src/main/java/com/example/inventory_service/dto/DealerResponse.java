package com.example.inventory_service.dto;

import com.example.inventory_service.model.SubscriptionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for dealer response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DealerResponse {
    private UUID id;
    private String tenantId;
    private String name;
    private String email;
    private SubscriptionType subscriptionType;
}

