package it.unimib.icasiduso.sportrack.data.repository.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

public interface IMealFoodRepository {
    interface GetMealFoodsCallback {
        void onMealFoodsLoaded(List<MealFoodWithFood> mealFoods);
        void onDataNotAvailable();
    }

    interface GetMealFoodsRemoteCallback {
        void onMealFoodsLoaded(List<MealFood> mealFoods);
        void onDataNotAvailable();
    }

    interface SaveMealFoodCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    void getMealFoods(String userId, long mealPlanId, GetMealFoodsCallback callback);
    void newMealFood(MealFood mealFood, SaveMealFoodCallback callback);
    void deleteMealFood(MealFood mealFood, SaveMealFoodCallback callback);
}
