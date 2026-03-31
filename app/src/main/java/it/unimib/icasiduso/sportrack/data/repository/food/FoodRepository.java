package it.unimib.icasiduso.sportrack.data.repository.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.data.source.food.IFoodDataSource;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealDBCategoryResponse;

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

        foodRemoteDataSource.fetchFoods(query, new GetFoodsCallback() {
            @Override
            public void onSuccess(List<Food> foods) {
                saveFoods(foods, callback);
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
    public void getFoodsByCategory(String category, GetFoodsCallback callback) {
        foodRemoteDataSource.fetchFoodsByCategory(category, new GetFoodsCallback() {
            @Override
            public void onSuccess(List<Food> foods) {
                saveFoods(foods, callback);
            }

            @Override
            public void onDataNotAvailable() {
                callback.onDataNotAvailable();
            }

            @Override
            public void onFailure(Exception exception) {
                callback.onFailure(exception);
            }
        });
    }

    @Override
    public void getCategories(GetCategoriesCallback callback) {
        foodRemoteDataSource.fetchCategories(callback);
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
