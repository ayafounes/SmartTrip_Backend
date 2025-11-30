package com.smarttrip.tools;



import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class ItineraryGeneratorTool {

    @Tool("Generates a detailed day-by-day itinerary for a trip based on destination, number of days, and travel style (romantic, adventure, cultural, beach, city)")
    public List<Map<String, Object>> generateItinerary(String destination, int days, String style) {
        log.info("📅 Generating {}-day {} itinerary for {}", days, style, destination);

        List<Map<String, Object>> itinerary = new ArrayList<>();

        for (int i = 1; i <= days; i++) {
            Map<String, Object> day = new HashMap<>();
            day.put("day", i);
            day.put("title", getDayTitle(destination, i, days, style));
            day.put("description", getDayDescription(destination, i, days, style));
            day.put("activities", getActivitiesForDay(destination, i, days, style));
            itinerary.add(day);
        }

        return itinerary;
    }

    private String getDayTitle(String destination, int day, int totalDays, String style) {
        if (day == 1) {
            return "Welcome to " + destination + "!";
        } else if (day == totalDays) {
            return "Final Day & Departure";
        } else {
            return switch (style.toLowerCase()) {
                case "beach" -> day == 2 ? "Beach Paradise" : "Coastal Exploration";
                case "cultural" -> "Cultural Immersion Day " + (day - 1);
                case "romantic" -> "Romantic Escapade";
                case "adventure" -> "Adventure Time!";
                default -> "Discover " + destination;
            };
        }
    }

    private String getDayDescription(String destination, int day, int totalDays, String style) {
        if (day == 1) {
            return "Arrive in " + destination + ", settle into your accommodation, and begin exploring the local area.";
        } else if (day == totalDays) {
            return "Last-minute shopping, final sightseeing, and departure preparations.";
        }
        return "Full day of " + style + " activities and experiences in " + destination + ".";
    }

    private List<Map<String, String>> getActivitiesForDay(String destination, int day, int totalDays, String style) {
        List<Map<String, String>> activities = new ArrayList<>();

        if (day == 1) {
            activities.add(createActivity("10:00", "Arrival & Hotel Check-in",
                    "Arrive at the airport, transfer to hotel and settle in", "transport"));
            activities.add(createActivity("14:00", "Local Neighborhood Walk",
                    "Explore the area around your hotel, find nearby restaurants and shops", "sightseeing"));
            activities.add(createActivity("19:00", "Welcome Dinner",
                    "Enjoy local cuisine at a recommended restaurant", "food"));
        }
        else if (day == totalDays) {
            activities.add(createActivity("09:00", "Final Breakfast",
                    "Last meal in " + destination, "food"));
            activities.add(createActivity("11:00", "Last-minute Shopping",
                    "Pick up souvenirs and local products", "activity"));
            activities.add(createActivity("14:00", "Hotel Check-out & Departure",
                    "Head to airport for departure", "transport"));
        }
        else {
            activities.addAll(getStyleSpecificActivities(destination, day, style));
        }

        return activities;
    }

    private List<Map<String, String>> getStyleSpecificActivities(String destination, int day, String style) {
        List<Map<String, String>> activities = new ArrayList<>();

        switch (style.toLowerCase()) {
            case "romantic" -> {
                activities.add(createActivity("10:00", "Couples Breakfast",
                        "Start the day with a romantic breakfast at a charming cafe", "food"));
                activities.add(createActivity("12:00", "Scenic Walk",
                        "Stroll through beautiful gardens or along the waterfront", "sightseeing"));
                activities.add(createActivity("15:00", "Couples Spa Treatment",
                        "Relax with a couples massage or spa experience", "activity"));
                activities.add(createActivity("19:30", "Romantic Dinner",
                        "Candlelit dinner at an elegant restaurant", "food"));
            }
            case "adventure" -> {
                activities.add(createActivity("08:00", "Early Start",
                        "Energizing breakfast before adventure activities", "food"));
                activities.add(createActivity("09:30", "Adventure Activity",
                        "Hiking, climbing, water sports, or other thrilling experiences", "activity"));
                activities.add(createActivity("14:00", "Lunch Break",
                        "Refuel with a hearty local meal", "food"));
                activities.add(createActivity("16:00", "Explore Nature",
                        "Visit national parks, mountains, or natural wonders", "sightseeing"));
            }
            case "cultural" -> {
                activities.add(createActivity("09:00", "Museum Visit",
                        "Explore major museums and cultural institutions in " + destination, "sightseeing"));
                activities.add(createActivity("13:00", "Traditional Lunch",
                        "Authentic local cuisine at a traditional restaurant", "food"));
                activities.add(createActivity("15:00", "Historical Sites",
                        "Visit monuments, temples, or historical landmarks", "sightseeing"));
                activities.add(createActivity("18:00", "Cultural Show",
                        "Attend a traditional performance or music concert", "activity"));
            }
            case "beach" -> {
                activities.add(createActivity("09:00", "Beach Morning",
                        "Relax on the beach, swimming and sunbathing", "activity"));
                activities.add(createActivity("13:00", "Beachside Lunch",
                        "Fresh seafood at a beach restaurant", "food"));
                activities.add(createActivity("15:00", "Water Activities",
                        "Snorkeling, jet ski, or boat tour", "activity"));
                activities.add(createActivity("19:00", "Sunset Viewing",
                        "Watch the sunset from the beach with cocktails", "activity"));
            }
            default -> {
                activities.add(createActivity("10:00", "City Highlights Tour",
                        "Visit main attractions and landmarks of " + destination, "sightseeing"));
                activities.add(createActivity("13:00", "Local Cuisine Lunch",
                        "Try famous local dishes", "food"));
                activities.add(createActivity("15:30", "Shopping District",
                        "Explore local markets and shopping areas", "activity"));
                activities.add(createActivity("19:00", "Evening Entertainment",
                        "Dinner and nightlife experience", "food"));
            }
        }

        return activities;
    }

    private Map<String, String> createActivity(String time, String name, String description, String type) {
        Map<String, String> activity = new HashMap<>();
        activity.put("time", time);
        activity.put("name", name);
        activity.put("description", description);
        activity.put("type", type);
        return activity;
    }
}