package it.unimib.icasiduso.sportrack.ui.nutrition;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.adapters.FoodRecyclerViewAdapter;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.databinding.FragmentListFoodsBinding;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealFood;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import it.unimib.icasiduso.sportrack.viewmodel.FoodViewModel;
import it.unimib.icasiduso.sportrack.viewmodel.MealFoodViewModel;

public class ListFoodsFragment extends Fragment implements FoodRecyclerViewAdapter.OnItemClickListener {

    private FoodViewModel foodViewModel;
    private MealFoodViewModel mealFoodViewModel;
    private FoodRecyclerViewAdapter foodRecyclerViewAdapter;
    private FragmentListFoodsBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IFoodRepository foodRepository = ServiceLocator.getInstance().getFoodRepository();
        foodViewModel = new ViewModelProvider(requireActivity(), new FoodViewModel.Factory(foodRepository)).get(FoodViewModel.class);

        IMealFoodRepository mealFoodRepository = ServiceLocator.getInstance().getMealFoodRepository();
        mealFoodViewModel = new ViewModelProvider(requireActivity(), new MealFoodViewModel.Factory(mealFoodRepository)).get(MealFoodViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentListFoodsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        foodRecyclerViewAdapter = new FoodRecyclerViewAdapter(this);
        binding.recyclerviewFoodList.setAdapter(foodRecyclerViewAdapter);

        String category = ListFoodsFragmentArgs.fromBundle(getArguments()).getCategory();
        if (category != null && !category.isEmpty()) {
            foodViewModel.getFoodsByCategory(category);
        }

        binding.searchViewFood.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (!query.isEmpty()) {
                    foodViewModel.getFoods(query);
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        observeViewModel();
    }

    private void observeViewModel() {
        foodViewModel.getFoodsLiveData().observe(getViewLifecycleOwner(), result -> {
            if (result.isSuccess()) {
                foodRecyclerViewAdapter.setFoods(result.getSuccessData());
            } else {
                Toast.makeText(getActivity(), getString(R.string.loading_error_check_internet), Toast.LENGTH_SHORT).show();
            }
        });

        foodViewModel.getIsLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onFoodClick(Food food) {
        showAddFoodDialog(food);
    }

    private void showAddFoodDialog(Food food) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_meal_food, null);
        AutoCompleteTextView daySpinner = dialogView.findViewById(R.id.day_spinner);
        AutoCompleteTextView typeSpinner = dialogView.findViewById(R.id.type_spinner);

        String[] days = {
                getString(R.string.monday), getString(R.string.tuesday), getString(R.string.wednesday),
                getString(R.string.thursday), getString(R.string.friday), getString(R.string.saturday),
                getString(R.string.sunday)
        };
        ArrayAdapter<String> daysAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, days);
        daySpinner.setAdapter(daysAdapter);

        String[] types = {
                getString(R.string.breakfast), getString(R.string.lunch), getString(R.string.dinner), getString(R.string.snack)
        };
        ArrayAdapter<String> typesAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, types);
        typeSpinner.setAdapter(typesAdapter);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(food.getLabel())
                .setView(dialogView)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.add, (dialog, which) -> {
                    String selectedDay = daySpinner.getText().toString();
                    String selectedType = typeSpinner.getText().toString();

                    if (!selectedDay.isEmpty() && !selectedType.isEmpty()) {
                        long mealPlanId = ListFoodsFragmentArgs.fromBundle(getArguments()).getMealPlanId();
                        String userId = FirebaseAuth.getInstance().getUid();
                        
                        MealFood mealFood = new MealFood(food.getId(), mealPlanId, userId, selectedDay, selectedType);
                        mealFoodViewModel.newMealFood(mealFood);
                        
                        Toast.makeText(getContext(), R.string.saved_meal_food, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), R.string.invalid_input, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
