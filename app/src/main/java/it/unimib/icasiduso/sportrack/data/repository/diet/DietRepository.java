package it.unimib.icasiduso.sportrack.data.repository.diet;

import android.util.Log;
import java.util.List;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiCallback;
import it.unimib.icasiduso.sportrack.data.source.diet.IDietDataSource;
import it.unimib.icasiduso.sportrack.data.service.AiService;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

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
                Log.d(TAG, "onComplete: Piano generato con successo. Salvo nel DB locale.");

                DietPlan dietPlan = new DietPlan(
                        goal,
                        kcal,
                        fullResult
                );

                dietLocalDataSource.saveDietPlan(dietPlan);

                callback.onComplete(fullResult);
            }
        });
    }

    @Override
    public void getDietPlans(GetDietPlansCallback callback) {
        dietLocalDataSource.getDietPlans(callback);
    }

    @Override
    public void getDietPlanById(String id, GetDietPlanCallback callback) {
        // Run on background thread because Room doesn't allow UI thread access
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
