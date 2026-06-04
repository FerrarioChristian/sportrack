package it.unimib.icasiduso.sportrack.utils;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Validation layer for AI-generated responses.
 * Follows the Single Responsibility Principle (SRP) by exclusively handling
 * the sanitization, structural verification, and safety filtering of LLM outputs.
 * Ensures JSON schema integrity, type safety, and mitigates hallucinations.
 */
public class AiResponseValidator {
    private static final String TAG = "AiResponseValidator";

    private static final List<String> HALLUCINATION_PATTERNS = Arrays.asList(
            "As an AI", "Here is your plan", "I suggest", "Disclaimer:", 
            "I hope this helps", "based on your request"
    );

    public static class ValidationResult {
        private final boolean success;
        private final String message;
        private final String sanitizedData;

        public ValidationResult(boolean success, String message, String sanitizedData) {
            this.success = success;
            this.message = message;
            this.sanitizedData = sanitizedData;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public String getSanitizedData() { return sanitizedData; }
    }

    /**
     * Validates and sanitizes the raw AI string.
     */
    public static ValidationResult validate(String rawResponse, JSONObject schema) {
        return validate(rawResponse, schema, null);
    }

    /**
     * Validates and sanitizes the raw AI string with advanced safety checks.
     * This is a defensive programming barrier that ensures only safe, perfectly structured
     * JSON reaches the rest of the application.
     *
     * @param rawResponse The raw string from Gemini/LLM, which may contain markdown or conversational filler.
     * @param schema A {@link JSONObject} representing the expected keys and their specific types.
     * @param forbiddenTerms A list of terms (e.g., allergies) that should absolutely not appear in the payload.
     * @return A {@link ValidationResult} indicating success or failure, alongside the sanitized JSON payload.
     */
    public static ValidationResult validate(String rawResponse, JSONObject schema, List<String> forbiddenTerms) {
        try {
            // 1. Hallucination Filter & Extraction
            String extractedJson = extractJson(rawResponse);
            if (containsMetaTalk(rawResponse) && extractedJson.isEmpty()) {
                return new ValidationResult(false, "Hallucination detected: Response contains meta-talk without valid JSON", null);
            }

            if (extractedJson.isEmpty()) {
                return new ValidationResult(false, "No JSON block found in response", null);
            }

            JSONObject jsonObject = new JSONObject(extractedJson);

            // 2. Safety Check (Forbidden Terms / Allergies)
            if (forbiddenTerms != null && !forbiddenTerms.isEmpty()) {
                String violation = checkSafetyViolations(jsonObject, forbiddenTerms);
                if (violation != null) {
                    return new ValidationResult(false, "Safety violation: Found '" + violation + "' in AI result despite exclusion request.", null);
                }
            }

            // 3. Schema Validation
            String errorMessage = validateRecursive(jsonObject, schema);
            if (errorMessage != null) {
                return new ValidationResult(false, errorMessage, null);
            }

            String sanitized = jsonObject.toString();
            return new ValidationResult(true, "Validation Passed", sanitized);

        } catch (JSONException e) {
            Log.e(TAG, "Validation error: " + e.getMessage());
            return new ValidationResult(false, "Invalid JSON format: " + e.getMessage(), null);
        }
    }

    /**
     * Performs a strict blacklist check against the generated payload.
     * Ensures that sensitive or restricted terms (e.g., user allergies) do not
     * leak into the final generated diet.
     *
     * @param obj The parsed JSON payload from the AI.
     * @param forbiddenTerms List of terms to filter out.
     * @return The forbidden term that triggered the violation, or null if the payload is safe.
     */
    private static String checkSafetyViolations(JSONObject obj, List<String> forbiddenTerms) {
        String fullContent = obj.toString().toLowerCase();
        for (String term : forbiddenTerms) {
            // Basic heuristic: check if the forbidden term (e.g., "Nuts") appears in the JSON content
            if (fullContent.contains(term.toLowerCase())) {
                return term;
            }
        }
        return null;
    }

    private static String validateRecursive(JSONObject obj, JSONObject schema) throws JSONException {
        Iterator<String> keys = schema.keys();
        while (keys.hasNext()) {
            String key = keys.next();

            if (!obj.has(key)) {
                return "Missing Key: " + key;
            }

            Object expected = schema.get(key);
            if (expected instanceof String) {
                if (!checkType(obj, key, (String) expected)) {
                    return "Type Mismatch for '" + key + "': Expected " + expected;
                }
            } else if (expected instanceof JSONObject) {
                JSONObject nestedObj = obj.optJSONObject(key);
                if (nestedObj == null) return "Key '" + key + "' should be an Object";
                String nestedError = validateRecursive(nestedObj, (JSONObject) expected);
                if (nestedError != null) return nestedError;
            } else if (expected instanceof JSONArray) {
                JSONArray nestedArray = obj.optJSONArray(key);
                if (nestedArray == null) return "Key '" + key + "' should be an Array";
                
                JSONArray arraySchema = (JSONArray) expected;
                if (arraySchema.length() > 0) {
                    Object itemSchema = arraySchema.get(0);
                    for (int i = 0; i < nestedArray.length(); i++) {
                        if (itemSchema instanceof JSONObject) {
                            JSONObject item = nestedArray.optJSONObject(i);
                            if (item == null) return "Array '" + key + "' item at " + i + " should be an Object";
                            String itemError = validateRecursive(item, (JSONObject) itemSchema);
                            if (itemError != null) return itemError + " (in array '" + key + "' at index " + i + ")";
                        } else if (itemSchema instanceof String) {
                            if (!checkType(nestedArray, i, (String) itemSchema)) {
                                return "Type Mismatch in array '" + key + "' at " + i + ": Expected " + itemSchema;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    private static String extractJson(String input) {
        if (input == null) return "";
        int firstBrace = input.indexOf('{');
        int lastBrace = input.lastIndexOf('}');
        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            return input.substring(firstBrace, lastBrace + 1);
        }
        return "";
    }

    private static boolean containsMetaTalk(String input) {
        for (String pattern : HALLUCINATION_PATTERNS) {
            if (input.toLowerCase().contains(pattern.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private static boolean checkType(JSONObject obj, String key, String type) throws JSONException {
        Object val = obj.opt(key);
        return checkValueType(val, type);
    }

    private static boolean checkType(JSONArray array, int index, String type) {
        Object val = array.opt(index);
        return checkValueType(val, type);
    }

    private static boolean checkValueType(Object val, String type) {
        switch (type) {
            case "Integer":
                return val instanceof Integer || val instanceof Long || (val instanceof String && isInteger((String) val));
            case "Double":
            case "Number":
                return val instanceof Number || (val instanceof String && isDouble((String) val));
            case "String":
                return val instanceof String;
            case "List":
            case "Array":
                return val instanceof JSONArray;
            case "Boolean":
                return val instanceof Boolean;
            default:
                return true;
        }
    }

    private static boolean isInteger(String s) {
        try {
            Long.parseLong(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean isDouble(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
