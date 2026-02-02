package com.example.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway - Single Entry Point for eShop Microservices
 * Responsibilities:
 * - Request routing to appropriate microservices
 * - Load balancing
 * - JWT authentication & authorization
 * - Rate limiting
 * - CORS handling
 * - Circuit breaking
 * Port: 8080
 * All client requests go through this gateway
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
