package it.unimib.icasiduso.sportrack.data.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

@Dao
public interface DietDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertDietPlan(DietPlan dietPlan);

    @Query("SELECT * FROM diet_plans ORDER BY date DESC")
    List<DietPlan> getAllDietPlans();

    @Query("SELECT * FROM diet_plans WHERE id = :id")
    DietPlan getDietPlanById(String id);

    @Query("DELETE FROM diet_plans WHERE id = :id")
    void deleteDietPlanById(String id);

    @Query("DELETE FROM diet_plans")
    void deleteAllDietPlans();

    @Delete
    void delete(DietPlan dietPlan);
}
