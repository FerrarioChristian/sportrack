package it.unimib.icasiduso.sportrack.data.repository.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.data.source.food.IFoodDataSource;
import it.unimib.icasiduso.sportrack.model.food.Food;

public class FoodRepository implements IFoodRepository {
    private final IFoodDataSource.Local foodLocalDataSource;
    private final IFoodDataSource.Remote foodRemoteDataSource;

    public FoodRepository(IFoodDataSource.Local foodLocalDataSource, IFoodDataSource.Remote foodRemoteDataSource) {
        this.foodLocalDataSource = foodLocalDataSource;
        this.foodRemoteDataSource = foodRemoteDataSource;
    }

    @Override
    public void getFoods(String query, final GetFoodsCallback callback) {
        if (callback == null) return;

        // Try to fetch from remote first or local? 
        // For search, remote is better.
        foodRemoteDataSource.fetchFoods(query, new GetFoodsCallback() {
            @Override
            public void onSuccess(List<Food> foods) {
                saveFoods(foods, null);
                callback.onSuccess(foods);
            }

            @Override
            public void onDataNotAvailable() {
                foodLocalDataSource.getFoods(callback);
            }

            @Override
            public void onFailure(Exception exception) {
                foodLocalDataSource.getFoods(callback);
            }
        });
    }

    @Override
    public void getFoodById(long id, FoodCallback callback) {
        foodLocalDataSource.getFood(id, callback);
    }

    @Override
    public void saveFoods(List<Food> foods, GetFoodsCallback callback) {
        foodLocalDataSource.saveFoods(foods, callback);
    }
}
