package smart_event.policy;

import smart_event.model.EntryMethod;
import smart_event.model.Event;
import smart_event.model.EventRegistration;
import smart_event.model.QRPass;

/** Checks the proof a guest presents at the entrance. Throws if entry must be refused. */
public interface EntryVerification {
    void verify(Event event, EventRegistration registration, QRPass presentedPass);

    static EntryVerification forMethod(EntryMethod method) {
        return switch (method) {
            case QR_CODE -> new QrPassVerification();
            case MANUAL -> new ManualVerification();
        };
    }
}
