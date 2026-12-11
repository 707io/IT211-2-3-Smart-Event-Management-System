package smart_event.policy;

import smart_event.model.Event;
import smart_event.model.EventRegistration;
import smart_event.model.RegisteredGuest;

final class AnyGuest implements GalleryAccessPolicy {
    @Override public boolean allows(Event event, RegisteredGuest guest, EventRegistration registration) {
        return true;
    }
    @Override public boolean requiresRegistration() { return false; }
}
