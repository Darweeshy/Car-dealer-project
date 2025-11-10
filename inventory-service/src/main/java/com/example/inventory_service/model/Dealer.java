package com.example.inventory_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Entity representing a Dealer
 * Multi-tenant: each dealer belongs to a tenant
 */
@Entity
@Table(name = "dealers", indexes = {
    @Index(name = "idx_dealer_tenant", columnList = "tenantId"),
    @Index(name = "idx_dealer_tenant_id", columnList = "tenantId,id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Dealer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String tenantId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionType subscriptionType;
}

