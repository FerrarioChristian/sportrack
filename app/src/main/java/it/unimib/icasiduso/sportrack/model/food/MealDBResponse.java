package it.unimib.icasiduso.sportrack.model.food;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MealDBResponse {
    @SerializedName("meals")
    private List<Meal> meals;

    public List<Meal> getMeals() {
        return meals;
    }

    public static class Meal {
        @SerializedName("idMeal")
        private String idMeal;
        @SerializedName("strMeal")
        private String strMeal;
        @SerializedName("strMealThumb")
        private String strMealThumb;

        public String getIdMeal() {
            return idMeal;
        }

        public String getStrMeal() {
            return strMeal;
        }

        public String getStrMealThumb() {
            return strMealThumb;
        }
    }
}
