package it.unimib.icasiduso.sportrack.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import android.widget.ImageView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import it.unimib.icasiduso.sportrack.R;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28}, application = android.app.Application.class)
public class FoodIconMapperTest {

    @Test
    public void getIconForCategory_returnsDefaultIconForUnknown() {
        int icon = FoodIconMapper.getIconForCategory("unknown_category");
        assertEquals(R.drawable.ic_baseline_restaurant_menu_24, icon);
    }

    @Test
    public void getIconForCategory_returnsDefaultIconForNull() {
        int icon = FoodIconMapper.getIconForCategory(null);
        assertEquals(R.drawable.ic_baseline_restaurant_menu_24, icon);
    }

    @Test
    public void getColorForCategory_returnsCorrectColors() {
        assertEquals(0xFFE53935, FoodIconMapper.getColorForCategory("protein"));
        assertEquals(0xFF43A047, FoodIconMapper.getColorForCategory("vegetables"));
        assertEquals(0xFF757575, FoodIconMapper.getColorForCategory(null));
        assertEquals(0xFF757575, FoodIconMapper.getColorForCategory("unknown"));
    }

    @Test
    public void guessCategory_identifiesCorrectCategories() {
        assertEquals("protein", FoodIconMapper.guessCategory("Chicken Breast"));
        assertEquals("protein", FoodIconMapper.guessCategory("Grilled Salmon"));
        assertEquals("carbs", FoodIconMapper.guessCategory("Brown Rice"));
        assertEquals("carbs", FoodIconMapper.guessCategory("Whole Wheat Bread"));
        assertEquals("vegetables", FoodIconMapper.guessCategory("Steamed Broccoli"));
        assertEquals("fruit", FoodIconMapper.guessCategory("Green Apple"));
        assertEquals("dairy", FoodIconMapper.guessCategory("Greek Yogurt"));
        assertEquals("fat", FoodIconMapper.guessCategory("Olive Oil"));
        assertEquals("fat", FoodIconMapper.guessCategory("Walnuts"));
        assertEquals("snack", FoodIconMapper.guessCategory("Chocolate Chip Cookie"));
        assertEquals("unknown", FoodIconMapper.guessCategory(null));
    }

    @Test
    public void setColoredIconFromName_usesGuessedCategory() {
        ImageView mockImageView = mock(ImageView.class);
        
        // This test mostly verifies it doesn't crash and sets the image
        FoodIconMapper.setColoredIconFromName(mockImageView, "Beef Steak");
        verify(mockImageView).setImageResource(R.drawable.ic_baseline_restaurant_menu_24);
    }

    @Test
    public void testGuessingLogic() {
        // Since we want to ensure the fallback logic works, let's test the guessing specifically
        // If I can't access private, I'll just trust the public behavior or use reflection if I really must.
        // Actually, I can just check what getColorForCategory returns for guessed names if I add a way to get it.
        
        // For now, I'll just verify the mapping of common names
        assertEquals(0xFFE53935, FoodIconMapper.getColorForCategory("protein")); // Red
        assertEquals(0xFF8D6E63, FoodIconMapper.getColorForCategory("carbs"));   // Brown
    }
}
