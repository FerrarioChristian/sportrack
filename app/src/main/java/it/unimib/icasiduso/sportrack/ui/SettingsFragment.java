package it.unimib.icasiduso.sportrack.ui;

import static androidx.core.app.ActivityCompat.recreate;

import static it.unimib.icasiduso.sportrack.utils.Constants.MIN_PASSWORD_LENGTH;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

import androidx.work.WorkManager;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.content.ContextCompat;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.os.Build;

import it.unimib.icasiduso.sportrack.notifications.ReminderWorker;

import it.unimib.icasiduso.sportrack.App;
import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.data.repository.schedule.IScheduleRepository;
import it.unimib.icasiduso.sportrack.data.repository.user.IUserRepository;
import it.unimib.icasiduso.sportrack.databinding.FragmentSettingsBinding;
import it.unimib.icasiduso.sportrack.main.MainActivity;
import it.unimib.icasiduso.sportrack.model.Result;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import it.unimib.icasiduso.sportrack.viewmodel.ScheduleViewModel;
import it.unimib.icasiduso.sportrack.viewmodel.UserViewModel;

public class SettingsFragment extends Fragment {

    private static final String TAG = SettingsFragment.class.getSimpleName();

    private ScheduleViewModel scheduleViewModel;
    private UserViewModel userViewModel;
    private FragmentSettingsBinding binding;
    private SharedPreferences prefs;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (!isGranted) {
                    Toast.makeText(requireContext(), "Notifications permission is required to send reminders.", Toast.LENGTH_SHORT).show();
                }
            });

    public SettingsFragment() {
    }

    @Override

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        IUserRepository userRepository = ServiceLocator.getInstance().getUserRepository();
        userViewModel = new ViewModelProvider(requireActivity(),
                new UserViewModel.Factory(userRepository)).get(UserViewModel.class);

        IScheduleRepository scheduleRepository = ServiceLocator.getInstance()
                .getScheduleRepository();
        scheduleViewModel = new ViewModelProvider(requireActivity(),
                new ScheduleViewModel.Factory(scheduleRepository)).get(ScheduleViewModel.class);
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE);

        binding.darkModeSwitch.post(() -> {
            if (binding == null) return;
            boolean isDarkMode = prefs.getBoolean("dark_mode", false);
            binding.darkModeSwitch.setChecked(isDarkMode);
        });

        String lang = prefs.getString("language", "en");
        binding.languageSwitch.setChecked(lang.equals("it"));



        // Load existing preferences
        binding.switchMealReminder.setChecked(prefs.getBoolean("pref_meal_reminder", false));
        binding.btnMealTime.setText(prefs.getString("pref_meal_time", "08:00"));

        binding.switchWorkoutReminder.setChecked(prefs.getBoolean("pref_workout_reminder", false));
        binding.btnWorkoutTime.setText(prefs.getString("pref_workout_time", "18:00"));

        binding.switchGoalRefresh.setChecked(prefs.getBoolean("pref_goal_refresh", false));

        setListeners();
        observeViewModel();
    }

    private void setListeners() {
        binding.logoutButton.setOnClickListener(v -> userViewModel.logout()
                .observe(getViewLifecycleOwner(), result -> {
                    Intent intent = new Intent(requireContext(), MainActivity.class);
                    startActivity(intent);
                    requireActivity().finish();
                }));

        binding.darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("dark_mode", isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        binding.languageSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            String newLang = isChecked ? "it" : "en";
            prefs.edit().putString("language", newLang).apply();
            Locale newLocale = new Locale(newLang);
            Configuration config = new Configuration();
            config.setLocale(newLocale);
            getResources().updateConfiguration(config, getResources().getDisplayMetrics());
            App.setRes(getResources());
            recreate(requireActivity());
        });

        binding.resetButton.setOnClickListener(v -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                new MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.confirm_reset)
                        .setMessage(R.string.confirm_reset_message)
                        .setPositiveButton(R.string.confirm, (dialog, which) -> {
                            scheduleViewModel.deleteUserSchedules(user.getUid());
                            Toast.makeText(requireContext(),
                                    R.string.data_reset_successfully,
                                    Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(R.string.cancel, (dialog, which) -> {
                        })
                        .show();
            }
        });

        binding.buttonSave.setOnClickListener(v1 -> {
            String newPassword = binding.changePasswordEditText.getText() != null ?
                    binding.changePasswordEditText.getText()
                    .toString() : "";

            if (newPassword.isEmpty() || newPassword.length() < 8) {
                Toast.makeText(requireContext(), App.getRes().getString(R.string.invalid_password, MIN_PASSWORD_LENGTH ), Toast.LENGTH_SHORT).show();
                return;
            }

            userViewModel.changePassword(newPassword).observe(getViewLifecycleOwner(), result -> {
                if (result.isSuccess()) {
                    Toast.makeText(requireContext(), R.string.password_changed, Toast.LENGTH_SHORT)
                            .show();
                } else {
                    Toast.makeText(requireContext(),((Result.Error<String>) result).getMessage(), Toast.LENGTH_LONG)
                            .show();
                }

            });
        });

        // Notifications Handling
        binding.switchMealReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("pref_meal_reminder", isChecked).apply();
            if (isChecked) {
                checkNotificationPermission();
                ReminderWorker.scheduleNext(requireContext(), ReminderWorker.TYPE_MEAL, binding.btnMealTime.getText().toString());
            } else {
                WorkManager.getInstance(requireContext()).cancelUniqueWork(ReminderWorker.TYPE_MEAL);
            }
        });

        binding.btnMealTime.setOnClickListener(v -> showTimePicker(binding.btnMealTime, "pref_meal_time", ReminderWorker.TYPE_MEAL));

        binding.switchWorkoutReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("pref_workout_reminder", isChecked).apply();
            if (isChecked) {
                checkNotificationPermission();
                ReminderWorker.scheduleNext(requireContext(), ReminderWorker.TYPE_WORKOUT, binding.btnWorkoutTime.getText().toString());
            } else {
                WorkManager.getInstance(requireContext()).cancelUniqueWork(ReminderWorker.TYPE_WORKOUT);
            }
        });

        binding.btnWorkoutTime.setOnClickListener(v -> showTimePicker(binding.btnWorkoutTime, "pref_workout_time", ReminderWorker.TYPE_WORKOUT));

        binding.switchGoalRefresh.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("pref_goal_refresh", isChecked).apply();
            if (isChecked) {
                checkNotificationPermission();
                ReminderWorker.scheduleNext(requireContext(), ReminderWorker.TYPE_GOAL_REFRESH, "10:00");
            } else {
                WorkManager.getInstance(requireContext()).cancelUniqueWork(ReminderWorker.TYPE_GOAL_REFRESH);
            }
        });

        binding.labelMealReminder.setOnClickListener(v -> {
            checkNotificationPermission();
            it.unimib.icasiduso.sportrack.notifications.NotificationHelper.sendMealReminder(requireContext());
        });

        binding.labelWorkoutReminder.setOnClickListener(v -> {
            checkNotificationPermission();
            it.unimib.icasiduso.sportrack.notifications.NotificationHelper.sendWorkoutReminder(requireContext());
        });

        binding.labelGoalRefresh.setOnClickListener(v -> {
            checkNotificationPermission();
            it.unimib.icasiduso.sportrack.notifications.NotificationHelper.sendGoalRefreshReminder(requireContext());
        });
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void showTimePicker(android.widget.Button button, String prefKey, String workerType) {
        String currentTime = button.getText().toString();
        String[] parts = currentTime.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        TimePickerDialog timePickerDialog = new TimePickerDialog(requireContext(),
                (view, hourOfDay, minuteOfHour) -> {
                    String formattedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfHour);
                    button.setText(formattedTime);
                    prefs.edit().putString(prefKey, formattedTime).apply();

                    // Reschedule if currently active
                    if (prefs.getBoolean(prefKey.replace("time", "reminder"), false)) {
                        ReminderWorker.scheduleNext(requireContext(), workerType, formattedTime);
                    }
                }, hour, minute, true);
        timePickerDialog.show();
    }


    private void observeViewModel() {
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}