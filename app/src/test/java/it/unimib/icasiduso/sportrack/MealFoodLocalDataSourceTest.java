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
import it.unimib.icasiduso.sportrack.data.database.MealFoodDao;
import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.data.source.food.MealFoodLocalDataSource;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class MealFoodLocalDataSourceTest {

    private MealFoodLocalDataSource mealFoodLocalDataSource;
    private ExerciseRoomDatabase mockDatabase;
    private MealFoodDao mockMealFoodDao;
    private IMealFoodRepository.GetMealFoodsCallback getCallback;
    private IMealFoodRepository.SaveMealFoodCallback saveCallback;

    @Before
    public void setUp() {
        mockDatabase = mock(ExerciseRoomDatabase.class);
        mockMealFoodDao = mock(MealFoodDao.class);
        getCallback = mock(IMealFoodRepository.GetMealFoodsCallback.class);
        saveCallback = mock(IMealFoodRepository.SaveMealFoodCallback.class);

        when(mockDatabase.mealFoodDao()).thenReturn(mockMealFoodDao);
        mealFoodLocalDataSource = new MealFoodLocalDataSource(mockDatabase);
    }

    @Test
    public void getMealFoods_withData_callsOnSuccess() {
        String userId = "user123";
        long mealPlanId = 1L;

        List<MealFoodWithFood> mealFoods = new ArrayList<>();
        MealFoodWithFood item = new MealFoodWithFood();
        item.setMealFood(new MealFood(100L, mealPlanId, userId, "Monday", "Breakfast"));
        item.setFood(new Food("Apple", 52, 0.3, 0.2, 14, null));
        mealFoods.add(item);

        when(mockMealFoodDao.getMealFoodWithFood(userId, mealPlanId)).thenReturn(mealFoods);

        mealFoodLocalDataSource.getMealFoods(userId, mealPlanId, getCallback);

        verify(getCallback, timeout(1000)).onMealFoodsLoaded(mealFoods);
    }

    @Test
    public void getMealFoods_withoutData_callsOnDataNotAvailable() {
        String userId = "user123";
        long mealPlanId = 1L;
        List<MealFoodWithFood> emptyList = new ArrayList<>();

        when(mockMealFoodDao.getMealFoodWithFood(userId, mealPlanId)).thenReturn(emptyList);

        mealFoodLocalDataSource.getMealFoods(userId, mealPlanId, getCallback);

        verify(getCallback, timeout(1000)).onMealFoodsLoaded(emptyList);
    }

    @Test
    public void newMealFood_insertsAndCallsOnSuccess() {
        MealFood mealFood = new MealFood(100L, 1L, "user123", "Monday", "Breakfast");
        when(mockMealFoodDao.insert(mealFood)).thenReturn(1L);

        mealFoodLocalDataSource.newMealFood(mealFood, saveCallback);

        verify(mockMealFoodDao, timeout(1000)).insert(mealFood);
        verify(saveCallback, timeout(1000)).onSuccess();
    }

    @Test
    public void newMealFood_failsInsert_callsOnFailure() {
        MealFood mealFood = new MealFood(100L, 1L, "user123", "Monday", "Breakfast");
        when(mockMealFoodDao.insert(mealFood)).thenThrow(new RuntimeException("Database error"));

        mealFoodLocalDataSource.newMealFood(mealFood, saveCallback);

        verify(mockMealFoodDao, timeout(1000)).insert(mealFood);
        verify(saveCallback, timeout(1000)).onFailure("Database error");
    }

    @Test
    public void deleteMealFood_deletesAndCallsOnSuccess() {
        MealFood mealFood = new MealFood(100L, 1L, "user123", "Monday", "Dinner");

        mealFoodLocalDataSource.deleteMealFood(mealFood, saveCallback);

        verify(mockMealFoodDao, timeout(1000)).delete(mealFood);
        verify(saveCallback, timeout(1000)).onSuccess();
    }
}
