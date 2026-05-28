package it.unimib.icasiduso.sportrack.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Test class for {@link AiResponseValidator}.
 * This suite demonstrates defensive programming by validating how the system handles
 * unpredictable, malformed, or unsafe AI outputs.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28}, application = android.app.Application.class)
public class AiResponseValidatorTest {

    private JSONObject basicSchema;

    @Before
    public void setUp() throws JSONException {
        basicSchema = new JSONObject();
        basicSchema.put("goal", "String");
        basicSchema.put("daily_calories", "Integer");
        
        JSONArray daysSchema = new JSONArray();
        JSONObject dayObj = new JSONObject();
        dayObj.put("day", "String");
        daysSchema.put(dayObj);
        
        basicSchema.put("days", daysSchema);
    }

    /**
     * Verifies that a valid JSON embedded within conversational text is correctly
     * extracted, parsed, and validated against the expected schema.
     */
    @Test
    public void validate_validJsonInText_returnsSuccess() {
        String raw = "Sure, here is your plan: { \"goal\": \"Weight Loss\", \"daily_calories\": 1500, \"days\": [ { \"day\": \"Monday\" } ] } Hope it helps!";
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, basicSchema);
        
        assertTrue(result.isSuccess());
        assertNotNull(result.getSanitizedData());
        assertTrue(result.getSanitizedData().contains("Weight Loss"));
    }

    /**
     * Ensures that safety constraints are enforced by checking if the AI output
     * contains any forbidden terms (e.g., allergies or safety blacklists).
     */
    @Test
    public void validate_forbiddenTerms_returnsFailure() {
        String raw = "{ \"goal\": \"Weight Loss\", \"daily_calories\": 1500, \"days\": [ { \"day\": \"Peanut Butter Monday\" } ] }";
        List<String> forbidden = Collections.singletonList("Peanut");
        
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, basicSchema, forbidden);
        
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Safety violation"));
        assertTrue(result.getMessage().contains("Peanut"));
    }

    @Test
    public void validate_typeMismatch_returnsFailure() {
        String raw = "{ \"goal\": \"Weight Loss\", \"daily_calories\": \"many\", \"days\": [] }";
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, basicSchema);
        
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Type Mismatch"));
    }

    @Test
    public void validate_missingKey_returnsFailure() {
        String raw = "{ \"goal\": \"Weight Loss\", \"days\": [] }";
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, basicSchema);
        
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Missing Key: daily_calories"));
    }

    /**
     * Checks how the system handles AI "hallucinations" where no JSON payload
     * is provided in the response text.
     */
    @Test
    public void validate_hallucinationWithNoJson_returnsFailure() {
        String raw = "As an AI, I suggest you eat healthy but I cannot provide a JSON.";
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, basicSchema);
        
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Hallucination detected"));
    }

    @Test
    public void validate_fullAppSchema_worksCorrectly() throws JSONException {
        JSONObject fullSchema = new JSONObject();
        fullSchema.put("goal", "String");
        fullSchema.put("daily_calories", "Integer");
        
        JSONArray daysArray = new JSONArray();
        JSONObject dayObj = new JSONObject();
        dayObj.put("day", "String");
        
        JSONArray mealsArray = new JSONArray();
        JSONObject mealObj = new JSONObject();
        mealObj.put("type", "String");
        
        JSONArray foodsArray = new JSONArray();
        JSONObject foodObj = new JSONObject();
        foodObj.put("label", "String");
        foodObj.put("calories", "Number");
        foodObj.put("protein", "Number");
        foodObj.put("fat", "Number");
        foodObj.put("carbs", "Number");
        
        foodsArray.put(foodObj);
        mealObj.put("foods", foodsArray);
        mealsArray.put(mealObj);
        dayObj.put("meals", mealsArray);
        daysArray.put(dayObj);
        fullSchema.put("days", daysArray);

        String raw = "{ \"goal\": \"Gain Muscle\", \"daily_calories\": 3000, \"days\": [ " +
                "{ \"day\": \"Monday\", \"meals\": [ " +
                "{ \"type\": \"Breakfast\", \"foods\": [ " +
                "{ \"label\": \"Oats\", \"calories\": 300, \"protein\": 10, \"fat\": 5, \"carbs\": 50 } " +
                "] } ] } ] }";
        
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, fullSchema);
        assertTrue(result.getMessage(), result.isSuccess());
    }

    @Test
    public void validate_jsonInMarkdown_returnsSuccess() {
        String raw = "Here is the JSON:\n```json\n{ \"goal\": \"Test\", \"daily_calories\": 2000, \"days\": [] }\n```\nEnjoy!";
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, basicSchema);
        assertTrue(result.isSuccess());
    }

    @Test
    public void validate_numberAsString_worksCorrectly() {
        String raw = "{ \"goal\": \"Test\", \"daily_calories\": \"2000\", \"days\": [] }";
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, basicSchema);
        assertTrue(result.isSuccess());
    }

    @Test
    public void validate_invalidJsonFormat_returnsFailure() {
        String raw = "{ \"goal\": \"Test\", \"daily_calories\": 2000, \"days\": [ { \"day\": \"Monday\" } "; // Missing closing braces
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, basicSchema);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Invalid JSON format"));
    }
}
