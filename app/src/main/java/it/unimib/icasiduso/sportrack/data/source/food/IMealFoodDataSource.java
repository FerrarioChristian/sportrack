package it.unimib.icasiduso.sportrack.data.source.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

public interface IMealFoodDataSource {
    interface Remote {
        void getMealFoods(String userId, long mealPlanId, IMealFoodRepository.GetMealFoodsRemoteCallback callback);
        void newMealFood(MealFood mealFood, IMealFoodRepository.SaveMealFoodCallback callback);
        void deleteMealFood(MealFood mealFood, IMealFoodRepository.SaveMealFoodCallback callback);
    }

    interface Local {
        void getMealFoods(String userId, long mealPlanId, IMealFoodRepository.GetMealFoodsCallback callback);
        void newMealFood(MealFood mealFood, IMealFoodRepository.SaveMealFoodCallback callback);
        void deleteMealFood(MealFood mealFood, IMealFoodRepository.SaveMealFoodCallback callback);
        void updateMealFoods(List<MealFood> mealFoods);
    }
}
