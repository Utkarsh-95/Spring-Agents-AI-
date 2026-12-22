package spring.ai.example.spring_ai_demo.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class ChatMemoryChatClientConfig {

    @Bean("chatMemoryChatClient")
    public ChatClient chatClient(ChatClient.Builder builder, SessionService sessionService) {
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();

        List<Advisor> advisors = new ArrayList<>();
        advisors.add(loggerAdvisor);
        advisors.addAll(SessionAdvisors.builder(sessionService).memory(memory -> memory.eventFilter(EventFilter.lastN(10))).build());

        return builder.defaultAdvisors(advisors)
                // Sets a default session ID (replicates the old ChatMemory "default" behavior)
                .defaultAdvisors(a -> a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY, "default")).build();
    }
}
