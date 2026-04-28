package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.database.ExerciseRoomDatabase;
import it.unimib.icasiduso.sportrack.data.database.MealPlanDao;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.data.source.food.MealPlanLocalDataSource;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class MealPlanLocalDataSourceTest {

    private MealPlanLocalDataSource mealPlanLocalDataSource;
    private ExerciseRoomDatabase mockDatabase;
    private MealPlanDao mockMealPlanDao;
    private IMealPlanRepository.GetMealPlansCallback getCallback;
    private IMealPlanRepository.SaveMealPlanCallback saveCallback;

    @Before
    public void setUp() {
        mockDatabase = mock(ExerciseRoomDatabase.class);
        mockMealPlanDao = mock(MealPlanDao.class);
        getCallback = mock(IMealPlanRepository.GetMealPlansCallback.class);
        saveCallback = mock(IMealPlanRepository.SaveMealPlanCallback.class);

        when(mockDatabase.mealPlanDao()).thenReturn(mockMealPlanDao);
        mealPlanLocalDataSource = new MealPlanLocalDataSource(mockDatabase);
    }

    @Test
    public void getMealPlans_fetchesFromDao() {
        String userId = "user123";
        List<MealPlan> mealPlans = new ArrayList<>();
        mealPlans.add(new MealPlan(userId, "Diet Plan A"));
        when(mockMealPlanDao.getAllByUser(userId)).thenReturn(mealPlans);

        mealPlanLocalDataSource.getMealPlans(userId, getCallback);

        verify(getCallback, timeout(1000)).onMealPlansLoaded(mealPlans);
    }

    @Test
    public void newMealPlan_insertsAndCallsOnSuccess() {
        MealPlan mealPlan = new MealPlan("user123", "New Plan");
        when(mockMealPlanDao.insert(mealPlan)).thenReturn(1L);

        mealPlanLocalDataSource.newMealPlan(mealPlan, saveCallback);

        verify(mockMealPlanDao, timeout(1000)).insert(mealPlan);
        verify(saveCallback, timeout(1000)).onSuccess();
    }

    @Test
    public void newMealPlan_failsInsert_callsOnFailure() {
        MealPlan mealPlan = new MealPlan("user123", "New Plan");
        when(mockMealPlanDao.insert(mealPlan)).thenReturn(-1L);

        mealPlanLocalDataSource.newMealPlan(mealPlan, saveCallback);

        verify(mockMealPlanDao, timeout(1000)).insert(mealPlan);
        verify(saveCallback, timeout(1000)).onFailure(any());
    }

    @Test
    public void deleteMealPlan_deletesAndCallsOnSuccess() {
        MealPlan mealPlan = new MealPlan("user123", "Plan to delete");

        mealPlanLocalDataSource.deleteMealPlan(mealPlan, saveCallback);

        verify(mockMealPlanDao, timeout(1000)).delete(mealPlan);
        verify(saveCallback, timeout(1000)).onSuccess();
    }
}
