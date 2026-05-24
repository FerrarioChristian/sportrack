package it.unimib.icasiduso.sportrack.main;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Objects;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.data.repository.exercise.IExerciseRepository;
import it.unimib.icasiduso.sportrack.utils.Constants;
import it.unimib.icasiduso.sportrack.utils.ServiceLocator;
import it.unimib.icasiduso.sportrack.viewmodel.ExerciseViewModel;
import it.unimib.icasiduso.sportrack.viewmodel.UserViewModel;

public class MainActivityWithBottomNav extends AppCompatActivity {
    private static final String TAG = MainActivityWithBottomNav.class.getSimpleName();
    private NavController navController;
    private BottomNavigationView bottomNav;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_with_bottom_nav);

        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        downloadExercises();

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        checkSession(currentUser);

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager().findFragmentById(
                R.id.nav_host_fragment);
        navController = Objects.requireNonNull(navHostFragment).getNavController();
        bottomNav = findViewById(R.id.bottom_navigation);

        bottomNav.setOnItemReselectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.exercises) {
                navController.navigate(R.id.action_global_exercisesFragment);
            } else if (id == R.id.schedule) {
                navController.navigate(R.id.action_global_scheduleFragment);
            }
        });

        NavigationUI.setupWithNavController(bottomNav, navController);

        userViewModel = new ViewModelProvider(this,
                new UserViewModel.Factory(ServiceLocator.getInstance().getUserRepository())).get(UserViewModel.class);

        if (currentUser != null) {
            checkInterviewRequirement(currentUser.getUid());
        }

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            if (destination.getId() == R.id.interviewFragment) {
                bottomNav.setVisibility(View.GONE);
            } else {
                bottomNav.setVisibility(View.VISIBLE);
            }
        });
    }

    private void checkInterviewRequirement(String userId) {
        userViewModel.getUserProfile(userId).observe(this, user -> {
            if (user != null) {
                if (userViewModel.shouldShowInterview(user)) {
                    // Evita loop di navigazione se siamo già nel frammento dell'intervista
                    NavDestination currentDestination = navController.getCurrentDestination();
                    if (currentDestination != null && currentDestination.getId() != R.id.interviewFragment) {
                        try {
                            // Use global action if possible, fallback to direct ID
                            navController.navigate(R.id.action_global_interviewFragment);
                        } catch (IllegalArgumentException e) {
                            navController.navigate(R.id.interviewFragment);
                        }
                    }
                }
            }
        });
    }

    private void checkSession(FirebaseUser currentUser) {
        if (currentUser == null) {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void downloadExercises() {
        IExerciseRepository exerciseRepository = ServiceLocator.getInstance()
                .getExercisesRepository();
        ExerciseViewModel exerciseViewModel = new ViewModelProvider(this,
                new ExerciseViewModel.Factory(exerciseRepository)).get(ExerciseViewModel.class);
        for (String muscle : Constants.MUSCLES) {
            exerciseViewModel.getExercisesByMuscle(muscle);
        }
    }
}
