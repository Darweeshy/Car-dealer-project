package com.example.inventory_service.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * Standalone utility to generate JWT tokens for testing
 * 
 * Usage:
 *   java -cp target/classes:target/dependency/* com.example.inventory_service.util.JwtTokenGenerator
 * 
 * Or compile and run:
 *   javac -cp "path/to/jjwt-jars/*" JwtTokenGenerator.java
 *   java -cp ".:path/to/jjwt-jars/*" com.example.inventory_service.util.JwtTokenGenerator
 */
public class JwtTokenGenerator {

    public static void main(String[] args) {
        // JWT secret from application.properties
        String secret = "40YdjimkCfQ1l3xCzrOM8adLnCC3gptoPkqXDO+P2rk=";
        generateTokens(secret);
    }

    private static void generateTokens(String secret) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        long expirationTime = System.currentTimeMillis() + (24 * 60 * 60 * 1000); // 24 hours

        // Generate regular user token
        String userToken = Jwts.builder()
                .subject("user1")
                .claim("roles", List.of("ROLE_USER"))
                .issuedAt(new Date())
                .expiration(new Date(expirationTime))
                .signWith(key)
                .compact();

        // Generate admin token
        String adminToken = Jwts.builder()
                .subject("admin")
                .claim("roles", List.of("ROLE_GLOBAL_ADMIN"))
                .issuedAt(new Date())
                .expiration(new Date(expirationTime))
                .signWith(key)
                .compact();

        System.out.println("=".repeat(60));
        System.out.println("JWT TOKENS FOR TESTING");
        System.out.println("=".repeat(60));
        System.out.println("\nRegular User Token:");
        System.out.println(userToken);
        System.out.println("\nAdmin Token (ROLE_GLOBAL_ADMIN):");
        System.out.println(adminToken);
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Copy these tokens to your Postman environment variables:");
        System.out.println("  jwt_token = " + userToken);
        System.out.println("  admin_jwt_token = " + adminToken);
        System.out.println("=".repeat(60));
    }
}

