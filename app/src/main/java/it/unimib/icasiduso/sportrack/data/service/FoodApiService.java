package it.unimib.icasiduso.sportrack.data.service;

import it.unimib.icasiduso.sportrack.model.food.MealDBResponse;
import it.unimib.icasiduso.sportrack.model.food.MealDBCategoryResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface FoodApiService {
    @GET("api/json/v1/1/search.php")
    Call<MealDBResponse> searchFood(
            @Query("s") String query
    );

    @GET("api/json/v1/1/filter.php")
    Call<MealDBResponse> filterByCategory(
            @Query("c") String category
    );

    @GET("api/json/v1/1/categories.php")
    Call<MealDBCategoryResponse> getCategories();
}
