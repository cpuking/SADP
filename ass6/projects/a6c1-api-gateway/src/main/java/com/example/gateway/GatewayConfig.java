package com.example.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
            // http://localhost:8080/students/**  ->  http://localhost:8081/students/**
            .route("student-service", r -> r.path("/students/**")
                    .filters(f -> f.addResponseHeader("X-Gateway", "SADP-Gateway"))
                    .uri("http://localhost:8081"))
            // optional second service: employees
            .route("employee-service", r -> r.path("/employees/**")
                    .uri("http://localhost:8082"))
            .build();
    }
}
