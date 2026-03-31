package it.unimib.icasiduso.sportrack.model.food;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EdamamFoodResponse {
    @SerializedName("hints")
    private List<FoodHint> hints;

    public List<FoodHint> getHints() {
        return hints;
    }

    public static class FoodHint {
        @SerializedName("food")
        private FoodData food;

        public FoodData getFood() {
            return food;
        }
    }

    public static class FoodData {
        @SerializedName("label")
        private String label;
        @SerializedName("image")
        private String image;
        @SerializedName("nutrients")
        private Nutrients nutrients;

        public String getLabel() {
            return label;
        }

        public String getImage() {
            return image;
        }

        public Nutrients getNutrients() {
            return nutrients;
        }
    }

    public static class Nutrients {
        @SerializedName("ENERC_KCAL")
        private double calories;
        @SerializedName("PROCNT")
        private double protein;
        @SerializedName("FAT")
        private double fat;
        @SerializedName("CHOCDF")
        private double carbs;

        public double getCalories() {
            return calories;
        }

        public double getProtein() {
            return protein;
        }

        public double getFat() {
            return fat;
        }

        public double getCarbs() {
            return carbs;
        }
    }
}
