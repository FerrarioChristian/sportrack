package it.unimib.icasiduso.sportrack.data.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import it.unimib.icasiduso.sportrack.model.food.Food;

@Dao
public interface FoodDao {
    @Query("SELECT * FROM food")
    List<Food> getAll();

    @Query("SELECT * FROM food WHERE id = :id")
    Food getFoodById(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(Food... foods);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertFoodList(List<Food> foodList);

    @Delete
    void delete(Food food);
}
