package it.unimib.icasiduso.sportrack.ui.nutrition;

import android.graphics.Canvas;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.adapters.MealPlanRecyclerViewAdapter;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.databinding.FragmentMealPlanBinding;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import it.unimib.icasiduso.sportrack.viewmodel.MealPlanViewModel;
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

public class MealPlanFragment extends Fragment implements MealPlanRecyclerViewAdapter.OnItemClickListener {

    private final FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
    private FragmentMealPlanBinding binding;
    private MealPlanViewModel mealPlanViewModel;
    private MealPlanRecyclerViewAdapter mealPlanRecyclerViewAdapter;

    ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
        @Override
        public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
            return false;
        }

        @Override
        public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
            int position = viewHolder.getBindingAdapterPosition();
            mealPlanViewModel.deleteMealPlan(position);
            mealPlanRecyclerViewAdapter.notifyItemRemoved(position);
        }

        @Override
        public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
            new RecyclerViewSwipeDecorator.Builder(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                    .addBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.md_theme_errorContainer_mediumContrast))
                    .addActionIcon(R.drawable.ic_baseline_delete_24)
                    .setActionIconTint(ContextCompat.getColor(requireActivity(), R.color.md_theme_onErrorContainer))
                    .create()
                    .decorate();
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IMealPlanRepository repository = ServiceLocator.getInstance().getMealPlanRepository();
        MealPlanViewModel.Factory factory = new MealPlanViewModel.Factory(repository);
        mealPlanViewModel = new ViewModelProvider(this, factory).get(MealPlanViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMealPlanBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mealPlanRecyclerViewAdapter = new MealPlanRecyclerViewAdapter(this);
        binding.recyclerviewMealPlanList.setAdapter(mealPlanRecyclerViewAdapter);

        observeViewModel();

        binding.newMealPlanFAB.setOnClickListener(v -> showNewMealPlanDialog());

        binding.buttonAiChat.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.ai_chat)
        );

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(binding.recyclerviewMealPlanList);
    }

    private void observeViewModel() {
        if (user != null) {
            mealPlanViewModel.getMealPlans(user.getUid()).observe(getViewLifecycleOwner(), result -> {
                mealPlanRecyclerViewAdapter.setMealPlans(result);
                binding.noMealPlansText.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }

        mealPlanViewModel.getIsLoadingLiveData().observe(getViewLifecycleOwner(), result -> {
            binding.nutritionProgressBar.setVisibility(result ? View.VISIBLE : View.GONE);
        });
    }

    private void showNewMealPlanDialog() {
        View customView = LayoutInflater.from(getContext()).inflate(R.layout.new_schedule_dialog, null);
        TextInputLayout nameInput = customView.findViewById(R.id.scheduleName);
        nameInput.setHint(getString(R.string.meal_plan_name));
        customView.findViewById(R.id.difficultyButton).setVisibility(View.GONE);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.new_meal_plan))
                .setView(customView)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.add, null)
                .show();

        Button b = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        b.setOnClickListener(view -> {
            String name = nameInput.getEditText().getText().toString();
            if (name.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.invalid_input), Toast.LENGTH_SHORT).show();
                return;
            }
            mealPlanViewModel.newMealPlan(new MealPlan(user.getUid(), name));
            dialog.dismiss();
        });
    }

    @Override
    public void onMealPlanClick(MealPlan mealPlan) {
        MealPlanFragmentDirections.ActionMealPlanFragmentToListMealFoodsFragment action =
                MealPlanFragmentDirections.actionMealPlanFragmentToListMealFoodsFragment(mealPlan.getId());
        Navigation.findNavController(requireView()).navigate(action);
    }

    @Override
    public void onDeleteMealPlanClick(MealPlan mealPlan) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete)
                .setMessage(getString(R.string.ai_diet_delete_confirmation, mealPlan.getName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    mealPlanViewModel.deleteMealPlan(mealPlan);
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
