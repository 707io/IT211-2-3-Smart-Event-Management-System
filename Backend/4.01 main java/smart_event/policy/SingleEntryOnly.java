package smart_event.policy;

final class SingleEntryOnly implements ReEntryPolicy {
    @Override public boolean allowsEntry(int previousVisits) { return previousVisits == 0; }
}
