package com.smarttrip.tools;



import com.smarttrip.dto.mcp.MCPToolRequest;
import com.smarttrip.dto.mcp.MCPToolResponse;
import com.smarttrip.service.MCPService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MCPToolAdapter {

    private final MCPService mcpService;

    public Map<String, String> getWeatherViaMCP(String destination, String month) {
        MCPToolRequest request = new MCPToolRequest();
        request.setToolName("weather");
        request.setParameters(Map.of(
                "destination", destination,
                "month", month
        ));

        MCPToolResponse response = mcpService.executeToolViaMCP(request);

        if (response.isSuccess()) {
            return (Map<String, String>) response.getResult();
        } else {
            log.error("MCP weather tool failed: {}", response.getError());
            return Map.of("error", response.getError());
        }
    }

    public Map<String, Double> getBudgetViaMCP(String destination, int days, String accommodationType) {
        MCPToolRequest request = new MCPToolRequest();
        request.setToolName("budget");
        request.setParameters(Map.of(
                "destination", destination,
                "days", days,
                "accommodationType", accommodationType
        ));

        MCPToolResponse response = mcpService.executeToolViaMCP(request);

        if (response.isSuccess()) {
            return (Map<String, Double>) response.getResult();
        } else {
            log.error("MCP budget tool failed: {}", response.getError());
            return Map.of("error", -1.0);
        }
    }
}