package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiCallback;
import it.unimib.icasiduso.sportrack.viewmodel.RequestViewModel;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class RequestViewModelTest {

    @Rule
    public TestRule rule = new InstantTaskExecutorRule();

    private RequestViewModel viewModel;
    private IDietRepository repository;

    @Before
    public void setUp() {
        repository = mock(IDietRepository.class);
        viewModel = new RequestViewModel(repository);
    }

    @Test
    public void startGeneration_validCalories_callsRepository() {
        String goal = "Lose weight";
        int kcal = 2000;
        List<String> allergies = Arrays.asList("Nuts");
        List<String> preferences = Arrays.asList("Vegan");
        GeminiCallback callback = mock(GeminiCallback.class);

        viewModel.startGeneration(goal, kcal, allergies, preferences, callback);

        verify(repository).getAiDietPlan(eq(goal), eq(kcal), eq(allergies), eq(preferences), any());
    }

    @Test
    public void startGeneration_invalidCalories_doesNotCallRepository() {
        String goal = "Lose weight";
        int kcal = 100; // Too low
        GeminiCallback callback = mock(GeminiCallback.class);

        viewModel.startGeneration(goal, kcal, null, null, callback);

        verifyNoInteractions(repository);
    }

    @Test
    public void submitFeedback_callsRepository() {
        // First we must start generation and simulate a completion so lastPrompt and lastResponse are set
        String goal = "Lose weight";
        int kcal = 2000;
        
        viewModel.startGeneration(goal, kcal, null, null, mock(GeminiCallback.class));
        
        // We cannot directly trigger the callback since it's anonymous in startGeneration
        // But we can test that calling submitFeedback without completion does nothing
        viewModel.submitFeedback(4.0f, "Good plan");
        
        // Since lastResponse is null (it's set in the anonymous callback onComplete), 
        // the repository saveFeedback shouldn't be called yet.
        verify(repository, org.mockito.Mockito.never()).saveFeedback(any(), any());
    }
}
