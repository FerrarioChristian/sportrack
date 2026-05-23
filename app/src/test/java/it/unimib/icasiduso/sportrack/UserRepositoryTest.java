package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;

import it.unimib.icasiduso.sportrack.data.repository.user.IUserRepository;
import it.unimib.icasiduso.sportrack.data.repository.user.UserRepository;
import it.unimib.icasiduso.sportrack.data.source.user.IUserDataSource;
import it.unimib.icasiduso.sportrack.model.User;

public class UserRepositoryTest {

    private UserRepository userRepository;
    private IUserDataSource.Auth authDataSource;
    private IUserDataSource.Remote userRemoteDataSource;

    @Before
    public void setUp() {
        authDataSource = mock(IUserDataSource.Auth.class);
        userRemoteDataSource = mock(IUserDataSource.Remote.class);
        userRepository = new UserRepository(authDataSource, userRemoteDataSource);
    }

    @Test
    public void getLoggedUser_callsAuthDataSource() {
        IUserRepository.UserAuthCallback callback = mock(IUserRepository.UserAuthCallback.class);
        userRepository.getLoggedUser(callback);
        verify(authDataSource).getLoggedUser(callback);
    }

    @Test
    public void getUserProfile_callsRemoteDataSource() {
        IUserRepository.UserDatabaseCallback callback = mock(IUserRepository.UserDatabaseCallback.class);
        userRepository.getUserProfile("token", callback);
        verify(userRemoteDataSource).getUserProfile(eq("token"), eq(callback));
    }

    @Test
    public void updateUser_callsRemoteDataSource() {
        User user = new User("name", "email", "token");
        IUserRepository.UserDatabaseCallback callback = mock(IUserRepository.UserDatabaseCallback.class);
        userRepository.updateUser(user, callback);
        verify(userRemoteDataSource).updateUser(eq(user), eq(callback));
    }

    @Test
    public void logout_callsAuthDataSource() {
        IUserRepository.UserLogoutCallback callback = mock(IUserRepository.UserLogoutCallback.class);
        userRepository.logout(callback);
        verify(authDataSource).logout(callback);
    }
}
