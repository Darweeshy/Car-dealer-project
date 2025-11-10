package com.example.payment_service.dto;

import com.example.payment_service.model.PaymentMethod;
import com.example.payment_service.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for payment transaction response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {
    private UUID id;
    private String tenantId;
    private UUID dealerId;
    private BigDecimal amount;
    private PaymentMethod method;
    private PaymentStatus status;
    private String requestId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

