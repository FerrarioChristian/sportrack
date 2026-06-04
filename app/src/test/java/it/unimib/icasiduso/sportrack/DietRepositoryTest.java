package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.firebase.auth.FirebaseAuth;

import org.json.JSONException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.diet.DietRepository;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiCallback;
import it.unimib.icasiduso.sportrack.data.source.diet.IDietDataSource;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class DietRepositoryTest {

    private DietRepository dietRepository;
    private IDietDataSource.Local localDataSource;
    private IDietDataSource.Remote remoteDataSource;
    private IDietRepository.GetDietPlanCallback callback;

    private MockedStatic<FirebaseAuth> mockedAuth;
    private MockedStatic<ServiceLocator> mockedServiceLocator;

    @Before
    public void setUp() {
        localDataSource = mock(IDietDataSource.Local.class);
        remoteDataSource = mock(IDietDataSource.Remote.class);
        callback = mock(IDietRepository.GetDietPlanCallback.class);
        dietRepository = new DietRepository(localDataSource, remoteDataSource);

        mockedAuth = mockStatic(FirebaseAuth.class);
        mockedServiceLocator = mockStatic(ServiceLocator.class);
    }

    @After
    public void tearDown() {
        mockedAuth.close();
        mockedServiceLocator.close();
    }

    @Test
    public void getAiDietPlan_callsRemoteDataSource() {
        String goal = "Lose weight";
        int kcal = 2000;
        List<String> allergies = new ArrayList<>();
        List<String> preferences = new ArrayList<>();

        dietRepository.getAiDietPlan(goal, kcal, allergies, preferences, callback);

        verify(remoteDataSource).generateDietPlan(anyString(), any(GeminiCallback.class));
    }

    @Test
    public void getAiDietPlan_onSuccess_savesToLocalAndCallsCallback() throws JSONException {
        String goal = "Lose weight";
        int kcal = 2000;
        List<String> allergies = new ArrayList<>();
        List<String> preferences = new ArrayList<>();
        String validJson = "{\"goal\":\"Lose weight\",\"daily_calories\":2000,\"days\":[]}";

        dietRepository.getAiDietPlan(goal, kcal, allergies, preferences, callback);

        ArgumentCaptor<GeminiCallback> captor = ArgumentCaptor.forClass(GeminiCallback.class);
        verify(remoteDataSource).generateDietPlan(anyString(), captor.capture());

        GeminiCallback geminiCallback = captor.getValue();
        geminiCallback.onComplete(validJson);

        verify(localDataSource).saveDietPlan(any(DietPlan.class));
        verify(callback).onComplete(eq(validJson));
    }

    @Test
    public void loadIntoFoodSystem_parsesJsonAndCallsRepositories() throws JSONException {
        String validJson = "{ \"goal\": \"Lose weight\", \"daily_calories\": 2000, \"days\": [" +
                "{ \"day\": \"Monday\", \"meals\": [" +
                "{ \"type\": \"Breakfast\", \"foods\": [" +
                "{ \"label\": \"Apple\", \"calories\": 52, \"protein\": 0.3, \"fat\": 0.2, \"carbs\": 14 }" +
                "] }" +
                "] }" +
                "] }";

        FirebaseAuth auth = mock(FirebaseAuth.class);
        when(FirebaseAuth.getInstance()).thenReturn(auth);
        when(auth.getUid()).thenReturn("user123");

        ServiceLocator locator = mock(ServiceLocator.class);
        IMealPlanRepository mealPlanRepo = mock(IMealPlanRepository.class);
        IMealFoodRepository mealFoodRepo = mock(IMealFoodRepository.class);
        IFoodRepository foodRepo = mock(IFoodRepository.class);

        when(ServiceLocator.getInstance()).thenReturn(locator);
        when(locator.getMealPlanRepository()).thenReturn(mealPlanRepo);
        when(locator.getMealFoodRepository()).thenReturn(mealFoodRepo);
        when(locator.getFoodRepository()).thenReturn(foodRepo);

        dietRepository.loadIntoFoodSystem(validJson);

        verify(mealPlanRepo).newMealPlan(any(), any());
    }
}
