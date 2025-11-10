package com.example.payment_service.controller;

import com.example.payment_service.dto.PaymentInitiateRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.service.PaymentService;
import com.example.payment_service.service.TenantContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for payment operations
 * All operations are tenant-scoped via X-Tenant-Id header
 * All endpoints require JWT authentication
 */
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Initiate a payment transaction
     * POST /api/payment/initiate
     * 
     * Headers:
     * - Authorization: Bearer <JWT_TOKEN> (required)
     * - X-Tenant-Id: <tenant_id> (required)
     * - Idempotency-Key: <unique_key> (optional, for idempotency)
     */
    @PostMapping("/initiate")
    public ResponseEntity<PaymentResponse> initiatePayment(
            @Valid @RequestBody PaymentInitiateRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        String tenantId = TenantContext.getTenantId();
        log.info("Initiating payment - tenantId: {}, dealerId: {}, amount: {}, method: {}, requestId: {}", 
                tenantId, request.getDealerId(), request.getAmount(), request.getMethod(), idempotencyKey);
        
        PaymentResponse response = paymentService.initiatePayment(request, idempotencyKey);
        
        log.info("Payment initiated successfully - tenantId: {}, transactionId: {}, requestId: {}", 
                tenantId, response.getId(), response.getRequestId());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get transaction status by ID
     * GET /api/payment/{id}
     * 
     * Headers:
     * - Authorization: Bearer <JWT_TOKEN> (required)
     * - X-Tenant-Id: <tenant_id> (required)
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getTransactionStatus(@PathVariable UUID id) {
        String tenantId = TenantContext.getTenantId();
        log.info("Getting transaction status - tenantId: {}, transactionId: {}", tenantId, id);
        
        PaymentResponse response = paymentService.getTransactionById(id);
        
        log.info("Transaction retrieved - tenantId: {}, transactionId: {}, requestId: {}, status: {}", 
                tenantId, response.getId(), response.getRequestId(), response.getStatus());
        
        return ResponseEntity.ok(response);
    }
}

