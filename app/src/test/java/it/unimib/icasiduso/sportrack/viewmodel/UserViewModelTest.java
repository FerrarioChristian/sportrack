package it.unimib.icasiduso.sportrack.viewmodel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import it.unimib.icasiduso.sportrack.data.repository.user.IUserRepository;
import it.unimib.icasiduso.sportrack.model.User;
import it.unimib.icasiduso.sportrack.utils.Constants;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28}, application = android.app.Application.class)
public class UserViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private IUserRepository mockUserRepository;

    private UserViewModel userViewModel;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        userViewModel = new UserViewModel(mockUserRepository);
    }

    @Test
    public void updateUser_callsRepository() {
        User user = new User("user", "user@test.com", "token");
        
        doAnswer(invocation -> {
            IUserRepository.UserDatabaseCallback callback = invocation.getArgument(1);
            callback.onDatabaseSuccess(user);
            return null;
        }).when(mockUserRepository).updateUser(eq(user), any());

        userViewModel.updateUser(user);

        verify(mockUserRepository).updateUser(eq(user), any());
        assertTrue(userViewModel.updateUser(user).getValue());
    }

    @Test
    public void shouldShowInterview_NoPreviousInterview_ReturnsTrue() {
        User user = new User("name", "email", "token");
        user.setLastInterviewDate(0);

        assertTrue(userViewModel.shouldShowInterview(user));
    }

    @Test
    public void shouldShowInterview_RecentInterview_ReturnsFalse() {
        User user = new User("name", "email", "token");
        user.setLastInterviewDate(System.currentTimeMillis() - 1000);

        assertFalse(userViewModel.shouldShowInterview(user));
    }

    @Test
    public void shouldShowInterview_OldInterview_ReturnsTrue() {
        User user = new User("name", "email", "token");
        // Set interview date to (90 + 1) days ago
        long oldDate = System.currentTimeMillis() - ((Constants.INTERVIEW_THRESHOLD_DAYS + 1) * Constants.MILLISECONDS_IN_DAY);
        user.setLastInterviewDate(oldDate);

        assertTrue(userViewModel.shouldShowInterview(user));
    }

    @Test
    public void logout_callsRepository_clearsLiveData() {
        doAnswer(invocation -> {
            IUserRepository.UserLogoutCallback callback = invocation.getArgument(0);
            callback.onLogoutSuccess();
            return null;
        }).when(mockUserRepository).logout(any());

        userViewModel.logout();

        verify(mockUserRepository).logout(any());
        assertNull(userViewModel.getUserMutableLiveData().getValue());
    }
}
