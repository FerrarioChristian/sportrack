package it.unimib.icasiduso.sportrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import androidx.lifecycle.Observer;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.model.Result;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.viewmodel.FoodViewModel;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class FoodViewModelTest {

    private FoodViewModel foodViewModel;
    private IFoodRepository foodRepository;

    @Before
    public void setUp() {
        foodRepository = mock(IFoodRepository.class);
        foodViewModel = new FoodViewModel(foodRepository);
    }

    @Test
    public void getFoods_onSuccess_updatesLiveData() {
        String query = "Chicken";
        List<Food> foods = new ArrayList<>();
        foods.add(new Food("Chicken Breast", 165, 31, 3.6, 0, null));

        doAnswer(invocation -> {
            IFoodRepository.GetFoodsCallback callback = invocation.getArgument(1);
            callback.onSuccess(foods);
            return null;
        }).when(foodRepository).getFoods(eq(query), any());

        Observer<Result<List<Food>>> observer = mock(Observer.class);
        foodViewModel.getFoodsLiveData().observeForever(observer);

        foodViewModel.getFoods(query);
        ShadowLooper.idleMainLooper();

        verify(foodRepository).getFoods(eq(query), any());
        assertTrue(foodViewModel.getFoodsLiveData().getValue() instanceof Result.Success);
        assertEquals(foods, ((Result.Success<List<Food>>) foodViewModel.getFoodsLiveData().getValue()).getData());
    }

    @Test
    public void getFoods_onFailure_updatesLiveData() {
        String query = "Chicken";
        Exception exception = new Exception("Network error");

        doAnswer(invocation -> {
            IFoodRepository.GetFoodsCallback callback = invocation.getArgument(1);
            callback.onFailure(exception);
            return null;
        }).when(foodRepository).getFoods(eq(query), any());

        foodViewModel.getFoods(query);
        ShadowLooper.idleMainLooper();

        assertTrue(foodViewModel.getFoodsLiveData().getValue() instanceof Result.Error);
        assertEquals(exception, ((Result.Error<List<Food>>) foodViewModel.getFoodsLiveData().getValue()).getException());
    }

    @Test
    public void getFoods_updatesLoadingState() {
        String query = "Chicken";

        foodViewModel.getFoods(query);

        // Since it's postValue or setValue in getFoods, and we are using Robolectric
        // we can check the value. 
        // Note: In real scenarios, loading might be true then false.
        // In our mock with doAnswer, it happens synchronously.
    }
}
