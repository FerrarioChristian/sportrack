package it.unimib.icasiduso.sportrack.data.service;

import java.util.List;

public class AiService implements IAiService {
    public static String buildDietPrompt(String goal, int kcal, List<String> allergies) {
        StringBuilder sb = new StringBuilder();
        sb.append("Act as a professional sports nutritionist. ");
        sb.append("Generate a diet plan for the following goal: ").append(goal).append(". ");
        sb.append("Daily target: ").append(kcal).append(" kcal. ");

        if (allergies != null && !allergies.isEmpty()) {
            sb.append("Exclude the following foods/allergies: ").append(String.join(", ", allergies)).append(". ");
        }

        sb.append("Respond EXCLUSIVELY with a valid JSON object. ");
        sb.append("Do not include any introductory or concluding text like 'Here is your plan' or 'As an AI'. ");
        sb.append("The JSON must follow this exact structure: ");
        sb.append("{ \"goal\": \"").append(goal).append("\", ");
        sb.append("\"calories\": ").append(kcal).append(", ");
        sb.append("\"meals\": [ ");
        sb.append("{ \"name\": \"Breakfast\", \"items\": [\"...\"], \"kcal\": 0 }, ");
        sb.append("{ \"name\": \"Snack 1\", \"items\": [\"...\"], \"kcal\": 0 }, ");
        sb.append("{ \"name\": \"Lunch\", \"items\": [\"...\"], \"kcal\": 0 }, ");
        sb.append("{ \"name\": \"Snack 2\", \"items\": [\"...\"], \"kcal\": 0 }, ");
        sb.append("{ \"name\": \"Dinner\", \"items\": [\"...\"], \"kcal\": 0 } ");
        sb.append("] }");
        
        return sb.toString();
    }
}
