package it.unimib.icasiduso.sportrack.ui.ai;

import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.slider.Slider;
import java.util.ArrayList;
import java.util.List;
import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiCallback;
import it.unimib.icasiduso.sportrack.model.User;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import it.unimib.icasiduso.sportrack.utils.ValidationUtils;
import it.unimib.icasiduso.sportrack.viewmodel.RequestViewModel;
import it.unimib.icasiduso.sportrack.viewmodel.UserViewModel;

public class AiChatFragment extends Fragment {

    private RequestViewModel viewModel;
    private UserViewModel userViewModel;
    private Slider sliderCalories;
    private TextView tvLabelCalories, tvResult;
    private Button btnGenerate;
    private FrameLayout loadingOverlay;
    private Spinner spinnerGoal;
    private ChipGroup chipGroupAllergies, chipGroupPreferences;
    private View cardDisclaimer;
    private View cardFeedback;
    private RatingBar ratingBar;
    private EditText etFeedbackComments;
    private Button btnSubmitFeedback;
    private Button btnCloseFeedback;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle s) {
        return inflater.inflate(R.layout.fragment_ai_chat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        IDietRepository repository = ServiceLocator.getInstance().getDietRepository();
        viewModel = new ViewModelProvider(this, new RequestViewModel.Factory(repository)).get(RequestViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity(),
                new UserViewModel.Factory(ServiceLocator.getInstance().getUserRepository())).get(UserViewModel.class);

        // Binding
        sliderCalories = view.findViewById(R.id.slider_calories);
        tvLabelCalories = view.findViewById(R.id.label_calories);
        tvResult = view.findViewById(R.id.tv_ai_result);
        btnGenerate = view.findViewById(R.id.btn_generate_plan);
        loadingOverlay = view.findViewById(R.id.loading_overlay);
        spinnerGoal = view.findViewById(R.id.spinner_goal);
        chipGroupAllergies = view.findViewById(R.id.chip_group_allergies);
        chipGroupPreferences = view.findViewById(R.id.chip_group_preferences);
        cardDisclaimer = view.findViewById(R.id.card_disclaimer);
        cardFeedback = view.findViewById(R.id.card_feedback);
        ratingBar = view.findViewById(R.id.rating_bar);
        etFeedbackComments = view.findViewById(R.id.et_feedback_comments);
        btnSubmitFeedback = view.findViewById(R.id.btn_submit_feedback);
        btnCloseFeedback = view.findViewById(R.id.btn_close_feedback);

        loadUserData();

        // 1. Feedback Real-time
        sliderCalories.addOnChangeListener((slider, value, fromUser) -> {
            int kcal = (int) value;
            tvLabelCalories.setText(getString(R.string.ai_diet_calories_label, kcal));

            if (!ValidationUtils.isValidCalories(kcal)) {
                btnGenerate.setEnabled(false);
                tvLabelCalories.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                btnGenerate.setEnabled(true);
                tvLabelCalories.setTextColor(MaterialColors.getColor(tvLabelCalories, com.google.android.material.R.attr.colorOnSurface));
            }
        });

        tvLabelCalories.setText(getString(R.string.ai_diet_calories_label, (int) sliderCalories.getValue()));

        viewModel.isLoading.observe(getViewLifecycleOwner(), loading -> {
            loadingOverlay.setVisibility(loading ? View.VISIBLE : View.GONE);
            btnGenerate.setEnabled(!loading);
        });

        viewModel.feedbackSubmitted.observe(getViewLifecycleOwner(), submitted -> {
            if (submitted != null && submitted) {
                Toast.makeText(getContext(), "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                cardFeedback.setVisibility(View.GONE);
                viewModel.feedbackSubmitted.setValue(false); // Reset
            }
        });

        viewModel.errorMessage.observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                Toast.makeText(getContext(), "Error: " + errorMsg, Toast.LENGTH_SHORT).show();
                viewModel.errorMessage.setValue(""); // Reset
            }
        });

        viewModel.generatedDietPlan.observe(getViewLifecycleOwner(), dietPlan -> {
            if (dietPlan != null) {
                Bundle bundle = new Bundle();
                bundle.putString("diet_id", dietPlan.getId());
                androidx.navigation.Navigation.findNavController(requireView()).navigate(R.id.action_aiChatFragment_to_dietDetailFragment, bundle);
                viewModel.generatedDietPlan.setValue(null); // Reset
            }
        });

        cardDisclaimer.setOnClickListener(v -> showFullDisclaimer());

        btnSubmitFeedback.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String comments = etFeedbackComments.getText() != null ? etFeedbackComments.getText().toString() : "";
            if (rating == 0) {
                Toast.makeText(getContext(), "Please provide a rating", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.submitFeedback(rating, comments);
        });

        btnCloseFeedback.setOnClickListener(v -> {
            cardFeedback.setVisibility(View.GONE);
        });

        btnGenerate.setOnClickListener(v -> {
            tvResult.setVisibility(View.GONE);
            cardFeedback.setVisibility(View.GONE);
            ratingBar.setRating(0);
            etFeedbackComments.setText("");
            viewModel.startGeneration(
                    spinnerGoal.getSelectedItem().toString(),
                    (int) sliderCalories.getValue(),
                    getSelectedItems(chipGroupAllergies),
                    getSelectedItems(chipGroupPreferences),
                    new GeminiCallback() {
                        @Override
                        public void onProgress(String chunk) {
                            // Do nothing, just show loading overlay
                        }
                        @Override
                        public void onError(String m) {
                            if (getActivity() != null)
                                getActivity().runOnUiThread(() ->
                                    Toast.makeText(getContext(), getString(R.string.ai_error, m), Toast.LENGTH_SHORT).show()
                                );
                        }

                        @Override
                        public void onComplete() {
                            // Do nothing
                        }

                        @Override
                        public void onComplete(String fullResult) {
                            // Navigation happens via observer on generatedDietPlan
                        }
                    }
            );
        });
    }

    private void loadUserData() {
        userViewModel.getLoggedUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                userViewModel.getUserProfile(user.getIdToken()).observe(getViewLifecycleOwner(), profile -> {
                    if (profile != null) {
                        applyProfileToUI(profile);
                    }
                });
            }
        });
    }

    private void applyProfileToUI(User profile) {
        if (profile.getGoal() != null) {
            ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) spinnerGoal.getAdapter();
            if (adapter != null) {
                int position = adapter.getPosition(profile.getGoal());
                if (position >= 0) {
                    spinnerGoal.setSelection(position);
                }
            }
        }

        if (profile.getAllergies() != null) {
            setSelectedChips(chipGroupAllergies, profile.getAllergies());
        }

        if (profile.getPreferences() != null) {
            setSelectedChips(chipGroupPreferences, profile.getPreferences());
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

    private void showFullDisclaimer() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.ai_disclaimer_title)
                .setMessage(Html.fromHtml(getString(R.string.ai_disclaimer_full), Html.FROM_HTML_MODE_LEGACY))
                .setPositiveButton(R.string.confirm, null)
                .show();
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
}
