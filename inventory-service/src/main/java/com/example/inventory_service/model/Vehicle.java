package com.example.inventory_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Entity representing a Vehicle
 * Multi-tenant: each vehicle belongs to a tenant and is associated with a dealer
 */
@Entity
@Table(name = "vehicles", indexes = {
    @Index(name = "idx_vehicle_tenant", columnList = "tenantId"),
    @Index(name = "idx_vehicle_tenant_id", columnList = "tenantId,id"),
    @Index(name = "idx_vehicle_dealer", columnList = "dealerId")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dealerId", nullable = false)
    private Dealer dealer;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleStatus status;
}

