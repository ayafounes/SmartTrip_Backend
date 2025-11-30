package com.smarttrip.dto;




import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripResponse {
    private Long tripId;
    private String destination;
    private String style;
    private Integer days;
    private Double estimatedBudget;
    private BudgetBreakdown budgetBreakdown;
    private WeatherInfo weatherInfo;
    private List<DayItinerary> itinerary;
    private String summary;
    private String recommendations;
}