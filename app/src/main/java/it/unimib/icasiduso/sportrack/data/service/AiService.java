package it.unimib.icasiduso.sportrack.data.service;

import java.util.List;

public class AiService implements IAiService {
    public static String buildDietPrompt(String goal, int kcal, List<String> allergies, List<String> preferences) {
        int targetKcal = kcal;
        
        // Automatic adjustment based on the goal
        // Assuming kcal passed is the Maintenance value or the base input from user
        if (goal.equalsIgnoreCase("Perdita di peso") || goal.equalsIgnoreCase("Weight Loss")) {
            targetKcal = kcal - 500;
        } else if (goal.equalsIgnoreCase("Aumento massa muscolare") || goal.equalsIgnoreCase("Muscle Gain")) {
            targetKcal = kcal + 500;
        } else if (goal.equalsIgnoreCase("Definizione") || goal.equalsIgnoreCase("Definition")) {
            targetKcal = kcal - 300;
        }
        
        // Ensure safety floor
        if (targetKcal < 1200) targetKcal = 1200;

        StringBuilder sb = new StringBuilder();
        sb.append("Act as a professional sports nutritionist. ");
        sb.append("Generate a WEEKLY diet plan (7 days) for the following goal: ").append(goal).append(". ");
        sb.append("The user's base caloric intake is ").append(kcal).append(" kcal, ");
        sb.append("so the DAILY TARGET for this plan is ").append(targetKcal).append(" kcal. ");

        if (allergies != null && !allergies.isEmpty()) {
            sb.append("STRICTLY EXCLUDE the following foods/allergies: ").append(String.join(", ", allergies)).append(". ");
        }

        if (preferences != null && !preferences.isEmpty()) {
            sb.append("FOLLOW these dietary preferences: ").append(String.join(", ", preferences)).append(". ");
        }

        sb.append("Respond EXCLUSIVELY with a valid JSON object. ");
        sb.append("Do not include any introductory or concluding text. ");
        sb.append("The JSON must follow this exact structure: ");
        sb.append("{ \"goal\": \"").append(goal).append("\", ");
        sb.append("\"daily_calories\": ").append(targetKcal).append(", ");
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
