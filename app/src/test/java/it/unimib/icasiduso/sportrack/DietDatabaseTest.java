package it.unimib.icasiduso.sportrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

import it.unimib.icasiduso.sportrack.data.database.DietDao;
import it.unimib.icasiduso.sportrack.data.database.DietRoomDatabase;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class DietDatabaseTest {

    private DietDao dietDao;
    private DietRoomDatabase db;

    @Before
    public void createDb() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, DietRoomDatabase.class)
                .allowMainThreadQueries()
                .build();
        dietDao = db.dietPlanDao();
    }

    @After
    public void closeDb() {
        db.close();
    }

    @Test
    public void writeAndReadDietPlan() {
        DietPlan plan = new DietPlan("Lose weight", 2000, "{ \"test\": \"json\" }");
        plan.setId("plan1");
        dietDao.insertDietPlan(plan);

        List<DietPlan> allPlans = dietDao.getAllDietPlans();
        assertEquals(1, allPlans.size());
        assertEquals("Lose weight", allPlans.get(0).getGoal());
    }

    @Test
    public void deleteDietPlan() {
        DietPlan plan = new DietPlan("Lose weight", 2000, "{ \"test\": \"json\" }");
        plan.setId("plan1");
        dietDao.insertDietPlan(plan);
        dietDao.delete(plan);

        List<DietPlan> allPlans = dietDao.getAllDietPlans();
        assertEquals(0, allPlans.size());
    }

    @Test
    public void getDietPlanById() {
        DietPlan plan = new DietPlan("Gain weight", 3000, "{ \"test\": \"json\" }");
        plan.setId("plan_unique");
        dietDao.insertDietPlan(plan);

        DietPlan retrieved = dietDao.getDietPlanById("plan_unique");
        assertNotNull(retrieved);
        assertEquals(3000, retrieved.getCalories());
    }
}
