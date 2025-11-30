package com.smarttrip.mcp;



import com.smarttrip.dto.mcp.MCPToolRequest;
import com.smarttrip.dto.mcp.MCPToolResponse;
import com.smarttrip.tools.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MCPProtocolHandler {

    private final MCPToolRegistry toolRegistry;
    private final BudgetCalculatorTool budgetTool;
    private final WeatherCheckerTool weatherTool;
    private final ItineraryGeneratorTool itineraryTool;
    private final DestinationRecommenderTool destinationTool;

    public MCPToolResponse executeTool(MCPToolRequest request) {
        long startTime = System.currentTimeMillis();

        log.info("========================================");
        log.info("🔧 Executing MCP Tool: {}", request.getToolName());
        log.info("📋 Parameters: {}", request.getParameters());
        log.info("========================================");

        try {
            if (!toolRegistry.isToolRegistered(request.getToolName())) {
                log.error("❌ Tool not found: {}", request.getToolName());
                return MCPToolResponse.error("Tool not found: " + request.getToolName());
            }

            Object result = switch (request.getToolName()) {
                case "weather" -> executeWeatherTool(request.getParameters());
                case "budget" -> executeBudgetTool(request.getParameters());
                case "itinerary" -> executeItineraryTool(request.getParameters());
                case "destination" -> executeDestinationTool(request.getParameters());
                default -> throw new IllegalArgumentException("Unknown tool: " + request.getToolName());
            };

            long executionTime = System.currentTimeMillis() - startTime;

            log.info("========================================");
            log.info("✅ Tool executed successfully!");
            log.info("⏱️ Execution time: {}ms", executionTime);
            log.info("========================================");

            return MCPToolResponse.success(result, executionTime);

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("========================================");
            log.error("❌ Error executing tool: {}", request.getToolName(), e);
            log.error("⏱️ Failed after: {}ms", executionTime);
            log.error("========================================");
            return MCPToolResponse.error("Error: " + e.getMessage());
        }
    }

    private Object executeWeatherTool(Map<String, Object> params) {
        String destination = (String) params.get("destination");
        String month = (String) params.get("month");
        log.info("  → Checking weather for {} in {}", destination, month);
        return weatherTool.checkWeather(destination, month);
    }

    private Object executeBudgetTool(Map<String, Object> params) {
        String destination = (String) params.get("destination");
        Integer days = ((Number) params.get("days")).intValue();
        String accommodationType = (String) params.get("accommodationType");
        log.info("  → Calculating budget for {} ({} days, {} accommodation)",
                destination, days, accommodationType);
        return budgetTool.calculateBudget(destination, days, accommodationType);
    }

    private Object executeItineraryTool(Map<String, Object> params) {
        String destination = (String) params.get("destination");
        Integer days = ((Number) params.get("days")).intValue();
        String style = (String) params.get("style");
        log.info("  → Generating {}-day {} itinerary for {}", days, style, destination);
        return itineraryTool.generateItinerary(destination, days, style);
    }

    private Object executeDestinationTool(Map<String, Object> params) {
        String style = (String) params.get("style");
        Double budget = ((Number) params.get("budget")).doubleValue();
        String season = (String) params.get("season");
        log.info("  → Recommending {} destinations with budget €{} in {}", style, budget, season);
        return destinationTool.recommendDestinations(style, budget, season);
    }
}