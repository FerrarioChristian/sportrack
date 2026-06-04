package it.unimib.icasiduso.sportrack.model.food;

import static org.junit.Assert.assertNotNull;

import org.junit.Test;

public class PlanRequestTest {

    @Test
    public void testPlanRequestCreation() {
        PlanRequest planRequest = new PlanRequest();
        assertNotNull(planRequest);
        // We just ensure it initializes without crashing, since fields are private
        // without getters. If there were getters, we would test them.
    }
}
