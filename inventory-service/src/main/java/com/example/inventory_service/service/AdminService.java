package com.example.inventory_service.service;

import com.example.inventory_service.dto.SubscriptionCountResponse;
import com.example.inventory_service.model.SubscriptionType;
import com.example.inventory_service.repository.DealerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * Service for admin operations
 * Note: This returns overall counts (across all tenants) as per requirements
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final DealerRepository dealerRepository;

    /**
     * Get dealer counts by subscription type (overall, across all tenants)
     */
    @Transactional(readOnly = true)
    public SubscriptionCountResponse getDealerCountsBySubscription() {
        Map<SubscriptionType, Long> counts = new HashMap<>();
        
        for (SubscriptionType type : SubscriptionType.values()) {
            Long count = dealerRepository.countBySubscriptionType(type);
            counts.put(type, count != null ? count : 0L);
        }
        
        log.info("Retrieved dealer counts by subscription: {}", counts);
        
        return SubscriptionCountResponse.builder()
                .counts(counts)
                .build();
    }
}

