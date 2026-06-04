package it.unimib.icasiduso.sportrack.model.food;

import static org.junit.Assert.assertNotNull;

import org.junit.Test;

public class EdamamResponseTest {

    @Test
    public void testEdamamResponseCreation() {
        EdamamResponse response = new EdamamResponse();
        assertNotNull(response);
    }

    @Test
    public void testEdamamRecipeResponseCreation() {
        EdamamRecipeResponse response = new EdamamRecipeResponse();
        assertNotNull(response);
    }

    @Test
    public void testEdamamFoodResponseCreation() {
        EdamamFoodResponse response = new EdamamFoodResponse();
        assertNotNull(response);
    }
}
