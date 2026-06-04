package it.unimib.icasiduso.sportrack.model.food;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

public class FoodTest {

    @Test
    public void testFoodCreation_WithAllParams() {
        Food food = new Food(1L, "Apple", 52.0, 0.3, 0.2, 14.0, "apple.jpg", "Fruit");
        
        assertEquals(1L, food.getId());
        assertEquals("Apple", food.getLabel());
        assertEquals(52.0, food.getCalories(), 0.01);
        assertEquals(0.3, food.getProtein(), 0.01);
        assertEquals(0.2, food.getFat(), 0.01);
        assertEquals(14.0, food.getCarbs(), 0.01);
        assertEquals("apple.jpg", food.getImage());
        assertEquals("Fruit", food.getCategory());
    }

    @Test
    public void testFoodCreation_GeneratesIdFromName() {
        Food food1 = new Food("Banana", 89.0, 1.1, 0.3, 22.8, "banana.jpg", "Fruit");
        Food food2 = new Food("Banana", 89.0, 1.1, 0.3, 22.8, "banana.jpg", "Fruit");
        Food food3 = new Food("Orange", 47.0, 0.9, 0.1, 11.8, "orange.jpg", "Fruit");

        assertNotNull(food1.getId());
        assertEquals(food1.getId(), food2.getId()); // Same name -> same ID
        assertNotEquals(food1.getId(), food3.getId()); // Different name -> different ID
    }

    @Test
    public void testSettersAndGetters() {
        Food food = new Food();
        food.setId(99L);
        food.setLabel("Oats");
        food.setCalories(389.0);
        food.setProtein(16.9);
        food.setFat(6.9);
        food.setCarbs(66.3);
        food.setImage("oats.jpg");
        food.setCategory("Grains");

        assertEquals(99L, food.getId());
        assertEquals("Oats", food.getLabel());
        assertEquals(389.0, food.getCalories(), 0.01);
        assertEquals(16.9, food.getProtein(), 0.01);
        assertEquals(6.9, food.getFat(), 0.01);
        assertEquals(66.3, food.getCarbs(), 0.01);
        assertEquals("oats.jpg", food.getImage());
        assertEquals("Grains", food.getCategory());
    }
}
