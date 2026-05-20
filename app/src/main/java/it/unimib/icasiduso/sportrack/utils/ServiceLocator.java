package it.unimib.icasiduso.sportrack.utils;


import static it.unimib.icasiduso.sportrack.utils.Constants.FIREBASE_DATABASE;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.gson.GsonBuilder;

import it.unimib.icasiduso.sportrack.App;
import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.data.database.ExerciseRoomDatabase;
import it.unimib.icasiduso.sportrack.data.repository.diet.DietRepository;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.data.repository.exercise.ExerciseRepository;
import it.unimib.icasiduso.sportrack.data.repository.exercise.IExerciseRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.FoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IFoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.MealFoodRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.MealPlanRepository;
import it.unimib.icasiduso.sportrack.data.repository.schedule.IScheduleRepository;
import it.unimib.icasiduso.sportrack.data.repository.schedule.ScheduleRepository;
import it.unimib.icasiduso.sportrack.data.repository.user.IUserRepository;
import it.unimib.icasiduso.sportrack.data.repository.user.UserRepository;
import it.unimib.icasiduso.sportrack.data.repository.workout_exercise.IWorkoutExercisesRepository;
import it.unimib.icasiduso.sportrack.data.repository.workout_exercise.WorkoutExercisesRepository;
import it.unimib.icasiduso.sportrack.data.service.ExercisesApiService;
import it.unimib.icasiduso.sportrack.data.service.FoodApiService;
import it.unimib.icasiduso.sportrack.data.database.DietRoomDatabase;
import it.unimib.icasiduso.sportrack.data.source.diet.DietRemoteDataSource;
import it.unimib.icasiduso.sportrack.data.source.diet.GeminiManager;
import it.unimib.icasiduso.sportrack.data.source.diet.IDietDataSource;
import it.unimib.icasiduso.sportrack.data.source.exercise.ExerciseLocalDataSource;
import it.unimib.icasiduso.sportrack.data.source.exercise.ExerciseRemoteDataSource;
import it.unimib.icasiduso.sportrack.data.source.exercise.IExerciseDataSource;
import it.unimib.icasiduso.sportrack.data.source.food.FoodLocalDataSource;
import it.unimib.icasiduso.sportrack.data.source.food.FoodRemoteDataSource;
import it.unimib.icasiduso.sportrack.data.source.food.IFoodDataSource;
import it.unimib.icasiduso.sportrack.data.source.food.IMealFoodDataSource;
import it.unimib.icasiduso.sportrack.data.source.food.IMealPlanDataSource;
import it.unimib.icasiduso.sportrack.data.source.food.MealFoodLocalDataSource;
import it.unimib.icasiduso.sportrack.data.source.food.MealFoodRemoteDataSource;
import it.unimib.icasiduso.sportrack.data.source.food.MealPlanLocalDataSource;
import it.unimib.icasiduso.sportrack.data.source.food.MealPlanRemoteDataSource;
import it.unimib.icasiduso.sportrack.data.source.schedule.IScheduleDataSource;
import it.unimib.icasiduso.sportrack.data.source.schedule.ScheduleLocalDataSource;
import it.unimib.icasiduso.sportrack.data.source.schedule.ScheduleRemoteDataSource;
import it.unimib.icasiduso.sportrack.data.source.user.AuthDataSource;
import it.unimib.icasiduso.sportrack.data.source.user.IUserDataSource;
import it.unimib.icasiduso.sportrack.data.source.user.UserRemoteDataSource;
import it.unimib.icasiduso.sportrack.data.source.workout_exercise.IWorkoutExerciseDataSource;
import it.unimib.icasiduso.sportrack.data.source.workout_exercise.WorkoutExerciseLocalDataSource;
import it.unimib.icasiduso.sportrack.data.source.workout_exercise.WorkoutExerciseRemoteDataSource;
import it.unimib.icasiduso.sportrack.model.exercise.Exercise;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import it.unimib.icasiduso.sportrack.data.source.diet.DietLocalDataSource;

/**
 * Registry for service objects (Repositories, Services, Databases).
 * Implements the Service Locator pattern to provide centralized access to data layers.
 */
public class ServiceLocator {
    private static volatile ServiceLocator INSTANCE = null;

    private ServiceLocator() {
    }

    /**
     * Returns the singleton instance of ServiceLocator.
     * @return The ServiceLocator instance.
     */
    public static ServiceLocator getInstance() {
        if (INSTANCE == null) {
            synchronized (ServiceLocator.class) {
                if (INSTANCE == null) {
                    INSTANCE = new ServiceLocator();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Creates and returns the Exercises API service.
     * @return An instance of {@link ExercisesApiService}.
     */
    public ExercisesApiService getExercisesApiService() {
        Retrofit retrofit = new Retrofit.Builder().baseUrl(Constants.API_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().registerTypeAdapter(
                        Exercise.class,
                        new ExerciseDeserializer()).create()))
                .build();
        return retrofit.create(ExercisesApiService.class);
    }

    public FoodApiService getFoodApiService() {
        Retrofit retrofit = new Retrofit.Builder().baseUrl("https://www.themealdb.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        return retrofit.create(FoodApiService.class);
    }

    /**
     * Provides access to the Room database for exercises.
     * @return The {@link ExerciseRoomDatabase} instance.
     */
    public ExerciseRoomDatabase getExerciseDatabase() {
        return ExerciseRoomDatabase.getDatabase();
    }

    /**
     * Gets the Firebase Database reference for the current authenticated user.
     * @return A {@link DatabaseReference} or null if the user is not logged in.
     */
    public DietRoomDatabase getDietDatabase() {
        return DietRoomDatabase.getDatabase();
    }

    public DatabaseReference getUserReference() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            return FirebaseDatabase.getInstance().getReference(FIREBASE_DATABASE + user.getUid());
        } else {
            return null;
        }
    }

    /**
     * Returns the User Repository.
     * @return An instance of {@link IUserRepository}.
     */
    public IUserRepository getUserRepository() {

        IUserDataSource.Auth authDataSource = new AuthDataSource();
        IUserDataSource.Remote userRemoteDataSource = new UserRemoteDataSource();

        return new UserRepository(authDataSource, userRemoteDataSource);

    }

    /**
     * Returns the Exercises Repository.
     * @return An instance of {@link IExerciseRepository}.
     */
    public IExerciseRepository getExercisesRepository() {
        IExerciseDataSource.Local exerciseLocalDataSource;
        IExerciseDataSource.Remote exerciseRemoteDataSource;

        exerciseLocalDataSource = new ExerciseLocalDataSource(getExerciseDatabase());
        exerciseRemoteDataSource = new ExerciseRemoteDataSource(App.getRes()
                .getString(R.string.api_key));

        return new ExerciseRepository(exerciseLocalDataSource, exerciseRemoteDataSource);
    }

    /**
     * Returns the Workout Exercises Repository.
     * @return An instance of {@link IWorkoutExercisesRepository}.
     */
    public IWorkoutExercisesRepository getWorkoutExercisesRepository() {
        IWorkoutExerciseDataSource.Local workoutExerciseLocalDataSource = new WorkoutExerciseLocalDataSource(
                getExerciseDatabase());
        IWorkoutExerciseDataSource.Remote workoutExerciseRemoteDataSource = new WorkoutExerciseRemoteDataSource();

        return new WorkoutExercisesRepository(workoutExerciseLocalDataSource,
                workoutExerciseRemoteDataSource);
    }

    /**
     * Returns the Schedule Repository.
     * @return An instance of {@link IScheduleRepository}.
     */
    public IScheduleRepository getScheduleRepository() {
        IScheduleDataSource.Local scheduleLocalDataSource = new ScheduleLocalDataSource(
                getExerciseDatabase());
        IScheduleDataSource.Remote scheduleRemoteDataSource = new ScheduleRemoteDataSource();

        return new ScheduleRepository(scheduleLocalDataSource, scheduleRemoteDataSource);
    }

    public IFoodRepository getFoodRepository() {
        IFoodDataSource.Local foodLocalDataSource = new FoodLocalDataSource(getExerciseDatabase());
        IFoodDataSource.Remote foodRemoteDataSource = new FoodRemoteDataSource(getFoodApiService(), getGeminiManager());

        return new FoodRepository(foodLocalDataSource, foodRemoteDataSource);
    }

    public IMealPlanRepository getMealPlanRepository() {
        IMealPlanDataSource.Local mealPlanLocalDataSource = new MealPlanLocalDataSource(getExerciseDatabase());
        IMealPlanDataSource.Remote mealPlanRemoteDataSource = new MealPlanRemoteDataSource();

        return new MealPlanRepository(mealPlanLocalDataSource, mealPlanRemoteDataSource);
    }

    public IMealFoodRepository getMealFoodRepository() {
        IMealFoodDataSource.Local mealFoodLocalDataSource = new MealFoodLocalDataSource(getExerciseDatabase());
        IMealFoodDataSource.Remote mealFoodRemoteDataSource = new MealFoodRemoteDataSource();

        return new MealFoodRepository(mealFoodLocalDataSource, mealFoodRemoteDataSource, getFoodRepository());
    }


    public GeminiManager getGeminiManager() {
        return new GeminiManager();
    }

    public IDietRepository getDietRepository() {

        IDietDataSource.Local dietLocalDataSource = new DietLocalDataSource(getDietDatabase());

        IDietDataSource.Remote dietRemoteDataSource = new DietRemoteDataSource(getGeminiManager());

        return new DietRepository(dietLocalDataSource, dietRemoteDataSource);
    }
}
