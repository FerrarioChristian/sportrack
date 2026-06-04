package it.unimib.icasiduso.sportrack.data.repository.diet;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiCallback;
import it.unimib.icasiduso.sportrack.data.source.diet.IDietDataSource;
import it.unimib.icasiduso.sportrack.data.service.AiService;
import it.unimib.icasiduso.sportrack.model.ai.AiFeedback;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealFood;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;
import it.unimib.icasiduso.sportrack.utils.AiResponseValidator;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;

public class DietRepository implements IDietRepository {

    private static final String TAG = DietRepository.class.getSimpleName();

    private final IDietDataSource.Local dietLocalDataSource;
    private final IDietDataSource.Remote dietRemoteDataSource;

    public DietRepository(IDietDataSource.Local dietLocalDataSource,
                          IDietDataSource.Remote dietRemoteDataSource) {
        this.dietLocalDataSource = dietLocalDataSource;
        this.dietRemoteDataSource = dietRemoteDataSource;
    }

    @Override
    public void getAiDietPlan(String goal, int kcal, List<String> allergies, List<String> preferences, GetDietPlanCallback callback) {
        Log.d(TAG, "getAiDietPlan: Avvio generazione per " + goal + " (" + kcal + " kcal)");

        String prompt = AiService.buildDietPrompt(goal, kcal, allergies, preferences);

        dietRemoteDataSource.generateDietPlan(prompt, new GeminiCallback() {
            @Override
            public void onProgress(String chunk) {
                callback.onProgress(chunk);
            }

            @Override
            public void onError(String message) {
                Log.e(TAG, "onError: Errore durante la generazione -> " + message);
                callback.onError(message);
            }

            @Override
            public void onComplete() {
            }

            @Override
            public void onComplete(String fullResult) {
                Log.d(TAG, "onComplete: Piano ricevuto. Avvio validazione.");

                try {
                    JSONObject schema = new JSONObject();
                    schema.put("goal", "String");
                    schema.put("daily_calories", "Number");
                    
                    JSONArray daysArraySchema = new JSONArray();
                    JSONObject daySchema = new JSONObject();
                    daySchema.put("day", "String");
                    
                    JSONArray mealsArraySchema = new JSONArray();
                    JSONObject mealSchema = new JSONObject();
                    mealSchema.put("type", "String");
                    
                    JSONArray foodsArraySchema = new JSONArray();
                    JSONObject foodSchema = new JSONObject();
                    foodSchema.put("label", "String");
                    foodSchema.put("calories", "Number");
                    foodSchema.put("protein", "Number");
                    foodSchema.put("fat", "Number");
                    foodSchema.put("carbs", "Number");
                    foodSchema.put("category", "String");
                    
                    foodsArraySchema.put(foodSchema);
                    mealSchema.put("foods", foodsArraySchema);
                    mealsArraySchema.put(mealSchema);
                    
                    daySchema.put("meals", mealsArraySchema);
                    daysArraySchema.put(daySchema);
                    
                    schema.put("days", daysArraySchema);

                    AiResponseValidator.ValidationResult validationResult = 
                            AiResponseValidator.validate(fullResult, schema, allergies);

                    if (validationResult.isSuccess()) {
                        String sanitizedJson = validationResult.getSanitizedData();
                        
                        DietPlan dietPlan = new DietPlan(goal, kcal, sanitizedJson);
                        dietLocalDataSource.saveDietPlan(dietPlan);
                        
                        // Load into MealPlan and MealFood
                        loadIntoFoodSystem(sanitizedJson);
                        
                        callback.onComplete(sanitizedJson);
                        callback.onSuccess(dietPlan);
                    } else {
                        Log.e(TAG, "Validation Failed: " + validationResult.getMessage());
                        callback.onError("Errore validazione AI: " + validationResult.getMessage());
                    }

                } catch (JSONException e) {
                    Log.e(TAG, "onComplete: Errore nella configurazione dello schema", e);
                    callback.onError("Errore interno di validazione.");
                }
            }
        });
    }

    @Override
    public void loadIntoFoodSystem(String json) {
        try {
            JSONObject root = new JSONObject(json);
            String userId = FirebaseAuth.getInstance().getUid();
            if (userId == null) return;

            IMealPlanRepository mealPlanRepo = ServiceLocator.getInstance().getMealPlanRepository();
            IMealFoodRepository mealFoodRepo = ServiceLocator.getInstance().getMealFoodRepository();
            IFoodRepository foodRepo = ServiceLocator.getInstance().getFoodRepository();

            String goalTitle = root.optString("goal", "AI Plan");
            MealPlan newPlan = new MealPlan(userId, "AI Diet: " + goalTitle);
            
            mealPlanRepo.newMealPlan(newPlan, new IMealPlanRepository.SaveMealPlanCallback() {
                @Override
                public void onSuccess() {
                    try {
                        JSONArray days = root.optJSONArray("days");
                        if (days == null) return;

                        for (int i = 0; i < days.length(); i++) {
                            JSONObject dayObj = days.getJSONObject(i);
                            String dayName = dayObj.optString("day", "Monday");
                            JSONArray meals = dayObj.optJSONArray("meals");
                            if (meals == null) continue;
                            
                            for (int j = 0; j < meals.length(); j++) {
                                JSONObject mealObj = meals.getJSONObject(j);
                                String mealType = mealObj.optString("type", "Meal");
                                JSONArray foods = mealObj.optJSONArray("foods");
                                if (foods == null) continue;
                                
                                for (int k = 0; k < foods.length(); k++) {
                                    JSONObject foodObj = foods.getJSONObject(k);
                                    
                                    String label = foodObj.optString("label", foodObj.optString("name", "Unknown Food"));
                                    double cals = foodObj.optDouble("calories", foodObj.optDouble("kcal", 0));
                                    double prot = foodObj.optDouble("protein", 0);
                                    double fat = foodObj.optDouble("fat", 0);
                                    double carbs = foodObj.optDouble("carbs", 0);
                                    String category = foodObj.optString("category", "Snack");

                                    Food food = new Food(label, cals, prot, fat, carbs, null, category);
                                    
                                    foodRepo.saveFoods(Collections.singletonList(food), new IFoodRepository.GetFoodsCallback() {
                                        @Override
                                        public void onSuccess(List<Food> foods) {
                                            MealFood mealFood = new MealFood(
                                                food.getId(),
                                                newPlan.getId(),
                                                userId,
                                                dayName,
                                                mealType
                                            );
                                            mealFoodRepo.newMealFood(mealFood, null);
                                        }
                                        @Override public void onDataNotAvailable() {}
                                        @Override public void onFailure(Exception e) {}
                                    });
                                }
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing diet JSON for activation", e);
                    }
                }

                @Override
                public void onFailure(String errorMessage) {
                    Log.e(TAG, "Failed to create MealPlan: " + errorMessage);
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Error in loadIntoFoodSystem", e);
        }
    }

    @Override
    public void getDietPlans(GetDietPlansCallback callback) {
        dietLocalDataSource.getDietPlans(callback);
    }

    @Override
    public void getDietPlanById(String id, GetDietPlanCallback callback) {
        new Thread(() -> {
            DietPlan plan = dietLocalDataSource.getDietPlanById(id);
            if (plan != null) {
                callback.onSuccess(plan);
            } else {
                callback.onError("Diet plan not found");
            }
        }).start();
    }

    @Override
    public void saveDietPlan(DietPlan dietPlan) {
        dietLocalDataSource.saveDietPlan(dietPlan);
    }

    @Override
    public void deleteDietPlan(DietPlan dietPlan) {
        dietLocalDataSource.deleteDietPlan(dietPlan);
    }

    @Override
    public void saveFeedback(AiFeedback feedback, SaveFeedbackCallback callback) {
        String safeKey = feedback.getUserId() + "_" + Math.abs(feedback.getResponse().hashCode());
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("ai_feedbacks").child(safeKey);
        feedback.setId(safeKey);
        ref.setValue(feedback)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    @Override
    public void checkFeedbackExists(String userId, String serializedPlan, CheckFeedbackCallback callback) {
        String safeKey = userId + "_" + Math.abs(serializedPlan.hashCode());
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("ai_feedbacks").child(safeKey);
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                callback.onResult(snapshot.exists());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onResult(false);
            }
        });
    }
}
