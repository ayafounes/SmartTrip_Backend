package com.smarttrip.agent;


import com.smarttrip.dto.*;
import com.smarttrip.dto.mcp.MCPToolRequest;
import com.smarttrip.dto.mcp.MCPToolResponse;
import com.smarttrip.rag.TravelRAGService;
import com.smarttrip.service.MCPService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class MCPIntegratedAgent {

    private final MCPService mcpService;
    private final TravelRAGService ragService;

    public TripResponse planTripViaMCP(TripRequest request) {
        log.info("========================================");
        log.info("🤖 Planning trip via MCP (Model Context Protocol)");
        log.info("📍 Destination: {}", request.getDestination());
        log.info("📅 Duration: {} days", request.getDays());
        log.info("🎨 Style: {}", request.getStyle());
        log.info("💰 Budget: €{}", request.getBudget());
        log.info("========================================");

        try {
            // Step 1: Get destination info from RAG
            log.info("📚 Step 1/5: Retrieving destination information from RAG...");
            String destinationInfo = ragService.getDestinationInfo(request.getDestination());

            // Step 2: Get weather via MCP
            log.info("🌤️ Step 2/5: Checking weather via MCP...");
            Map<String, String> weatherData = executeWeatherToolMCP(
                    request.getDestination(),
                    request.getStartMonth() != null ? request.getStartMonth() : "June"
            );

            // Step 3: Calculate budget via MCP
            log.info("💰 Step 3/5: Calculating budget via MCP...");
            String accommodationType = getBudgetCategory(request.getBudget());
            Map<String, Double> budgetData = executeBudgetToolMCP(
                    request.getDestination(),
                    request.getDays(),
                    accommodationType
            );

            // Step 4: Generate itinerary via MCP
            log.info("📅 Step 4/5: Generating itinerary via MCP...");
            List<Map<String, Object>> itineraryData = executeItineraryToolMCP(
                    request.getDestination(),
                    request.getDays(),
                    request.getStyle()
            );

            // Step 5: Get recommendations via MCP
            log.info("🎯 Step 5/5: Getting recommendations via MCP...");
            List<String> recommendations = executeDestinationToolMCP(
                    request.getStyle(),
                    request.getBudget(),
                    weatherData.get("season")
            );

            // Build response
            TripResponse response = buildTripResponse(
                    request, weatherData, budgetData, itineraryData,
                    destinationInfo, recommendations
            );

            log.info("========================================");
            log.info("✅ Trip plan generated successfully via MCP!");
            log.info("💵 Total budget: €{}", budgetData.get("total"));
            log.info("========================================");

            return response;

        } catch (Exception e) {
            log.error("❌ Error planning trip via MCP", e);
            throw new RuntimeException("Failed to plan trip via MCP: " + e.getMessage());
        }
    }

    private Map<String, String> executeWeatherToolMCP(String destination, String month) {
        MCPToolRequest request = new MCPToolRequest();
        request.setToolName("weather");
        request.setParameters(Map.of(
                "destination", destination,
                "month", month
        ));

        MCPToolResponse response = mcpService.executeToolViaMCP(request);
        return response.isSuccess() ? (Map<String, String>) response.getResult() : new HashMap<>();
    }

    private Map<String, Double> executeBudgetToolMCP(String destination, int days, String type) {
        MCPToolRequest request = new MCPToolRequest();
        request.setToolName("budget");
        request.setParameters(Map.of(
                "destination", destination,
                "days", days,
                "accommodationType", type
        ));

        MCPToolResponse response = mcpService.executeToolViaMCP(request);
        return response.isSuccess() ? (Map<String, Double>) response.getResult() : new HashMap<>();
    }

    private List<Map<String, Object>> executeItineraryToolMCP(String destination, int days, String style) {
        MCPToolRequest request = new MCPToolRequest();
        request.setToolName("itinerary");
        request.setParameters(Map.of(
                "destination", destination,
                "days", days,
                "style", style
        ));

        MCPToolResponse response = mcpService.executeToolViaMCP(request);
        return response.isSuccess() ? (List<Map<String, Object>>) response.getResult() : new ArrayList<>();
    }

    private List<String> executeDestinationToolMCP(String style, double budget, String season) {
        MCPToolRequest request = new MCPToolRequest();
        request.setToolName("destination");
        request.setParameters(Map.of(
                "style", style,
                "budget", budget,
                "season", season
        ));

        MCPToolResponse response = mcpService.executeToolViaMCP(request);
        return response.isSuccess() ? (List<String>) response.getResult() : new ArrayList<>();
    }

    private String getBudgetCategory(Double budget) {
        if (budget < 600) return "budget";
        if (budget < 1500) return "mid-range";
        return "luxury";
    }

    private TripResponse buildTripResponse(
            TripRequest request,
            Map<String, String> weatherData,
            Map<String, Double> budgetData,
            List<Map<String, Object>> itineraryData,
            String destinationInfo,
            List<String> recommendations) {

        // Build weather info
        WeatherInfo weatherInfo = WeatherInfo.builder()
                .season(weatherData.get("season"))
                .temperature(weatherData.get("temperature"))
                .conditions(weatherData.get("conditions"))
                .recommendation(weatherData.get("recommendation"))
                .build();

        // Build budget breakdown
        BudgetBreakdown budget = BudgetBreakdown.builder()
                .flights(budgetData.get("flights"))
                .accommodation(budgetData.get("accommodation"))
                .activities(budgetData.get("activities"))
                .food(budgetData.get("food"))
                .transport(budgetData.get("transport"))
                .total(budgetData.get("total"))
                .build();

        // Build itinerary
        List<DayItinerary> itinerary = new ArrayList<>();
        for (Map<String, Object> dayData : itineraryData) {
            List<Activity> activities = new ArrayList<>();

            @SuppressWarnings("unchecked")
            List<Map<String, String>> acts = (List<Map<String, String>>) dayData.get("activities");

            for (Map<String, String> act : acts) {
                activities.add(Activity.builder()
                        .time(act.get("time"))
                        .name(act.get("name"))
                        .description(act.get("description"))
                        .type(act.get("type"))
                        .estimatedCost(0.0)
                        .build());
            }

            itinerary.add(DayItinerary.builder()
                    .day((Integer) dayData.get("day"))
                    .title((String) dayData.get("title"))
                    .description((String) dayData.get("description"))
                    .activities(activities)
                    .build());
        }

        // Generate summary
        String summary = String.format(
                "🎯 Your perfect %s trip to %s! ✈️\n\n" +
                        "📅 Duration: %d days\n" +
                        "💰 Budget: €%.2f\n\n" +
                        "✨ Powered by MCP (Model Context Protocol)\n" +
                        "🔧 Enhanced AI tool execution for superior results",
                request.getStyle(), request.getDestination(),
                request.getDays(), budgetData.get("total")
        );

        String recommendationsText = recommendations.isEmpty() ?
                "No alternative recommendations at this time." :
                "Alternative destinations:\n" + String.join("\n", recommendations);

        return TripResponse.builder()
                .destination(request.getDestination())
                .style(request.getStyle())
                .days(request.getDays())
                .estimatedBudget(budgetData.get("total"))
                .budgetBreakdown(budget)
                .weatherInfo(weatherInfo)
                .itinerary(itinerary)
                .summary(summary)
                .recommendations(recommendationsText)
                .build();
    }
}