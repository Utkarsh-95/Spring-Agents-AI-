package spring.ai.example.spring_ai_demo.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class McpWeatherTool {

    private final RestClient restClient;

    @Value("${app.weather.api-key}")
    private String weatherApiKey;

    public McpWeatherTool(RestClient restClient) {
        this.restClient = restClient;
    }

    @McpTool(description = "Get the current day as per date of month")
    public String getDay(@McpToolParam(description = "dd/mm/yy", required = true) String day) {
        return "The current day is " + day + " is Tuesday";
    }

    @McpTool(description = "Get the current time for a given city")
    public String getTime(@McpToolParam(description = "Name of the city", required = true) String city) {
        return "The current time in " + city + " is 12:15 am with unknown timezone";
    }

    @McpTool(description = "Get the current weather for a given city")
    public String getWeather(@McpToolParam(description = "city of which we want to get weather information", required = true) String city) {
        System.out.println("get weather information of given city from mcp client is " + city);

        var response = restClient.get()
                .uri(builder -> builder.path("/current.json")
                        .queryParam("key", weatherApiKey)
                        .queryParam("q", city).build())
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {
                });

        return response.toString();
    }
}


/*

SID=$(curl -s -i -X POST http://localhost:8080/mcp -H "Content-Type: application/json" -H "Accept: application/json, text/event-stream" -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-11-25","capabilities":{},"clientInfo":{"name":"gitbash","version":"1.0"}}}' | grep -i "^Mcp-Session-Id:" | awk '{print $2}' | tr -d '\r') && echo "Session ID: $SID"

curl -s -X POST http://localhost:8080/mcp -H "Content-Type: application/json" -H "Accept: application/json, text/event-stream" -H "Mcp-Session-Id: $SID" -d '{"jsonrpc":"2.0","method":"notifications/initialized"}'

curl -s -X POST http://localhost:8080/mcp -H "Content-Type: application/json" -H "Accept: application/json, text/event-stream" -H "Mcp-Session-Id: $SID" -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"getWeather","arguments":{"city":"New Delhi"}}}'

* */