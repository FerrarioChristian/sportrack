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

    @Test
    public void validate_validJsonInText_returnsSuccess() {
        String raw = "Sure, here is your plan: { \"goal\": \"Weight Loss\", \"daily_calories\": 1500, \"days\": [ { \"day\": \"Monday\" } ] } Hope it helps!";
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, basicSchema);
        
        assertTrue(result.isSuccess());
        assertNotNull(result.getSanitizedData());
        assertTrue(result.getSanitizedData().contains("Weight Loss"));
    }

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

    @Test
    public void validate_hallucinationWithNoJson_returnsFailure() {
        String raw = "As an AI, I suggest you eat healthy but I cannot provide a JSON.";
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, basicSchema);
        
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Hallucination detected"));
    }

    @Test
    public void validate_nestedSchema_worksCorrectly() throws JSONException {
        JSONObject nestedSchema = new JSONObject();
        JSONObject inner = new JSONObject();
        inner.put("key", "String");
        nestedSchema.put("outer", inner);

        String raw = "{ \"outer\": { \"key\": \"value\" } }";
        AiResponseValidator.ValidationResult result = AiResponseValidator.validate(raw, nestedSchema);
        
        assertTrue(result.isSuccess());
    }
}
