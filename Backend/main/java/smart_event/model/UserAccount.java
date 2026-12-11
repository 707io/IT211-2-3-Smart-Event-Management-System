package smart_event.model;

/**
 * Abstract base type for every account in the system.
 *
 * <p>Holds what all roles share: identity and profile fields, the password hash,
 * login state, and the login, logout, profile and password operations.
 *
 * <p>Role-specific data and rules belong in the subclasses. This class must not
 * refer to any particular subclass.
 */
public abstract class UserAccount {
    private final String userId;
    private String username;
    private String email;
    private String fullName;
    private String passwordHash;
    private boolean loggedIn;

    protected UserAccount(String userId, String username, String email,
                          String fullName, String passwordHash) {
        this.userId = requireText(userId, "userId");
        this.username = requireText(username, "username");
        this.email = requireText(email, "email");
        this.fullName = requireText(fullName, "fullName");
        this.passwordHash = requireText(passwordHash, "passwordHash");
        this.loggedIn = false;
    }

    // Role behavior: every subclass gives its own answer, so callers never check the type.
    public abstract String getRoleName();
    public abstract boolean canManageEvent();
    public abstract boolean canRecordAttendance();
    public abstract boolean canCapturePhoto();
    public abstract boolean canPublishAlbum();

    /** One call that works for every account; each answer comes from the subclass. */
    public String getAccessSummary() {
        return getRoleName()
                + " | manage event: " + canManageEvent()
                + " | attendance: " + canRecordAttendance()
                + " | camera: " + canCapturePhoto()
                + " | publish album: " + canPublishAlbum();
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public boolean isLoggedIn() { return loggedIn; }

    public void login(String passwordHashAttempt) {
        if (passwordHash.equals(passwordHashAttempt)) loggedIn = true;
        else throw new IllegalArgumentException("Invalid credentials.");
    }

    public void logout() { loggedIn = false; }

    public void updateProfile(String username, String email, String fullName) {
        String validUsername = requireText(username, "username");
        String validEmail = requireText(email, "email");
        String validName = requireText(fullName, "fullName");
        this.username = validUsername;
        this.email = validEmail;
        this.fullName = validName;
    }

    public void changePassword(String currentPasswordHash, String newPasswordHash) {
        if (!passwordHash.equals(currentPasswordHash))
            throw new IllegalArgumentException("Current password is incorrect.");
        passwordHash = requireText(newPasswordHash, "newPasswordHash");
    }

    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(field + " cannot be blank.");
        return value;
    }
}
