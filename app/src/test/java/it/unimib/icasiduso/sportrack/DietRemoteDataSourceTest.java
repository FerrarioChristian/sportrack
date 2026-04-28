package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;

import it.unimib.icasiduso.sportrack.data.source.diet.DietRemoteDataSource;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiCallback;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiManager;

public class DietRemoteDataSourceTest {

    private DietRemoteDataSource dietRemoteDataSource;
    private GeminiManager geminiManager;
    private GeminiCallback callback;

    @Before
    public void setUp() {
        geminiManager = mock(GeminiManager.class);
        callback = mock(GeminiCallback.class);
        dietRemoteDataSource = new DietRemoteDataSource(geminiManager);
    }

    @Test
    public void generateDietPlan_callsGeminiManager() {
        String prompt = "Create a 2000 kcal diet";

        dietRemoteDataSource.generateDietPlan(prompt, callback);

        verify(geminiManager).generaPiano(eq(prompt), eq(callback));
    }
}
