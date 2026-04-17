package it.unimib.icasiduso.sportrack.model.food;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EdamamResponse {
    @SerializedName("hints")
    private List<Hint> hints;

    public List<Hint> getHints() {
        return hints;
    }

    public void setHints(List<Hint> hints) {
        this.hints = hints;
    }

    public static class Hint {
        @SerializedName("food")
        private FoodData food;

        public FoodData getFood() {
            return food;
        }

        public void setFood(FoodData food) {
            this.food = food;
        }
    }

    public static class FoodData {
        @SerializedName("label")
        private String label;
        @SerializedName("nutrients")
        private Nutrients nutrients;
        @SerializedName("image")
        private String image;

        public String getLabel() {
            return label;
        }

        public Nutrients getNutrients() {
            return nutrients;
        }

        public String getImage() {
            return image;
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
