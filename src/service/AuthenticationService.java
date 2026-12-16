package service;

import model.UserSession;
import database.DataPersistence;
import java.util.Optional;

public class AuthenticationService {

    public Optional<UserSession.Role> validateUser(String userId, String password) {
        String checkUserId = userId.isEmpty() ? "guest" : userId;
        return DataPersistence.validateUser(checkUserId, password);
    }

    public boolean validatePassword(String password) {
        return password.length() >= 8 &&
                password.matches(".*[a-z].*") &&
                password.matches(".*[A-Z].*") &&
                password.matches(".*[0-9].*") &&
                password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
    }

    public boolean isValidAdminCredentials(String userId, String password) {
        return userId.equals("admin") && password.equals("admin");
    }
}
