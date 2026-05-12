package it.unimib.icasiduso.sportrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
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

import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealFood;
import it.unimib.icasiduso.sportrack.viewmodel.MealFoodViewModel;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class MealFoodViewModelTest {

    private MealFoodViewModel mealFoodViewModel;
    private IMealFoodRepository mealFoodRepository;

    @Before
    public void setUp() {
        mealFoodRepository = mock(IMealFoodRepository.class);
        mealFoodViewModel = new MealFoodViewModel(mealFoodRepository);
    }

    @Test
    public void getMealFoods_updatesLiveData() {
        String userId = "user123";
        long mealPlanId = 1L;
        List<MealFoodWithFood> mealFoods = new ArrayList<>();
        MealFoodWithFood item = new MealFoodWithFood();
        item.setMealFood(new MealFood(100L, mealPlanId, userId, "Monday", "Breakfast"));
        item.setFood(new Food("Apple", 52, 0.3, 0.2, 14, null));
        mealFoods.add(item);

        doAnswer(invocation -> {
            IMealFoodRepository.GetMealFoodsCallback callback = invocation.getArgument(2);
            callback.onMealFoodsLoaded(mealFoods);
            return null;
        }).when(mealFoodRepository).getMealFoods(eq(userId), eq(mealPlanId), any());

        mealFoodViewModel.getMealFoods(userId, mealPlanId);
        ShadowLooper.idleMainLooper();

        verify(mealFoodRepository).getMealFoods(eq(userId), eq(mealPlanId), any());
        assertEquals(mealFoods, mealFoodViewModel.getMealFoods(userId, mealPlanId).getValue());
    }

    @Test
    public void newMealFood_callsRepositoryAndRefreshes() {
        String userId = "user123";
        long mealPlanId = 1L;
        MealFood mealFood = new MealFood(100L, mealPlanId, userId, "Monday", "Lunch");

        // Set initial state
        mealFoodViewModel.getMealFoods(userId, mealPlanId);
        ShadowLooper.idleMainLooper();

        doAnswer(invocation -> {
            IMealFoodRepository.SaveMealFoodCallback callback = invocation.getArgument(1);
            callback.onSuccess();
            return null;
        }).when(mealFoodRepository).newMealFood(eq(mealFood), any());

        mealFoodViewModel.newMealFood(mealFood);
        ShadowLooper.idleMainLooper();

        verify(mealFoodRepository).newMealFood(eq(mealFood), any());
        verify(mealFoodRepository, org.mockito.Mockito.atLeast(2)).getMealFoods(eq(userId), eq(mealPlanId), any());
    }

    @Test
    public void deleteMealFood_callsRepositoryAndRefreshes() {
        String userId = "user123";
        long mealPlanId = 1L;
        MealFood mealFood = new MealFood(100L, mealPlanId, userId, "Monday", "Dinner");

        // Set initial state
        mealFoodViewModel.getMealFoods(userId, mealPlanId);
        ShadowLooper.idleMainLooper();

        doAnswer(invocation -> {
            IMealFoodRepository.SaveMealFoodCallback callback = invocation.getArgument(1);
            callback.onSuccess();
            return null;
        }).when(mealFoodRepository).deleteMealFood(eq(mealFood), any());

        mealFoodViewModel.deleteMealFood(mealFood);
        ShadowLooper.idleMainLooper();

        verify(mealFoodRepository).deleteMealFood(eq(mealFood), any());
        verify(mealFoodRepository, org.mockito.Mockito.atLeast(2)).getMealFoods(eq(userId), eq(mealPlanId), any());
    }
}
