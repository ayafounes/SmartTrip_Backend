package com.smarttrip.controller;


import com.smarttrip.dto.mcp.*;
import com.smarttrip.service.MCPService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/mcp")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8900")
public class MCPController {

    private final MCPService mcpService;

    /**
     * Get MCP Server Information
     * Endpoint: GET /api/mcp/info
     */
    @GetMapping("/info")
    public ResponseEntity<MCPServerInfo> getServerInfo() {
        log.info("========================================");
        log.info("📡 MCP Server Info requested");
        log.info("========================================");
        MCPServerInfo info = mcpService.getServerInfo();
        return ResponseEntity.ok(info);
    }

    /**
     * List all available MCP tools
     * Endpoint: GET /api/mcp/tools
     */
    @GetMapping("/tools")
    public ResponseEntity<List<MCPToolDefinition>> listTools() {
        log.info("========================================");
        log.info("📋 MCP Tools list requested");
        log.info("========================================");
        List<MCPToolDefinition> tools = mcpService.listAvailableTools();
        log.info("✅ Returning {} tools", tools.size());
        return ResponseEntity.ok(tools);
    }

    /**
     * Get specific tool information
     * Endpoint: GET /api/mcp/tools/{toolName}
     */
    @GetMapping("/tools/{toolName}")
    public ResponseEntity<MCPToolDefinition> getToolInfo(@PathVariable String toolName) {
        log.info("========================================");
        log.info("🔍 Tool info requested: {}", toolName);
        log.info("========================================");
        MCPToolDefinition tool = mcpService.getToolInfo(toolName);

        if (tool == null) {
            log.warn("⚠️ Tool not found: {}", toolName);
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(tool);
    }

    /**
     * Execute a tool via MCP
     * Endpoint: POST /api/mcp/tools/execute
     */
    @PostMapping("/tools/execute")
    public ResponseEntity<MCPToolResponse> executeTool(@RequestBody MCPToolRequest request) {
        log.info("========================================");
        log.info("🚀 MCP Tool execution requested: {}", request.getToolName());
        log.info("========================================");

        if (!mcpService.isToolAvailable(request.getToolName())) {
            log.error("❌ Tool not available: {}", request.getToolName());
            return ResponseEntity.ok(
                    MCPToolResponse.error("Tool not available: " + request.getToolName())
            );
        }

        MCPToolResponse response = mcpService.executeToolViaMCP(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Health check for MCP server
     * Endpoint: GET /api/mcp/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        log.info("💚 MCP Health check");
        return ResponseEntity.ok("MCP Server is running ✅");
    }
}