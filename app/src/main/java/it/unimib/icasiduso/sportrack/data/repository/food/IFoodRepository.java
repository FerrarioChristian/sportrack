package it.unimib.icasiduso.sportrack.data.repository.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealDBCategoryResponse;

public interface IFoodRepository {
    interface GetFoodsCallback {
        void onSuccess(List<Food> foods);
        void onDataNotAvailable();
        void onFailure(Exception exception);
    }

    interface FoodCallback {
        void onSuccess(Food food);
        void onFailure(Exception exception);
    }

    interface GetCategoriesCallback {
        void onSuccess(List<MealDBCategoryResponse.Category> categories);
        void onFailure(Exception exception);
    }

    void getFoods(String query, GetFoodsCallback callback);
    void getFoodsByCategory(String category, GetFoodsCallback callback);
    void getCategories(GetCategoriesCallback callback);
    void getFoodById(long id, FoodCallback callback);
    void saveFoods(List<Food> foods, GetFoodsCallback callback);
}
