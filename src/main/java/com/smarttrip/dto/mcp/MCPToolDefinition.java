package com.smarttrip.dto.mcp;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MCPToolDefinition {
    private String name;
    private String description;
    private Map<String, Object> inputSchema;
    private List<String> tags;

    public static MCPToolDefinition create(String name, String description, Map<String, Object> schema) {
        return MCPToolDefinition.builder()
                .name(name)
                .description(description)
                .inputSchema(schema)
                .build();
    }
}