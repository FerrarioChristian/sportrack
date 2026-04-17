package it.unimib.icasiduso.sportrack.data.repository.food;

import java.util.ArrayList;
import java.util.List;
import it.unimib.icasiduso.sportrack.data.source.food.IMealFoodDataSource;
import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

public class MealFoodRepository implements IMealFoodRepository {
    private final IMealFoodDataSource.Local mealFoodLocalDataSource;
    private final IMealFoodDataSource.Remote mealFoodRemoteDataSource;
    private final IFoodRepository foodRepository;

    public MealFoodRepository(IMealFoodDataSource.Local mealFoodLocalDataSource, 
                             IMealFoodDataSource.Remote mealFoodRemoteDataSource,
                             IFoodRepository foodRepository) {
        this.mealFoodLocalDataSource = mealFoodLocalDataSource;
        this.mealFoodRemoteDataSource = mealFoodRemoteDataSource;
        this.foodRepository = foodRepository;
    }

    @Override
    public void getMealFoods(String userId, long mealPlanId, GetMealFoodsCallback callback) {
        // Try local first
        mealFoodLocalDataSource.getMealFoods(userId, mealPlanId, new GetMealFoodsCallback() {
            @Override
            public void onMealFoodsLoaded(List<MealFoodWithFood> mealFoods) {
                callback.onMealFoodsLoaded(mealFoods);
                // Sync from remote
                fetchFromRemote(userId, mealPlanId, callback);
            }

            @Override
            public void onDataNotAvailable() {
                fetchFromRemote(userId, mealPlanId, callback);
            }
        });
    }

    private void fetchFromRemote(String userId, long mealPlanId, GetMealFoodsCallback callback) {
        mealFoodRemoteDataSource.getMealFoods(userId, mealPlanId, new GetMealFoodsRemoteCallback() {
            @Override
            public void onMealFoodsLoaded(List<MealFood> mealFoods) {
                if (mealFoods != null) {
                    mealFoodLocalDataSource.updateMealFoods(mealFoods);
                    // After updating local, trigger a re-fetch to get MealFoodWithFood
                    mealFoodLocalDataSource.getMealFoods(userId, mealPlanId, callback);
                }
            }

            @Override
            public void onDataNotAvailable() {
                // Keep local data if remote fails
            }
        });
    }

    @Override
    public void newMealFood(MealFood mealFood, SaveMealFoodCallback callback) {
        // 1. Get food details from repository and save them locally if not present
        foodRepository.getFoodById(mealFood.getFoodId(), new IFoodRepository.FoodCallback() {
            @Override
            public void onSuccess(it.unimib.icasiduso.sportrack.model.food.Food food) {
                // 2. Save mealFood locally
                mealFoodLocalDataSource.newMealFood(mealFood, new SaveMealFoodCallback() {
                    @Override
                    public void onSuccess() {
                        // 3. Save mealFood remotely
                        mealFoodRemoteDataSource.newMealFood(mealFood, callback);
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        if (callback != null) callback.onFailure(errorMessage);
                    }
                });
            }

            @Override
            public void onFailure(Exception exception) {
                // Even if we can't find food details, we try to save the mealFood
                mealFoodLocalDataSource.newMealFood(mealFood, new SaveMealFoodCallback() {
                    @Override
                    public void onSuccess() {
                        mealFoodRemoteDataSource.newMealFood(mealFood, callback);
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        if (callback != null) callback.onFailure(errorMessage);
                    }
                });
            }
        });
    }

    @Override
    public void deleteMealFood(MealFood mealFood, SaveMealFoodCallback callback) {
        mealFoodLocalDataSource.deleteMealFood(mealFood, new SaveMealFoodCallback() {
            @Override
            public void onSuccess() {
                mealFoodRemoteDataSource.deleteMealFood(mealFood, callback);
            }

            @Override
            public void onFailure(String errorMessage) {
                if (callback != null) callback.onFailure(errorMessage);
            }
        });
    }
}
