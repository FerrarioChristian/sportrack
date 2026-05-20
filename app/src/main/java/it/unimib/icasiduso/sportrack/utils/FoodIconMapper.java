package it.unimib.icasiduso.sportrack.utils;

import android.content.res.ColorStateList;
import android.widget.ImageView;
import androidx.core.widget.ImageViewCompat;
import it.unimib.icasiduso.sportrack.R;

public class FoodIconMapper {

    public static int getIconForCategory(String category) {
        if (category == null) return R.drawable.ic_baseline_restaurant_menu_24;
        
        switch (category.toLowerCase()) {
            case "protein":
            case "meat":
            case "fish":
                return R.drawable.ic_baseline_restaurant_menu_24; // Ideally a meat icon
            case "carbs":
            case "bread":
            case "grain":
                return R.drawable.ic_baseline_restaurant_menu_24; // Ideally a bread icon
            case "vegetables":
                return R.drawable.ic_baseline_restaurant_menu_24; // Ideally a leaf icon
            case "fruit":
                return R.drawable.ic_baseline_restaurant_menu_24; // Ideally an apple icon
            case "dairy":
                return R.drawable.ic_baseline_restaurant_menu_24; // Ideally a milk icon
            case "snack":
            case "fat":
                return R.drawable.ic_baseline_restaurant_menu_24;
            default:
                return R.drawable.ic_baseline_restaurant_menu_24;
        }
    }

    public static int getColorForCategory(String category) {
        if (category == null) return 0xFF757575; // Gray

        switch (category.toLowerCase()) {
            case "protein":
                return 0xFFE53935; // Red
            case "carbs":
                return 0xFF8D6E63; // Brown
            case "vegetables":
                return 0xFF43A047; // Green
            case "fruit":
                return 0xFFFFB300; // Amber/Orange
            case "dairy":
                return 0xFF2196F3; // Blue
            case "fat":
                return 0xFFFDD835; // Yellow
            case "snack":
                return 0xFF9C27B0; // Purple
            default:
                return 0xFF757575; // Gray
        }
    }

    public static void setColoredIcon(ImageView imageView, String category) {
        int color = getColorForCategory(category);
        imageView.setImageResource(R.drawable.ic_baseline_restaurant_menu_24);
        ImageViewCompat.setImageTintList(imageView, ColorStateList.valueOf(color));
    }
    
    // Overload to guess category from name if not provided
    public static void setColoredIconFromName(ImageView imageView, String foodName) {
        String category = guessCategory(foodName);
        setColoredIcon(imageView, category);
    }

    static String guessCategory(String name) {
        if (name == null) return "unknown";
        name = name.toLowerCase();
        if (name.contains("chicken") || name.contains("meat") || name.contains("beef") || name.contains("fish") || name.contains("egg") || name.contains("protein") || name.contains("salmon") || name.contains("tuna") || name.contains("turkey") || name.contains("pork") || name.contains("steak")) return "protein";
        if (name.contains("bread") || name.contains("pasta") || name.contains("rice") || name.contains("oat") || name.contains("carb") || name.contains("cereal") || name.contains("wheat") || name.contains("grain") || name.contains("potato") || name.contains("corn")) return "carbs";
        if (name.contains("salad") || name.contains("veg") || name.contains("spinach") || name.contains("broccoli") || name.contains("carrot") || name.contains("tomato") || name.contains("onion") || name.contains("garlic")) return "vegetables";
        if (name.contains("apple") || name.contains("fruit") || name.contains("berry") || name.contains("banana") || name.contains("orange") || name.contains("grape") || name.contains("lemon") || name.contains("melon")) return "fruit";
        if (name.contains("milk") || name.contains("yogurt") || name.contains("cheese") || name.contains("dairy") || name.contains("cream") || name.contains("butter")) return "dairy";
        if (name.contains("oil") || name.contains("nut") || name.contains("fat") || name.contains("avocado") || name.contains("seed")) return "fat";
        return "snack";
    }
}
