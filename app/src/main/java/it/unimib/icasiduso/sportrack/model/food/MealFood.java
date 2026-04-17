package it.unimib.icasiduso.sportrack.model.food;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(foreignKeys = {
        @ForeignKey(entity = MealPlan.class,
                parentColumns = "id",
                childColumns = "mealPlanId",
                onDelete = ForeignKey.CASCADE)
}, indices = {@Index("mealPlanId")})
public class MealFood {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private long foodId;
    private String userId;
    private long mealPlanId;
    private String dayOfWeek; // e.g., "Monday", "Tuesday", etc.
    private String mealType;  // e.g., "Breakfast", "Lunch", "Dinner"

    @Ignore
    public MealFood(long foodId, long mealPlanId, String userId, String dayOfWeek, String mealType) {
        this.foodId = foodId;
        this.mealPlanId = mealPlanId;
        this.userId = userId;
        this.dayOfWeek = dayOfWeek;
        this.mealType = mealType;
    }

    public MealFood() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }
}
