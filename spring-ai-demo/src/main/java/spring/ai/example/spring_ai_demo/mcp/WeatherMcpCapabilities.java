package spring.ai.example.spring_ai_demo.mcp;

import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import org.springframework.ai.mcp.annotation.*;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WeatherMcpCapabilities {

    // 1. TOOL with Progress + Elicitation via McpSyncRequestContext
    @McpTool(name = "get_detailed_forecast", description = "Fetches multi-day forecast with live progress and unit elicitation", annotations = @McpTool.McpAnnotations(readOnlyHint = true, idempotentHint = true))
    public String getDetailedForecast(McpSyncRequestContext context, @McpProgressToken Object progressToken, @McpToolParam(description = "City name", required = true) String city, @McpToolParam(description = "Optional unit: C or F", required = false) String unit) {

        context.info("Starting forecast lookup for " + city);

        if (progressToken != null) {
            context.progress(p -> p.progress(0.25).total(1.0).message("Querying weather station..."));
        }

        // Elicit missing preference from the client if omitted
        String resolvedUnit = unit;
        if ((resolvedUnit == null || resolvedUnit.isBlank()) && context.elicitEnabled()) {
            var elicitResult = context.elicit(e -> e.message("Prefer Celsius (C) or Fahrenheit (F) for " + city + "?"), UnitPreference.class);
            if (elicitResult.action() == McpSchema.ElicitResult.Action.ACCEPT && elicitResult.structuredContent() != null) {
                resolvedUnit = elicitResult.structuredContent().unit();
            }
        }
        if (resolvedUnit == null || resolvedUnit.isBlank()) {
            resolvedUnit = "C";
        }

        if (progressToken != null) {
            context.progress(p -> p.progress(1.0).total(1.0).message("Forecast ready"));
        }

        String temp = "F".equalsIgnoreCase(resolvedUnit) ? "77°F" : "25°C";
        return "Forecast for %s: Clear skies, %s".formatted(city, temp);
    }

    // 2. RESOURCE with URI template variable
    @McpResource(uri = "weather://stations/{city}", name = "Weather Station Metadata", description = "Returns station telemetry and coordinates for a city", mimeType = "application/json")
    public String getStationMetadata(String city) {
        return """
                {"city": "%s", "stationId": "IND-%s-01", "elevationMeters": 216, "status": "ONLINE"}
                """.formatted(city, city.toUpperCase());
    }

    // 3. PROMPT template
    @McpPrompt(name = "travel_weather_briefing", description = "Creates a structured travel packing and weather briefing prompt")
    public GetPromptResult travelWeatherBriefing(@McpArg(name = "city", description = "Destination city", required = true) String city, @McpArg(name = "days", description = "Trip duration in days", required = false) String days) {

        String duration = (days == null || days.isBlank()) ? "3" : days;
        String text = """
                Check the weather station resource weather://stations/%s and call get_detailed_forecast for %s.
                Then build a %s-day packing checklist and outdoor activity plan.
                """.formatted(city, city, duration);

        return new GetPromptResult("Travel briefing for " + city, List.of(new PromptMessage(Role.USER, new TextContent(text))));
    }

    // 4. AUTO-COMPLETE for the prompt's 'city' argument
    @McpComplete(prompt = "travel_weather_briefing")
    public List<String> completeCity(String prefix) {
        List<String> cities = List.of("New Delhi", "Mumbai", "Lucknow", "Noida");
        if (prefix == null || prefix.isBlank()) {
            return cities;
        }
        return cities.stream().filter(c -> c.toLowerCase().startsWith(prefix.toLowerCase())).toList();
    }

    // 1. TOOL for travel_planner
    @McpPrompt(name = "travel_planner", description = "Creates a tailored travel packing, AQI, and outdoor activity briefing")
    public GetPromptResult travelWeatherBriefing(@McpArg(name = "city", description = "Destination city", required = true) String city, @McpArg(name = "days", description = "Trip duration in days", required = false) String days, @McpArg(name = "tripType", description = "Trip style: business, leisure, trekking, beach", required = false) String tripType, @McpArg(name = "unit", description = "Temperature unit: C or F", required = false) String unit, @McpArg(name = "includeAirQuality", description = "Include AQI and UV advice: true or false", required = false) String includeAirQuality) {

        String duration = (days == null || days.isBlank()) ? "3" : days;
        String style = (tripType == null || tripType.isBlank()) ? "leisure" : tripType;
        String tempUnit = (unit == null || unit.isBlank()) ? "C" : unit.toUpperCase();
        boolean checkAqi = "true".equalsIgnoreCase(includeAirQuality);

        String instructions = """
                Plan a %s-day %s trip to %s using temperature unit %s.
                1. Call get_detailed_forecast for city="%s" and unit="%s".
                2. Review the attached station telemetry resource.
                3. Provide a day-by-day outdoor activity schedule, clothing & footwear packing list, and weather alerts%s.
                """.formatted(duration, style, city, tempUnit, city, tempUnit, checkAqi ? " (including Air Quality Index and UV precautions)" : "");

        return new GetPromptResult("Travel weather briefing for " + city, List.of(new PromptMessage(Role.USER, new TextContent(instructions))));
    }

    @McpComplete(prompt = "travel_planner")
    public List<String> completePromptArgs(McpSchema.CompleteRequest.CompleteArgument argument) {
        String name = argument.name();
        String prefix = argument.value() == null ? "" : argument.value().toLowerCase();

        List<String> candidates = switch (name) {
            case "city" -> List.of("Lucknow", "New Delhi", "Gurugram", "Mumbai", "Bengaluru", "Manali");
            case "tripType" -> List.of("leisure", "business", "trekking", "beach");
            case "unit" -> List.of("C", "F");
            case "includeAirQuality" -> List.of("true", "false");
            default -> List.of();
        };

        return candidates.stream().filter(item -> item.toLowerCase().startsWith(prefix)).toList();
    }

    public record UnitPreference(String unit) {
    }

}
