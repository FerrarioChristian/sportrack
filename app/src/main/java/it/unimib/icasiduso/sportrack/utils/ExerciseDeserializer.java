package it.unimib.icasiduso.sportrack.utils;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.lang.reflect.Type;

import it.unimib.icasiduso.sportrack.model.exercise.Exercise;

public class ExerciseDeserializer implements JsonDeserializer<Exercise> {
    @Override
    public Exercise deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();
        
        String name = getStringOrEmpty(jsonObject, "name");
        String type = getStringOrEmpty(jsonObject, "type");
        String muscle = getStringOrEmpty(jsonObject, "muscle");
        String equipment = getStringOrEmpty(jsonObject, "equipment");
        String difficulty = getStringOrEmpty(jsonObject, "difficulty");
        String instructions = getStringOrEmpty(jsonObject, "instructions");

        return new Exercise(name, type, muscle, equipment, difficulty, instructions);
    }

    private String getStringOrEmpty(JsonObject jsonObject, String memberName) {
        if (jsonObject.has(memberName) && !jsonObject.get(memberName).isJsonNull()) {
            return jsonObject.get(memberName).getAsString();
        }
        return "";
    }
}
