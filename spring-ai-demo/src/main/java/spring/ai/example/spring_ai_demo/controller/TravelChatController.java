package spring.ai.example.spring_ai_demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/travelchat")
public class TravelChatController {

    private final ChatClient travelPlannerAgent;

    public TravelChatController(@Qualifier("travelPlannerChatMemoryChatClient") ChatClient travelPlannerAgent) {
        this.travelPlannerAgent = travelPlannerAgent;
    }

    @GetMapping
    public String chat(@RequestParam String message, @RequestParam(defaultValue = "default-session") String sessionId) {

        return travelPlannerAgent
                .prompt()
                .user(message)
                .advisors(a -> a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY, sessionId))
                .call()
                .content();
    }
}

