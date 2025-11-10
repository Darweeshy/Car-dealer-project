package com.example.payment_service.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign client configuration
 * Automatically forwards JWT token and X-Tenant-Id header to Inventory Service
 */
@Configuration
@Slf4j
public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                ServletRequestAttributes attributes = 
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                
                if (attributes != null) {
                    var request = attributes.getRequest();
                    
                    // Forward Authorization header (JWT token)
                    String authorization = request.getHeader("Authorization");
                    if (authorization != null) {
                        template.header("Authorization", authorization);
                    }
                    
                    // Forward X-Tenant-Id header
                    String tenantId = request.getHeader("X-Tenant-Id");
                    if (tenantId != null) {
                        template.header("X-Tenant-Id", tenantId);
                    }
                }
            }
        };
    }
}

