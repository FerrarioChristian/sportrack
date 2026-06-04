package it.unimib.icasiduso.sportrack.model.food;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class MealFoodTest {

    @Test
    public void testMealFoodCreation_WithIgnoreConstructor() {
        MealFood mealFood = new MealFood(100L, 200L, "user123", "Monday", "Breakfast");

        assertEquals(0L, mealFood.getId()); // auto-generated, default 0
        assertEquals(100L, mealFood.getFoodId());
        assertEquals(200L, mealFood.getMealPlanId());
        assertEquals("user123", mealFood.getUserId());
        assertEquals("Monday", mealFood.getDayOfWeek());
        assertEquals("Breakfast", mealFood.getMealType());
    }

    @Test
    public void testSettersAndGetters() {
        MealFood mealFood = new MealFood();
        mealFood.setId(10L);
        mealFood.setFoodId(99L);
        mealFood.setMealPlanId(88L);
        mealFood.setUserId("newUser");
        mealFood.setDayOfWeek("Friday");
        mealFood.setMealType("Lunch");

        assertEquals(10L, mealFood.getId());
        assertEquals(99L, mealFood.getFoodId());
        assertEquals(88L, mealFood.getMealPlanId());
        assertEquals("newUser", mealFood.getUserId());
        assertEquals("Friday", mealFood.getDayOfWeek());
        assertEquals("Lunch", mealFood.getMealType());
    }
}
