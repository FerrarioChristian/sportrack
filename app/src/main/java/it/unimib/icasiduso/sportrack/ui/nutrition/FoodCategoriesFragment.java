package it.unimib.icasiduso.sportrack.ui.nutrition;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.adapters.CategoryRecyclerViewAdapter;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.databinding.FragmentFoodCategoriesBinding;
import it.unimib.icasiduso.sportrack.model.food.MealDBCategoryResponse;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import it.unimib.icasiduso.sportrack.viewmodel.FoodViewModel;

public class FoodCategoriesFragment extends Fragment implements CategoryRecyclerViewAdapter.OnItemClickListener {

    private FragmentFoodCategoriesBinding binding;
    private FoodViewModel foodViewModel;
    private CategoryRecyclerViewAdapter adapter;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IFoodRepository foodRepository = ServiceLocator.getInstance().getFoodRepository();
        foodViewModel = new ViewModelProvider(requireActivity(), new FoodViewModel.Factory(foodRepository)).get(FoodViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFoodCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        adapter = new CategoryRecyclerViewAdapter(this);
        binding.recyclerviewCategories.setAdapter(adapter);

        observeViewModel();
        
        foodViewModel.getCategories();
    }

    private void observeViewModel() {
        foodViewModel.getCategoriesLiveData().observe(getViewLifecycleOwner(), result -> {
            if (result.isSuccess()) {
                adapter.setCategories(result.getSuccessData());
            } else {
                Toast.makeText(getContext(), R.string.loading_error_check_internet, Toast.LENGTH_SHORT).show();
            }
        });

        foodViewModel.getIsLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBarCategories.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onCategoryClick(MealDBCategoryResponse.Category category) {
        long mealPlanId = FoodCategoriesFragmentArgs.fromBundle(getArguments()).getMealPlanId();
        FoodCategoriesFragmentDirections.ActionFoodCategoriesFragmentToListFoodsFragment action =
                FoodCategoriesFragmentDirections.actionFoodCategoriesFragmentToListFoodsFragment(mealPlanId, category.getStrCategory());
        Navigation.findNavController(requireView()).navigate(action);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
