package com.aegis.infrastructure;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class InfrastructureMonitoringApplication {

    public static void main(String[] args) {
        SpringApplication.run(InfrastructureMonitoringApplication.class, args);
    }
}
