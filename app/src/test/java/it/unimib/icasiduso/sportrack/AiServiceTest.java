package it.unimib.icasiduso.sportrack;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.service.AiService;
import it.unimib.icasiduso.sportrack.utils.AiResponseValidator;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28}, application = android.app.Application.class)
public class AiServiceTest {

    @Test
    public void buildDietPrompt_containsCorrectInformation() {
        String goal = "Lose weight";
        int kcal = 2000;
        List<String> allergies = Arrays.asList("Nuts", "Dairy");

        String prompt = AiService.buildDietPrompt(goal, kcal, allergies);

        assertNotNull(prompt);
        assertTrue(prompt.contains(goal));
        assertTrue(prompt.contains(String.valueOf(kcal)));
        assertTrue(prompt.contains("Nuts"));
        assertTrue(prompt.contains("Dairy"));
        assertTrue(prompt.contains("JSON"));
    }

    @Test
    public void validateResponse_validJson_returnsSuccess() throws JSONException {
        String rawResponse = "Here is your plan: { \"goal\": \"test\", \"daily_calories\": 2000, \"days\": [] }";
        
        JSONObject schema = new JSONObject();
        schema.put("goal", "String");
        schema.put("daily_calories", "Integer");
        schema.put("days", "Array");

        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(rawResponse, schema);

        assertTrue(result.isSuccess());
        assertNotNull(result.getSanitizedData());
        assertTrue(result.getSanitizedData().contains("\"goal\":\"test\""));
    }

    @Test
    public void validateResponse_invalidJson_returnsFailure() throws JSONException {
        String rawResponse = "This is not a JSON";
        
        JSONObject schema = new JSONObject();
        schema.put("test", "String");

        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(rawResponse, schema);

        assertFalse(result.isSuccess());
    }

    @Test
    public void validateResponse_missingKey_returnsFailure() throws JSONException {
        String rawResponse = "{ \"goal\": \"test\" }";
        
        JSONObject schema = new JSONObject();
        schema.put("goal", "String");
        schema.put("daily_calories", "Integer");

        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(rawResponse, schema);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Missing Key: daily_calories"));
    }
}
