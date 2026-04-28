package it.unimib.icasiduso.sportrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;
import it.unimib.icasiduso.sportrack.model.Result;

public class ApiResponseTest {
    @Test
    public void testResultSuccess() {
        String mockData = "Generative Plan Result";
        Result.Success<String> success = new Result.Success<>(mockData);
        
        assertTrue(success.isSuccess());
        assertEquals(mockData, success.getData());
    }

    @Test
    public void testResultError() {
        String errorMessage = "AI Error";
        Exception exception = new Exception(errorMessage);
        Result.Error<String> error = new Result.Error<>(errorMessage, exception);
        
        assertTrue(!error.isSuccess());
        assertEquals(errorMessage, error.getMessage());
        assertEquals(exception, error.getException());
    }
}
