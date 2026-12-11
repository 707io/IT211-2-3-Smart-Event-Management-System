package smart_event.app;

import smart_event.model.*;
import smart_event.policy.NotificationSender;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/** Runs the demo in the order of the operational scenario: Plan, Identify, Count, Capture, Compile. */
public class SmartEventApplication {
    // Fixed demo schedule: reproducible regardless of the current clock.
    private final LocalDate day = LocalDate.of(2026, 12, 1);
    private final Venue venue = new Venue("V1", "Gymnasium", "Sorsogon", 500);
    private final Event event = new Event("E1", "Campus Technology Conference", day,
            LocalTime.of(9, 0), LocalTime.of(17, 0), venue, false, true, true);
    private final Administrator admin = new Administrator("A1", "mira", "mira@example.com",
            "Mira", "demo-only-hash", true);
    private final EventStaff staff = new EventStaff("S1", "leon", "leon@example.com",
            "Leon", "demo-only-hash", "Gate");
    private final RegisteredGuest guest = new RegisteredGuest("G1", "bea", "bea@example.com",
            "Bea", "demo-only-hash", "ELIGIBLE");
    private final AuditLog auditLog = new AuditLog();

    private EventRegistration registration;
    private QRPass pass;
    private OccupancyMonitor monitor;
    private PhotoGallery gallery;
    private Photo photo;

    public void runWorkflow() {
        plan();
        identify();
        count();
        capture();
        compile();
        System.out.println("Workflow completed.");
    }

    private void plan() {
        System.out.println("\n[1. PLAN]");
        admin.login("demo-only-hash");
        staff.login("demo-only-hash");
        guest.login("demo-only-hash");
        require(admin.canManageEvent(), admin, "manage events");
        event.openRegistration();
        System.out.println("Event: " + event.getName() + " | " + day);
        showPermissions(List.of(admin, staff, guest));
        registration = new EventRegistration("R1", event, guest, RegistrationStatus.REGISTERED);
        pass = new QRPass("P1", UUID.randomUUID().toString(), registration);
        registration.assignPass(pass);
        System.out.println("Registration: " + registration.getRegistrationStatus());
        System.out.println("QR pass issued: " + pass.getPassId());
    }

    private void identify() {
        System.out.println("\n[2. IDENTIFY]");
        require(admin.canManageEvent(), admin, "start the event");
        event.startEvent();
        monitor = new OccupancyMonitor(event, venue, null, 0.9);
        require(staff.canRecordAttendance(), staff, "record attendance");
        monitor.checkIn(registration, EntryMethod.QR_CODE, pass, day.atTime(10, 0));
        System.out.println("QR pass validated. Guest checked in.");
        try {
            monitor.checkIn(registration, EntryMethod.QR_CODE, pass, day.atTime(10, 1));
        } catch (IllegalStateException duplicate) {
            System.out.println("Second scan rejected: " + duplicate.getMessage());
        }
    }

    private void count() {
        System.out.println("\n[3. COUNT]");
        showOccupancy(monitor);
        System.out.println("Near capacity: " + monitor.isNearCapacity());
    }

    private void capture() {
        System.out.println("\n[4. CAPTURE]");
        require(guest.canCapturePhoto() && event.acceptsNewPhotos(), guest, "capture photos");
        photo = new Photo("PH1", event, guest, day.atTime(10, 30), true);
        PhotoModeration review = new PhotoModeration("M1", photo, guest,
                "Review before publishing", day.atTime(10, 35));
        review.approve(admin);
        auditLog.recordAction(admin, "PHOTO_APPROVED", "Approved photo PH1", "Passed review");
        gallery = new PhotoGallery(event, List.of(photo), true);
        System.out.println("Photo captured by " + guest.getFullName() + " and published.");
        System.out.println("Guest gallery access: " + gallery.checkAccess(guest, registration));
    }

    private void compile() {
        System.out.println("\n[5. COMPILE]");
        require(staff.canRecordAttendance(), staff, "record attendance");
        monitor.checkOut(registration, day.atTime(16, 0));
        showOccupancy(monitor);
        require(admin.canManageEvent(), admin, "close the event");
        event.closeEvent();
        System.out.println("Event status: " + event.getStatus());
        FinalAlbum album = new FinalAlbum("AL1", event, gallery.listPublishedPhotos());
        album.publish(admin);
        auditLog.recordAction(admin, "ALBUM_PUBLISHED", "Published album AL1", "Event ended");
        System.out.println("Final album: " + album.getPublishStatus()
                + " (" + album.preview().size() + " photo)");
        Notification notice = new Notification("N1", guest, "The final album is ready.",
                NotificationChannel.IN_APP);
        notice.deliver(NotificationSender.inApp());
        System.out.println("Notification: " + notice.getDeliveryStatus());
        EventReport report = new EventReport("RP1", event, day.atTime(17, 30), 1, 1, 1, 1);
        System.out.println(report.generate());
        System.out.println("Audit entries: " + auditLog.getEntries().size());
    }

    private void showPermissions(List<UserAccount> accounts) {
        System.out.println("\nRole permissions:");
        for (UserAccount account : accounts) {
            System.out.println("- " + account.getAccessSummary());
        }
        System.out.println();
    }

    private void require(boolean allowed, UserAccount account, String action) {
        if (!account.isLoggedIn() || !allowed)
            throw new SecurityException(account.getRoleName() + " is not allowed to " + action + ".");
    }

    private void showOccupancy(OccupancyMonitor monitor) {
        System.out.println("Occupancy: " + monitor.getCurrentOccupancy()
                + " / " + monitor.getVenue().getMaximumCapacity()
                + " | Remaining: " + monitor.getRemainingPlaces());
    }
}
