package it.unimib.icasiduso.sportrack.data.source.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.model.food.MealDBCategoryResponse;

public interface IFoodDataSource {
    interface Remote {
        void fetchFoods(String query, IFoodRepository.GetFoodsCallback callback);
        void fetchCategories(IFoodRepository.GetCategoriesCallback callback);
        void fetchFoodsByCategory(String category, IFoodRepository.GetFoodsCallback callback);
    }

    interface Local {
        void getFoods(IFoodRepository.GetFoodsCallback callback);
        void getFood(long id, IFoodRepository.FoodCallback callback);
        void saveFoods(List<Food> foods, IFoodRepository.GetFoodsCallback callback);
    }
}
