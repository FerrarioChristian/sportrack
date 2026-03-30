package it.unimib.icasiduso.sportrack.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.model.Result;
import it.unimib.icasiduso.sportrack.model.food.Food;

public class FoodViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>();
    private final MutableLiveData<Food> foodLiveData = new MutableLiveData<>();
    private final MutableLiveData<Result<List<Food>>> foodsLiveData = new MutableLiveData<>();

    private final IFoodRepository foodRepository;

    public FoodViewModel(IFoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    public void setIsLoading(boolean isLoading) {
        isLoadingLiveData.postValue(isLoading);
    }

    public MutableLiveData<Result<List<Food>>> getFoods(String query) {
        setIsLoading(true);
        foodRepository.getFoods(query, new IFoodRepository.GetFoodsCallback() {
            @Override
            public void onSuccess(List<Food> foods) {
                setIsLoading(false);
                foodsLiveData.postValue(new Result.Success<>(foods));
            }

            @Override
            public void onDataNotAvailable() {
                setIsLoading(false);
                foodsLiveData.postValue(new Result.Error<>("No data available", new Exception("Data not available")));
            }

            @Override
            public void onFailure(Exception exception) {
                setIsLoading(false);
                foodsLiveData.postValue(new Result.Error<>(exception.getMessage(), exception));
            }
        });
        return foodsLiveData;
    }

    public MutableLiveData<Food> getFoodById(long id) {
        setIsLoading(true);
        foodRepository.getFoodById(id, new IFoodRepository.FoodCallback() {
            @Override
            public void onSuccess(Food food) {
                setIsLoading(false);
                foodLiveData.postValue(food);
            }

            @Override
            public void onFailure(Exception exception) {
                setIsLoading(false);
            }
        });
        return foodLiveData;
    }

    public MutableLiveData<Boolean> getIsLoadingLiveData() {
        return isLoadingLiveData;
    }

    public MutableLiveData<Result<List<Food>>> getFoodsLiveData() {
        return foodsLiveData;
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final IFoodRepository repository;

        public Factory(IFoodRepository repository) {
            this.repository = repository;
        }

        @SuppressWarnings("unchecked")
        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(FoodViewModel.class)) {
                return (T) new FoodViewModel(repository);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
