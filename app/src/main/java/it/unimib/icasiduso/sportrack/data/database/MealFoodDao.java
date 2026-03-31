package it.unimib.icasiduso.sportrack.data.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

import it.unimib.icasiduso.sportrack.model.food.MealFood;

@Dao
public interface MealFoodDao {
    @Query("SELECT * FROM mealfood WHERE userId = :userId AND mealPlanId = :mealPlanId")
    List<MealFood> getAllByMealPlan(String userId, long mealPlanId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(MealFood mealFood);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(MealFood... mealFoods);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMealFoodList(List<MealFood> mealFoodList);

    @Delete
    void delete(MealFood mealFood);

    @Transaction
    @Query("SELECT * FROM mealfood WHERE userId = :userId AND mealPlanId = :mealPlanId")
    List<MealFoodWithFood> getMealFoodWithFood(String userId, long mealPlanId);
}
