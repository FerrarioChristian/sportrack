package it.unimib.icasiduso.sportrack.data.source.food;

import android.util.Log;
import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.service.FoodApiService;
import it.unimib.icasiduso.sportrack.model.food.EdamamRecipeResponse;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.PlanRequest;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodRemoteDataSource implements IFoodDataSource.Remote {
    private static final String TAG = "FoodRemote";
    private final String appId;
    private final String apiKey;
    private final String edamamUser;
    private final FoodApiService foodApiService;

    public FoodRemoteDataSource(String appId, String apiKey, String edamamUser) {
        this.appId = appId;
        this.apiKey = apiKey;
        this.edamamUser = edamamUser;
        this.foodApiService = ServiceLocator.getInstance().getFoodApiService();
    }

    @Override
    public void fetchFoods(String query, IFoodRepository.GetFoodsCallback callback) {
        if (query == null || query.isEmpty()) {
            callback.onFailure(new Exception("Search query is empty"));
            return;
        }

        Log.d(TAG, "Fetching via Meal Planner Selection (Hybrid) for: " + query);
        
        PlanRequest request = new PlanRequest();
        Call<EdamamRecipeResponse> call = foodApiService.getMealPlannerRecipes(appId, apiKey, query, edamamUser, request);

        call.enqueue(new Callback<EdamamRecipeResponse>() {
            @Override
            public void onResponse(@NonNull Call<EdamamRecipeResponse> call, @NonNull Response<EdamamRecipeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Food> foods = new ArrayList<>();
                    if (response.body().getHits() != null) {
                        for (EdamamRecipeResponse.Hit hit : response.body().getHits()) {
                            EdamamRecipeResponse.RecipeData data = hit.getRecipe();
                            if (data != null) {
                                double protein = 0, fat = 0, carbs = 0;
                                if (data.getTotalNutrients() != null) {
                                    if (data.getTotalNutrients().getProtein() != null)
                                        protein = data.getTotalNutrients().getProtein().getQuantity();
                                    if (data.getTotalNutrients().getFat() != null)
                                        fat = data.getTotalNutrients().getFat().getQuantity();
                                    if (data.getTotalNutrients().getCarbs() != null)
                                        carbs = data.getTotalNutrients().getCarbs().getQuantity();
                                }

                                foods.add(new Food(
                                        data.getLabel(),
                                        data.getCalories(),
                                        protein,
                                        fat,
                                        carbs,
                                        data.getImage()
                                ));
                            }
                        }
                    }
                    Log.d(TAG, "Successfully fetched " + foods.size() + " foods from Meal Planner");
                    callback.onSuccess(foods);
                } else {
                    Log.e(TAG, "API Error: " + response.code());
                    try {
                        if (response.errorBody() != null) {
                            Log.e(TAG, "Error body: " + response.errorBody().string());
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing error body", e);
                    }
                    callback.onFailure(new Exception("API Error " + response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<EdamamRecipeResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "Network Failure: " + t.getMessage());
                callback.onFailure(new Exception(t.getMessage()));
            }
        });
    }
}
