package it.unimib.icasiduso.sportrack.data.service;

import it.unimib.icasiduso.sportrack.model.food.EdamamRecipeResponse;
import it.unimib.icasiduso.sportrack.model.food.PlanRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface FoodApiService {
    @POST("api/meal-planner/v1/{app_id}/select")
    Call<EdamamRecipeResponse> getMealPlannerRecipes(
            @Path("app_id") String appId,
            @Query("app_key") String apiKey,
            @Query("q") String query,
            @Header("Edamam-Account-User") String userId,
            @Body PlanRequest request
    );
}
