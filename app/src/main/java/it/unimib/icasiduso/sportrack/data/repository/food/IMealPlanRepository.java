package it.unimib.icasiduso.sportrack.data.repository.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;

public interface IMealPlanRepository {
    interface GetMealPlansCallback {
        void onMealPlansLoaded(List<MealPlan> mealPlans);
        void onDataNotAvailable();
    }

    interface SaveMealPlanCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    void getMealPlans(String userId, GetMealPlansCallback callback);
    void newMealPlan(MealPlan mealPlan, SaveMealPlanCallback callback);
    void deleteMealPlan(MealPlan mealPlan, SaveMealPlanCallback callback);
}
