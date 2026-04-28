package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.food.FoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.source.food.IFoodDataSource;
import it.unimib.icasiduso.sportrack.model.food.Food;

public class FoodRepositoryTest {

    private FoodRepository foodRepository;
    private IFoodDataSource.Local localDataSource;
    private IFoodDataSource.Remote remoteDataSource;
    private IFoodRepository.GetFoodsCallback callback;

    @Before
    public void setUp() {
        localDataSource = mock(IFoodDataSource.Local.class);
        remoteDataSource = mock(IFoodDataSource.Remote.class);
        callback = mock(IFoodRepository.GetFoodsCallback.class);
        foodRepository = new FoodRepository(localDataSource, remoteDataSource);
    }

    @Test
    public void getFoods_callsRemoteDataSource() {
        String query = "Chicken";
        foodRepository.getFoods(query, callback);
        verify(remoteDataSource).fetchFoods(eq(query), any());
    }

    @Test
    public void getFoodsByCategory_callsRemoteDataSource() {
        String category = "Seafood";
        foodRepository.getFoodsByCategory(category, callback);
        verify(remoteDataSource).fetchFoodsByCategory(eq(category), any());
    }

    @Test
    public void saveFoods_callsLocalDataSource() {
        List<Food> foods = new ArrayList<>();
        foodRepository.saveFoods(foods, callback);
        verify(localDataSource).saveFoods(eq(foods), any());
    }
}
