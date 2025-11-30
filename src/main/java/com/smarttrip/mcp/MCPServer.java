package com.smarttrip.mcp;

import com.smarttrip.config.MCPProperties;
import com.smarttrip.dto.mcp.MCPServerInfo;
import com.smarttrip.dto.mcp.MCPToolDefinition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MCPServer {

    private final MCPProperties mcpProperties;
    private final MCPToolRegistry toolRegistry;

    private MCPServerInfo serverInfo;

    @PostConstruct
    public void initialize() {
        if (!mcpProperties.getServer().isEnabled()) {
            log.warn("========================================");
            log.warn("⚠️ MCP Server is DISABLED");
            log.warn("⚠️ Set mcp.server.enabled=true to enable");
            log.warn("========================================");
            return;
        }

        log.info("========================================");
        log.info("🚀 Initializing MCP Server...");
        log.info("========================================");

        serverInfo = MCPServerInfo.builder()
                .name(mcpProperties.getServer().getName())
                .version(mcpProperties.getServer().getVersion())
                .description(mcpProperties.getServer().getDescription())
                .protocolVersion("1.0.0")
                .capabilities(List.of("tools", "resources", "prompts"))
                .tools(toolRegistry.getAllToolDefinitions())
                .build();

        log.info("✅ MCP Server Name: {}", serverInfo.getName());
        log.info("✅ MCP Version: {}", serverInfo.getVersion());
        log.info("✅ Protocol Version: {}", serverInfo.getProtocolVersion());
        log.info("✅ Capabilities: {}", serverInfo.getCapabilities());
        log.info("✅ Available Tools: {}", serverInfo.getTools().size());

        log.info("========================================");
        log.info("✅ MCP Server initialized successfully!");
        log.info("🔗 Access MCP API at: http://localhost:8080/api/mcp");
        log.info("========================================");
    }

    public MCPServerInfo getServerInfo() {
        return serverInfo;
    }

    public List<MCPToolDefinition> listTools() {
        return toolRegistry.getAllToolDefinitions();
    }

    public boolean isEnabled() {
        return mcpProperties.getServer().isEnabled();
    }
}