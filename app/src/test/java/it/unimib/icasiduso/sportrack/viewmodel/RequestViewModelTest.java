package it.unimib.icasiduso.sportrack.viewmodel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiCallback;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

/**
 * Unit tests for {@link RequestViewModel}.
 * This class demonstrates MVVM architectural testing, focusing on Mockito mocking
 * of Repository dependencies and LiveData synchronous verification using {@link InstantTaskExecutorRule}.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28}, application = android.app.Application.class)
public class RequestViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private IDietRepository mockDietRepository;

    private RequestViewModel requestViewModel;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        requestViewModel = new RequestViewModel(mockDietRepository);
    }

    /**
     * Verifies that when valid parameters (e.g., correct calories) are provided, 
     * the ViewModel correctly updates the loading state and delegates the AI generation 
     * call to the underlying repository.
     */
    @Test
    public void startGeneration_validCalories_callsRepository() {
        GeminiCallback callback = mock(GeminiCallback.class);

        // When
        requestViewModel.startGeneration("Weight Loss", 2000, new ArrayList<>(), new ArrayList<>(), callback);

        // Then
        assertTrue(requestViewModel.isLoading.getValue());
        verify(mockDietRepository).getAiDietPlan(anyString(), anyInt(), anyList(), anyList(), any(IDietRepository.GetDietPlanCallback.class));
    }

    @Test
    public void startGeneration_invalidCalories_doesNothing() {
        GeminiCallback callback = mock(GeminiCallback.class);

        // When
        requestViewModel.startGeneration("Weight Loss", 100, new ArrayList<>(), new ArrayList<>(), callback);

        // Then
        assertFalse(requestViewModel.isLoading.getValue());
        // verify no interactions ? We can check that loading wasn't set to true
    }

    @Test
    public void saveImportedDietPlan_callsRepository() {
        DietPlan plan = new DietPlan("Goal", 2000, "{}");
        requestViewModel.saveImportedDietPlan(plan);

        verify(mockDietRepository).saveDietPlan(plan);
        verify(mockDietRepository).getDietPlans(any()); // fetchDietPlans is called
    }

    /**
     * Demonstrates testing an asynchronous flow deterministically.
     * Simulates a successful AI generation callback from the repository and verifies
     * that a subsequent user feedback submission is correctly saved.
     */
    @Test
    public void submitFeedback_validData_callsRepository() {
        // Setup internal state
        GeminiCallback callback = mock(GeminiCallback.class);
        doAnswer(invocation -> {
            IDietRepository.GetDietPlanCallback repoCallback = invocation.getArgument(4);
            repoCallback.onComplete("Mock Response");
            return null;
        }).when(mockDietRepository).getAiDietPlan(anyString(), anyInt(), anyList(), anyList(), any());

        requestViewModel.startGeneration("Gain Muscle", 3000, new ArrayList<>(), new ArrayList<>(), callback);

        // Act
        requestViewModel.submitFeedback(5.0f, "Great plan");

        // Assert
        assertTrue(requestViewModel.feedbackSubmitted.getValue());
        verify(mockDietRepository).saveFeedback(any(), any());
    }

    @Test
    public void submitFeedback_noPreviousGeneration_doesNothing() {
        // Act directly without startGeneration
        requestViewModel.submitFeedback(5.0f, "Great plan");

        // Assert
        // feedbackSubmitted shouldn't be set to true because lastPrompt is null
        Boolean submitted = requestViewModel.feedbackSubmitted.getValue();
        assertTrue(submitted == null || !submitted);
    }
}
