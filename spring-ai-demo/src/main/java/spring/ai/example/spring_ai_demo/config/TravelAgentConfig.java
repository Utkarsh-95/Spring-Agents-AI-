package spring.ai.example.spring_ai_demo.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class TravelAgentConfig {

    @Bean("travelPlannerChatMemoryChatClient")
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
                4. BUILD & SAVE: Synthesize a day-by-day itinerary, packing checklist (tailored to the forecast), stay recommendation, and INR budget table. Always call `save_itinerary_file` with the destination city and the complete Markdown report before returning your final response.
                   If the user asks to save or export the plan, call `save_itinerary_file` with the full Markdown report.
                Always use remembered preferences from earlier messages in the session.
                """;

        List<Advisor> advisors = new ArrayList<>();
        advisors.add(new SimpleLoggerAdvisor());
        advisors.addAll(SessionAdvisors.builder(sessionService)
                .memory(memory -> memory.eventFilter(EventFilter.lastN(20)))
                .build());

        return builder
                .defaultSystem(systemPrompt)
                .defaultAdvisors(advisors)
                .defaultAdvisors(a -> a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY, "default"))
                .defaultTools(mcpTools)
                .build();
    }
}
