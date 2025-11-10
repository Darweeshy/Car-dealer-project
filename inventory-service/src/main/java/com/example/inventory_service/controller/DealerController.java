package com.example.inventory_service.controller;

import com.example.inventory_service.dto.DealerRequest;
import com.example.inventory_service.dto.DealerResponse;
import com.example.inventory_service.dto.PageResponse;
import com.example.inventory_service.service.DealerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for dealer operations
 * All operations are tenant-scoped via X-Tenant-Id header
 */
@RestController
@RequestMapping("/dealers")
@RequiredArgsConstructor
public class DealerController {

    private final DealerService dealerService;

    /**
     * Create a new dealer
     * POST /dealers
     */
    @PostMapping
    public ResponseEntity<DealerResponse> createDealer(@Valid @RequestBody DealerRequest request) {
        DealerResponse response = dealerService.createDealer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get dealer by ID
     * GET /dealers/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<DealerResponse> getDealerById(@PathVariable UUID id) {
        DealerResponse response = dealerService.getDealerById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * List dealers with pagination and sorting
     * GET /dealers?page=0&size=10&sortBy=name&sortDir=asc
     */
    @GetMapping
    public ResponseEntity<PageResponse<DealerResponse>> listDealers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir
    ) {
        PageResponse<DealerResponse> response = dealerService.listDealers(page, size, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }

    /**
     * Update dealer
     * PATCH /dealers/{id}
     */
    @PatchMapping("/{id}")
    public ResponseEntity<DealerResponse> updateDealer(
            @PathVariable UUID id,
            @Valid @RequestBody DealerRequest request
    ) {
        DealerResponse response = dealerService.updateDealer(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete dealer
     * DELETE /dealers/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDealer(@PathVariable UUID id) {
        dealerService.deleteDealer(id);
        return ResponseEntity.noContent().build();
    }
}

