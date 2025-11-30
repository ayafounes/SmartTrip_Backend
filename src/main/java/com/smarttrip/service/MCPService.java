package com.smarttrip.service;



import com.smarttrip.dto.mcp.*;
import com.smarttrip.mcp.MCPProtocolHandler;
import com.smarttrip.mcp.MCPServer;
import com.smarttrip.mcp.MCPToolRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MCPService {

    private final MCPServer mcpServer;
    private final MCPToolRegistry toolRegistry;
    private final MCPProtocolHandler protocolHandler;

    public MCPServerInfo getServerInfo() {
        log.info("📊 Fetching MCP server info");
        return mcpServer.getServerInfo();
    }

    public List<MCPToolDefinition> listAvailableTools() {
        log.info("📋 Listing available MCP tools");
        return toolRegistry.getAllToolDefinitions();
    }

    public MCPToolDefinition getToolInfo(String toolName) {
        log.info("🔍 Fetching info for tool: {}", toolName);
        return toolRegistry.getToolDefinition(toolName);
    }

    public MCPToolResponse executeToolViaMCP(MCPToolRequest request) {
        log.info("🚀 Executing tool via MCP: {}", request.getToolName());
        return protocolHandler.executeTool(request);
    }

    public boolean isToolAvailable(String toolName) {
        return toolRegistry.isToolRegistered(toolName);
    }
}