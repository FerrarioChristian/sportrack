package it.unimib.icasiduso.sportrack.data.source.food;

import android.util.Log;
import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.service.FoodApiService;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealDBResponse;
import it.unimib.icasiduso.sportrack.model.food.MealDBCategoryResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodRemoteDataSource implements IFoodDataSource.Remote {
    private static final String TAG = "FoodRemote";
    private final FoodApiService foodApiService;

    public FoodRemoteDataSource(FoodApiService foodApiService) {
        this.foodApiService = foodApiService;
    }

    @Override
    public void fetchFoods(String query, IFoodRepository.GetFoodsCallback callback) {
        if (query == null || query.isEmpty()) {
            callback.onFailure(new Exception("Search query is empty"));
            return;
        }

        Log.d(TAG, "Searching MealDB for: " + query);
        
        Call<MealDBResponse> call = foodApiService.searchFood(query);
        executeFoodCall(call, callback);
    }

    @Override
    public void fetchCategories(IFoodRepository.GetCategoriesCallback callback) {
        foodApiService.getCategories().enqueue(new Callback<MealDBCategoryResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealDBCategoryResponse> call, @NonNull Response<MealDBCategoryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body().getCategories());
                } else {
                    callback.onFailure(new Exception("API Error " + response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<MealDBCategoryResponse> call, @NonNull Throwable t) {
                callback.onFailure(new Exception(t.getMessage()));
            }
        });
    }

    @Override
    public void fetchFoodsByCategory(String category, IFoodRepository.GetFoodsCallback callback) {
        Call<MealDBResponse> call = foodApiService.filterByCategory(category);
        executeFoodCall(call, callback);
    }

    private void executeFoodCall(Call<MealDBResponse> call, IFoodRepository.GetFoodsCallback callback) {
        call.enqueue(new Callback<MealDBResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealDBResponse> call, @NonNull Response<MealDBResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Food> foods = new ArrayList<>();
                    if (response.body().getMeals() != null) {
                        for (MealDBResponse.Meal meal : response.body().getMeals()) {
                            long id;
                            try {
                                id = Long.parseLong(meal.getIdMeal());
                            } catch (NumberFormatException e) {
                                id = meal.getStrMeal().hashCode();
                            }
                            
                            foods.add(new Food(
                                    id,
                                    meal.getStrMeal(),
                                    0, 0, 0, 0, // Placeholder macros
                                    meal.getStrMealThumb(),
                                    null
                            ));
                        }
                    }
                    callback.onSuccess(foods);
                } else {
                    callback.onFailure(new Exception("API Error " + response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<MealDBResponse> call, @NonNull Throwable t) {
                callback.onFailure(new Exception(t.getMessage()));
            }
        });
    }
}
