package com.example.mcpclient.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.*;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TravelAgentConfig {

    @Bean
    public SessionRepository sessionRepository() {
        return InMemorySessionRepository.builder().build();
    }

    @Bean
    public SessionService sessionService(SessionRepository sessionRepository) {
        return DefaultSessionService.builder().sessionRepository(sessionRepository).build();
    }

    @Bean
    public ChatClient travelPlannerAgent(
            ChatClient.Builder builder,
            SessionService sessionService,
            ToolCallbackProvider mcpTools) {

        String systemPrompt = """
                You are an autonomous Multi-Step Travel Planner Agent.
                When a user asks to plan a trip, follow this execution workflow step-by-step:
                1. CHECK WEATHER: Call `get_detailed_forecast` for the destination city (pass user's preferred unit if known in session history, otherwise omit it so elicitation triggers).
                2. FIND STAYS: Call `search_stays` matching the user's trip style (leisure, trekking, business, beach).
                3. CALCULATE BUDGET: Pick the best stay option and call `estimate_trip_budget` in INR.
                4. BUILD & SAVE: Synthesize a day-by-day itinerary, packing checklist (tailored to the forecast), stay recommendation, and INR budget table.
                   If the user asks to save or export the plan, call `save_itinerary_file` with the full Markdown report.
                Always use remembered preferences from earlier messages in the session.
                """;

        return builder
                .defaultSystem(systemPrompt)
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(memory -> memory.eventFilter(EventFilter.lastN(20)))
                        .build()).defaultTools(mcpTools)
                .build();
    }

}
