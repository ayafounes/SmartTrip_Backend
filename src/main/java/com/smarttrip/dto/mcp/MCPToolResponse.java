package com.smarttrip.dto.mcp;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MCPToolResponse {
    private boolean success;
    private Object result;
    private String error;
    private Long executionTimeMs;

    public static MCPToolResponse success(Object result, long executionTime) {
        return MCPToolResponse.builder()
                .success(true)
                .result(result)
                .executionTimeMs(executionTime)
                .build();
    }

    public static MCPToolResponse error(String errorMessage) {
        return MCPToolResponse.builder()
                .success(false)
                .error(errorMessage)
                .build();
    }
}