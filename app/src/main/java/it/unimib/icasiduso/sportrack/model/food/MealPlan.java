package it.unimib.icasiduso.sportrack.model.food;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(indices = {@Index(value = {"userId", "name"}, unique = true)})
public class MealPlan {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String userId;
    private String name;

    public MealPlan() {
    }

    @Ignore
    public MealPlan(String userId, String name) {
        this.userId = userId;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
