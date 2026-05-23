package it.unimib.icasiduso.sportrack.data.repository.diet;

import java.util.List;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;
import it.unimib.icasiduso.sportrack.model.ai.AiFeedback;

public interface IDietRepository {
    interface GetDietPlanCallback {
        void onProgress(String chunk);
        void onError(String message);
        void onComplete(String fullResult);
        void onSuccess(DietPlan dietPlan);
    }

    interface GetDietPlansCallback {
        void onSuccess(List<DietPlan> plans);
        void onFailure(String message);
    }

    interface SaveFeedbackCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    interface CheckFeedbackCallback {
        void onResult(boolean exists);
    }

    void getAiDietPlan(String goal, int kcal, List<String> allergies, List<String> preferences, GetDietPlanCallback callback);
    void getDietPlans(GetDietPlansCallback callback);
    void getDietPlanById(String id, GetDietPlanCallback callback);
    void saveDietPlan(DietPlan dietPlan);
    void deleteDietPlan(DietPlan dietPlan);
    void loadIntoFoodSystem(String json);
    void checkFeedbackExists(String userId, String serializedPlan, CheckFeedbackCallback callback);
    void saveFeedback(AiFeedback feedback, SaveFeedbackCallback callback);
}
