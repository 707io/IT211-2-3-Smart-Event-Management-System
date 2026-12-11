package smart_event.policy;

final class PercentageWarning implements CapacityWarningPolicy {
    private final double threshold;

    PercentageWarning(double threshold) {
        if (!Double.isFinite(threshold) || threshold <= 0 || threshold > 1)
            throw new IllegalArgumentException("warningThreshold must be a finite number between 0 and 1.");
        this.threshold = threshold;
    }

    @Override public boolean isNearCapacity(int occupancy, int maximumCapacity) {
        return occupancy >= Math.ceil(maximumCapacity * threshold);
    }
}
