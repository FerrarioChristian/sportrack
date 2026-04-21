package it.unimib.icasiduso.sportrack.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;

public class MealPlanViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<MealPlan>> mealPlansLiveData = new MutableLiveData<>();
    private final IMealPlanRepository mealPlanRepository;
    private String currentUserId;

    public MealPlanViewModel(IMealPlanRepository mealPlanRepository) {
        this.mealPlanRepository = mealPlanRepository;
    }

    public MutableLiveData<List<MealPlan>> getMealPlans(String userId) {
        this.currentUserId = userId;
        isLoadingLiveData.postValue(true);
        mealPlanRepository.getMealPlans(userId, new IMealPlanRepository.GetMealPlansCallback() {
            @Override
            public void onMealPlansLoaded(List<MealPlan> mealPlans) {
                mealPlansLiveData.postValue(mealPlans);
                isLoadingLiveData.postValue(false);
            }

            @Override
            public void onDataNotAvailable() {
                isLoadingLiveData.postValue(false);
            }
        });
        return mealPlansLiveData;
    }

    public void newMealPlan(MealPlan mealPlan) {
        mealPlanRepository.newMealPlan(mealPlan, new IMealPlanRepository.SaveMealPlanCallback() {
            @Override
            public void onSuccess() {
                if (currentUserId != null) {
                    getMealPlans(currentUserId);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                // Handle failure
            }
        });
    }

    public void deleteMealPlan(int position) {
        List<MealPlan> currentList = mealPlansLiveData.getValue();
        if (currentList != null && position < currentList.size()) {
            MealPlan mealPlan = currentList.get(position);
            deleteMealPlan(mealPlan);
        }
    }

    public void deleteMealPlan(MealPlan mealPlan) {
        mealPlanRepository.deleteMealPlan(mealPlan, new IMealPlanRepository.SaveMealPlanCallback() {
            @Override
            public void onSuccess() {
                if (currentUserId != null) {
                    getMealPlans(currentUserId);
                }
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
        private final IMealPlanRepository repository;

        public Factory(IMealPlanRepository repository) {
            this.repository = repository;
        }

        @SuppressWarnings("unchecked")
        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(MealPlanViewModel.class)) {
                return (T) new MealPlanViewModel(repository);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
