package com.example.inventory_service.repository;

import com.example.inventory_service.model.SubscriptionType;
import com.example.inventory_service.model.Vehicle;
import com.example.inventory_service.model.VehicleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Vehicle entity
 * All queries are tenant-scoped
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {
    
    Optional<Vehicle> findByIdAndTenantId(UUID id, String tenantId);
    
    Page<Vehicle> findByTenantId(String tenantId, Pageable pageable);
    
    @Query(value = "SELECT * FROM vehicles v WHERE v.tenant_id = :tenantId " +
           "AND (:model IS NULL OR LOWER(v.model) LIKE LOWER('%' || :model || '%')) " +
           "AND (:status IS NULL OR v.status = CAST(:status AS text)) " +
           "AND (:priceMin IS NULL OR v.price >= :priceMin) " +
           "AND (:priceMax IS NULL OR v.price <= :priceMax)",
           nativeQuery = true,
           countQuery = "SELECT COUNT(*) FROM vehicles v WHERE v.tenant_id = :tenantId " +
                   "AND (:model IS NULL OR LOWER(v.model) LIKE LOWER('%' || :model || '%')) " +
                   "AND (:status IS NULL OR v.status = CAST(:status AS text)) " +
                   "AND (:priceMin IS NULL OR v.price >= :priceMin) " +
                   "AND (:priceMax IS NULL OR v.price <= :priceMax)")
    Page<Vehicle> findByTenantIdWithFilters(
            @Param("tenantId") String tenantId,
            @Param("model") String model,
            @Param("status") String status,
            @Param("priceMin") BigDecimal priceMin,
            @Param("priceMax") BigDecimal priceMax,
            Pageable pageable
    );
    
    @Query("SELECT v FROM Vehicle v WHERE v.tenantId = :tenantId " +
           "AND v.dealer.subscriptionType = :subscriptionType")
    Page<Vehicle> findByTenantIdAndDealerSubscriptionType(
            @Param("tenantId") String tenantId,
            @Param("subscriptionType") SubscriptionType subscriptionType,
            Pageable pageable
    );
}

