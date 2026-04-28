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

import it.unimib.icasiduso.sportrack.data.database.ExerciseRoomDatabase;
import it.unimib.icasiduso.sportrack.data.database.FoodDao;
import it.unimib.icasiduso.sportrack.data.database.MealFoodDao;
import it.unimib.icasiduso.sportrack.data.database.MealPlanDao;
import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealFood;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class FoodDatabaseTest {

    private ExerciseRoomDatabase db;
    private FoodDao foodDao;
    private MealFoodDao mealFoodDao;
    private MealPlanDao mealPlanDao;

    @Before
    public void createDb() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, ExerciseRoomDatabase.class)
                .allowMainThreadQueries()
                .build();
        foodDao = db.foodDao();
        mealFoodDao = db.mealFoodDao();
        mealPlanDao = db.mealPlanDao();
    }

    @After
    public void closeDb() {
        db.close();
    }

    @Test
    public void insertAndRetrieveFood() {
        Food food = new Food("Pasta", 350, 12, 1.5, 70, null);
        food.setId(100);
        foodDao.insertAll(food);

        Food retrieved = foodDao.getFoodById(100);
        assertNotNull(retrieved);
        assertEquals("Pasta", retrieved.getLabel());
    }

    @Test
    public void mealPlanAndMealFoodRelationship() {
        String userId = "user123";
        
        MealPlan plan = new MealPlan(userId, "My Diet");
        plan.setId(1);
        mealPlanDao.insert(plan);

        Food food = new Food("Apple", 52, 0.3, 0.2, 14, null);
        food.setId(200);
        foodDao.insertAll(food);

        MealFood mealFood = new MealFood(200, 1, userId, "Monday", "Breakfast");
        mealFoodDao.insert(mealFood);

        List<MealFoodWithFood> results = mealFoodDao.getMealFoodWithFood(userId, 1);
        assertEquals(1, results.size());
        assertEquals("Apple", results.get(0).getFood().getLabel());
        assertEquals("Breakfast", results.get(0).getMealFood().getMealType());
    }
}
