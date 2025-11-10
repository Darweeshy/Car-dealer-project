package com.example.inventory_service.dto;

import com.example.inventory_service.model.VehicleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for vehicle response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponse {
    private UUID id;
    private String tenantId;
    private UUID dealerId;
    private String dealerName;
    private String model;
    private BigDecimal price;
    private VehicleStatus status;
}

