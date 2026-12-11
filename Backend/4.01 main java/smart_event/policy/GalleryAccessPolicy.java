package smart_event.policy;

import smart_event.model.Event;
import smart_event.model.EventRegistration;
import smart_event.model.RegisteredGuest;

/** Decides which guests may open an event gallery. */
public interface GalleryAccessPolicy {
    boolean allows(Event event, RegisteredGuest guest, EventRegistration registration);
    boolean requiresRegistration();

    static GalleryAccessPolicy of(boolean requiresRegistration) {
        return requiresRegistration ? new RegisteredGuestsOnly() : new AnyGuest();
    }
}
