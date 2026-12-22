package com.example.mcpclient.agent;

import io.modelcontextprotocol.modern.McpSchema;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.modern.client.SyncModernMcpConnection;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/agent")
public class TravelAgentController {

    private final ChatClient agent;
    private final List<SyncModernMcpConnection> modernConnections;

    public TravelAgentController(ChatClient travelPlannerAgent, List<SyncModernMcpConnection> modernConnections) {
        this.agent = travelPlannerAgent;
        this.modernConnections = modernConnections;
    }

    // 1. Multi-turn conversational agent endpoint (remembers context per sessionId)
    @PostMapping("/chat")
    public String chat(
            @RequestParam(defaultValue = "user-1") String sessionId,
            @RequestBody String userMessage) {

        return agent.prompt()
                .user(userMessage)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }

    // 2. Kick off directly from the server's @McpPrompt ("travel_weather_briefing")
    @GetMapping("/briefing")
    public String runPromptBriefing(
            @RequestParam(defaultValue = "user-1") String sessionId,
            @RequestParam String city,
            @RequestParam(defaultValue = "4") String days,
            @RequestParam(defaultValue = "trekking") String tripType) {

        var client = modernConnections.getFirst().applicationClient();

        var promptResult = client.prompt("travel_weather_briefing")
                .arguments(Map.of(
                        "city", city,
                        "days", days,
                        "tripType", tripType,
                        "includeAirQuality", "true"
                ))
                .get();

        String combinedPrompt = promptResult.messages().stream()
                .map(msg -> msg.content() instanceof McpSchema.TextContent tc
                        ? tc.text()
                        : "Attached Station Resource: " + msg.content().toString())
                .collect(Collectors.joining("\n\n"));

        return agent.prompt()
                .user(combinedPrompt + "\nAlso find stays, calculate the INR budget, and save the itinerary file.")
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }
}
