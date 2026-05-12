package it.unimib.icasiduso.sportrack.ui.ai;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.adapters.DietRecyclerViewAdapter;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import it.unimib.icasiduso.sportrack.viewmodel.RequestViewModel;

public class DietHistoryFragment extends Fragment implements DietRecyclerViewAdapter.OnItemClickListener {

    private RequestViewModel viewModel;
    private DietRecyclerViewAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private ProgressBar progressBar;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_diet_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        IDietRepository repository = ServiceLocator.getInstance().getDietRepository();
        viewModel = new ViewModelProvider(this, new RequestViewModel.Factory(repository)).get(RequestViewModel.class);

        recyclerView = view.findViewById(R.id.rv_diet_history);
        tvEmpty = view.findViewById(R.id.tv_empty_history);
        progressBar = view.findViewById(R.id.pb_history);
        FloatingActionButton fab = view.findViewById(R.id.fab_new_diet);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DietRecyclerViewAdapter(this);
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.action_dietHistoryFragment_to_aiChatFragment));

        viewModel.dietPlans.observe(getViewLifecycleOwner(), plans -> {
            if (plans == null || plans.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                adapter.setDietPlans(plans);
            }
        });

        viewModel.isLoading.observe(getViewLifecycleOwner(), loading -> progressBar.setVisibility(loading ? View.VISIBLE : View.GONE));

        viewModel.fetchDietPlans();
    }

    @Override
    public void onDietClick(DietPlan dietPlan) {
        Bundle bundle = new Bundle();
        bundle.putString("diet_id", dietPlan.getId());
        Navigation.findNavController(requireView()).navigate(R.id.action_dietHistoryFragment_to_dietDetailFragment, bundle);
    }

    @Override
    public void onDeleteDietClick(DietPlan dietPlan) {
        viewModel.deleteDietPlan(dietPlan);
    }

    @Override
    public void onAddToFoodClick(DietPlan dietPlan) {
        ServiceLocator.getInstance().getDietRepository().loadIntoFoodSystem(dietPlan.getSerializedPlan());
        Toast.makeText(getContext(), "Diet added to Nutrition section!", Toast.LENGTH_SHORT).show();
    }
}
