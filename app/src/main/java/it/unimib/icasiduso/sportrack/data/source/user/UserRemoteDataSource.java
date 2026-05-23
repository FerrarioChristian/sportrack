package it.unimib.icasiduso.sportrack.data.source.user;

import static it.unimib.icasiduso.sportrack.utils.Constants.FIREBASE_DATABASE;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import it.unimib.icasiduso.sportrack.data.repository.user.IUserRepository;
import it.unimib.icasiduso.sportrack.model.User;

public class UserRemoteDataSource implements IUserDataSource.Remote {
    private static final String TAG = UserRemoteDataSource.class.getSimpleName();
    private final DatabaseReference databaseReference;

    public UserRemoteDataSource() {
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        databaseReference = firebaseDatabase.getReference(FIREBASE_DATABASE);
    }

    @Override
    public void saveUser(User user, IUserRepository.UserDatabaseCallback callback) {
        databaseReference.child(user.getIdToken())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            callback.onDatabaseSuccess(mapSnapshotToUser(snapshot));
                        } else {
                            databaseReference.child(user.getIdToken())
                                    .updateChildren(mapUserToMap(user))
                                    .addOnSuccessListener(aVoid -> callback.onDatabaseSuccess(user))
                                    .addOnFailureListener(e -> callback.onDatabaseFailure(e.getLocalizedMessage()));
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onDatabaseFailure(error.getMessage());
                    }
                });
    }

    @Override
    public void getUserProfile(String idToken, IUserRepository.UserDatabaseCallback callback) {
        databaseReference.child(idToken).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    callback.onDatabaseSuccess(mapSnapshotToUser(snapshot));
                } else {
                    callback.onDatabaseFailure("User not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onDatabaseFailure(error.getMessage());
            }
        });
    }

    @Override
    public void updateUser(User user, IUserRepository.UserDatabaseCallback callback) {
        databaseReference.child(user.getIdToken()).updateChildren(mapUserToMap(user))
                .addOnSuccessListener(aVoid -> callback.onDatabaseSuccess(user))
                .addOnFailureListener(e -> callback.onDatabaseFailure(e.getLocalizedMessage()));
    }

    private User mapSnapshotToUser(DataSnapshot snapshot) {
        User user = new User();
        user.setIdToken(snapshot.getKey());
        user.setName(snapshot.child("name").getValue(String.class));
        user.setEmail(snapshot.child("email").getValue(String.class));
        user.setGoal(snapshot.child("goal").getValue(String.class));
        user.setActivityLevel(snapshot.child("activityLevel").getValue(String.class));
        
        Long lastInt = snapshot.child("lastInterviewDate").getValue(Long.class);
        user.setLastInterviewDate(lastInt != null ? lastInt : 0L);
        
        Double weight = snapshot.child("weight").getValue(Double.class);
        user.setWeight(weight != null ? weight : 0.0);
        
        Double height = snapshot.child("height").getValue(Double.class);
        user.setHeight(height != null ? height : 0.0);
        
        Integer age = snapshot.child("age").getValue(Integer.class);
        user.setAge(age != null ? age : 0);
        
        user.setGender(snapshot.child("gender").getValue(String.class));

        DataSnapshot prefSnap = snapshot.child("preferences");
        if (prefSnap.exists()) {
            List<String> prefs = new ArrayList<>();
            for (DataSnapshot ds : prefSnap.getChildren()) {
                prefs.add(ds.getValue(String.class));
            }
            user.setPreferences(prefs);
        }

        DataSnapshot allergySnap = snapshot.child("allergies");
        if (allergySnap.exists()) {
            List<String> allergies = new ArrayList<>();
            for (DataSnapshot ds : allergySnap.getChildren()) {
                allergies.add(ds.getValue(String.class));
            }
            user.setAllergies(allergies);
        }

        return user;
    }

    private Map<String, Object> mapUserToMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("name", user.getName());
        map.put("email", user.getEmail());
        map.put("goal", user.getGoal());
        map.put("activityLevel", user.getActivityLevel());
        map.put("lastInterviewDate", user.getLastInterviewDate());
        map.put("weight", user.getWeight());
        map.put("height", user.getHeight());
        map.put("age", user.getAge());
        map.put("gender", user.getGender());
        map.put("preferences", user.getPreferences());
        map.put("allergies", user.getAllergies());
        return map;
    }
}
