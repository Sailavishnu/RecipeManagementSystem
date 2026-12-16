package model;

public class UserSession {
    public enum Role {
        ADMIN, HEALTH_ADVISOR, NORMAL_USER, GUEST
    }

    private Role currentRole = Role.GUEST;
    private boolean isLoggedIn = false;
    private String userId;
    private String mobileNo;

    public void login(Role role, String userId, String mobileNo) {
        this.currentRole = role;
        this.isLoggedIn = true;
        this.userId = userId;
        this.mobileNo = mobileNo;
    }

    public void logout() {
        this.currentRole = Role.GUEST;
        this.isLoggedIn = false;
        this.userId = null;
        this.mobileNo = null;
    }

    public String getUserId() {
        return userId;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public Role getCurrentRole() {
        return currentRole;
    }

    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    public boolean canManageRecipes() {
        return currentRole == Role.ADMIN || currentRole == Role.HEALTH_ADVISOR;
    }

    public boolean canAccessProfile() {
        return isLoggedIn;
    }
}
