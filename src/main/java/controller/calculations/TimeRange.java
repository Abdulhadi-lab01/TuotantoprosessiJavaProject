package controller.calculations;

public class TimeRange {
    private double minTime;
    private double maxTime;

    public TimeRange(double minTime, double maxTime) {
        this.minTime = minTime;
        this.maxTime = maxTime;
    }

    public double getMinTime() {
        return minTime;
    }

    public double getMaxTime() {
        return maxTime;
    }
}