package it.unimib.icasiduso.sportrack.data.repository.diet;

import java.util.List;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

public interface IDietRepository {

    void getAiDietPlan(String goal, int kcal, List<String> allergies, GetDietPlanCallback callback);

    void getDietPlans(GetDietPlansCallback callback);

    void getDietPlanById(String id, GetDietPlanCallback callback);

    void saveDietPlan(DietPlan dietPlan);

    void deleteDietPlan(DietPlan dietPlan);

    interface GetDietPlanCallback {
        void onProgress(String chunk);
        void onError(String message);
        void onComplete(String fullResult);
        default void onSuccess(DietPlan dietPlan) {}
    }

    interface GetDietPlansCallback {
        void onSuccess(List<DietPlan> dietPlans);
        void onFailure(String message);
    }
}
