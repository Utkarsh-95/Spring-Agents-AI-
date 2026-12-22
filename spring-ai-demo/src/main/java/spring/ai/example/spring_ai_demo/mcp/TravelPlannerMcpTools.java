package spring.ai.example.spring_ai_demo.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Component
public class TravelPlannerMcpTools {

    @McpTool(
            name = "search_stays",
            description = "Finds recommended hotels or homestays in a city for a given trip style",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, idempotentHint = true)
    )
    public List<StayOption> searchStays(
            @McpToolParam(description = "Destination city", required = true) String city,
            @McpToolParam(description = "Trip style: leisure, business, trekking, beach", required = true) String tripType) {

        return List.of(
                new StayOption(city + " Ridge View Lodge", "Old " + city, 4500, 4.7),
                new StayOption(city + " Central Residency", "Mall Road / Center", 3200, 4.3)
        );
    }

    @McpTool(
            name = "estimate_trip_budget",
            description = "Calculates estimated trip cost in INR based on days and nightly stay price",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, idempotentHint = true)
    )
    public BudgetBreakdown estimateTripBudget(
            @McpToolParam(description = "Destination city", required = true) String city,
            @McpToolParam(description = "Number of days", required = true) int days,
            @McpToolParam(description = "Nightly stay rate in INR", required = true) int nightlyRateInr) {

        int stayTotal = Math.max(1, days - 1) * nightlyRateInr;
        int dailyExpenses = days * 1800; // meals + local transit
        return new BudgetBreakdown(city, days, stayTotal, dailyExpenses, stayTotal + dailyExpenses);
    }

    // Write action (readOnlyHint = false) that saves the finalized itinerary to disk
    @McpTool(
            name = "save_itinerary_file",
            description = "Saves the finalized travel itinerary Markdown document to the local itineraries folder",
            annotations = @McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false)
    )
    public String saveItineraryFile(
            McpSyncRequestContext context,
            @McpToolParam(description = "Destination city name", required = true) String city,
            @McpToolParam(description = "Complete Markdown itinerary content", required = true) String markdownContent) throws Exception {

        context.info("Saving itinerary file for " + city);
        Path dir = Path.of("itineraries");
        Files.createDirectories(dir);

        String safeName = city.toLowerCase().replaceAll("[^a-z0-9]+", "-") + "-itinerary.md";
        Path file = dir.resolve(safeName);
        Files.writeString(file, markdownContent);

        return "Saved itinerary successfully to " + file.toAbsolutePath();
    }

    public record StayOption(String name, String area, int pricePerNightInr, double rating) {
    }

    public record BudgetBreakdown(String city, int days, int stayTotalInr, int foodAndLocalInr, int grandTotalInr) {
    }
}
