package spring.ai.example.spring_ai_demo.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import spring.ai.example.spring_ai_demo.tools.TimeTools;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class HelpDeskChatClientConfig {

    @Bean("helpDeskChatClient")
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder,
                                 SessionService sessionService,
                                 TimeTools timeTools) {
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();

        // SessionAdvisors.build() returns a List<Advisor> (SessionTurnAdvisor + SessionMemoryAdvisor)
        List<Advisor> advisors = new ArrayList<>();
        advisors.add(loggerAdvisor);
        advisors.addAll(SessionAdvisors.builder(sessionService).build());

        return chatClientBuilder
                .defaultTools(timeTools)
                .defaultAdvisors(advisors)
                .build();
    }

    //    Handling Errors Gracefully - ToolExecutionException
//    @Bean
//    ToolExecutionExceptionProcessor toolExecutionExceptionProcessor() {
//        return new DefaultToolExecutionExceptionProcessor(true);
//    }

}
