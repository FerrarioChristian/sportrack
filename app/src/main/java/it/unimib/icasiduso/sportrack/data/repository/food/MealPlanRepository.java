package it.unimib.icasiduso.sportrack.data.repository.food;

import java.util.List;
import it.unimib.icasiduso.sportrack.data.source.food.IMealPlanDataSource;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;

public class MealPlanRepository implements IMealPlanRepository {
    private final IMealPlanDataSource.Local mealPlanLocalDataSource;
    private final IMealPlanDataSource.Remote mealPlanRemoteDataSource;

    public MealPlanRepository(IMealPlanDataSource.Local mealPlanLocalDataSource, IMealPlanDataSource.Remote mealPlanRemoteDataSource) {
        this.mealPlanLocalDataSource = mealPlanLocalDataSource;
        this.mealPlanRemoteDataSource = mealPlanRemoteDataSource;
    }

    @Override
    public void getMealPlans(String userId, GetMealPlansCallback callback) {
        mealPlanRemoteDataSource.getMealPlans(userId, new GetMealPlansCallback() {
            @Override
            public void onMealPlansLoaded(List<MealPlan> mealPlans) {
                callback.onMealPlansLoaded(mealPlans);
            }

            @Override
            public void onDataNotAvailable() {
                mealPlanLocalDataSource.getMealPlans(userId, callback);
            }
        });
    }

    @Override
    public void newMealPlan(MealPlan mealPlan, SaveMealPlanCallback callback) {
        mealPlanLocalDataSource.newMealPlan(mealPlan, callback);
        mealPlanRemoteDataSource.newMealPlan(mealPlan, null);
    }

    @Override
    public void deleteMealPlan(MealPlan mealPlan, SaveMealPlanCallback callback) {
        mealPlanLocalDataSource.deleteMealPlan(mealPlan, callback);
        mealPlanRemoteDataSource.deleteMealPlan(mealPlan, null);
    }
}
