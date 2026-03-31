package it.unimib.icasiduso.sportrack.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.model.Result;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealDBCategoryResponse;

public class FoodViewModel extends ViewModel {
    private final IFoodRepository foodRepository;
    private final MutableLiveData<Result<List<Food>>> foodsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Result<List<MealDBCategoryResponse.Category>>> categoriesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>();

    public FoodViewModel(IFoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    public void getFoods(String query) {
        isLoadingLiveData.setValue(true);
        foodRepository.getFoods(query, new IFoodRepository.GetFoodsCallback() {
            @Override
            public void onSuccess(List<Food> foods) {
                foodsLiveData.postValue(new Result.Success<>(foods));
                isLoadingLiveData.postValue(false);
            }

            @Override
            public void onDataNotAvailable() {
                foodsLiveData.postValue(new Result.Error<>(new Exception("No data available")));
                isLoadingLiveData.postValue(false);
            }

            @Override
            public void onFailure(Exception exception) {
                foodsLiveData.postValue(new Result.Error<>(exception));
                isLoadingLiveData.postValue(false);
            }
        });
    }

    public void getFoodsByCategory(String category) {
        isLoadingLiveData.setValue(true);
        foodRepository.getFoodsByCategory(category, new IFoodRepository.GetFoodsCallback() {
            @Override
            public void onSuccess(List<Food> foods) {
                foodsLiveData.postValue(new Result.Success<>(foods));
                isLoadingLiveData.postValue(false);
            }

            @Override
            public void onDataNotAvailable() {
                foodsLiveData.postValue(new Result.Error<>(new Exception("No data available")));
                isLoadingLiveData.postValue(false);
            }

            @Override
            public void onFailure(Exception exception) {
                foodsLiveData.postValue(new Result.Error<>(exception));
                isLoadingLiveData.postValue(false);
            }
        });
    }

    public void getCategories() {
        isLoadingLiveData.setValue(true);
        foodRepository.getCategories(new IFoodRepository.GetCategoriesCallback() {
            @Override
            public void onSuccess(List<MealDBCategoryResponse.Category> categories) {
                categoriesLiveData.postValue(new Result.Success<>(categories));
                isLoadingLiveData.postValue(false);
            }

            @Override
            public void onFailure(Exception exception) {
                categoriesLiveData.postValue(new Result.Error<>(exception));
                isLoadingLiveData.postValue(false);
            }
        });
    }

    public MutableLiveData<Result<List<Food>>> getFoodsLiveData() {
        return foodsLiveData;
    }

    public MutableLiveData<Result<List<MealDBCategoryResponse.Category>>> getCategoriesLiveData() {
        return categoriesLiveData;
    }

    public MutableLiveData<Boolean> getIsLoadingLiveData() {
        return isLoadingLiveData;
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final IFoodRepository foodRepository;

        public Factory(IFoodRepository foodRepository) {
            this.foodRepository = foodRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new FoodViewModel(foodRepository);
        }
    }
}
