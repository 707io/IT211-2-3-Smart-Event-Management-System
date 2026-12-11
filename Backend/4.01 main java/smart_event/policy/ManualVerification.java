package smart_event.policy;

import smart_event.model.Event;
import smart_event.model.EventRegistration;
import smart_event.model.QRPass;

/** Staff verify the guest in person, so there is no pass to check. */
final class ManualVerification implements EntryVerification {
    @Override public void verify(Event event, EventRegistration registration, QRPass pass) { }
}
