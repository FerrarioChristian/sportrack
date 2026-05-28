package it.unimib.icasiduso.sportrack.model.food;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MealPlanTest {

    @Test
    public void testMealPlanCreation_WithIgnoreConstructor() {
        MealPlan mealPlan = new MealPlan("user123", "My Plan");

        assertEquals(0L, mealPlan.getId()); // auto-generated, default 0
        assertEquals("user123", mealPlan.getUserId());
        assertEquals("My Plan", mealPlan.getName());
    }

    @Test
    public void testSettersAndGetters() {
        MealPlan mealPlan = new MealPlan();
        mealPlan.setId(5L);
        mealPlan.setUserId("newUser");
        mealPlan.setName("Updated Plan");

        assertEquals(5L, mealPlan.getId());
        assertEquals("newUser", mealPlan.getUserId());
        assertEquals("Updated Plan", mealPlan.getName());
    }
}
