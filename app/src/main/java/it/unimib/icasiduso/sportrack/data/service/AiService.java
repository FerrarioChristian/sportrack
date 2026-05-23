package it.unimib.icasiduso.sportrack.data.service;

import java.util.List;

public class AiService implements IAiService {
    public static String buildDietPrompt(String goal, int kcal, List<String> allergies, List<String> preferences) {
        int targetKcal = kcal;
        
        if (goal.equalsIgnoreCase("Perdita di peso") || goal.equalsIgnoreCase("Weight Loss")) {
            targetKcal = kcal - 500;
        } else if (goal.equalsIgnoreCase("Aumento massa muscolare") || goal.equalsIgnoreCase("Muscle Gain")) {
            targetKcal = kcal + 500;
        } else if (goal.equalsIgnoreCase("Definizione") || goal.equalsIgnoreCase("Definition")) {
            targetKcal = kcal - 300;
        }
        
        if (targetKcal < 1200) targetKcal = 1200;

        StringBuilder sb = new StringBuilder();
        sb.append("Act as a professional sports nutritionist. ");
        sb.append("Generate a COMPLETE 7-day diet plan (Monday to Sunday) for goal: ").append(goal).append(". ");
        sb.append("Daily target: ").append(targetKcal).append(" kcal. ");

        if (allergies != null && !allergies.isEmpty()) {
            sb.append("STRICTLY EXCLUDE: ").append(String.join(", ", allergies)).append(". ");
        }

        if (preferences != null && !preferences.isEmpty()) {
            sb.append("PREFERENCES: ").append(String.join(", ", preferences)).append(". ");
        }

        sb.append("For EVERY food, assign a 'category' from this list: [Protein, Carbs, Vegetables, Fruit, Dairy, Fat, Snack]. ");
        sb.append("Do NOT provide image URLs. ");
        
        sb.append("Respond ONLY with a valid JSON object. No markdown, no triple backticks. ");
        sb.append("The JSON MUST use these EXACT keys: 'goal', 'daily_calories', 'days', 'day', 'meals', 'type', 'foods', 'label', 'calories', 'protein', 'fat', 'carbs', 'category'. ");
        sb.append("Structure: ");
        sb.append("{ ");
        sb.append("  \"goal\": \"").append(goal).append("\", ");
        sb.append("  \"daily_calories\": ").append(targetKcal).append(", ");
        sb.append("  \"days\": [ ");
        sb.append("    { ");
        sb.append("      \"day\": \"Monday\", ");
        sb.append("      \"meals\": [ ");
        sb.append("        { ");
        sb.append("          \"type\": \"Breakfast\", ");
        sb.append("          \"foods\": [ ");
        sb.append("            { \"label\": \"Oatmeal\", \"calories\": 300, \"protein\": 10, \"fat\": 5, \"carbs\": 45, \"category\": \"Carbs\" } ");
        sb.append("          ] ");
        sb.append("        } ");
        sb.append("      ] ");
        sb.append("    } ");
        sb.append("  ] ");
        sb.append("}");
        
        return sb.toString();
    }
}
