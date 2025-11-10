package com.example.inventory_service.repository;

import com.example.inventory_service.model.Dealer;
import com.example.inventory_service.model.SubscriptionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Dealer entity
 * All queries are tenant-scoped
 */
@Repository
public interface DealerRepository extends JpaRepository<Dealer, UUID> {
    
    Optional<Dealer> findByIdAndTenantId(UUID id, String tenantId);
    
    Page<Dealer> findByTenantId(String tenantId, Pageable pageable);
    
    @Query("SELECT COUNT(d) FROM Dealer d WHERE d.subscriptionType = :subscriptionType")
    Long countBySubscriptionType(@Param("subscriptionType") SubscriptionType subscriptionType);
    
    @Query("SELECT COUNT(d) FROM Dealer d WHERE d.tenantId = :tenantId AND d.subscriptionType = :subscriptionType")
    Long countByTenantIdAndSubscriptionType(@Param("tenantId") String tenantId, 
                                             @Param("subscriptionType") SubscriptionType subscriptionType);
}

