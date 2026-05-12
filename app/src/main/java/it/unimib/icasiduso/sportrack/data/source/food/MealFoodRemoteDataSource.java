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

import it.unimib.icasiduso.sportrack.data.repository.food.IMealFoodRepository;
import it.unimib.icasiduso.sportrack.model.food.MealFood;

public class MealFoodRemoteDataSource implements IMealFoodDataSource.Remote {
    private final DatabaseReference databaseReference;

    public MealFoodRemoteDataSource() {
        this.databaseReference = FirebaseDatabase.getInstance().getReference(FIREBASE_DATABASE);
    }

    @Override
    public void getMealFoods(String userId, long mealPlanId, IMealFoodRepository.GetMealFoodsRemoteCallback callback) {
        databaseReference.child(userId).child("mealFoods").child(String.valueOf(mealPlanId)).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<MealFood> mealFoods = new ArrayList<>();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        MealFood mealFood = snapshot.getValue(MealFood.class);
                        if (mealFood != null) {
                            mealFoods.add(mealFood);
                        }
                    }
                }
                callback.onMealFoodsLoaded(mealFoods);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onDataNotAvailable();
            }
        });
    }

    @Override
    public void newMealFood(MealFood mealFood, IMealFoodRepository.SaveMealFoodCallback callback) {
        String key = String.valueOf(mealFood.getId());
        databaseReference.child(mealFood.getUserId())
                .child("mealFoods")
                .child(String.valueOf(mealFood.getMealPlanId()))
                .child(key)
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
