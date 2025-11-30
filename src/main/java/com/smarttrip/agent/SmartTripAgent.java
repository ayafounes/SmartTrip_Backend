package com.smarttrip.agent;



import com.fasterxml.jackson.databind.ObjectMapper;
import com.smarttrip.config.OllamaConfig;
import com.smarttrip.dto.*;
import com.smarttrip.rag.TravelRAGService;
import com.smarttrip.tools.*;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

@Slf4j
@Service
public class SmartTripAgent {

    private final OllamaConfig ollamaConfig;
    private final TravelRAGService ragService;
    private final BudgetCalculatorTool budgetTool;
    private final WeatherCheckerTool weatherTool;
    private final ItineraryGeneratorTool itineraryTool;
    private final DestinationRecommenderTool destinationTool;
    private final ObjectMapper objectMapper;

    private TravelAssistant assistant;

    public SmartTripAgent(
            OllamaConfig ollamaConfig,
            TravelRAGService ragService,
            BudgetCalculatorTool budgetTool,
            WeatherCheckerTool weatherTool,
            ItineraryGeneratorTool itineraryTool,
            DestinationRecommenderTool destinationTool) {

        this.ollamaConfig = ollamaConfig;
        this.ragService = ragService;
        this.budgetTool = budgetTool;
        this.weatherTool = weatherTool;
        this.itineraryTool = itineraryTool;
        this.destinationTool = destinationTool;
        this.objectMapper = new ObjectMapper();

        initializeAgent();
    }

    private void initializeAgent() {
        log.info("========================================");
        log.info("🤖 Initializing SmartTrip AI Agent with Ollama...");
        log.info("========================================");

        try {
            ChatLanguageModel chatModel = OllamaChatModel.builder()
                    .baseUrl(ollamaConfig.getBaseUrl())
                    .modelName(ollamaConfig.getModel())
                    .temperature(ollamaConfig.getTemperature())
                    .timeout(Duration.ofSeconds(ollamaConfig.getTimeout()))
                    .build();

            assistant = AiServices.builder(TravelAssistant.class)
                    .chatLanguageModel(chatModel)
                    .chatMemory(MessageWindowChatMemory.withMaxMessages(20))
                    .tools(budgetTool, weatherTool, itineraryTool, destinationTool)
                    .build();

            log.info("✅ SmartTrip AI Agent initialized successfully!");
            log.info("🦙 Using Ollama model: {}", ollamaConfig.getModel());
            log.info("🔗 Ollama URL: {}", ollamaConfig.getBaseUrl());
            log.info("📋 Tools registered: Budget, Weather, Itinerary, Destination");
            log.info("========================================");
        } catch (Exception e) {
            log.error("❌ Error initializing AI Agent", e);
            log.error("⚠️ Make sure Ollama is running: ollama serve");
        }
    }

    public ChatResponse chat(String message) {
        log.info("💬 Processing chat message: {}", message);

        try {
            String response = assistant.chat(message);

            return ChatResponse.builder()
                    .message(response)
                    .type("text")
                    .build();

        } catch (Exception e) {
            log.error("❌ Error processing chat", e);
            return ChatResponse.builder()
                    .message("I apologize, but I encountered an error. Please make sure Ollama is running (ollama serve) and try again.")
                    .type("error")
                    .build();
        }
    }

    public TripResponse planTrip(TripRequest request) {
        log.info("========================================");
        log.info("🗺️ Planning trip (STANDARD MODE)");
        log.info("📍 Destination: {}", request.getDestination());
        log.info("📅 Duration: {} days", request.getDays());
        log.info("🎨 Style: {}", request.getStyle());
        log.info("💰 Budget: €{}", request.getBudget());
        log.info("========================================");

        try {
            // Step 1: Get destination info from RAG
            log.info("📚 Step 1/5: Retrieving destination information from RAG...");
            String destinationInfo = ragService.getDestinationInfo(request.getDestination());
            String activityInfo = ragService.getActivityRecommendations(
                    request.getDestination(), request.getStyle()
            );

            // Step 2: Check weather
            log.info("🌤️ Step 2/5: Checking weather conditions...");
            Map<String, String> weatherData = weatherTool.checkWeather(
                    request.getDestination(),
                    request.getStartMonth() != null ? request.getStartMonth() : "June"
            );

            // Step 3: Calculate budget
            log.info("💰 Step 3/5: Calculating budget breakdown...");
            String accommodationType = getBudgetCategory(request.getBudget());
            Map<String, Double> budgetData = budgetTool.calculateBudget(
                    request.getDestination(),
                    request.getDays(),
                    accommodationType
            );

            // Step 4: Generate itinerary
            log.info("📅 Step 4/5: Generating day-by-day itinerary...");
            List<Map<String, Object>> itineraryData = itineraryTool.generateItinerary(
                    request.getDestination(),
                    request.getDays(),
                    request.getStyle()
            );

            // Step 5: Get destination recommendations
            log.info("🎯 Step 5/5: Getting alternative recommendations...");
            List<String> recommendations = destinationTool.recommendDestinations(
                    request.getStyle(),
                    request.getBudget(),
                    weatherData.get("season")
            );

            // Build comprehensive response
            TripResponse response = buildTripResponse(
                    request, weatherData, budgetData, itineraryData,
                    destinationInfo, activityInfo, recommendations
            );

            log.info("========================================");
            log.info("✅ Trip plan generated successfully!");
            log.info("💵 Total budget: €{}", budgetData.get("total"));
            log.info("========================================");

            return response;

        } catch (Exception e) {
            log.error("❌ Error planning trip", e);
            throw new RuntimeException("Failed to plan trip: " + e.getMessage());
        }
    }

    private TripResponse buildTripResponse(
            TripRequest request,
            Map<String, String> weatherData,
            Map<String, Double> budgetData,
            List<Map<String, Object>> itineraryData,
            String destinationInfo,
            String activityInfo,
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
        String summary = generateEnhancedSummary(request, destinationInfo, activityInfo);

        String recommendationsText = recommendations.isEmpty() ?
                "No alternative recommendations at this time." :
                "Alternative destinations you might love:\n" + String.join("\n", recommendations);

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

    private String getBudgetCategory(Double budget) {
        if (budget < 600) return "budget";
        if (budget < 1500) return "mid-range";
        return "luxury";
    }

    private String generateEnhancedSummary(TripRequest request, String destinationInfo, String activityInfo) {
        StringBuilder summary = new StringBuilder();

        summary.append(String.format("🎯 Your perfect %s trip to %s awaits!\n\n",
                request.getStyle(), request.getDestination()));

        summary.append(String.format("📅 Duration: %d unforgettable days\n", request.getDays()));
        summary.append(String.format("💰 Budget: €%.2f\n", request.getBudget()));
        summary.append(String.format("🎨 Style: %s\n\n", capitalize(request.getStyle())));

        summary.append("🌟 Get ready for an amazing adventure!");

        return summary.toString();
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    interface TravelAssistant {
        @SystemMessage("""
            You are SmartTrip AI, an expert travel planning assistant.
            Help users plan perfect trips based on their preferences.
            Be friendly, helpful, and provide actionable recommendations.
            """)
        String chat(@UserMessage String message);
    }
}