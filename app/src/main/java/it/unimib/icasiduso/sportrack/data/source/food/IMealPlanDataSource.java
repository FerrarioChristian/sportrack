package it.unimib.icasiduso.sportrack.data.source.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;

public interface IMealPlanDataSource {
    interface Remote {
        void getMealPlans(String userId, IMealPlanRepository.GetMealPlansCallback callback);
        void newMealPlan(MealPlan mealPlan, IMealPlanRepository.SaveMealPlanCallback callback);
        void deleteMealPlan(MealPlan mealPlan, IMealPlanRepository.SaveMealPlanCallback callback);
    }

    interface Local {
        void getMealPlans(String userId, IMealPlanRepository.GetMealPlansCallback callback);
        void newMealPlan(MealPlan mealPlan, IMealPlanRepository.SaveMealPlanCallback callback);
        void deleteMealPlan(MealPlan mealPlan, IMealPlanRepository.SaveMealPlanCallback callback);
        void updateMealPlans(List<MealPlan> mealPlans);
    }
}
