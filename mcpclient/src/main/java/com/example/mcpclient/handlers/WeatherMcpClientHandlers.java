package com.example.mcpclient.handlers;

import io.modelcontextprotocol.spec.McpSchema.ElicitRequest;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import io.modelcontextprotocol.spec.McpSchema.LoggingMessageNotification;
import io.modelcontextprotocol.spec.McpSchema.ProgressNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpElicitation;
import org.springframework.ai.mcp.annotation.McpLogging;
import org.springframework.ai.mcp.annotation.McpProgress;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class WeatherMcpClientHandlers {

    private static final Logger log = LoggerFactory.getLogger(WeatherMcpClientHandlers.class);

    @McpLogging(clients = "weather-server")
    public void onServerLog(LoggingMessageNotification notification) {
        log.info("[MCP Server {}] {}", notification.level(), notification.data());
    }

    @McpProgress(clients = "weather-server")
    public void onProgress(ProgressNotification progress) {
        log.info("[MCP Progress] {}/{} - {}", progress.progress(), progress.total(), progress.message());
    }

    @McpElicitation(clients = "weather-server")
    public ElicitResult onElicit(ElicitRequest request) {
        log.info("[MCP Elicitation] Server asks: {}", request.message());
        // In a real UI, prompt the user; here we return Celsius by default
        return new ElicitResult(ElicitResult.Action.ACCEPT, Map.of("unit", "C"));
    }
}
