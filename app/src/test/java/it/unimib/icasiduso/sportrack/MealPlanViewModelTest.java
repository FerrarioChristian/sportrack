package it.unimib.icasiduso.sportrack;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;
import it.unimib.icasiduso.sportrack.viewmodel.MealPlanViewModel;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class MealPlanViewModelTest {

    private MealPlanViewModel mealPlanViewModel;
    private IMealPlanRepository mealPlanRepository;

    @Before
    public void setUp() {
        mealPlanRepository = mock(IMealPlanRepository.class);
        mealPlanViewModel = new MealPlanViewModel(mealPlanRepository);
    }

    @Test
    public void getMealPlans_updatesLiveData() {
        String userId = "user123";
        List<MealPlan> plans = new ArrayList<>();
        plans.add(new MealPlan(userId, "Test Plan"));

        doAnswer(invocation -> {
            IMealPlanRepository.GetMealPlansCallback callback = invocation.getArgument(1);
            callback.onMealPlansLoaded(plans);
            return null;
        }).when(mealPlanRepository).getMealPlans(eq(userId), any());

        mealPlanViewModel.getMealPlans(userId);
        ShadowLooper.idleMainLooper();

        verify(mealPlanRepository).getMealPlans(eq(userId), any());
        assertEquals(plans, mealPlanViewModel.getMealPlans(userId).getValue());
    }

    @Test
    public void newMealPlan_callsRepositoryAndRefreshes() {
        String userId = "user123";
        MealPlan plan = new MealPlan(userId, "New Plan");

        // First call to set currentUserId
        mealPlanViewModel.getMealPlans(userId);

        doAnswer(invocation -> {
            IMealPlanRepository.SaveMealPlanCallback callback = invocation.getArgument(1);
            callback.onSuccess();
            return null;
        }).when(mealPlanRepository).newMealPlan(eq(plan), any());

        mealPlanViewModel.newMealPlan(plan);
        ShadowLooper.idleMainLooper();

        verify(mealPlanRepository).newMealPlan(eq(plan), any());
        // Should call getMealPlans again on success
        verify(mealPlanRepository, org.mockito.Mockito.atLeast(2)).getMealPlans(eq(userId), any());
    }
}
