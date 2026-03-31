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
            List<MealFoodWithFood> mealFoods = mealFoodDao.getMealFoodWithFood(userId, mealPlanId);
            callback.onMealFoodsLoaded(mealFoods);
        });
    }

    @Override
    public void newMealFood(MealFood mealFood, IMealFoodRepository.SaveMealFoodCallback callback) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            try {
                long id = mealFoodDao.insert(mealFood);
                mealFood.setId(id);
                callback.onSuccess();
            } catch (Exception e) {
                callback.onFailure(e.getMessage());
            }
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
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            mealFoodDao.insertMealFoodList(mealFoods);
        });
    }
}
