package smart_event.policy;

/** Decides whether a guest may enter an event again. */
public interface ReEntryPolicy {
    boolean allowsEntry(int previousVisits);

    static ReEntryPolicy of(boolean reEntryAllowed) {
        return reEntryAllowed ? new ReEntryAllowed() : new SingleEntryOnly();
    }
}
