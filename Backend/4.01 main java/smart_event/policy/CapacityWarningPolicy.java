package smart_event.policy;

/** Decides when a venue counts as nearly full. */
public interface CapacityWarningPolicy {
    boolean isNearCapacity(int occupancy, int maximumCapacity);

    /** Warns once occupancy reaches this fraction of capacity, for example 0.9 for 90%. */
    static CapacityWarningPolicy percentage(double threshold) {
        return new PercentageWarning(threshold);
    }
}
