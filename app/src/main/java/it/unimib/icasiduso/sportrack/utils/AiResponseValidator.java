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
 * Ensures JSON schema integrity, type safety, and filters hallucinations.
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
     * @param rawResponse The raw string from Gemini/LLM.
     * @param schema A JSONObject representing expected keys and their types (e.g. {"calories": "Integer"})
     */
    public static ValidationResult validate(String rawResponse, JSONObject schema) {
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

            Iterator<String> keys = schema.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                String expectedType = schema.getString(key);

                if (!jsonObject.has(key)) {
                    return new ValidationResult(false, "Missing Key: " + key, null);
                }

                if (!checkType(jsonObject, key, expectedType)) {
                    return new ValidationResult(false, "Type Mismatch for '" + key + "': Expected " + expectedType, null);
                }
            }

            String sanitized = jsonObject.toString();
            
            return new ValidationResult(true, "Validation Passed", sanitized);

        } catch (JSONException e) {
            Log.e(TAG, "Validation error: " + e.getMessage());
            return new ValidationResult(false, "Invalid JSON format: " + e.getMessage(), null);
        }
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
        switch (type) {
            case "Integer":
                return obj.opt(key) instanceof Integer || (obj.opt(key) instanceof String && isInteger(obj.getString(key)));
            case "String":
                return obj.opt(key) instanceof String;
            case "List":
            case "Array":
                return obj.opt(key) instanceof JSONArray;
            case "Boolean":
                return obj.opt(key) instanceof Boolean;
            default:
                return true;
        }
    }

    private static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
