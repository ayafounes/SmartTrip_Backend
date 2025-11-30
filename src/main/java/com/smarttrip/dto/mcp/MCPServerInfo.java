package com.smarttrip.dto.mcp;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MCPServerInfo {
    private String name;
    private String version;
    private String description;
    private String protocolVersion;
    private List<String> capabilities;
    private List<MCPToolDefinition> tools;
}