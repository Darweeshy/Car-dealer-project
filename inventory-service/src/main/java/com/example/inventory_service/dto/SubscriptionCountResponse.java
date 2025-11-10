package com.example.inventory_service.dto;

import com.example.inventory_service.model.SubscriptionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO for admin subscription count response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionCountResponse {
    private Map<SubscriptionType, Long> counts;
}

