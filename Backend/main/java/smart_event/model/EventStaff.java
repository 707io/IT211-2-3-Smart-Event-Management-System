package smart_event.model;

/** User role responsible for event operations and attendance. */
public class EventStaff extends UserAccount {
    private String eventRole;

    public EventStaff(String userId, String username, String email, String fullName,
                      String passwordHash, String eventRole) {
        super(userId, username, email, fullName, passwordHash);
        this.eventRole = requireText(eventRole, "eventRole");
    }

    @Override public String getRoleName() { return "Event Staff"; }
    @Override public boolean canManageEvent() { return false; }
    @Override public boolean canRecordAttendance() { return true; }
    @Override public boolean canCapturePhoto() { return false; }
    @Override public boolean canPublishAlbum() { return false; }

    public String getEventRole() { return eventRole; }
    public void changeEventRole(String eventRole) {
        this.eventRole = requireText(eventRole, "eventRole");
    }
}
