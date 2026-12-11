package smart_event.app;

import smart_event.model.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class SmartEventApplication {
    public void runWorkflow() {
        // Fixed demo schedule: reproducible regardless of the current clock.
        LocalDate day = LocalDate.of(2026, 12, 1);
        Venue venue = new Venue("V1", "Gymnasium", "Sorsogon", 5);
        Event event = new Event("E1", "Tech Fest", day, LocalTime.of(9, 0),
                LocalTime.of(17, 0), venue, false, true, true);
        Administrator admin = new Administrator("A1", "admin", "admin@example.com",
                "Demo Admin", "demo-only-hash", true);
        EventStaff staff = new EventStaff("S1", "staff", "staff@example.com",
                "Demo Staff", "demo-only-hash", "Gate");
        admin.login("demo-only-hash");
        require(admin.canManageEvent(), admin, "manage events");
        event.openRegistration();
        System.out.println("\nEvent: " + event.getName() + " | " + day);
        RegisteredGuest guest = new RegisteredGuest("G1", "demo", "demo@example.com",
                "Demo Guest", "demo-only-hash", "ELIGIBLE");
        staff.login("demo-only-hash");
        guest.login("demo-only-hash");
        showPermissions(List.of(admin, staff, guest));
        EventRegistration registration = new EventRegistration("R1", event, guest,
                RegistrationStatus.REGISTERED);
        QRPass pass = new QRPass("P1", UUID.randomUUID().toString(), registration);
        registration.assignPass(pass);
        System.out.println("Registration: " + registration.getRegistrationStatus());
        System.out.println("QR pass issued: " + pass.getPassId());
        require(admin.canManageEvent(), admin, "start the event");
        event.startEvent();
        OccupancyMonitor monitor = new OccupancyMonitor(event, venue, null, 0.8);
        require(staff.canRecordAttendance(), staff, "record attendance");
        pass.requireValid(event);
        System.out.println("QR pass validated.");
        showOccupancy(monitor);
        monitor.checkIn(registration, day.atTime(10, 0));
        System.out.println("Guest checked in.");
        showOccupancy(monitor);
        require(guest.canCapturePhoto() && event.isCameraEnabled(), guest, "capture photos");
        Photo photo = new Photo("PH1", event, guest, day.atTime(10, 30), true);
        System.out.println("Photo captured by " + guest.getFullName() + ".");
        require(staff.canRecordAttendance(), staff, "record attendance");
        monitor.checkOut(registration, day.atTime(11, 0));
        System.out.println("Guest checked out.");
        showOccupancy(monitor);
        require(admin.canManageEvent(), admin, "close the event");
        event.closeEvent();
        PhotoModeration review = new PhotoModeration("M1", photo, guest,
                "Review before album", day.atTime(17, 5));
        review.approve(admin);
        FinalAlbum album = new FinalAlbum("AL1", event, List.of(photo));
        album.publish(admin);
        System.out.println("Final album: " + album.getPublishStatus());
        System.out.println("Event status: " + event.getStatus());
        System.out.println("Workflow completed.");
    }

    private void showPermissions(List<UserAccount> accounts) {
        System.out.println("\nRole permissions:");
        for (UserAccount account : accounts) {
            System.out.println("- " + account.getRoleName()
                    + " | manage event: " + account.canManageEvent()
                    + " | attendance: " + account.canRecordAttendance()
                    + " | camera: " + account.canCapturePhoto()
                    + " | publish album: " + account.canPublishAlbum());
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
