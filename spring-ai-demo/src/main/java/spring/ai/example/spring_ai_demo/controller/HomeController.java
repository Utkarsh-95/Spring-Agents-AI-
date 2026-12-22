package spring.ai.example.spring_ai_demo.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import spring.ai.example.spring_ai_demo.advisors.TokenUsageAuditAdvisor;

@Controller
public class HomeController {

    private final ChatClient chatClient;

    public HomeController(@Qualifier("chatMemoryChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/chatMemory")
    public String chatMemory() {
        return "chatMemory";
    }

    @GetMapping("/stream")
    public String stream() {
        return "stream";
    }

    @GetMapping("/travel-planner")
    public String travelPlanner() {
        return "travelPlanner";
    }

    @GetMapping("/chatMemory/ask")
    public String chatMemory(Model model, @RequestParam("message") String message, HttpSession httpSession) {

        String sessionId = httpSession.getId();

        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(new TokenUsageAuditAdvisor())
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .chatResponse();

        String response = "";
        int promptTokens = 0;
        int completionTokens = 0;
        int totalTokens = 0;

        if (chatResponse != null) {
            if (chatResponse.getResult() != null) {
                chatResponse.getResult();
                response = chatResponse.getResult().getOutput().getText();
            }
            Usage usage = chatResponse.getMetadata().getUsage();
            usage.getPromptTokens();
            promptTokens = usage.getPromptTokens();
            usage.getCompletionTokens();
            completionTokens = usage.getCompletionTokens();
            usage.getTotalTokens();
            totalTokens = usage.getTotalTokens();
        }

        model.addAttribute("response", response);
        model.addAttribute("message", message);
        model.addAttribute("promptTokens", promptTokens);
        model.addAttribute("completionTokens", completionTokens);
        model.addAttribute("totalTokens", totalTokens);

        return "chatMemory";
    }
}
