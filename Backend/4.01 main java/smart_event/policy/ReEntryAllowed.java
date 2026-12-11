package smart_event.policy;

final class ReEntryAllowed implements ReEntryPolicy {
    @Override public boolean allowsEntry(int previousVisits) { return true; }
}
