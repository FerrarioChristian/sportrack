package it.unimib.icasiduso.sportrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.Observer;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import it.unimib.icasiduso.sportrack.data.repository.user.IUserRepository;
import it.unimib.icasiduso.sportrack.model.User;
import it.unimib.icasiduso.sportrack.viewmodel.UserViewModel;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class UserViewModelTest {

    @Rule
    public TestRule rule = new InstantTaskExecutorRule();

    private UserViewModel viewModel;
    private IUserRepository repository;

    @Before
    public void setUp() {
        repository = mock(IUserRepository.class);
        viewModel = new UserViewModel(repository);
    }

    @Test
    public void getLoggedUser_callsRepository() {
        User user = new User("Test", "test@test.com", "token");
        
        doAnswer(invocation -> {
            IUserRepository.UserAuthCallback callback = invocation.getArgument(0);
            callback.onAuthSuccess(user);
            return null;
        }).when(repository).getLoggedUser(any());

        viewModel.getLoggedUser().observeForever(loggedUser -> {
            assertNotNull(loggedUser);
            assertEquals("token", loggedUser.getIdToken());
        });

        verify(repository).getLoggedUser(any());
    }

    @Test
    public void getUserProfile_callsRepository() {
        User user = new User("Test", "test@test.com", "token");
        user.setGoal("Weight Loss");

        doAnswer(invocation -> {
            IUserRepository.UserDatabaseCallback callback = invocation.getArgument(1);
            callback.onDatabaseSuccess(user);
            return null;
        }).when(repository).getUserProfile(eq("token"), any());

        viewModel.getUserProfile("token").observeForever(profile -> {
            assertNotNull(profile);
            assertEquals("Weight Loss", profile.getGoal());
        });

        verify(repository).getUserProfile(eq("token"), any());
    }

    @Test
    public void updateUser_callsRepository() {
        User user = new User("Test", "test@test.com", "token");

        doAnswer(invocation -> {
            IUserRepository.UserDatabaseCallback callback = invocation.getArgument(1);
            callback.onDatabaseSuccess(user);
            return null;
        }).when(repository).updateUser(eq(user), any());

        viewModel.updateUser(user).observeForever(success -> {
            assertTrue(success);
        });

        verify(repository).updateUser(eq(user), any());
    }
}
