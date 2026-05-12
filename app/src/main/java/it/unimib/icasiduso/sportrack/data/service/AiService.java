package it.unimib.icasiduso.sportrack.data.service;

import java.util.List;

public class AiService implements IAiService {
    public static String buildDietPrompt(String goal, int kcal, List<String> allergies) {
        StringBuilder sb = new StringBuilder();
        sb.append("Act as a professional sports nutritionist. ");
        sb.append("Generate a WEEKLY diet plan (7 days) for the following goal: ").append(goal).append(". ");
        sb.append("Daily target: ").append(kcal).append(" kcal. ");

        if (allergies != null && !allergies.isEmpty()) {
            sb.append("Exclude the following foods/allergies: ").append(String.join(", ", allergies)).append(". ");
        }

        sb.append("Respond EXCLUSIVELY with a valid JSON object. ");
        sb.append("Do not include any introductory or concluding text. ");
        sb.append("The JSON must follow this exact structure: ");
        sb.append("{ \"goal\": \"").append(goal).append("\", ");
        sb.append("\"daily_calories\": ").append(kcal).append(", ");
        sb.append("\"days\": [ ");
        sb.append("{ \"day\": \"Monday\", \"meals\": [ ");
        sb.append("{ \"type\": \"Breakfast\", \"foods\": [ ");
        sb.append("{ \"label\": \"Food Name\", \"calories\": 200, \"protein\": 10, \"fat\": 5, \"carbs\": 25 } ");
        sb.append("] }, ");
        sb.append("{ \"type\": \"Lunch\", \"foods\": [ ... ] }, ");
        sb.append("{ \"type\": \"Dinner\", \"foods\": [ ... ] } ");
        sb.append("] }, ");
        sb.append("{ \"day\": \"Tuesday\", \"meals\": [ ... ] }, ");
        sb.append("... (repeat for all 7 days) ");
        sb.append("] }");
        
        return sb.toString();
    }
}
