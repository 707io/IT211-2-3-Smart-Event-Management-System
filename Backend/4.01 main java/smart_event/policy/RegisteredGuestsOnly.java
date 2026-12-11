package smart_event.policy;

import smart_event.model.Event;
import smart_event.model.EventRegistration;
import smart_event.model.RegisteredGuest;

final class RegisteredGuestsOnly implements GalleryAccessPolicy {
    @Override public boolean allows(Event event, RegisteredGuest guest, EventRegistration registration) {
        return registration != null && registration.getGuest().equals(guest)
                && registration.getEvent().equals(event) && registration.isValid();
    }
    @Override public boolean requiresRegistration() { return true; }
}
