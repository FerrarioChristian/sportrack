package it.unimib.icasiduso.sportrack.ui.nutrition;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import it.unimib.icasiduso.sportrack.databinding.FragmentFoodCategoriesBinding;

public class FoodCategoriesFragment extends Fragment {

    private FragmentFoodCategoriesBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFoodCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setOnClickListeners();
    }

    private void setOnClickListeners() {
        long mealPlanId = FoodCategoriesFragmentArgs.fromBundle(getArguments()).getMealPlanId();
        
        binding.genericFoodsCard.cardview.setOnClickListener(v -> navigateToListFoods(mealPlanId, "generic-foods"));
        binding.genericMealsCard.cardview.setOnClickListener(v -> navigateToListFoods(mealPlanId, "generic-meals"));
        binding.packagedFoodsCard.cardview.setOnClickListener(v -> navigateToListFoods(mealPlanId, "packaged-foods"));
        binding.fastFoodsCard.cardview.setOnClickListener(v -> navigateToListFoods(mealPlanId, "fast-foods"));
    }

    private void navigateToListFoods(long mealPlanId, String category) {
        FoodCategoriesFragmentDirections.ActionFoodCategoriesFragmentToListFoodsFragment action =
                FoodCategoriesFragmentDirections.actionFoodCategoriesFragmentToListFoodsFragment(mealPlanId, category);
        Navigation.findNavController(requireView()).navigate(action);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
