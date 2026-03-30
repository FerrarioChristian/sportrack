package it.unimib.icasiduso.sportrack.model.food;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(foreignKeys = @ForeignKey(entity = MealPlan.class, parentColumns = {"userId", "id"},
        childColumns = {"userId", "mealPlanId"}, onDelete = ForeignKey.CASCADE), indices =
        {@Index({"userId", "mealPlanId"})})
public class MealFood {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private double quantity; // e.g., grams or number of items
    private long foodId;
    private String userId;
    private long mealPlanId;

    @Ignore
    public MealFood(double quantity, long foodId, long mealPlanId, String userId) {
        this.quantity = quantity;
        this.foodId = foodId;
        this.mealPlanId = mealPlanId;
        this.userId = userId;
    }

    public MealFood() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public long getFoodId() {
        return foodId;
    }

    public void setFoodId(long foodId) {
        this.foodId = foodId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public long getMealPlanId() {
        return mealPlanId;
    }

    public void setMealPlanId(long mealPlanId) {
        this.mealPlanId = mealPlanId;
    }
}
