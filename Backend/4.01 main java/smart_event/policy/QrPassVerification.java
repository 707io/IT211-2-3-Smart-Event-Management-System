package smart_event.policy;

import smart_event.model.Event;
import smart_event.model.EventRegistration;
import smart_event.model.QRPass;

final class QrPassVerification implements EntryVerification {
    @Override public void verify(Event event, EventRegistration registration, QRPass pass) {
        if (pass == null) throw new IllegalStateException("A QR pass is required for QR entry.");
        if (!pass.getRegistration().getRegistrationId().equals(registration.getRegistrationId())
                || registration.getQrPass() != pass)
            throw new IllegalStateException("QR pass does not belong to this registration.");
        pass.requireValid(event);
    }
}
