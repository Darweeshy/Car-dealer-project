package com.example.inventory_service.exception;

/**
 * Exception thrown for tenant-related errors (missing tenant, cross-tenant access)
 */
public class TenantException extends RuntimeException {
    public TenantException(String message) {
        super(message);
    }
}

