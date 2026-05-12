package it.unimib.icasiduso.sportrack.model.diet;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.UUID;

@Entity(tableName = "diet_plans")
public class DietPlan {

    @PrimaryKey
    @NonNull
    private String id;
    private String date;
    private String goal;
    private int calories;
    private String serializedPlan;

    public DietPlan(@NonNull String id, String date, String goal, int calories, String serializedPlan) {
        this.id = id;
        this.date = date;
        this.goal = goal;
        this.calories = calories;
        this.serializedPlan = serializedPlan;
    }

    @Ignore
    public DietPlan(String goal, int calories, String serializedPlan) {
        this.id = UUID.randomUUID().toString();
        this.date = String.valueOf(System.currentTimeMillis());
        this.goal = goal;
        this.calories = calories;
        this.serializedPlan = serializedPlan;
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public int getCalories() {
        return calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public String getSerializedPlan() {
        return serializedPlan;
    }

    public void setSerializedPlan(String serializedPlan) {
        this.serializedPlan = serializedPlan;
    }
}
