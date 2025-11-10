package com.example.inventory_service.service;

import com.example.inventory_service.dto.VehicleRequest;
import com.example.inventory_service.dto.VehicleResponse;
import com.example.inventory_service.dto.PageResponse;
import com.example.inventory_service.exception.ResourceNotFoundException;
import com.example.inventory_service.exception.TenantException;
import com.example.inventory_service.model.Dealer;
import com.example.inventory_service.model.SubscriptionType;
import com.example.inventory_service.model.Vehicle;
import com.example.inventory_service.model.VehicleStatus;
import com.example.inventory_service.repository.DealerRepository;
import com.example.inventory_service.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Service for managing vehicles with tenant isolation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleService {

    private final VehicleRepository vehicleRepository;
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
     * Create a new vehicle for the current tenant
     */
    @Transactional
    public VehicleResponse createVehicle(VehicleRequest request) {
        String tenantId = getTenantId();
        
        // Verify dealer exists and belongs to the same tenant
        Dealer dealer = dealerRepository.findByIdAndTenantId(request.getDealerId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + request.getDealerId()));
        
        Vehicle vehicle = Vehicle.builder()
                .tenantId(tenantId)
                .dealer(dealer)
                .model(request.getModel())
                .price(request.getPrice())
                .status(request.getStatus())
                .build();
        
        vehicle = vehicleRepository.save(vehicle);
        log.info("Created vehicle {} for tenant {}", vehicle.getId(), tenantId);
        
        return mapToResponse(vehicle);
    }

    /**
     * Get vehicle by ID (tenant-scoped)
     */
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(UUID id) {
        String tenantId = getTenantId();
        
        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        
        return mapToResponse(vehicle);
    }

    /**
     * List vehicles with optional filters, pagination and sorting (tenant-scoped)
     */
    @Transactional(readOnly = true)
    public PageResponse<VehicleResponse> listVehicles(
            String model,
            VehicleStatus status,
            BigDecimal priceMin,
            BigDecimal priceMax,
            SubscriptionType subscription,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        String tenantId = getTenantId();
        
        Sort sort = sortDir != null && sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy != null ? sortBy : "model").descending()
                : Sort.by(sortBy != null ? sortBy : "model").ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Vehicle> vehiclePage;
        
        // If subscription filter is provided, use special query
        if (subscription != null) {
            vehiclePage = vehicleRepository.findByTenantIdAndDealerSubscriptionType(tenantId, subscription, pageable);
        } else {
            // Convert enum to string for native query
            String statusStr = status != null ? status.name() : null;
            vehiclePage = vehicleRepository.findByTenantIdWithFilters(
                    tenantId, model, statusStr, priceMin, priceMax, pageable
            );
        }
        
        return PageResponse.<VehicleResponse>builder()
                .content(vehiclePage.getContent().stream().map(this::mapToResponse).toList())
                .page(vehiclePage.getNumber())
                .size(vehiclePage.getSize())
                .totalElements(vehiclePage.getTotalElements())
                .totalPages(vehiclePage.getTotalPages())
                .first(vehiclePage.isFirst())
                .last(vehiclePage.isLast())
                .build();
    }

    /**
     * Update vehicle (tenant-scoped)
     */
    @Transactional
    public VehicleResponse updateVehicle(UUID id, VehicleRequest request) {
        String tenantId = getTenantId();
        
        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        
        // If dealer is being changed, verify it belongs to the same tenant
        if (!vehicle.getDealer().getId().equals(request.getDealerId())) {
            Dealer dealer = dealerRepository.findByIdAndTenantId(request.getDealerId(), tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + request.getDealerId()));
            vehicle.setDealer(dealer);
        }
        
        vehicle.setModel(request.getModel());
        vehicle.setPrice(request.getPrice());
        vehicle.setStatus(request.getStatus());
        
        vehicle = vehicleRepository.save(vehicle);
        log.info("Updated vehicle {} for tenant {}", vehicle.getId(), tenantId);
        
        return mapToResponse(vehicle);
    }

    /**
     * Delete vehicle (tenant-scoped)
     */
    @Transactional
    public void deleteVehicle(UUID id) {
        String tenantId = getTenantId();
        
        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        
        vehicleRepository.delete(vehicle);
        log.info("Deleted vehicle {} for tenant {}", id, tenantId);
    }

    /**
     * Map entity to response DTO
     */
    private VehicleResponse mapToResponse(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .tenantId(vehicle.getTenantId())
                .dealerId(vehicle.getDealer().getId())
                .dealerName(vehicle.getDealer().getName())
                .model(vehicle.getModel())
                .price(vehicle.getPrice())
                .status(vehicle.getStatus())
                .build();
    }
}

