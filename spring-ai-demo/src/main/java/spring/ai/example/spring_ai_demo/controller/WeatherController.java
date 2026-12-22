package spring.ai.example.spring_ai_demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import spring.ai.example.spring_ai_demo.service.WeatherService;
import spring.ai.example.spring_ai_demo.tools.WeatherTools;

@RestController
@RequestMapping("/api/tools")
public class WeatherController {

    // WeatherController -> WeatherService -> GetWeatherClientConfig -> WeatherTools

    private final WeatherService weatherService;
    private final WeatherTools weatherTools;

    public WeatherController(WeatherService weatherService, WeatherTools weatherTools) {
        this.weatherService = weatherService;
        this.weatherTools = weatherTools;
    }

    @GetMapping("/weather")
    public String fetch(@RequestParam(required = true) String query) {
        return weatherService.fetch(query);
    }

    @GetMapping("/weather-test")
    public String fetchTest(@RequestParam(required = true) String query) {
        // fetch the weather details directly from weather api
        return weatherTools.getWeather(query);
    }
}
