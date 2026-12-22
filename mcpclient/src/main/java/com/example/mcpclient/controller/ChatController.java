package com.example.mcpclient.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController("/api")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder chatClientBuilder, ToolCallbackProvider mcpTools) {
        this.chatClient = chatClientBuilder.defaultTools(mcpTools).build();
    }

    @GetMapping("/ask")
    public String ask(@RequestParam(defaultValue = "What is the weather in City?") String message) {
        return chatClient.prompt(message).call().content();
    }

    @GetMapping("/asktime")
    public String askTime(@RequestParam(defaultValue = "What is the time in City?") String message) {
        return chatClient.prompt(message).call().content();
    }
}
