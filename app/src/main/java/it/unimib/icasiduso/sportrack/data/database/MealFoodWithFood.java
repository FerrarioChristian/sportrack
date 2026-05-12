package it.unimib.icasiduso.sportrack.data.database;

import androidx.room.Embedded;
import androidx.room.Relation;

import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

public class MealFoodWithFood {
    @Embedded
    private MealFood mealFood;
    @Relation(
            parentColumn = "foodId",
            entityColumn = "id"
    )
    private Food food;

    public MealFood getMealFood() {
        return mealFood;
    }

    public void setMealFood(MealFood mealFood) {
        this.mealFood = mealFood;
    }

    public Food getFood() {
        return food;
    }

    public void setFood(Food food) {
        this.food = food;
    }
}
