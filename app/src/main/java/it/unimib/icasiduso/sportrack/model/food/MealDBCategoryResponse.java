package it.unimib.icasiduso.sportrack.model.food;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MealDBCategoryResponse {
    @SerializedName("categories")
    private List<Category> categories;

    public List<Category> getCategories() {
        return categories;
    }

    public static class Category {
        @SerializedName("idCategory")
        private String idCategory;
        @SerializedName("strCategory")
        private String strCategory;
        @SerializedName("strCategoryThumb")
        private String strCategoryThumb;
        @SerializedName("strCategoryDescription")
        private String strCategoryDescription;

        public String getIdCategory() {
            return idCategory;
        }

        public String getStrCategory() {
            return strCategory;
        }

        public String getStrCategoryThumb() {
            return strCategoryThumb;
        }

        public String getStrCategoryDescription() {
            return strCategoryDescription;
        }
    }
}
