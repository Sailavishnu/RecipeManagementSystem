package service;

/**
 * Standalone unit tests for AuthenticationService (no external test framework required).
 */
public class AuthenticationServiceTest {

    public static void main(String[] args) {
        testPasswordPolicy();
        testAdminCredentials();
        System.out.println("AuthenticationServiceTest: ALL PASSED");
    }

    private static void testPasswordPolicy() {
        AuthenticationService auth = new AuthenticationService();
        if (auth.validatePassword(null)) {
            throw new AssertionError("Null password must fail policy");
        }
        if (auth.validatePassword("weak")) {
            throw new AssertionError("Short password must fail policy");
        }
        if (auth.validatePassword("NoSpecial1")) {
            throw new AssertionError("Password without special char must fail policy");
        }
        if (!auth.validatePassword("StrongPass@1")) {
            throw new AssertionError("Valid password should pass policy");
        }
    }

    private static void testAdminCredentials() {
        AuthenticationService auth = new AuthenticationService();
        if (!auth.isValidAdminCredentials("admin", "admin")) {
            throw new AssertionError("Default admin credentials should be accepted");
        }
        if (auth.isValidAdminCredentials("admin", "wrong")) {
            throw new AssertionError("Invalid admin password must be rejected");
        }
    }
}
