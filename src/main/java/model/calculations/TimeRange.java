package model.calculations;

/**
 * Represents a processing time interval with minimum and maximum bounds.
 */
public class TimeRange {
    private double minTime;
    private double maxTime;

    /**
     * Creates a new time range.
     *
     * @param minTime the minimum processing time
     * @param maxTime the maximum processing time
     */
    public TimeRange(double minTime, double maxTime) {
        this.minTime = minTime;
        this.maxTime = maxTime;
    }

    /**
     * Returns the minimum processing time.
     *
     * @return the minimum processing time
     */
    public double getMinTime() {
        return minTime;
    }

    /**
     * Returns the maximum processing time.
     *
     * @return the maximum processing time
     */
    public double getMaxTime() {
        return maxTime;
    }
}