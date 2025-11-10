package com.example.inventory_service.service;

import com.example.inventory_service.dto.DealerRequest;
import com.example.inventory_service.dto.DealerResponse;
import com.example.inventory_service.dto.PageResponse;
import com.example.inventory_service.exception.ResourceNotFoundException;
import com.example.inventory_service.exception.TenantException;
import com.example.inventory_service.model.Dealer;
import com.example.inventory_service.repository.DealerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing dealers with tenant isolation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DealerService {

    private final DealerRepository dealerRepository;

    /**
     * Get tenant ID from context
     * Throws exception if missing
     */
    private String getTenantId() {
        String tenantId = TenantContext.getTenantId();
        if (tenantId == null || tenantId.isBlank()) {
            throw new TenantException("Missing X-Tenant-Id header");
        }
        return tenantId;
    }

    /**
     * Create a new dealer for the current tenant
     */
    @Transactional
    public DealerResponse createDealer(DealerRequest request) {
        String tenantId = getTenantId();
        
        Dealer dealer = Dealer.builder()
                .tenantId(tenantId)
                .name(request.getName())
                .email(request.getEmail())
                .subscriptionType(request.getSubscriptionType())
                .build();
        
        dealer = dealerRepository.save(dealer);
        log.info("Created dealer {} for tenant {}", dealer.getId(), tenantId);
        
        return mapToResponse(dealer);
    }

    /**
     * Get dealer by ID (tenant-scoped)
     */
    @Transactional(readOnly = true)
    public DealerResponse getDealerById(UUID id) {
        String tenantId = getTenantId();
        
        Dealer dealer = dealerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + id));
        
        return mapToResponse(dealer);
    }

    /**
     * List dealers with pagination and sorting (tenant-scoped)
     */
    @Transactional(readOnly = true)
    public PageResponse<DealerResponse> listDealers(int page, int size, String sortBy, String sortDir) {
        String tenantId = getTenantId();
        
        Sort sort = sortDir != null && sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy != null ? sortBy : "name").descending()
                : Sort.by(sortBy != null ? sortBy : "name").ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Dealer> dealerPage = dealerRepository.findByTenantId(tenantId, pageable);
        
        return PageResponse.<DealerResponse>builder()
                .content(dealerPage.getContent().stream().map(this::mapToResponse).toList())
                .page(dealerPage.getNumber())
                .size(dealerPage.getSize())
                .totalElements(dealerPage.getTotalElements())
                .totalPages(dealerPage.getTotalPages())
                .first(dealerPage.isFirst())
                .last(dealerPage.isLast())
                .build();
    }

    /**
     * Update dealer (tenant-scoped)
     */
    @Transactional
    public DealerResponse updateDealer(UUID id, DealerRequest request) {
        String tenantId = getTenantId();
        
        Dealer dealer = dealerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + id));
        
        dealer.setName(request.getName());
        dealer.setEmail(request.getEmail());
        dealer.setSubscriptionType(request.getSubscriptionType());
        
        dealer = dealerRepository.save(dealer);
        log.info("Updated dealer {} for tenant {}", dealer.getId(), tenantId);
        
        return mapToResponse(dealer);
    }

    /**
     * Delete dealer (tenant-scoped)
     */
    @Transactional
    public void deleteDealer(UUID id) {
        String tenantId = getTenantId();
        
        Dealer dealer = dealerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + id));
        
        dealerRepository.delete(dealer);
        log.info("Deleted dealer {} for tenant {}", id, tenantId);
    }

    /**
     * Map entity to response DTO
     */
    private DealerResponse mapToResponse(Dealer dealer) {
        return DealerResponse.builder()
                .id(dealer.getId())
                .tenantId(dealer.getTenantId())
                .name(dealer.getName())
                .email(dealer.getEmail())
                .subscriptionType(dealer.getSubscriptionType())
                .build();
    }
}

