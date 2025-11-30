package com.smarttrip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SmartTripMlApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartTripMlApplication.class, args);
        System.out.println("========================================");
        System.out.println("🚀 SmartTrip Backend is RUNNING!");
        System.out.println("📍 API: http://localhost:8900/api");
        System.out.println("🔧 MCP: http://localhost:8900/api/mcp");
        System.out.println("========================================");
    }

}
