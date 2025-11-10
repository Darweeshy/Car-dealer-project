package com.example.payment_service.service;

import com.example.payment_service.client.InventoryServiceClient;
import com.example.payment_service.dto.DealerResponse;
import com.example.payment_service.dto.PaymentInitiateRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.exception.ResourceNotFoundException;
import com.example.payment_service.exception.TenantException;
import com.example.payment_service.model.PaymentStatus;
import com.example.payment_service.model.PaymentTransaction;
import com.example.payment_service.repository.PaymentTransactionRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing payment transactions with tenant isolation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final InventoryServiceClient inventoryServiceClient;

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
     * Initiate a payment transaction
     * Supports idempotency via Idempotency-Key header
     * Validates dealer existence via Inventory Service
     */
    @Transactional
    public PaymentResponse initiatePayment(PaymentInitiateRequest request, String idempotencyKey) {
        String tenantId = getTenantId();
        
        // Check idempotency: if requestId exists, return existing transaction
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            PaymentTransaction existing = paymentTransactionRepository.findByRequestId(idempotencyKey)
                    .orElse(null);
            if (existing != null) {
                // Verify tenant matches
                if (!existing.getTenantId().equals(tenantId)) {
                    throw new TenantException("Cross-tenant access forbidden");
                }
                log.info("Idempotent request detected for requestId: {}, returning existing transaction: {}", 
                        idempotencyKey, existing.getId());
                return mapToResponse(existing);
            }
        }

        // Validate dealer exists via Inventory Service
        // FeignConfig interceptor automatically forwards JWT token and X-Tenant-Id header
        try {
            DealerResponse dealer = inventoryServiceClient.getDealerById(request.getDealerId());
            
            // Verify dealer belongs to the same tenant
            if (!dealer.getTenantId().equals(tenantId)) {
                throw new TenantException("Dealer does not belong to the current tenant");
            }
            
            log.info("Dealer validated: {} for tenant {}", dealer.getId(), tenantId);
        } catch (FeignException.NotFound e) {
            log.warn("Dealer not found: {} for tenant {}", request.getDealerId(), tenantId);
            throw new ResourceNotFoundException("Dealer not found with id: " + request.getDealerId());
        } catch (FeignException e) {
            log.error("Error calling Inventory Service: {}", e.getMessage());
            throw new RuntimeException("Failed to validate dealer: " + e.getMessage());
        }

        // Generate requestId if not provided
        String requestId = idempotencyKey != null && !idempotencyKey.isBlank() 
                ? idempotencyKey 
                : UUID.randomUUID().toString();

        // Create transaction with PENDING status
        PaymentTransaction transaction = PaymentTransaction.builder()
                .tenantId(tenantId)
                .dealerId(request.getDealerId())
                .amount(request.getAmount())
                .method(request.getMethod())
                .status(PaymentStatus.PENDING)
                .requestId(requestId)
                .build();

        transaction = paymentTransactionRepository.save(transaction);
        log.info("Created payment transaction {} for tenant {} with requestId: {}", 
                transaction.getId(), tenantId, requestId);

        // Schedule async completion
        completePaymentAsync(transaction.getId());

        return mapToResponse(transaction);
    }

    /**
     * Get transaction by ID (tenant-scoped)
     */
    @Transactional(readOnly = true)
    public PaymentResponse getTransactionById(UUID id) {
        String tenantId = getTenantId();
        
        PaymentTransaction transaction = paymentTransactionRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment transaction not found with id: " + id));
        
        return mapToResponse(transaction);
    }

    /**
     * Async method to complete payment (PENDING -> SUCCESS)
     * Simulates payment gateway processing (~5 seconds delay)
     */
    @Async
    public void completePaymentAsync(UUID transactionId) {
        try {
            // Wait ~5 seconds to simulate payment processing
            Thread.sleep(5000);
            
            // Update transaction status to SUCCESS
            paymentTransactionRepository.findById(transactionId).ifPresent(transaction -> {
                transaction.setStatus(PaymentStatus.SUCCESS);
                paymentTransactionRepository.save(transaction);
                log.info("Payment transaction {} completed successfully for tenant {}", 
                        transactionId, transaction.getTenantId());
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Payment completion interrupted for transaction: {}", transactionId);
        } catch (Exception e) {
            log.error("Error completing payment for transaction: {}", transactionId, e);
        }
    }

    /**
     * Scheduled task to process pending transactions
     * This is a backup mechanism in case async completion fails
     */
    @Scheduled(fixedDelay = 10000) // Run every 10 seconds
    @Transactional
    public void processPendingTransactions() {
        List<PaymentTransaction> pendingTransactions = paymentTransactionRepository.findAll()
                .stream()
                .filter(t -> t.getStatus() == PaymentStatus.PENDING)
                .filter(t -> t.getCreatedAt().isBefore(java.time.LocalDateTime.now().minusSeconds(5)))
                .toList();

        for (PaymentTransaction transaction : pendingTransactions) {
            transaction.setStatus(PaymentStatus.SUCCESS);
            paymentTransactionRepository.save(transaction);
            log.info("Scheduled task completed payment transaction: {}", transaction.getId());
        }
    }


    /**
     * Map entity to DTO
     */
    private PaymentResponse mapToResponse(PaymentTransaction transaction) {
        return PaymentResponse.builder()
                .id(transaction.getId())
                .tenantId(transaction.getTenantId())
                .dealerId(transaction.getDealerId())
                .amount(transaction.getAmount())
                .method(transaction.getMethod())
                .status(transaction.getStatus())
                .requestId(transaction.getRequestId())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }
}

