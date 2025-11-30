package com.smarttrip.dto;



import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TripRequest {

    @NotBlank(message = "Style is required")
    private String style;

    @NotBlank(message = "Destination is required")
    private String destination;

    @NotNull(message = "Days is required")
    @Min(value = 1, message = "Days must be at least 1")
    @Max(value = 30, message = "Days cannot exceed 30")
    private Integer days;

    @NotNull(message = "Budget is required")
    @Min(value = 0, message = "Budget must be positive")
    private Double budget;

    private String startMonth;
    private String preferences;
    private Long userId;
}