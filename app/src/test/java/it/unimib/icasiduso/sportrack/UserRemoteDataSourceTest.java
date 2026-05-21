package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.util.Map;

import it.unimib.icasiduso.sportrack.data.repository.user.IUserRepository;
import it.unimib.icasiduso.sportrack.data.source.user.UserRemoteDataSource;
import it.unimib.icasiduso.sportrack.model.User;

public class UserRemoteDataSourceTest {

    private UserRemoteDataSource userRemoteDataSource;
    private DatabaseReference databaseReference;
    private FirebaseDatabase firebaseDatabase;
    private MockedStatic<FirebaseDatabase> mockedFirebaseDatabase;

    @Before
    public void setUp() {
        firebaseDatabase = mock(FirebaseDatabase.class);
        databaseReference = mock(DatabaseReference.class);
        
        mockedFirebaseDatabase = mockStatic(FirebaseDatabase.class);
        mockedFirebaseDatabase.when(FirebaseDatabase::getInstance).thenReturn(firebaseDatabase);
        when(firebaseDatabase.getReference(any(String.class))).thenReturn(databaseReference);
        
        userRemoteDataSource = new UserRemoteDataSource();
    }

    @After
    public void tearDown() {
        mockedFirebaseDatabase.close();
    }

    @Test
    public void getUserProfile_callsFirebase() {
        String idToken = "testToken";
        IUserRepository.UserDatabaseCallback callback = mock(IUserRepository.UserDatabaseCallback.class);
        
        DatabaseReference childRef = mock(DatabaseReference.class);
        when(databaseReference.child(idToken)).thenReturn(childRef);

        userRemoteDataSource.getUserProfile(idToken, callback);

        verify(childRef).addListenerForSingleValueEvent(any(ValueEventListener.class));
    }

    @Test
    public void updateUser_callsUpdateChildren() {
        User user = new User("Name", "email@test.com", "token");
        IUserRepository.UserDatabaseCallback callback = mock(IUserRepository.UserDatabaseCallback.class);
        
        DatabaseReference childRef = mock(DatabaseReference.class);
        when(databaseReference.child("token")).thenReturn(childRef);
        
        Task<Void> mockTask = mock(Task.class);
        when(childRef.updateChildren(any(Map.class))).thenReturn(mockTask);
        when(mockTask.addOnSuccessListener(any())).thenReturn(mockTask);
        when(mockTask.addOnFailureListener(any())).thenReturn(mockTask);

        userRemoteDataSource.updateUser(user, callback);

        verify(childRef).updateChildren(any(Map.class));
    }
}
