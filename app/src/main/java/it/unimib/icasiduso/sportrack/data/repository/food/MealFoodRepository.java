package it.unimib.icasiduso.sportrack.data.repository.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.data.source.food.IMealFoodDataSource;
import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

public class MealFoodRepository implements IMealFoodRepository {
    private final IMealFoodDataSource.Local mealFoodLocalDataSource;
    private final IMealFoodDataSource.Remote mealFoodRemoteDataSource;

    public MealFoodRepository(IMealFoodDataSource.Local mealFoodLocalDataSource, IMealFoodDataSource.Remote mealFoodRemoteDataSource) {
        this.mealFoodLocalDataSource = mealFoodLocalDataSource;
        this.mealFoodRemoteDataSource = mealFoodRemoteDataSource;
    }

    @Override
    public void getMealFoods(String userId, long mealPlanId, GetMealFoodsCallback callback) {
        mealFoodRemoteDataSource.getMealFoods(userId, mealPlanId, new GetMealFoodsCallback() {
            @Override
            public void onMealFoodsLoaded(List<MealFoodWithFood> mealFoods) {
                callback.onMealFoodsLoaded(mealFoods);
            }

            @Override
            public void onDataNotAvailable() {
                mealFoodLocalDataSource.getMealFoods(userId, mealPlanId, callback);
            }
        });
    }

    @Override
    public void newMealFood(MealFood mealFood, SaveMealFoodCallback callback) {
        mealFoodLocalDataSource.newMealFood(mealFood, callback);
        mealFoodRemoteDataSource.newMealFood(mealFood, null);
    }

    @Override
    public void deleteMealFood(MealFood mealFood, SaveMealFoodCallback callback) {
        mealFoodLocalDataSource.deleteMealFood(mealFood, callback);
        mealFoodRemoteDataSource.deleteMealFood(mealFood, null);
    }
}
