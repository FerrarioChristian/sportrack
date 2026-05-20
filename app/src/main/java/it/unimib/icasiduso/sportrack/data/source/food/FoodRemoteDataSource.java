package it.unimib.icasiduso.sportrack.data.source.food;

import android.util.Log;
import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.App;
import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.service.FoodApiService;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiCallback;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiManager;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.GoogleSearchImageResponse;
import it.unimib.icasiduso.sportrack.model.food.MealDBResponse;
import it.unimib.icasiduso.sportrack.model.food.MealDBCategoryResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodRemoteDataSource implements IFoodDataSource.Remote {
    private static final String TAG = "FoodRemote";
    private final FoodApiService foodApiService;
    private final GeminiManager geminiManager;

    public FoodRemoteDataSource(FoodApiService foodApiService, GeminiManager geminiManager) {
        this.foodApiService = foodApiService;
        this.geminiManager = geminiManager;
    }

    @Override
    public void fetchFoods(String query, IFoodRepository.GetFoodsCallback callback) {
        if (query == null || query.isEmpty()) {
            callback.onFailure(new Exception("Search query is empty"));
            return;
        }

        Log.d(TAG, "Searching Gemini for food analysis: " + query);
        
        geminiManager.analizzaCibo(query, new GeminiCallback() {
            @Override
            public void onProgress(String chunk) {
                // Nessuna operazione in fase di streaming
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Gemini food analysis error: " + error);
                callback.onFailure(new Exception(error));
            }

            @Override
            public void onComplete() {
                // Nessuna operazione
            }

            @Override
            public void onComplete(String fullResult) {
                Log.d(TAG, "Gemini analysis result: " + fullResult);
                
                // Puliamo il risultato JSON nel caso Gemini inserisca formattazioni Markdown ```json
                String cleanJson = fullResult.trim();
                if (cleanJson.startsWith("```json")) {
                    cleanJson = cleanJson.substring(7);
                }
                if (cleanJson.endsWith("```")) {
                    cleanJson = cleanJson.substring(0, cleanJson.length() - 3);
                }
                cleanJson = cleanJson.trim();

                try {
                    com.google.gson.JsonObject jsonObject = com.google.gson.JsonParser.parseString(cleanJson).getAsJsonObject();
                    
                    String label = jsonObject.has("label") ? jsonObject.get("label").getAsString() : query;
                    double calories = jsonObject.has("calories") ? jsonObject.get("calories").getAsDouble() : 0.0;
                    double protein = jsonObject.has("protein") ? jsonObject.get("protein").getAsDouble() : 0.0;
                    double fat = jsonObject.has("fat") ? jsonObject.get("fat").getAsDouble() : 0.0;
                    double carbs = jsonObject.has("carbs") ? jsonObject.get("carbs").getAsDouble() : 0.0;

                    // Ora cerchiamo l'immagine pertinente su Google Custom Search
                    searchGoogleImageAndDeliver(label, calories, protein, fat, carbs, callback);

                } catch (Exception e) {
                    Log.e(TAG, "JSON parsing error: " + e.getMessage(), e);
                    callback.onFailure(e);
                }
            }
        });
    }

    private void searchGoogleImageAndDeliver(
            String label, double calories, double protein, double fat, double carbs,
            IFoodRepository.GetFoodsCallback callback) {
        
        Log.d(TAG, "Searching Google Images for: " + label);

        Call<GoogleSearchImageResponse> call = foodApiService.searchGoogleImage(
                "https://www.googleapis.com/customsearch/v1",
                App.getRes().getString(R.string.google_search_api_key),
                App.getRes().getString(R.string.google_search_cx),
                label,
                "image"
        );

        call.enqueue(new retrofit2.Callback<GoogleSearchImageResponse>() {
            @Override
            public void onResponse(@NonNull Call<GoogleSearchImageResponse> call, @NonNull retrofit2.Response<GoogleSearchImageResponse> response) {
                String imageUrl = null;
                if (response.isSuccessful() && response.body() != null && response.body().getItems() != null && !response.body().getItems().isEmpty()) {
                    imageUrl = response.body().getItems().get(0).getLink();
                    Log.d(TAG, "Google Image found: " + imageUrl);
                } else {
                    Log.w(TAG, "Google Image search empty or error: Code " + response.code());
                }

                if (imageUrl != null) {
                    // Generiamo un ID hash univoco basato sulla label normalizzata
                    long id = Math.abs((long) label.hashCode());

                    Food food = new Food(
                            id,
                            label,
                            calories,
                            protein,
                            fat,
                            carbs,
                            imageUrl,
                            null
                    );

                    List<Food> foods = new ArrayList<>();
                    foods.add(food);

                    callback.onSuccess(foods);
                } else {
                    Log.d(TAG, "Google Image search failed or returned 403/empty. Trying keyless Wikimedia Commons fallback...");
                    searchWikimediaCommonsAndDeliver(label, calories, protein, fat, carbs, callback);
                }
            }

            @Override
            public void onFailure(@NonNull Call<GoogleSearchImageResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "Google Image search network failure: " + t.getMessage() + ". Trying keyless Wikimedia Commons fallback...", t);
                searchWikimediaCommonsAndDeliver(label, calories, protein, fat, carbs, callback);
            }
        });
    }

    private void searchWikimediaCommonsAndDeliver(
            String label, double calories, double protein, double fat, double carbs,
            IFoodRepository.GetFoodsCallback callback) {
        
        Log.d(TAG, "Searching Wikimedia Commons for: " + label);

        String encodedLabel;
        try {
            encodedLabel = java.net.URLEncoder.encode(label, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            encodedLabel = label;
        }

        String url = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=" 
                + encodedLabel 
                + "&gsrnamespace=6&prop=imageinfo&iiprop=url&format=json&origin=*";

        Call<okhttp3.ResponseBody> call = foodApiService.getRawJson(url);
        call.enqueue(new retrofit2.Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<okhttp3.ResponseBody> call, @NonNull retrofit2.Response<okhttp3.ResponseBody> response) {
                String imageUrl = null;
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String bodyString = response.body().string();
                        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(bodyString).getAsJsonObject();
                        if (json.has("query")) {
                            com.google.gson.JsonObject queryObj = json.getAsJsonObject("query");
                            if (queryObj.has("pages")) {
                                com.google.gson.JsonObject pagesObj = queryObj.getAsJsonObject("pages");
                                for (java.util.Map.Entry<String, com.google.gson.JsonElement> entry : pagesObj.entrySet()) {
                                    com.google.gson.JsonObject page = entry.getValue().getAsJsonObject();
                                    if (page.has("imageinfo")) {
                                        com.google.gson.JsonArray imageinfo = page.getAsJsonArray("imageinfo");
                                        if (imageinfo.size() > 0) {
                                            com.google.gson.JsonObject firstImage = imageinfo.get(0).getAsJsonObject();
                                            if (firstImage.has("url")) {
                                                imageUrl = firstImage.get("url").getAsString();
                                                Log.d(TAG, "Wikimedia Commons Image found: " + imageUrl);
                                                break;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing Wikimedia Commons response: " + e.getMessage(), e);
                    }
                } else {
                    Log.w(TAG, "Wikimedia Commons search unsuccessful: Code " + response.code());
                }

                deliverFoodWithImageUrl(label, calories, protein, fat, carbs, imageUrl, callback);
            }

            @Override
            public void onFailure(@NonNull Call<okhttp3.ResponseBody> call, @NonNull Throwable t) {
                Log.e(TAG, "Wikimedia Commons network failure: " + t.getMessage(), t);
                deliverFoodWithImageUrl(label, calories, protein, fat, carbs, null, callback);
            }
        });
    }

    private void deliverFoodWithImageUrl(
            String label, double calories, double protein, double fat, double carbs,
            String imageUrl, IFoodRepository.GetFoodsCallback callback) {
        
        long id = Math.abs((long) label.hashCode());
        Food food = new Food(
                id,
                label,
                calories,
                protein,
                fat,
                carbs,
                imageUrl,
                null
        );

        List<Food> foods = new ArrayList<>();
        foods.add(food);

        callback.onSuccess(foods);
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
                if (response.isSuccessful() && response.body() != null && response.body().getMeals() != null) {
                    List<MealDBResponse.Meal> meals = response.body().getMeals();
                    
                    if (meals.isEmpty()) {
                        callback.onSuccess(new ArrayList<>());
                        return;
                    }

                    // Creiamo il prompt di gruppo per stimare i nutrienti di tutti i cibi della categoria in un colpo solo!
                    StringBuilder listBuilder = new StringBuilder();
                    for (int i = 0; i < meals.size(); i++) {
                        listBuilder.append("- ").append(meals.get(i).getStrMeal()).append("\n");
                    }

                    String prompt = "Comportati come un database nutrizionale. Ho una lista di cibi. Per favore stima i nutrienti (calorie, proteine, grassi, carboidrati) per 100g di ciascun cibo. " +
                            "Rispondi ESCLUSIVAMENTE con un array JSON valido (senza markdown, senza ```json) in cui ogni oggetto ha i campi 'label', 'calories', 'protein', 'fat', 'carbs'. I valori di 'label' devono corrispondere esattamente ai nomi forniti nella lista:\n\n" +
                            listBuilder.toString();

                    geminiManager.generaPiano(prompt, new GeminiCallback() {
                        @Override
                        public void onProgress(String chunk) {}

                        @Override
                        public void onError(String error) {
                            Log.w(TAG, "Gemini batch nutrition estimation failed: " + error + ". Using placeholders.");
                            deliverMealDBWithPlaceholders(meals, callback);
                        }

                        @Override
                        public void onComplete() {}

                        @Override
                        public void onComplete(String fullResult) {
                            String cleanJson = fullResult.trim();
                            if (cleanJson.startsWith("```json")) {
                                cleanJson = cleanJson.substring(7);
                            }
                            if (cleanJson.endsWith("```")) {
                                cleanJson = cleanJson.substring(0, cleanJson.length() - 3);
                            }
                            cleanJson = cleanJson.trim();

                            try {
                                com.google.gson.JsonArray jsonArray = com.google.gson.JsonParser.parseString(cleanJson).getAsJsonArray();
                                java.util.Map<String, Food> nutrientMap = new java.util.HashMap<>();
                                
                                for (int i = 0; i < jsonArray.size(); i++) {
                                    com.google.gson.JsonObject obj = jsonArray.get(i).getAsJsonObject();
                                    String label = obj.has("label") ? obj.get("label").getAsString().toLowerCase().trim() : "";
                                    double calories = obj.has("calories") ? obj.get("calories").getAsDouble() : 0.0;
                                    double protein = obj.has("protein") ? obj.get("protein").getAsDouble() : 0.0;
                                    double fat = obj.has("fat") ? obj.get("fat").getAsDouble() : 0.0;
                                    double carbs = obj.has("carbs") ? obj.get("carbs").getAsDouble() : 0.0;
                                    
                                    nutrientMap.put(label, new Food(0, "", calories, protein, fat, carbs, null, null));
                                }

                                List<Food> foods = new ArrayList<>();
                                for (MealDBResponse.Meal meal : meals) {
                                    long id;
                                    try {
                                        id = Long.parseLong(meal.getIdMeal());
                                    } catch (NumberFormatException e) {
                                        id = meal.getStrMeal().hashCode();
                                    }

                                    String mealNameLower = meal.getStrMeal().toLowerCase().trim();
                                    double calories = 150.0; // Valori standard di fallback per ricette
                                    double protein = 5.0;
                                    double fat = 5.0;
                                    double carbs = 15.0;

                                    if (nutrientMap.containsKey(mealNameLower)) {
                                        Food nut = nutrientMap.get(mealNameLower);
                                        calories = nut.getCalories();
                                        protein = nut.getProtein();
                                        fat = nut.getFat();
                                        carbs = nut.getCarbs();
                                    } else {
                                        // Proviamo a cercare con corrispondenza parziale
                                        for (String key : nutrientMap.keySet()) {
                                            if (mealNameLower.contains(key) || key.contains(mealNameLower)) {
                                                Food nut = nutrientMap.get(key);
                                                calories = nut.getCalories();
                                                protein = nut.getProtein();
                                                fat = nut.getFat();
                                                carbs = nut.getCarbs();
                                                break;
                                            }
                                        }
                                    }

                                    foods.add(new Food(
                                            id,
                                            meal.getStrMeal(),
                                            calories, protein, fat, carbs,
                                            meal.getStrMealThumb(),
                                            null
                                    ));
                                }
                                callback.onSuccess(foods);

                            } catch (Exception e) {
                                Log.e(TAG, "Batch JSON parse error: " + e.getMessage(), e);
                                deliverMealDBWithPlaceholders(meals, callback);
                            }
                        }
                    });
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

    private void deliverMealDBWithPlaceholders(List<MealDBResponse.Meal> meals, IFoodRepository.GetFoodsCallback callback) {
        List<Food> foods = new ArrayList<>();
        for (MealDBResponse.Meal meal : meals) {
            long id;
            try {
                id = Long.parseLong(meal.getIdMeal());
            } catch (NumberFormatException e) {
                id = meal.getStrMeal().hashCode();
            }
            foods.add(new Food(
                    id,
                    meal.getStrMeal(),
                    150.0, 5.0, 5.0, 15.0, // Valori di fallback ragionevoli
                    meal.getStrMealThumb(),
                    null
            ));
        }
        callback.onSuccess(foods);
    }
}
