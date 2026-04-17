package it.unimib.icasiduso.sportrack.data.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import it.unimib.icasiduso.sportrack.model.food.MealPlan;

@Dao
public interface MealPlanDao {
    @Query("SELECT * FROM mealplan WHERE userId = :userId")
    List<MealPlan> getAllByUser(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(MealPlan mealPlan);

    @Delete
    void delete(MealPlan mealPlan);
}
