package com.smarttrip.dto.mcp;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MCPToolRequest {
    private String toolName;
    private Map<String, Object> parameters;
    private String sessionId;
}