package it.unimib.icasiduso.sportrack.model.diet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DietPlanTest {

    @Test
    public void testDietPlanCreation_FullConstructor() {
        DietPlan plan = new DietPlan("123", "123456789", "Weight Loss", 1500, "{...}");
        assertEquals("123", plan.getId());
        assertEquals("123456789", plan.getDate());
        assertEquals("Weight Loss", plan.getGoal());
        assertEquals(1500, plan.getCalories());
        assertEquals("{...}", plan.getSerializedPlan());
    }

    @Test
    public void testDietPlanCreation_IgnoreConstructor() {
        DietPlan plan = new DietPlan("Muscle Gain", 3000, "{...}");
        assertNotNull(plan.getId());
        assertNotNull(plan.getDate());
        assertTrue(plan.getId().length() > 0);
        assertEquals("Muscle Gain", plan.getGoal());
        assertEquals(3000, plan.getCalories());
        assertEquals("{...}", plan.getSerializedPlan());
    }

    @Test
    public void testSettersAndGetters() {
        DietPlan plan = new DietPlan("Goal", 2000, "{}");
        plan.setId("newId");
        plan.setDate("newDate");
        plan.setGoal("newGoal");
        plan.setCalories(2500);
        plan.setSerializedPlan("{\"key\":\"value\"}");

        assertEquals("newId", plan.getId());
        assertEquals("newDate", plan.getDate());
        assertEquals("newGoal", plan.getGoal());
        assertEquals(2500, plan.getCalories());
        assertEquals("{\"key\":\"value\"}", plan.getSerializedPlan());
    }
}
