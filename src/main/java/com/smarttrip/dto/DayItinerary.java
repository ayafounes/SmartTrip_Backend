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
public class DayItinerary {
    private Integer day;
    private String title;
    private String description;
    private List<Activity> activities;
}