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
        // Try local first for immediate response
        mealPlanLocalDataSource.getMealPlans(userId, new GetMealPlansCallback() {
            @Override
            public void onMealPlansLoaded(List<MealPlan> mealPlans) {
                if (mealPlans != null && !mealPlans.isEmpty()) {
                    callback.onMealPlansLoaded(mealPlans);
                }
                // Fetch from remote to sync
                fetchFromRemote(userId, callback);
            }

            @Override
            public void onDataNotAvailable() {
                fetchFromRemote(userId, callback);
            }
        });
    }

    private void fetchFromRemote(String userId, GetMealPlansCallback callback) {
        mealPlanRemoteDataSource.getMealPlans(userId, new GetMealPlansCallback() {
            @Override
            public void onMealPlansLoaded(List<MealPlan> mealPlans) {
                if (mealPlans != null) {
                    mealPlanLocalDataSource.updateMealPlans(mealPlans);
                    // Inform the caller with the updated list from local to ensure IDs are consistent
                    mealPlanLocalDataSource.getMealPlans(userId, callback);
                }
            }

            @Override
            public void onDataNotAvailable() {
                callback.onDataNotAvailable();
            }
        });
    }

    @Override
    public void newMealPlan(MealPlan mealPlan, SaveMealPlanCallback callback) {
        // Save locally first to get the auto-generated ID
        mealPlanLocalDataSource.newMealPlan(mealPlan, new SaveMealPlanCallback() {
            @Override
            public void onSuccess() {
                // Now that we have the ID, save to remote
                mealPlanRemoteDataSource.newMealPlan(mealPlan, callback);
            }

            @Override
            public void onFailure(String errorMessage) {
                if (callback != null) callback.onFailure(errorMessage);
            }
        });
    }

    @Override
    public void deleteMealPlan(MealPlan mealPlan, SaveMealPlanCallback callback) {
        mealPlanLocalDataSource.deleteMealPlan(mealPlan, new SaveMealPlanCallback() {
            @Override
            public void onSuccess() {
                mealPlanRemoteDataSource.deleteMealPlan(mealPlan, callback);
            }

            @Override
            public void onFailure(String errorMessage) {
                if (callback != null) callback.onFailure(errorMessage);
            }
        });
    }
}
