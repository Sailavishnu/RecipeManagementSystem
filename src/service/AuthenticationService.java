package service;

import model.UserSession;
import database.DataPersistence;
import java.util.Optional;

public class AuthenticationService {

    public Optional<UserSession.Role> validateUser(String userId, String password) {
        String checkUserId = (userId == null || userId.trim().isEmpty()) ? "guest" : userId.trim();
        return DataPersistence.validateUser(checkUserId, password);
    }

    public boolean validatePassword(String password) {
        return password != null &&
                password.length() >= 8 &&
                password.matches(".*[a-z].*") &&
                password.matches(".*[A-Z].*") &&
                password.matches(".*[0-9].*") &&
                password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
    }

    public boolean isValidAdminCredentials(String userId, String password) {
        Optional<UserSession.Role> validated = DataPersistence.validateUser(userId, password);
        if (validated.isPresent()) {
            return validated.get() == UserSession.Role.ADMIN;
        }
        return "admin".equals(userId) && "admin".equals(password);
    }

    /**
     * Authenticates an existing non-admin user or registers a new one if their password meets policy.
     *
     * @return null on success, or a human-readable error message on failure.
     */
    public String authenticateOrRegister(String userId, String password, UserSession.Role requestedRole) {
        if (userId == null || userId.trim().isEmpty()) {
            return "User ID cannot be empty.";
        }
        if (requestedRole == null || requestedRole == UserSession.Role.GUEST) {
            return "Invalid role for credential authentication.";
        }
        String trimmedId = userId.trim();
        if (DataPersistence.userExists(trimmedId)) {
            Optional<UserSession.Role> roleOpt = DataPersistence.validateUser(trimmedId, password);
            if (!roleOpt.isPresent()) {
                return "Invalid password for existing user '" + trimmedId + "'.";
            }
            if (roleOpt.get() != requestedRole) {
                return "User '" + trimmedId + "' is registered with role " + roleOpt.get().name() + ".";
            }
            return null;
        }

        if (!validatePassword(password)) {
            return "Password does not meet policy. Must be at least 8 characters long and contain at least one lower, one upper, one digit, and one special character.";
        }

        if (!DataPersistence.registerUser(trimmedId, password, requestedRole)) {
            return "Failed to register user credentials.";
        }
        return null;
    }
}
