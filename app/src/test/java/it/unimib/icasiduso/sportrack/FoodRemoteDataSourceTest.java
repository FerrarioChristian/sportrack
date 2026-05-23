package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.service.FoodApiService;
import it.unimib.icasiduso.sportrack.data.source.food.FoodRemoteDataSource;
import it.unimib.icasiduso.sportrack.model.food.MealDBResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class FoodRemoteDataSourceTest {

    private FoodRemoteDataSource foodRemoteDataSource;
    private FoodApiService foodApiService;
    private it.unimib.icasiduso.sportrack.data.source.diet.GeminiManager geminiManager;
    private IFoodRepository.GetFoodsCallback callback;

    @Before
    public void setUp() {
        foodApiService = mock(FoodApiService.class);
        geminiManager = mock(it.unimib.icasiduso.sportrack.data.source.diet.GeminiManager.class);
        callback = mock(IFoodRepository.GetFoodsCallback.class);
        foodRemoteDataSource = new FoodRemoteDataSource(foodApiService, geminiManager);
    }

    @Test
    public void fetchFoods_callsGeminiManager() {
        String query = "Chicken";

        foodRemoteDataSource.fetchFoods(query, callback);

        verify(geminiManager).analizzaCibo(org.mockito.ArgumentMatchers.eq(query), any());
    }

    @Test
    public void fetchFoodsByCategory_callsApiService() {
        String category = "Seafood";
        Call<MealDBResponse> mockedCall = mock(Call.class);
        when(foodApiService.filterByCategory(category)).thenReturn(mockedCall);

        foodRemoteDataSource.fetchFoodsByCategory(category, callback);

        verify(foodApiService).filterByCategory(category);
        verify(mockedCall).enqueue(any(Callback.class));
    }
}
