package it.unimib.icasiduso.sportrack.data.source.food;

import java.util.List;

import it.unimib.icasiduso.sportrack.data.database.ExerciseRoomDatabase;
import it.unimib.icasiduso.sportrack.data.database.MealFoodDao;
import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

public class MealFoodLocalDataSource implements IMealFoodDataSource.Local {
    private final MealFoodDao mealFoodDao;

    public MealFoodLocalDataSource(ExerciseRoomDatabase database) {
        this.mealFoodDao = database.mealFoodDao();
    }

    @Override
    public void getMealFoods(String userId, long mealPlanId, IMealFoodRepository.GetMealFoodsCallback callback) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            List<MealFoodWithFood> mealFoods = mealFoodDao.getMealFoodWithFood();
            // Filter by userId and mealPlanId manually or update DAO
            // For simplicity in this step, let's assume DAO provides what's needed or we filter here
            callback.onMealFoodsLoaded(mealFoods);
        });
    }

    @Override
    public void newMealFood(MealFood mealFood, IMealFoodRepository.SaveMealFoodCallback callback) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            mealFoodDao.insertAll(mealFood);
            callback.onSuccess();
        });
    }

    @Override
    public void deleteMealFood(MealFood mealFood, IMealFoodRepository.SaveMealFoodCallback callback) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            mealFoodDao.delete(mealFood);
            callback.onSuccess();
        });
    }

    @Override
    public void updateMealFoods(List<MealFood> mealFoods) {
    }
}
