package it.unimib.icasiduso.sportrack.model.food;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EdamamRecipeResponse {
    @SerializedName("hits")
    private List<Hit> hits;

    public List<Hit> getHits() {
        return hits;
    }

    public static class Hit {
        @SerializedName("recipe")
        private RecipeData recipe;

        public RecipeData getRecipe() {
            return recipe;
        }
    }

    public static class RecipeData {
        @SerializedName("label")
        private String label;
        @SerializedName("image")
        private String image;
        @SerializedName("calories")
        private double calories;
        @SerializedName("totalNutrients")
        private TotalNutrients totalNutrients;

        public String getLabel() {
            return label;
        }

        public String getImage() {
            return image;
        }

        public double getCalories() {
            return calories;
        }

        public TotalNutrients getTotalNutrients() {
            return totalNutrients;
        }
    }

    public static class TotalNutrients {
        @SerializedName("PROCNT")
        private Nutrient protein;
        @SerializedName("FAT")
        private Nutrient fat;
        @SerializedName("CHOCDF")
        private Nutrient carbs;

        public Nutrient getProtein() {
            return protein;
        }

        public Nutrient getFat() {
            return fat;
        }

        public Nutrient getCarbs() {
            return carbs;
        }
    }

    public static class Nutrient {
        @SerializedName("quantity")
        private double quantity;

        public double getQuantity() {
            return quantity;
        }
    }
}
