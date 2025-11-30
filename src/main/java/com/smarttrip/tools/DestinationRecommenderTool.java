package com.smarttrip.tools;



import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class DestinationRecommenderTool {

    @Tool("Recommends travel destinations based on travel style (romantic, adventure, beach, cultural, city), budget range, and preferred season")
    public List<String> recommendDestinations(String style, double budget, String season) {
        log.info("🎯 Recommending destinations for {} style with budget {} in {}", style, budget, season);

        List<String> recommendations = new ArrayList<>();

        boolean isBudget = budget < 600;
        boolean isMidRange = budget >= 600 && budget < 1500;
        boolean isLuxury = budget >= 1500;

        String styleKey = style.toLowerCase();

        if (styleKey.contains("beach")) {
            if (isBudget) {
                recommendations.addAll(Arrays.asList(
                        "Barcelona - Beautiful beaches with vibrant culture",
                        "Split, Croatia - Stunning Adriatic coast at great prices",
                        "Algarve, Portugal - Golden beaches and charming towns"
                ));
            } else if (isMidRange) {
                recommendations.addAll(Arrays.asList(
                        "Santorini, Greece - Iconic white buildings and blue waters",
                        "Nice, French Riviera - Elegant beaches and Mediterranean charm",
                        "Bali, Indonesia - Tropical paradise with temples and beaches"
                ));
            } else {
                recommendations.addAll(Arrays.asList(
                        "Maldives - Overwater bungalows and pristine waters",
                        "Seychelles - Exclusive island paradise",
                        "Bora Bora - Ultimate luxury beach destination"
                ));
            }
        }
        else if (styleKey.contains("romantic")) {
            if (isBudget) {
                recommendations.addAll(Arrays.asList(
                        "Prague - Fairy-tale architecture and intimate atmosphere",
                        "Budapest - Romantic thermal baths and stunning views",
                        "Bruges - Medieval charm and peaceful canals"
                ));
            } else if (isMidRange) {
                recommendations.addAll(Arrays.asList(
                        "Paris - City of Love with iconic landmarks",
                        "Venice - Gondola rides through romantic canals",
                        "Santorini - Sunset views and intimate settings"
                ));
            } else {
                recommendations.addAll(Arrays.asList(
                        "Amalfi Coast - Luxurious coastal romance",
                        "Maldives - Private island paradise for couples",
                        "Paris - Luxury hotels and Michelin-star dining"
                ));
            }
        }
        else if (styleKey.contains("cultural")) {
            if (isBudget) {
                recommendations.addAll(Arrays.asList(
                        "Krakow - Rich history and affordable culture",
                        "Athens - Ancient ruins without breaking the bank",
                        "Cairo - Pyramids and ancient wonders"
                ));
            } else if (isMidRange) {
                recommendations.addAll(Arrays.asList(
                        "Rome - Ancient history at every corner",
                        "Istanbul - Where East meets West",
                        "Kyoto - Traditional Japanese culture and temples"
                ));
            } else {
                recommendations.addAll(Arrays.asList(
                        "Florence - Renaissance art and luxury experiences",
                        "Kyoto - Premium cultural immersion",
                        "Vienna - Classical music and imperial grandeur"
                ));
            }
        }
        else if (styleKey.contains("adventure")) {
            if (isBudget) {
                recommendations.addAll(Arrays.asList(
                        "Romanian Carpathians - Hiking and nature at low cost",
                        "Bulgaria - Mountain adventures on a budget",
                        "Albania - Undiscovered adventure destination"
                ));
            } else if (isMidRange) {
                recommendations.addAll(Arrays.asList(
                        "Iceland - Volcanic landscapes and northern lights",
                        "New Zealand - Extreme sports paradise",
                        "Costa Rica - Jungle adventures and wildlife"
                ));
            } else {
                recommendations.addAll(Arrays.asList(
                        "Patagonia - Premium trekking experiences",
                        "Swiss Alps - Luxury mountain adventures",
                        "African Safari - Ultimate wildlife experience"
                ));
            }
        }
        else {
            if (isBudget) {
                recommendations.addAll(Arrays.asList(
                        "Berlin - Vibrant culture and history",
                        "Lisbon - Charming hills and trams",
                        "Porto - Wine and riverside beauty"
                ));
            } else if (isMidRange) {
                recommendations.addAll(Arrays.asList(
                        "Amsterdam - Canals and culture",
                        "Barcelona - Gaudi architecture and beaches",
                        "Prague - Gothic spires and beer culture"
                ));
            } else {
                recommendations.addAll(Arrays.asList(
                        "London - World-class museums and dining",
                        "Dubai - Luxury shopping and modern wonders",
                        "Tokyo - High-tech city with ancient traditions"
                ));
            }
        }

        return recommendations.subList(0, Math.min(3, recommendations.size()));
    }
}