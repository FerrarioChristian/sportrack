package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
import it.unimib.icasiduso.sportrack.data.database.FoodDao;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.source.food.FoodLocalDataSource;
import it.unimib.icasiduso.sportrack.model.food.Food;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class FoodLocalDataSourceTest {

    private FoodLocalDataSource foodLocalDataSource;
    private ExerciseRoomDatabase mockDatabase;
    private FoodDao mockFoodDao;
    private IFoodRepository.GetFoodsCallback getFoodsCallback;
    private IFoodRepository.FoodCallback foodCallback;

    @Before
    public void setUp() {
        mockDatabase = mock(ExerciseRoomDatabase.class);
        mockFoodDao = mock(FoodDao.class);
        getFoodsCallback = mock(IFoodRepository.GetFoodsCallback.class);
        foodCallback = mock(IFoodRepository.FoodCallback.class);

        when(mockDatabase.foodDao()).thenReturn(mockFoodDao);
        foodLocalDataSource = new FoodLocalDataSource(mockDatabase);
    }

    @Test
    public void getFoods_withData_callsOnSuccess() {
        List<Food> foods = new ArrayList<>();
        foods.add(new Food("Apple", 52, 0.3, 0.2, 14, null));
        when(mockFoodDao.getAll()).thenReturn(foods);

        foodLocalDataSource.getFoods(getFoodsCallback);

        verify(getFoodsCallback, timeout(1000)).onSuccess(foods);
    }

    @Test
    public void getFoods_withoutData_callsOnDataNotAvailable() {
        when(mockFoodDao.getAll()).thenReturn(new ArrayList<>());

        foodLocalDataSource.getFoods(getFoodsCallback);

        verify(getFoodsCallback, timeout(1000)).onDataNotAvailable();
    }

    @Test
    public void getFood_exists_callsOnSuccess() {
        Food food = new Food("Apple", 52, 0.3, 0.2, 14, null);
        when(mockFoodDao.getFoodById(100L)).thenReturn(food);

        foodLocalDataSource.getFood(100L, foodCallback);

        verify(foodCallback, timeout(1000)).onSuccess(food);
    }

    @Test
    public void saveFoods_insertsAndCallsOnSuccess() {
        List<Food> foods = new ArrayList<>();
        foods.add(new Food("Apple", 52, 0.3, 0.2, 14, null));

        foodLocalDataSource.saveFoods(foods, getFoodsCallback);

        verify(mockFoodDao, timeout(1000)).insertFoodList(foods);
        verify(getFoodsCallback, timeout(1000)).onSuccess(foods);
    }
}
