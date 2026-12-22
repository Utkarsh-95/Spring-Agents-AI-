package spring.ai.example.spring_ai_demo.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import spring.ai.example.spring_ai_demo.tools.WeatherTools;

@Service
public class WeatherService {

    private final ChatClient chatClient;
    private final WeatherTools weatherTool;

    public WeatherService(@Qualifier("weatherChatClient") ChatClient chatClient, WeatherTools weatherTool) {
        this.chatClient = chatClient;
        this.weatherTool = weatherTool;
    }

    // fetch method::: get response from llm model
    // chatClient:: client for calling llm model
    // tool description : chatbot for tool calling
    public String fetch(String query) {
        return chatClient.prompt().tools(weatherTool).user(query).call().content();
    }

}
