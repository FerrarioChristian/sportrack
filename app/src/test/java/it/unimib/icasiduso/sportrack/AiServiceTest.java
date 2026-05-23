package it.unimib.icasiduso.sportrack;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.service.AiService;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28}, application = android.app.Application.class)
public class AiServiceTest {

    @Test
    public void buildDietPrompt_containsCorrectInformation() {
        String goal = "Weight Loss";
        int kcal = 2000;
        List<String> allergies = Arrays.asList("Nuts", "Dairy");
        List<String> preferences = Collections.singletonList("Vegan");

        String prompt = AiService.buildDietPrompt(goal, kcal, allergies, preferences);

        assertNotNull(prompt);
        assertTrue(prompt.contains(goal));
        assertTrue(prompt.contains("the DAILY TARGET for this plan is 1500 kcal")); // 2000 - 500
        assertTrue(prompt.contains("Nuts"));
        assertTrue(prompt.contains("Dairy"));
        assertTrue(prompt.contains("Vegan"));
        assertTrue(prompt.contains("JSON"));
    }

    @Test
    public void buildDietPrompt_weightGainAdjustment() {
        String goal = "Muscle Gain";
        int kcal = 2500;
        String prompt = AiService.buildDietPrompt(goal, kcal, null, null);
        assertTrue(prompt.contains("the DAILY TARGET for this plan is 3000 kcal")); // 2500 + 500
    }

    @Test
    public void buildDietPrompt_safetyFloorApplied() {
        String goal = "Weight Loss";
        int kcal = 1400;
        String prompt = AiService.buildDietPrompt(goal, kcal, null, null);
        assertTrue(prompt.contains("the DAILY TARGET for this plan is 1200 kcal")); // 1400 - 500 = 900 -> floor 1200
    }
}
