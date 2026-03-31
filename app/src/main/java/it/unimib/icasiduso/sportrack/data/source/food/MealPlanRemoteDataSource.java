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

import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;

public class MealPlanRemoteDataSource implements IMealPlanDataSource.Remote {
    private final DatabaseReference databaseReference;

    public MealPlanRemoteDataSource() {
        this.databaseReference = FirebaseDatabase.getInstance().getReference(FIREBASE_DATABASE);
    }

    @Override
    public void getMealPlans(String userId, IMealPlanRepository.GetMealPlansCallback callback) {
        // Use addListenerForSingleValueEvent to avoid multiple triggers and buildup of listeners
        databaseReference.child(userId).child("mealPlans").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<MealPlan> mealPlans = new ArrayList<>();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        MealPlan mealPlan = snapshot.getValue(MealPlan.class);
                        if (mealPlan != null) {
                            // Ensure the ID is correctly restored from the key if it's missing in the object
                            if (mealPlan.getId() == 0 && snapshot.getKey() != null) {
                                try {
                                    mealPlan.setId(Long.parseLong(snapshot.getKey()));
                                } catch (NumberFormatException ignored) {}
                            }
                            mealPlans.add(mealPlan);
                        }
                    }
                }
                callback.onMealPlansLoaded(mealPlans);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onDataNotAvailable();
            }
        });
    }

    @Override
    public void newMealPlan(MealPlan mealPlan, IMealPlanRepository.SaveMealPlanCallback callback) {
        databaseReference.child(mealPlan.getUserId())
                .child("mealPlans")
                .child(String.valueOf(mealPlan.getId()))
                .setValue(mealPlan)
                .addOnSuccessListener(aVoid -> {
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onFailure(e.getMessage());
                });
    }

    @Override
    public void deleteMealPlan(MealPlan mealPlan, IMealPlanRepository.SaveMealPlanCallback callback) {
        databaseReference.child(mealPlan.getUserId())
                .child("mealPlans")
                .child(String.valueOf(mealPlan.getId()))
                .removeValue()
                .addOnSuccessListener(aVoid -> {
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onFailure(e.getMessage());
                });
    }
}
