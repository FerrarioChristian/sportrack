package it.unimib.icasiduso.sportrack.data.source.food;

import static it.unimib.icasiduso.sportrack.utils.Constants.FIREBASE_DATABASE;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

public class MealFoodRemoteDataSource implements IMealFoodDataSource.Remote {
    private final DatabaseReference databaseReference;

    public MealFoodRemoteDataSource() {
        this.databaseReference = FirebaseDatabase.getInstance().getReference(FIREBASE_DATABASE);
    }

    @Override
    public void getMealFoods(String userId, long mealPlanId, IMealFoodRepository.GetMealFoodsCallback callback) {
        databaseReference.child(userId).child("mealFoods").child(String.valueOf(mealPlanId)).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    List<MealFoodWithFood> mealFoods = new ArrayList<>();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        MealFoodWithFood mealFoodWithFood = snapshot.getValue(MealFoodWithFood.class);
                        mealFoods.add(mealFoodWithFood);
                    }
                    callback.onMealFoodsLoaded(mealFoods);
                } else {
                    callback.onMealFoodsLoaded(new ArrayList<>());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onDataNotAvailable();
            }
        });
    }

    @Override
    public void newMealFood(MealFood mealFood, IMealFoodRepository.SaveMealFoodCallback callback) {
        databaseReference.child(mealFood.getUserId())
                .child("mealFoods")
                .child(String.valueOf(mealFood.getMealPlanId()))
                .child(String.valueOf(mealFood.getId()))
                .setValue(mealFood)
                .addOnSuccessListener(aVoid -> {
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onFailure(e.getMessage());
                });
    }

    @Override
    public void deleteMealFood(MealFood mealFood, IMealFoodRepository.SaveMealFoodCallback callback) {
        databaseReference.child(mealFood.getUserId())
                .child("mealFoods")
                .child(String.valueOf(mealFood.getMealPlanId()))
                .child(String.valueOf(mealFood.getId()))
                .removeValue()
                .addOnSuccessListener(aVoid -> {
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onFailure(e.getMessage());
                });
    }
}
