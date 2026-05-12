package it.unimib.icasiduso.sportrack.data.source.food;

import java.util.List;

import it.unimib.icasiduso.sportrack.data.database.ExerciseRoomDatabase;
import it.unimib.icasiduso.sportrack.data.database.MealPlanDao;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;

public class MealPlanLocalDataSource implements IMealPlanDataSource.Local {
    private final MealPlanDao mealPlanDao;

    public MealPlanLocalDataSource(ExerciseRoomDatabase database) {
        this.mealPlanDao = database.mealPlanDao();
    }

    @Override
    public void getMealPlans(String userId, IMealPlanRepository.GetMealPlansCallback callback) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            List<MealPlan> mealPlans = mealPlanDao.getAllByUser(userId);
            callback.onMealPlansLoaded(mealPlans);
        });
    }

    @Override
    public void newMealPlan(MealPlan mealPlan, IMealPlanRepository.SaveMealPlanCallback callback) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            long id = mealPlanDao.insert(mealPlan);
            if (id > 0) {
                mealPlan.setId(id);
                callback.onSuccess();
            } else {
                callback.onFailure("Error inserting meal plan");
            }
        });
    }

    @Override
    public void deleteMealPlan(MealPlan mealPlan, IMealPlanRepository.SaveMealPlanCallback callback) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            mealPlanDao.delete(mealPlan);
            callback.onSuccess();
        });
    }

    @Override
    public void updateMealPlans(List<MealPlan> mealPlans) {
        ExerciseRoomDatabase.databaseWriteExecutor.execute(() -> {
            for (MealPlan mealPlan : mealPlans) {
                mealPlanDao.insert(mealPlan);
            }
        });
    }
}
