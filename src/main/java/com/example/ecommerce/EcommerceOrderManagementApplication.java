package com.example.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the E-Commerce Order Management System.
 *
 * This is a layered, production-style Spring Boot REST API demonstrating:
 *  - JWT based authentication & role-based authorization
 *  - Clean separation of Controller / Service / Repository layers
 *  - DTOs with bean validation (never exposing entities directly)
 *  - Centralized exception handling
 *  - OpenAPI/Swagger documentation
 *  - Unit tested service layer
 */
@SpringBootApplication
public class EcommerceOrderManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceOrderManagementApplication.class, args);
    }
}
