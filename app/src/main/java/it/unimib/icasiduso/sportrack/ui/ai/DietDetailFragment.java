package it.unimib.icasiduso.sportrack.ui.ai;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.databinding.FragmentDietDetailBinding;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import it.unimib.icasiduso.sportrack.viewmodel.RequestViewModel;

public class DietDetailFragment extends Fragment {

    private FragmentDietDetailBinding binding;
    private RequestViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDietDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        IDietRepository repository = ServiceLocator.getInstance().getDietRepository();
        viewModel = new ViewModelProvider(this, new RequestViewModel.Factory(repository)).get(RequestViewModel.class);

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
                                binding.setDietPlan(dietPlan);
                                
                                try {
                                    long timestamp = Long.parseLong(dietPlan.getDate());
                                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                                    binding.tvDetailDate.setText(sdf.format(new Date(timestamp)));
                                } catch (Exception e) {
                                    binding.tvDetailDate.setText(dietPlan.getDate());
                                }
                            });
                        }
                    }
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
