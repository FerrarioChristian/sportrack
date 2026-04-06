package it.unimib.icasiduso.sportrack.data.repository.diet;

import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import it.unimib.icasiduso.sportrack.data.source.diet.GeminiCallback;
import it.unimib.icasiduso.sportrack.data.source.diet.IDietDataSource;
import it.unimib.icasiduso.sportrack.data.service.AiService;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;
import it.unimib.icasiduso.sportrack.utils.AiResponseValidator;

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
    public void getAiDietPlan(String goal, int kcal, List<String> allergies, GetDietPlanCallback callback) {
        Log.d(TAG, "getAiDietPlan: Avvio generazione per " + goal + " (" + kcal + " kcal)");

        String prompt = AiService.buildDietPrompt(goal, kcal, allergies);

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
                    // Define the expected schema for validation
                    JSONObject schema = new JSONObject();
                    schema.put("goal", "String");
                    schema.put("calories", "Integer");
                    schema.put("meals", "Array");

                    // Validate the AI response using the new utility
                    AiResponseValidator.ValidationResult validationResult = 
                            AiResponseValidator.validate(fullResult, schema);

                    if (validationResult.isSuccess()) {
                        Log.d(TAG, "onComplete: Validazione superata. Salvo nel DB locale.");
                        
                        String sanitizedJson = validationResult.getSanitizedData();
                        
                        DietPlan dietPlan = new DietPlan(
                                goal,
                                kcal,
                                sanitizedJson
                        );

                        dietLocalDataSource.saveDietPlan(dietPlan);
                        callback.onComplete(sanitizedJson);
                    } else {
                        Log.e(TAG, "onComplete: Validazione fallita -> " + validationResult.getMessage());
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
}
