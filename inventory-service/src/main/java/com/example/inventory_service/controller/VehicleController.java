package com.example.inventory_service.controller;

import com.example.inventory_service.dto.VehicleRequest;
import com.example.inventory_service.dto.VehicleResponse;
import com.example.inventory_service.dto.PageResponse;
import com.example.inventory_service.model.SubscriptionType;
import com.example.inventory_service.model.VehicleStatus;
import com.example.inventory_service.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * REST controller for vehicle operations
 * All operations are tenant-scoped via X-Tenant-Id header
 */
@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    /**
     * Create a new vehicle
     * POST /vehicles
     */
    @PostMapping
    public ResponseEntity<VehicleResponse> createVehicle(@Valid @RequestBody VehicleRequest request) {
        VehicleResponse response = vehicleService.createVehicle(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get vehicle by ID
     * GET /vehicles/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicleById(@PathVariable UUID id) {
        VehicleResponse response = vehicleService.getVehicleById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * List vehicles with optional filters, pagination and sorting
     * GET /vehicles?model=Toyota&status=AVAILABLE&priceMin=10000&priceMax=50000&subscription=PREMIUM&page=0&size=10&sortBy=price&sortDir=asc
     */
    @GetMapping
    public ResponseEntity<PageResponse<VehicleResponse>> listVehicles(
            @RequestParam(required = false) String model,
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) BigDecimal priceMin,
            @RequestParam(required = false) BigDecimal priceMax,
            @RequestParam(required = false) SubscriptionType subscription,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir
    ) {
        PageResponse<VehicleResponse> response = vehicleService.listVehicles(
                model, status, priceMin, priceMax, subscription, page, size, sortBy, sortDir
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Update vehicle
     * PATCH /vehicles/{id}
     */
    @PatchMapping("/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            @PathVariable UUID id,
            @Valid @RequestBody VehicleRequest request
    ) {
        VehicleResponse response = vehicleService.updateVehicle(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete vehicle
     * DELETE /vehicles/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable UUID id) {
        vehicleService.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }
}

