package it.unimib.icasiduso.sportrack.data.source.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;

public interface IFoodDataSource {
    interface Remote {
        void fetchFoods(String query, IFoodRepository.GetFoodsCallback callback);
    }

    interface Local {
        void getFoods(IFoodRepository.GetFoodsCallback callback);
        void getFood(long id, IFoodRepository.FoodCallback callback);
        void saveFoods(List<Food> foods, IFoodRepository.GetFoodsCallback callback);
    }
}
