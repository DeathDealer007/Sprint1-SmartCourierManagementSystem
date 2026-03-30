package com.capg.smartcourier.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
@Tag(name = "API Gateway", description = "API Gateway Controller")
public class ApiGatewayController {

    @GetMapping("/")
    @Operation(summary = "Welcome to Smart Courier API Gateway", description = "Returns gateway status and available routes")
    public Map<String, Object> welcome() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "API Gateway is Running");
        response.put("service", "Smart Courier System");
        response.put("message", "Access Swagger UI at /swagger-ui.html");
        response.put("routes", new String[]{
            "/api/auth/** -> Auth Service (8081)",
            "/api/deliveries/** -> Delivery Service (8082)",
            "/api/tracking/** -> Tracking Service (8083)",
            "/api/admin/** -> Admin Service (8084)"
        });
        return response;
    }

    @GetMapping("/health")
    @Operation(summary = "Gateway Health Check", description = "Check if the gateway is operational")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("gateway", "API Gateway");
        return response;
    }
}
