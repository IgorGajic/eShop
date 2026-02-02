package com.example.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka Discovery Server
 * 
 * Service Registry where all microservices register themselves
 * Dashboard: http://localhost:8761
 * 
 * Features:
 * - Service registration
 * - Service discovery
 * - Health monitoring
 * - Load balancing support
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
