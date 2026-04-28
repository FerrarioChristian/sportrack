package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.MealFoodRepository;
import it.unimib.icasiduso.sportrack.data.source.food.IMealFoodDataSource;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

public class MealFoodRepositoryTest {

    private MealFoodRepository mealFoodRepository;
    private IMealFoodDataSource.Local localDataSource;
    private IMealFoodDataSource.Remote remoteDataSource;
    private IFoodRepository foodRepository;
    private IMealFoodRepository.GetMealFoodsCallback getCallback;
    private IMealFoodRepository.SaveMealFoodCallback saveCallback;

    @Before
    public void setUp() {
        localDataSource = mock(IMealFoodDataSource.Local.class);
        remoteDataSource = mock(IMealFoodDataSource.Remote.class);
        foodRepository = mock(IFoodRepository.class);
        getCallback = mock(IMealFoodRepository.GetMealFoodsCallback.class);
        saveCallback = mock(IMealFoodRepository.SaveMealFoodCallback.class);
        
        mealFoodRepository = new MealFoodRepository(localDataSource, remoteDataSource, foodRepository);
    }

    @Test
    public void getMealFoods_fetchesFromLocalAndSyncsRemote() {
        String userId = "user123";
        long mealPlanId = 1L;

        List<MealFoodWithFood> localData = new ArrayList<>();
        MealFoodWithFood item = new MealFoodWithFood();
        item.setMealFood(new MealFood(100L, mealPlanId, userId, "Monday", "Breakfast"));
        item.setFood(new Food("Apple", 52, 0.3, 0.2, 14, null));
        localData.add(item);

        doAnswer(invocation -> {
            IMealFoodRepository.GetMealFoodsCallback cb = invocation.getArgument(2);
            cb.onMealFoodsLoaded(localData);
            return null;
        }).when(localDataSource).getMealFoods(eq(userId), eq(mealPlanId), any());

        List<MealFood> remoteData = new ArrayList<>();
        remoteData.add(new MealFood(100L, mealPlanId, userId, "Monday", "Breakfast"));
        
        doAnswer(invocation -> {
            IMealFoodRepository.GetMealFoodsRemoteCallback cb = invocation.getArgument(2);
            cb.onMealFoodsLoaded(remoteData);
            return null;
        }).when(remoteDataSource).getMealFoods(eq(userId), eq(mealPlanId), any());

        mealFoodRepository.getMealFoods(userId, mealPlanId, getCallback);

        verify(localDataSource, atLeastOnce()).getMealFoods(eq(userId), eq(mealPlanId), any());
        verify(getCallback, org.mockito.Mockito.times(2)).onMealFoodsLoaded(localData);
        verify(remoteDataSource).getMealFoods(eq(userId), eq(mealPlanId), any());
        verify(localDataSource).updateMealFoods(remoteData);
    }

    @Test
    public void newMealFood_whenFoodExists_savesLocalThenRemote() {
        MealFood mealFood = new MealFood(100L, 1L, "user123", "Monday", "Lunch");
        Food food = new Food("Apple", 52, 0.3, 0.2, 14, null);

        doAnswer(invocation -> {
            IFoodRepository.FoodCallback cb = invocation.getArgument(1);
            cb.onSuccess(food);
            return null;
        }).when(foodRepository).getFoodById(eq(100L), any());

        doAnswer(invocation -> {
            IMealFoodRepository.SaveMealFoodCallback cb = invocation.getArgument(1);
            cb.onSuccess();
            return null;
        }).when(localDataSource).newMealFood(eq(mealFood), any());

        doAnswer(invocation -> {
            IMealFoodRepository.SaveMealFoodCallback cb = invocation.getArgument(1);
            cb.onSuccess();
            return null;
        }).when(remoteDataSource).newMealFood(eq(mealFood), any());

        mealFoodRepository.newMealFood(mealFood, saveCallback);

        verify(foodRepository).getFoodById(eq(100L), any());
        verify(localDataSource).newMealFood(eq(mealFood), any());
        verify(remoteDataSource).newMealFood(eq(mealFood), any());
        verify(saveCallback).onSuccess();
    }

    @Test
    public void newMealFood_whenFoodNotExists_stillSavesLocalThenRemote() {
        MealFood mealFood = new MealFood(100L, 1L, "user123", "Monday", "Lunch");

        doAnswer(invocation -> {
            IFoodRepository.FoodCallback cb = invocation.getArgument(1);
            cb.onFailure(new Exception("Not found"));
            return null;
        }).when(foodRepository).getFoodById(eq(100L), any());

        doAnswer(invocation -> {
            IMealFoodRepository.SaveMealFoodCallback cb = invocation.getArgument(1);
            cb.onSuccess();
            return null;
        }).when(localDataSource).newMealFood(eq(mealFood), any());

        doAnswer(invocation -> {
            IMealFoodRepository.SaveMealFoodCallback cb = invocation.getArgument(1);
            cb.onSuccess();
            return null;
        }).when(remoteDataSource).newMealFood(eq(mealFood), any());

        mealFoodRepository.newMealFood(mealFood, saveCallback);

        verify(foodRepository).getFoodById(eq(100L), any());
        verify(localDataSource).newMealFood(eq(mealFood), any());
        verify(remoteDataSource).newMealFood(eq(mealFood), any());
        verify(saveCallback).onSuccess();
    }

    @Test
    public void deleteMealFood_deletesLocalThenRemote() {
        MealFood mealFood = new MealFood(100L, 1L, "user123", "Monday", "Dinner");

        doAnswer(invocation -> {
            IMealFoodRepository.SaveMealFoodCallback cb = invocation.getArgument(1);
            cb.onSuccess();
            return null;
        }).when(localDataSource).deleteMealFood(eq(mealFood), any());

        doAnswer(invocation -> {
            IMealFoodRepository.SaveMealFoodCallback cb = invocation.getArgument(1);
            cb.onSuccess();
            return null;
        }).when(remoteDataSource).deleteMealFood(eq(mealFood), any());

        mealFoodRepository.deleteMealFood(mealFood, saveCallback);

        verify(localDataSource).deleteMealFood(eq(mealFood), any());
        verify(remoteDataSource).deleteMealFood(eq(mealFood), any());
        verify(saveCallback).onSuccess();
    }
}
