package it.unimib.icasiduso.sportrack.ui.nutrition;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

import it.unimib.icasiduso.sportrack.model.ai.AiFeedback;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;
import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.adapters.MealFoodRecyclerViewAdapter;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.databinding.FragmentListMealFoodsBinding;
import it.unimib.icasiduso.sportrack.model.food.MealFood;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import it.unimib.icasiduso.sportrack.viewmodel.MealFoodViewModel;
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

public class ListMealFoodsFragment extends Fragment implements MealFoodRecyclerViewAdapter.OnDeleteClickListener {

    private MealFoodViewModel mealFoodViewModel;
    private MealFoodRecyclerViewAdapter mealFoodRecyclerViewAdapter;
    private FragmentListMealFoodsBinding binding;
    
    private View cardFeedback;
    private RatingBar ratingBar;
    private EditText etFeedbackComments;
    private Button btnSubmitFeedback;
    private Button btnCloseFeedback;
    private DietPlan matchingDietPlan;

    ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
        @Override
        public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
            return false;
        }

        @Override
        public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
            int position = viewHolder.getBindingAdapterPosition();
            if (mealFoodRecyclerViewAdapter.getItemViewType(position) == 1) { // TYPE_ITEM
                MealFood mealFood = mealFoodRecyclerViewAdapter.getMealFoodAt(position);
                if (mealFood != null) {
                    mealFoodViewModel.deleteMealFood(mealFood);
                }
            } else {
                mealFoodRecyclerViewAdapter.notifyItemChanged(position);
            }
        }

        @Override
        public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
            if (viewHolder.getItemViewType() == 1) { // TYPE_ITEM
                new RecyclerViewSwipeDecorator.Builder(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                        .addBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.md_theme_errorContainer_mediumContrast))
                        .addActionIcon(R.drawable.ic_baseline_delete_24)
                        .setActionIconTint(ContextCompat.getColor(requireActivity(), R.color.md_theme_onErrorContainer))
                        .create()
                        .decorate();
            }
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IMealFoodRepository repository = ServiceLocator.getInstance().getMealFoodRepository();
        mealFoodViewModel = new ViewModelProvider(this, new MealFoodViewModel.Factory(repository)).get(MealFoodViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentListMealFoodsBinding.inflate(inflater, container, false);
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
        
        mealFoodRecyclerViewAdapter = new MealFoodRecyclerViewAdapter(this);
        binding.recyclerviewMealFoodList.setAdapter(mealFoodRecyclerViewAdapter);

        observeViewModel();

        long mealPlanId = ListMealFoodsFragmentArgs.fromBundle(getArguments()).getMealPlanId();
        binding.addFoodFAB.setOnClickListener(v -> {
            ListMealFoodsFragmentDirections.ActionListMealFoodsFragmentToFoodCategoriesFragment action =
                    ListMealFoodsFragmentDirections.actionListMealFoodsFragmentToFoodCategoriesFragment(mealPlanId);
            Navigation.findNavController(v).navigate(action);
        });

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(binding.recyclerviewMealFoodList);
    }

    private void observeViewModel() {
        String userId = FirebaseAuth.getInstance().getUid();
        long mealPlanId = ListMealFoodsFragmentArgs.fromBundle(getArguments()).getMealPlanId();

        if (userId != null) {
            mealFoodViewModel.getMealFoods(userId, mealPlanId).observe(getViewLifecycleOwner(), result -> {
                mealFoodRecyclerViewAdapter.setMealFoods(result);
                binding.noFoodsText.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }

        mealFoodViewModel.getIsLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        if (userId != null) {
            setupAiFeedbackUI(userId, mealPlanId);
        }
    }

    private void setupAiFeedbackUI(String userId, long mealPlanId) {
        IMealPlanRepository mealPlanRepo = ServiceLocator.getInstance().getMealPlanRepository();
        mealPlanRepo.getMealPlans(userId, new IMealPlanRepository.GetMealPlansCallback() {
            @Override
            public void onMealPlansLoaded(List<MealPlan> mealPlans) {
                MealPlan currentMealPlan = null;
                for (MealPlan plan : mealPlans) {
                    if (plan.getId() == mealPlanId) {
                        currentMealPlan = plan;
                        break;
                    }
                }
                
                if (currentMealPlan != null && currentMealPlan.getName().startsWith("AI Diet: ")) {
                    String goal = currentMealPlan.getName().replace("AI Diet: ", "").trim();
                    findMatchingDietPlanAndShowFeedback(goal);
                }
            }
            @Override public void onDataNotAvailable() {}
        });
    }

    private void findMatchingDietPlanAndShowFeedback(String goal) {
        IDietRepository dietRepo = ServiceLocator.getInstance().getDietRepository();
        dietRepo.getDietPlans(new IDietRepository.GetDietPlansCallback() {
            @Override
            public void onSuccess(List<DietPlan> plans) {
                for (DietPlan plan : plans) {
                    if (plan.getGoal().equalsIgnoreCase(goal)) {
                        matchingDietPlan = plan;
                        
                        String uId = FirebaseAuth.getInstance().getUid();
                        if (uId != null) {
                            dietRepo.checkFeedbackExists(uId, plan.getSerializedPlan(), new IDietRepository.CheckFeedbackCallback() {
                                @Override
                                public void onResult(boolean exists) {
                                    if (!exists && getActivity() != null) {
                                        getActivity().runOnUiThread(() -> {
                                            cardFeedback.setVisibility(View.VISIBLE);
                                            setupFeedbackButton(dietRepo);
                                        });
                                    }
                                }
                            });
                        }
                        break; // found the matching AI DietPlan
                    }
                }
            }
            @Override public void onFailure(String message) {}
        });
    }

    private void setupFeedbackButton(IDietRepository dietRepo) {
        btnSubmitFeedback.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String comments = etFeedbackComments.getText() != null ? etFeedbackComments.getText().toString() : "";
            if (rating == 0) {
                Toast.makeText(getContext(), "Please provide a rating", Toast.LENGTH_SHORT).show();
                return;
            }
            if (matchingDietPlan != null) {
                String uId = FirebaseAuth.getInstance().getUid();
                String pseudoPrompt = "Goal: " + matchingDietPlan.getGoal() + ", Calories: " + matchingDietPlan.getCalories();
                AiFeedback feedback = new AiFeedback(pseudoPrompt, matchingDietPlan.getSerializedPlan(), rating, comments, uId != null ? uId : "anonymous", System.currentTimeMillis());

                Toast.makeText(getContext(), "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                cardFeedback.setVisibility(View.GONE);

                dietRepo.saveFeedback(feedback, new IDietRepository.SaveFeedbackCallback() {
                    @Override public void onSuccess() {}
                    @Override public void onFailure(String error) {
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
    }

    @Override
    public void onDeleteClick(MealFood mealFood) {
        mealFoodViewModel.deleteMealFood(mealFood);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
