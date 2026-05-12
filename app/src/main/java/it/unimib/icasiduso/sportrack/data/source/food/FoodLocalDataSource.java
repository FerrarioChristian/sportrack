package it.unimib.icasiduso.sportrack.data.source.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.data.database.ExerciseRoomDatabase;
import it.unimib.icasiduso.sportrack.data.database.FoodDao;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.model.food.Food;

public class FoodLocalDataSource implements IFoodDataSource.Local {
    private final FoodDao foodDao;

    public FoodLocalDataSource(ExerciseRoomDatabase database) {
        this.foodDao = database.foodDao();
    }

    @Override
    public void getFoods(IFoodRepository.GetFoodsCallback callback) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            List<Food> foods = foodDao.getAll();
            if (foods != null && !foods.isEmpty()) {
                callback.onSuccess(foods);
            } else {
                callback.onDataNotAvailable();
            }
        });
    }

    @Override
    public void getFood(long id, IFoodRepository.FoodCallback callback) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            Food food = foodDao.getFoodById(id);
            if (food != null) {
                callback.onSuccess(food);
            } else {
                callback.onFailure(new Exception("Food not found"));
            }
        });
    }

    @Override
    public void saveFoods(List<Food> foods, IFoodRepository.GetFoodsCallback callback) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            foodDao.insertFoodList(foods);
            if (callback != null) {
                callback.onSuccess(foods);
            }
        });
    }
}
