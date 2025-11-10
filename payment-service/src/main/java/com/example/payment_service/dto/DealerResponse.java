package com.example.payment_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for dealer response from Inventory Service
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
    private String subscriptionType;
}

