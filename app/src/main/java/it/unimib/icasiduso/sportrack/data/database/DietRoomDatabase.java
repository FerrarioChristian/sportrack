package it.unimib.icasiduso.sportrack.data.database;

import static it.unimib.icasiduso.sportrack.utils.Constants.DATABASE_VERSION;
import static it.unimib.icasiduso.sportrack.utils.Constants.DIET_DATABASE_NAME;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import it.unimib.icasiduso.sportrack.App;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

@Database(entities = {DietPlan.class}, version = DATABASE_VERSION, exportSchema = false)
public abstract class DietRoomDatabase extends RoomDatabase {
    private static final int NUMBER_OF_THREADS = Runtime.getRuntime().availableProcessors();
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(
            NUMBER_OF_THREADS);
    private static volatile DietRoomDatabase INSTANCE;

    public static DietRoomDatabase getDatabase() {
        if (INSTANCE == null) {
            synchronized (DietRoomDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(App.getInstance(),
                                    DietRoomDatabase.class,
                                    DIET_DATABASE_NAME)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    public abstract DietDao dietPlanDao();
}
