package it.unimib.icasiduso.sportrack.ui.ai;

import android.os.Bundle;
import android.text.Html;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.RatingBar;
import android.widget.EditText;
import android.widget.Button;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.adapters.FoodRecyclerViewAdapter;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.databinding.FragmentDietDetailBinding;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.ai.AiFeedback;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;

public class DietDetailFragment extends Fragment {

    private static final String TAG = "DietDetailFragment";
    private FragmentDietDetailBinding binding;
    private FoodRecyclerViewAdapter adapter;
    private View cardFeedback;
    private RatingBar ratingBar;
    private EditText etFeedbackComments;
    private Button btnSubmitFeedback;
    private Button btnCloseFeedback;
    private DietPlan currentDietPlan;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDietDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cardFeedback = view.findViewById(R.id.card_feedback);
        ratingBar = view.findViewById(R.id.rating_bar);
        etFeedbackComments = view.findViewById(R.id.et_feedback_comments);
        btnSubmitFeedback = view.findViewById(R.id.btn_submit_feedback);
        btnCloseFeedback = view.findViewById(R.id.btn_close_feedback);

        adapter = new FoodRecyclerViewAdapter(new FoodRecyclerViewAdapter.OnItemClickListener() {
            @Override
            public void onFoodClick(Food food) {
                // Optional: click on food item
            }

            @Override
            public void onDeleteFoodClick(Food food) {
                // Deleting food from a generated AI diet plan (read-only view usually)
                // If you want to allow this, you'd need to update the DietPlan JSON.
                Toast.makeText(getContext(), "Cannot delete food from history", Toast.LENGTH_SHORT).show();
            }
        });
        binding.rvDietFoods.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvDietFoods.setAdapter(adapter);

        binding.btnDisclaimerInfo.setOnClickListener(v -> showFullDisclaimer());

        IDietRepository repository = ServiceLocator.getInstance().getDietRepository();

        btnSubmitFeedback.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String comments = etFeedbackComments.getText() != null ? etFeedbackComments.getText().toString() : "";
            if (rating == 0) {
                Toast.makeText(getContext(), "Please provide a rating", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentDietPlan != null) {
                String userId = "anonymous";
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                if (user != null) {
                    userId = user.getUid();
                }

                String pseudoPrompt = "Goal: " + currentDietPlan.getGoal() + ", Calories: " + currentDietPlan.getCalories();
                AiFeedback feedback = new AiFeedback(pseudoPrompt, currentDietPlan.getSerializedPlan(), rating, comments, userId, System.currentTimeMillis());

                Toast.makeText(getContext(), "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                cardFeedback.setVisibility(View.GONE);

                repository.saveFeedback(feedback, new IDietRepository.SaveFeedbackCallback() {
                    @Override
                    public void onSuccess() {
                        // Success already shown
                    }
                    @Override
                    public void onFailure(String error) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Failed to save: " + error, Toast.LENGTH_SHORT).show());
                        }
                    }
                });
            }
        });

        btnCloseFeedback.setOnClickListener(v -> {
            cardFeedback.setVisibility(View.GONE);
        });

        if (getArguments() != null) {
            String dietId = getArguments().getString("diet_id");
            if (dietId != null) {
                repository.getDietPlanById(dietId, new IDietRepository.GetDietPlanCallback() {
                    @Override
                    public void onProgress(String chunk) {}

                    @Override
                    public void onError(String message) {
                        if (getActivity() != null)
                            getActivity().runOnUiThread(() -> Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show());
                    }

                    @Override
                    public void onComplete(String fullResult) {}

                    @Override
                    public void onSuccess(DietPlan dietPlan) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                currentDietPlan = dietPlan;
                                binding.setDietPlan(dietPlan);
                                
                                String uId = FirebaseAuth.getInstance().getUid();
                                if (uId != null) {
                                    repository.checkFeedbackExists(uId, dietPlan.getSerializedPlan(), new IDietRepository.CheckFeedbackCallback() {
                                        @Override
                                        public void onResult(boolean exists) {
                                            if (exists && getActivity() != null) {
                                                getActivity().runOnUiThread(() -> cardFeedback.setVisibility(View.GONE));
                                            }
                                        }
                                    });
                                }
                                
                                try {
                                    long timestamp = Long.parseLong(dietPlan.getDate());
                                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                                    binding.tvDetailDate.setText(sdf.format(new Date(timestamp)));
                                } catch (Exception e) {
                                    binding.tvDetailDate.setText(dietPlan.getDate());
                                }

                                parseAndEnrichFoods(dietPlan.getSerializedPlan());
                            });
                        }
                    }
                });
            }
        }
    }

    private void showFullDisclaimer() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.ai_disclaimer_title)
                .setMessage(Html.fromHtml(getString(R.string.ai_disclaimer_full), Html.FROM_HTML_MODE_LEGACY))
                .setPositiveButton(R.string.confirm, null)
                .show();
    }

    private void parseAndEnrichFoods(String jsonPlan) {
        try {
            JSONObject jsonObject = new JSONObject(jsonPlan);
            List<Food> allFoods = new ArrayList<>();
            IFoodRepository foodRepository = ServiceLocator.getInstance().getFoodRepository();

            if (jsonObject.has("days")) {
                JSONArray days = jsonObject.getJSONArray("days");
                for (int i = 0; i < days.length(); i++) {
                    JSONObject day = days.getJSONObject(i);
                    JSONArray meals = day.getJSONArray("meals");
                    processMeals(meals, allFoods, foodRepository);
                }
            } else if (jsonObject.has("meals")) {
                JSONArray meals = jsonObject.getJSONArray("meals");
                processMeals(meals, allFoods, foodRepository);
            }

            adapter.setFoods(allFoods);

        } catch (Exception e) {
            Log.e(TAG, "Error parsing diet plan", e);
        }
    }

    private void processMeals(JSONArray meals, List<Food> allFoods, IFoodRepository foodRepository) throws Exception {
        for (int i = 0; i < meals.length(); i++) {
            JSONObject meal = meals.getJSONObject(i);
            JSONArray foods = meal.getJSONArray("foods");
            for (int j = 0; j < foods.length(); j++) {
                JSONObject foodJson = foods.getJSONObject(j);
                String label = foodJson.getString("label");
                double aiCalories = foodJson.optDouble("calories", 0);
                double aiProtein = foodJson.optDouble("protein", 0);
                double aiFat = foodJson.optDouble("fat", 0);
                double aiCarbs = foodJson.optDouble("carbs", 0);

                Food food = new Food(label, aiCalories, aiProtein, aiFat, aiCarbs, null);
                allFoods.add(food);
                
                foodRepository.getFoods(label, new IFoodRepository.GetFoodsCallback() {
                    @Override
                    public void onSuccess(List<Food> fetchedFoods) {
                        if (!fetchedFoods.isEmpty()) {
                            Food apiFood = fetchedFoods.get(0);
                            if (apiFood.getImage() != null) food.setImage(apiFood.getImage());
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> adapter.notifyDataSetChanged());
                            }
                        }
                    }
                    @Override public void onDataNotAvailable() {}
                    @Override public void onFailure(Exception exception) {}
                });
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
