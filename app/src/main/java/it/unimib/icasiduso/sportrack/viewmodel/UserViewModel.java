package it.unimib.icasiduso.sportrack.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import it.unimib.icasiduso.sportrack.data.repository.user.IUserRepository;
import it.unimib.icasiduso.sportrack.model.Result;
import it.unimib.icasiduso.sportrack.model.User;
import it.unimib.icasiduso.sportrack.utils.Constants;

public class UserViewModel extends ViewModel {
    private static final String TAG = UserViewModel.class.getSimpleName();

    private final IUserRepository userRepository;
    private final MutableLiveData<Result<User>> userMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<Result<String>> changePasswordMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<User> loggedUserLiveData = new MutableLiveData<>();
    private final MutableLiveData<User> userProfileLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateResultLiveData = new MutableLiveData<>();

    public UserViewModel(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LiveData<Result<User>> getUserMutableLiveData() {
        return userMutableLiveData;
    }

    public void getUserData(String email, String password, boolean isUserRegistered) {
        if (userMutableLiveData.getValue() instanceof Result.Error || userMutableLiveData.getValue() == null) {

            userRepository.getUser(email,
                    password,
                    isUserRegistered,
                    new IUserRepository.UserAuthCallback() {

                        @Override
                        public void onAuthSuccess(User user) {
                            userMutableLiveData.postValue(new Result.Success<>(user));
                        }

                        @Override
                        public void onAuthFailure(String message) {
                            userMutableLiveData.postValue(new Result.Error<>(message, null));
                        }
                    });
        }
    }

    public LiveData<User> getLoggedUser() {
        userRepository.getLoggedUser(new IUserRepository.UserAuthCallback() {
            @Override
            public void onAuthSuccess(User user) {
                loggedUserLiveData.postValue(user);
            }

            @Override
            public void onAuthFailure(String message) {
                loggedUserLiveData.postValue(null);
            }
        });
        return loggedUserLiveData;
    }

    public LiveData<User> getUserProfile(String idToken) {
        userRepository.getUserProfile(idToken, new IUserRepository.UserDatabaseCallback() {
            @Override
            public void onDatabaseSuccess(User user) {
                userProfileLiveData.postValue(user);
            }

            @Override
            public void onDatabaseFailure(String message) {
                userProfileLiveData.postValue(null);
            }
        });
        return userProfileLiveData;
    }

    public LiveData<Boolean> updateUser(User user) {
        userRepository.updateUser(user, new IUserRepository.UserDatabaseCallback() {
            @Override
            public void onDatabaseSuccess(User user) {
                updateResultLiveData.postValue(true);
            }

            @Override
            public void onDatabaseFailure(String message) {
                updateResultLiveData.postValue(false);
            }
        });
        return updateResultLiveData;
    }

    public boolean shouldShowInterview(User user) {
        if (user == null) return false;
        long lastInterview = user.getLastInterviewDate();
        if (lastInterview == 0) return true;
        
        long currentTime = System.currentTimeMillis();
        long diff = currentTime - lastInterview;
        long days = diff / Constants.MILLISECONDS_IN_DAY;
        
        return days >= Constants.INTERVIEW_THRESHOLD_DAYS;
    }

    public void clearUserMutableLiveData() {
        userMutableLiveData.postValue(null);
    }

    public MutableLiveData<Result<User>> logout() {
        userRepository.logout(() -> userMutableLiveData.postValue(null));
        return userMutableLiveData;
    }

    public MutableLiveData<Result<String>> changePassword(String newPassword) {

        userRepository.changePassword(newPassword, new IUserRepository.ChangePasswordCallback() {

            @Override
            public void onSuccess() {
                changePasswordMutableLiveData.postValue(new Result.Success<>(null));
            }

            @Override
            public void onFailure(String message) {
                changePasswordMutableLiveData.postValue(new Result.Error<>(message, null));
            }
        });
        return changePasswordMutableLiveData;
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final IUserRepository repository;

        public Factory(IUserRepository repository) {
            this.repository = repository;
        }

        @SuppressWarnings("unchecked")
        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(UserViewModel.class)) {
                return (T) new UserViewModel(repository);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
