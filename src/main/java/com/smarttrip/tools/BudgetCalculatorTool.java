package com.smarttrip.tools;



import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class BudgetCalculatorTool {

    @Tool("Calculates the estimated budget for a trip including flights, accommodation, food, activities, and transport. Returns a detailed breakdown.")
    public Map<String, Double> calculateBudget(String destination, int days, String accommodationType) {
        log.info("💰 Calculating budget for {} days in {} with {} accommodation", days, destination, accommodationType);

        Map<String, Double> budget = new HashMap<>();

        double flightCost = getFlightCost(destination);
        double hotelPerNight = getAccommodationCost(accommodationType);
        double foodPerDay = getFoodCost(accommodationType);
        double activitiesPerDay = getActivitiesCost(destination);
        double transportPerDay = getTransportCost(destination);

        budget.put("flights", flightCost);
        budget.put("accommodation", hotelPerNight * days);
        budget.put("food", foodPerDay * days);
        budget.put("activities", activitiesPerDay * days);
        budget.put("transport", transportPerDay * days);

        double total = flightCost + (hotelPerNight * days) + (foodPerDay * days) +
                (activitiesPerDay * days) + (transportPerDay * days);
        budget.put("total", Math.round(total * 100.0) / 100.0);

        return budget;
    }

    private double getFlightCost(String destination) {
        Map<String, Double> flightPrices = Map.ofEntries(
                Map.entry("Paris", 150.0),
                Map.entry("Rome", 180.0),
                Map.entry("Barcelona", 120.0),
                Map.entry("London", 100.0),
                Map.entry("Amsterdam", 140.0),
                Map.entry("Berlin", 130.0),
                Map.entry("Vienna", 160.0),
                Map.entry("Prague", 140.0),
                Map.entry("Madrid", 150.0),
                Map.entry("Lisbon", 160.0),
                Map.entry("Athens", 200.0),
                Map.entry("Istanbul", 220.0),
                Map.entry("Dubai", 400.0),
                Map.entry("Bangkok", 450.0),
                Map.entry("Tokyo", 600.0),
                Map.entry("New York", 600.0),
                Map.entry("Los Angeles", 650.0)
        );

        return flightPrices.getOrDefault(destination, 200.0);
    }

    private double getAccommodationCost(String type) {
        return switch (type.toLowerCase()) {
            case "budget", "hostel" -> 35.0;
            case "mid-range", "moderate" -> 90.0;
            case "luxury", "premium" -> 250.0;
            default -> 75.0;
        };
    }

    private double getFoodCost(String type) {
        return switch (type.toLowerCase()) {
            case "budget" -> 25.0;
            case "mid-range" -> 50.0;
            case "luxury" -> 100.0;
            default -> 40.0;
        };
    }

    private double getActivitiesCost(String destination) {
        if (destination.equalsIgnoreCase("Paris") || destination.equalsIgnoreCase("London") ||
                destination.equalsIgnoreCase("Dubai") || destination.equalsIgnoreCase("New York")) {
            return 60.0;
        }
        return 40.0;
    }

    private double getTransportCost(String destination) {
        if (destination.equalsIgnoreCase("Paris") || destination.equalsIgnoreCase("London") ||
                destination.equalsIgnoreCase("Berlin") || destination.equalsIgnoreCase("Tokyo")) {
            return 10.0;
        }
        return 15.0;
    }
}