package smart_event;

import smart_event.model.*;
import smart_event.policy.*;

/** Task 4.01: each rule works through its interface and can be swapped. */
public class PolicyTest {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + name);
    }

    public static void main(String[] args) {
        check("re-entry allowed", ReEntryPolicy.of(true).allowsEntry(3));
        check("single entry blocks a second visit", !ReEntryPolicy.of(false).allowsEntry(1));
        check("90% warning starts at 450 of 500",
                CapacityWarningPolicy.percentage(0.9).isNearCapacity(450, 500)
                && !CapacityWarningPolicy.percentage(0.9).isNearCapacity(449, 500));
        check("gallery rules differ",
                GalleryAccessPolicy.of(false).allows(null, null, null)
                && !GalleryAccessPolicy.of(true).allows(null, null, null));
        RegisteredGuest guest = new RegisteredGuest("G1", "g", "g@mail.com", "Guest", "hash", "ELIGIBLE");
        Notification notice = new Notification("N1", guest, "Hello", NotificationChannel.EMAIL);
        notice.deliver(n -> false);
        check("a new sender can be plugged in (failure)", notice.getDeliveryStatus() == DeliveryStatus.FAILED);
        notice.retry();
        notice.deliver(n -> true);
        check("a new sender can be plugged in (success)", notice.getDeliveryStatus() == DeliveryStatus.SENT);
        Venue venue = new Venue("V1", "Hall", "Sorsogon", 1);
        java.time.LocalDate day = java.time.LocalDate.of(2026, 12, 1);
        Event event = new Event("E1", "Fest", day, java.time.LocalTime.of(9, 0),
                java.time.LocalTime.of(17, 0), venue, false, true, true);
        event.startEvent();
        OccupancyMonitor monitor = new OccupancyMonitor(event, venue, null, 0.9);
        java.util.List<Thread> scans = new java.util.ArrayList<>();
        for (int i = 0; i < 50; i++) {
            RegisteredGuest g = new RegisteredGuest("T" + i, "t", "t@mail.com", "T", "hash", "ELIGIBLE");
            EventRegistration r = new EventRegistration("R" + i, event, g, RegistrationStatus.REGISTERED);
            scans.add(new Thread(() -> {
                try { monitor.checkIn(r, day.atTime(10, 0)); } catch (IllegalStateException full) { }
            }));
        }
        scans.forEach(Thread::start);
        for (Thread scan : scans) {
            try { scan.join(); } catch (InterruptedException e) { throw new AssertionError(e); }
        }
        check("simultaneous scans take only the last place once", monitor.getCurrentOccupancy() == 1);

        Photo photo = new Photo("PH1", event, guest, day.atTime(10, 0), true);
        photo.publish();
        FinalAlbum album = new FinalAlbum("AL1", event, java.util.List.of(photo));
        photo.remove();
        check("removed photo leaves the album", album.preview().isEmpty());
        check("camera works while the event is open", event.acceptsNewPhotos());
        event.closeEvent();
        check("no new photos after closing", !event.acceptsNewPhotos());
        System.out.println("Passed: " + passed + ", Failed: " + failed);
        if (failed != 0) System.exit(1);
    }
}
