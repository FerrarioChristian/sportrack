package it.unimib.icasiduso.sportrack.ui.nutrition;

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

import com.google.firebase.auth.FirebaseAuth;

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
