package com.smarttrip.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Activity {
    private String time;
    private String name;
    private String description;
    private Double estimatedCost;
    private String type;
}
