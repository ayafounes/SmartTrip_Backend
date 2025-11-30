package com.smarttrip.dto;





import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetBreakdown {
    private Double flights;
    private Double accommodation;
    private Double activities;
    private Double food;
    private Double transport;
    private Double total;
}