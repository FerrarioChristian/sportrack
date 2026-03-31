package it.unimib.icasiduso.sportrack.data.service;

import java.util.List;

public class AiService implements IAiService    {
    public static String buildDietPrompt(String goal, int kcal, List<String> allergies) {
        StringBuilder sb = new StringBuilder();
        sb.append("Agisci come un nutrizionista sportivo. ");
        sb.append("Genera un piano per l'obiettivo: ").append(goal).append(". ");
        sb.append("Target: ").append(kcal).append(" kcal. ");

        if (allergies != null && !allergies.isEmpty()) {
            sb.append("Escludi questi alimenti/allergie: ").append(String.join(", ", allergies)).append(". ");
        }

        sb.append("Suddividi in Colazione, Spuntino, Pranzo, Merenda e Cena con grammature.");
        return sb.toString();
    }
}