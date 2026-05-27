package it.unimib.icasiduso.sportrack.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.annotation.NonNull;

import java.util.List;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiCallback;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;
import it.unimib.icasiduso.sportrack.model.ai.AiFeedback;
import it.unimib.icasiduso.sportrack.data.service.AiService;
import it.unimib.icasiduso.sportrack.utils.ValidationUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class RequestViewModel extends ViewModel {
    private final IDietRepository dietRepository;
    public final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public final MutableLiveData<List<DietPlan>> dietPlans = new MutableLiveData<>();
    public final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    public final MutableLiveData<Boolean> feedbackSubmitted = new MutableLiveData<>();
    public final MutableLiveData<DietPlan> generatedDietPlan = new MutableLiveData<>();

    private String lastPrompt;
    private String lastResponse;

    public RequestViewModel(IDietRepository repository) {
        this.dietRepository = repository;
    }

    public void startGeneration(String goal, int kcal, List<String> allergies, List<String> preferences, GeminiCallback callback) {
        if (!ValidationUtils.isValidCalories(kcal)) return;

        isLoading.setValue(true);
        lastPrompt = AiService.buildDietPrompt(goal, kcal, allergies, preferences);
        lastResponse = "";

        dietRepository.getAiDietPlan(goal, kcal, allergies, preferences, new IDietRepository.GetDietPlanCallback() {
            @Override
            public void onProgress(String chunk) {
                callback.onProgress(chunk);
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                callback.onError(message);
            }

            @Override
            public void onComplete(String fullResult) {
                lastResponse = fullResult;
                isLoading.postValue(false);
                callback.onComplete(fullResult);
                callback.onComplete();
            }

            @Override
            public void onSuccess(DietPlan dietPlan) {
                generatedDietPlan.postValue(dietPlan);
            }
        });
    }

    public void submitFeedback(float rating, String comments) {
        if (lastPrompt == null || lastResponse == null || lastResponse.isEmpty()) return;
        
        String userId = "anonymous";
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            userId = user.getUid();
        }

        AiFeedback feedback = new AiFeedback(
                lastPrompt,
                lastResponse,
                rating,
                comments,
                userId,
                System.currentTimeMillis()
        );

        feedbackSubmitted.postValue(true);
        dietRepository.saveFeedback(feedback, new IDietRepository.SaveFeedbackCallback() {
            @Override
            public void onSuccess() {
                // Already posted success for better UX
            }

            @Override
            public void onFailure(String error) {
                errorMessage.postValue(error);
            }
        });
    }

    public void fetchDietPlans() {
        isLoading.setValue(true);
        dietRepository.getDietPlans(new IDietRepository.GetDietPlansCallback() {
            @Override
            public void onSuccess(List<DietPlan> plans) {
                isLoading.postValue(false);
                dietPlans.postValue(plans);
            }

            @Override
            public void onFailure(String message) {
                isLoading.postValue(false);
                errorMessage.postValue(message);
            }
        });
    }

    public void deleteDietPlan(DietPlan dietPlan) {
        dietRepository.deleteDietPlan(dietPlan);
        fetchDietPlans(); // Refresh list
    }

    public void saveImportedDietPlan(DietPlan dietPlan) {
        dietRepository.saveDietPlan(dietPlan);
        fetchDietPlans(); // Refresh list
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final IDietRepository repository;

        public Factory(IDietRepository repository) {
            this.repository = repository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(RequestViewModel.class)) {
                return (T) new RequestViewModel(repository);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
