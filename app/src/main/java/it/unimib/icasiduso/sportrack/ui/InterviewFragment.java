package it.unimib.icasiduso.sportrack.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.databinding.FragmentInterviewBinding;
import it.unimib.icasiduso.sportrack.model.User;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import it.unimib.icasiduso.sportrack.viewmodel.UserViewModel;

public class InterviewFragment extends Fragment {

    private FragmentInterviewBinding binding;
    private UserViewModel userViewModel;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInterviewBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Block back press to make interview truly mandatory
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Do nothing to stay on this fragment
            }
        });

        userViewModel = new ViewModelProvider(requireActivity(),
                new UserViewModel.Factory(ServiceLocator.getInstance().getUserRepository())).get(UserViewModel.class);

        userViewModel.getLoggedUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                userViewModel.getUserProfile(user.getIdToken()).observe(getViewLifecycleOwner(), profile -> {
                    if (profile != null && currentUser == null) {
                        currentUser = profile;
                        populateFields();
                    }
                });
            }
        });

        binding.buttonSubmit.setOnClickListener(v -> submitInterview());
    }

    private void populateFields() {
        if (currentUser.getGoal() != null) {
            ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) binding.spinnerGoal.getAdapter();
            if (adapter != null) {
                int position = adapter.getPosition(currentUser.getGoal());
                if (position >= 0) binding.spinnerGoal.setSelection(position);
            }
        }
        if (currentUser.getActivityLevel() != null) {
            ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) binding.spinnerActivityLevel.getAdapter();
            if (adapter != null) {
                int position = adapter.getPosition(currentUser.getActivityLevel());
                if (position >= 0) binding.spinnerActivityLevel.setSelection(position);
            }
        }
        if (currentUser.getWeight() > 0) {
            binding.editTextWeight.setText(String.valueOf(currentUser.getWeight()));
        }
        if (currentUser.getHeight() > 0) {
            binding.editTextHeight.setText(String.valueOf(currentUser.getHeight()));
        }
        if (currentUser.getAge() > 0) {
            binding.editTextAge.setText(String.valueOf(currentUser.getAge()));
        }

        if (getString(R.string.interview_male).equals(currentUser.getGender()) || "Male".equals(currentUser.getGender())) {
            binding.radioButtonMale.setChecked(true);
        } else if (getString(R.string.interview_female).equals(currentUser.getGender()) || "Female".equals(currentUser.getGender())) {
            binding.radioButtonFemale.setChecked(true);
        }

        if (currentUser.getAllergies() != null) {
            setSelectedChips(binding.chipGroupAllergies, currentUser.getAllergies());
        }
        if (currentUser.getPreferences() != null) {
            setSelectedChips(binding.chipGroupPreferences, currentUser.getPreferences());
        }
    }

    private void setSelectedChips(ChipGroup chipGroup, List<String> items) {
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            View child = chipGroup.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                if (items.contains(chip.getText().toString())) {
                    chip.setChecked(true);
                }
            }
        }
    }

    private List<String> getSelectedItems(ChipGroup chipGroup) {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            View child = chipGroup.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                if (chip.isChecked()) list.add(chip.getText().toString());
            }
        }
        return list;
    }

    private void submitInterview() {
        if (binding.editTextWeight.getText().toString().isEmpty() ||
                binding.editTextHeight.getText().toString().isEmpty() ||
                binding.editTextAge.getText().toString().isEmpty() ||
                binding.radioGroupGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(requireContext(), getString(R.string.interview_fill_fields_error), Toast.LENGTH_SHORT).show();
            return;
        }

        currentUser.setGoal(binding.spinnerGoal.getSelectedItem().toString());
        currentUser.setActivityLevel(binding.spinnerActivityLevel.getSelectedItem().toString());
        currentUser.setWeight(Double.parseDouble(binding.editTextWeight.getText().toString()));
        currentUser.setHeight(Double.parseDouble(binding.editTextHeight.getText().toString()));
        currentUser.setAge(Integer.parseInt(binding.editTextAge.getText().toString()));

        int selectedGenderId = binding.radioGroupGender.getCheckedRadioButtonId();
        RadioButton selectedGender = binding.getRoot().findViewById(selectedGenderId);
        currentUser.setGender(selectedGender.getText().toString());

        currentUser.setAllergies(getSelectedItems(binding.chipGroupAllergies));
        currentUser.setPreferences(getSelectedItems(binding.chipGroupPreferences));

        currentUser.setLastInterviewDate(System.currentTimeMillis());

        userViewModel.updateUser(currentUser).observe(getViewLifecycleOwner(), success -> {
            if (success) {
                Toast.makeText(requireContext(), getString(R.string.interview_update_success), Toast.LENGTH_SHORT).show();
                Navigation.findNavController(requireView()).navigate(R.id.action_interviewFragment_to_homepageFragment);
            } else {
                Toast.makeText(requireContext(), getString(R.string.interview_update_failure), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
