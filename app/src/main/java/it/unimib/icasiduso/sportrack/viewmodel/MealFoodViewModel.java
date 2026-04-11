package it.unimib.icasiduso.sportrack.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

public class MealFoodViewModel extends ViewModel {
    private final IMealFoodRepository mealFoodRepository;
    private final MutableLiveData<List<MealFoodWithFood>> mealFoodsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>();
    private String currentUserId;
    private long currentMealPlanId;

    public MealFoodViewModel(IMealFoodRepository mealFoodRepository) {
        this.mealFoodRepository = mealFoodRepository;
    }

    public MutableLiveData<List<MealFoodWithFood>> getMealFoods(String userId, long mealPlanId) {
        this.currentUserId = userId;
        this.currentMealPlanId = mealPlanId;
        isLoadingLiveData.setValue(true);
        mealFoodRepository.getMealFoods(userId, mealPlanId, new IMealFoodRepository.GetMealFoodsCallback() {
            @Override
            public void onMealFoodsLoaded(List<MealFoodWithFood> mealFoods) {
                mealFoodsLiveData.postValue(mealFoods);
                isLoadingLiveData.postValue(false);
            }

            @Override
            public void onDataNotAvailable() {
                mealFoodsLiveData.postValue(new ArrayList<>());
                isLoadingLiveData.postValue(false);
            }
        });
        return mealFoodsLiveData;
    }

    public void newMealFood(MealFood mealFood) {
        mealFoodRepository.newMealFood(mealFood, new IMealFoodRepository.SaveMealFoodCallback() {
            @Override
            public void onSuccess() {
                if (currentUserId != null) {
                    getMealFoods(currentUserId, currentMealPlanId);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
            }
        });
    }

    public void deleteMealFood(int position) {
        List<MealFoodWithFood> currentList = mealFoodsLiveData.getValue();
        // Since the adapter now uses headers, the position in the RecyclerView 
        // no longer matches the index in the original list. 
        // For simplicity, we could pass the MealFood object or ID instead.
    }
    
    public void deleteMealFood(MealFood mealFood) {
        mealFoodRepository.deleteMealFood(mealFood, new IMealFoodRepository.SaveMealFoodCallback() {
            @Override
            public void onSuccess() {
                getMealFoods(currentUserId, currentMealPlanId);
            }

            @Override
            public void onFailure(String errorMessage) {
            }
        });
    }

    public MutableLiveData<Boolean> getIsLoadingLiveData() {
        return isLoadingLiveData;
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final IMealFoodRepository mealFoodRepository;

        public Factory(IMealFoodRepository mealFoodRepository) {
            this.mealFoodRepository = mealFoodRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new MealFoodViewModel(mealFoodRepository);
        }
    }
}
