package com.smarttrip.mcp;


import com.smarttrip.dto.mcp.MCPToolDefinition;
import com.smarttrip.tools.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class MCPToolRegistry {

    private final Map<String, Object> registeredTools = new HashMap<>();
    private final Map<String, MCPToolDefinition> toolDefinitions = new HashMap<>();

    private final BudgetCalculatorTool budgetTool;
    private final WeatherCheckerTool weatherTool;
    private final ItineraryGeneratorTool itineraryTool;
    private final DestinationRecommenderTool destinationTool;

    public MCPToolRegistry(
            BudgetCalculatorTool budgetTool,
            WeatherCheckerTool weatherTool,
            ItineraryGeneratorTool itineraryTool,
            DestinationRecommenderTool destinationTool) {

        this.budgetTool = budgetTool;
        this.weatherTool = weatherTool;
        this.itineraryTool = itineraryTool;
        this.destinationTool = destinationTool;

        registerAllTools();
    }

    private void registerAllTools() {
        log.info("========================================");
        log.info("🔧 Registering MCP Tools...");
        log.info("========================================");

        // Register Weather Tool
        registerTool("weather", weatherTool,
                "Checks weather conditions for a destination in a specific month",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "destination", Map.of("type", "string", "description", "Destination city"),
                                "month", Map.of("type", "string", "description", "Month of travel")
                        ),
                        "required", List.of("destination", "month")
                )
        );

        // Register Budget Tool
        registerTool("budget", budgetTool,
                "Calculates trip budget breakdown including flights, accommodation, food, activities, and transport",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "destination", Map.of("type", "string", "description", "Destination city"),
                                "days", Map.of("type", "integer", "description", "Number of days"),
                                "accommodationType", Map.of("type", "string", "description", "Type of accommodation (budget, mid-range, luxury)")
                        ),
                        "required", List.of("destination", "days", "accommodationType")
                )
        );

        // Register Itinerary Tool
        registerTool("itinerary", itineraryTool,
                "Generates day-by-day travel itinerary with activities based on destination, duration, and travel style",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "destination", Map.of("type", "string", "description", "Destination city"),
                                "days", Map.of("type", "integer", "description", "Number of days"),
                                "style", Map.of("type", "string", "description", "Travel style (romantic, adventure, cultural, beach, city)")
                        ),
                        "required", List.of("destination", "days", "style")
                )
        );

        // Register Destination Tool
        registerTool("destination", destinationTool,
                "Recommends travel destinations based on preferences, budget, and season",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "style", Map.of("type", "string", "description", "Travel style preference"),
                                "budget", Map.of("type", "number", "description", "Total budget in euros"),
                                "season", Map.of("type", "string", "description", "Preferred season")
                        ),
                        "required", List.of("style", "budget", "season")
                )
        );

        log.info("========================================");
        log.info("✅ Registered {} MCP tools successfully!", registeredTools.size());
        log.info("========================================");
    }

    private void registerTool(String name, Object tool, String description, Map<String, Object> schema) {
        registeredTools.put(name, tool);
        toolDefinitions.put(name, MCPToolDefinition.create(name, description, schema));
        log.info("  ✓ Registered tool: {} - {}", name, description);
    }

    public Object getTool(String toolName) {
        return registeredTools.get(toolName);
    }

    public List<MCPToolDefinition> getAllToolDefinitions() {
        return new ArrayList<>(toolDefinitions.values());
    }

    public MCPToolDefinition getToolDefinition(String toolName) {
        return toolDefinitions.get(toolName);
    }

    public boolean isToolRegistered(String toolName) {
        return registeredTools.containsKey(toolName);
    }

    public int getToolCount() {
        return registeredTools.size();
    }
}