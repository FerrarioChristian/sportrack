package it.unimib.icasiduso.sportrack.model.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class AiFeedbackTest {

    @Test
    public void testAiFeedbackCreation_FullConstructor() {
        AiFeedback feedback = new AiFeedback("prompt", "response", 4.5f, "Good plan", "user123", 1000L);
        
        assertNull(feedback.getId());
        assertEquals("prompt", feedback.getPrompt());
        assertEquals("response", feedback.getResponse());
        assertEquals(4.5f, feedback.getRating(), 0.0f);
        assertEquals("Good plan", feedback.getComments());
        assertEquals("user123", feedback.getUserId());
        assertEquals(1000L, feedback.getTimestamp());
    }

    @Test
    public void testAiFeedback_SettersAndGetters() {
        AiFeedback feedback = new AiFeedback();
        feedback.setId("feedback_id");
        feedback.setPrompt("new_prompt");
        feedback.setResponse("new_response");
        feedback.setRating(5.0f);
        feedback.setComments("Perfect");
        feedback.setUserId("user456");
        feedback.setTimestamp(2000L);

        assertEquals("feedback_id", feedback.getId());
        assertEquals("new_prompt", feedback.getPrompt());
        assertEquals("new_response", feedback.getResponse());
        assertEquals(5.0f, feedback.getRating(), 0.0f);
        assertEquals("Perfect", feedback.getComments());
        assertEquals("user456", feedback.getUserId());
        assertEquals(2000L, feedback.getTimestamp());
    }
}
