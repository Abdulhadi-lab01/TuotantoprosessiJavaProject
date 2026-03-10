package model.simulation;

/**
 * SimulationClock maintains and advances the simulation time.
 * Supports discrete-event simulation by providing the current time
 * and enabling control over simulation speed and step-by-step execution.
 * Implements the Singleton pattern to ensure a single global clock.
 */
public class SimulationClock {
    private double time;
    private static final SimulationClock instance = new SimulationClock();

    /**
     * Private constructor to enforce singleton pattern.
     */
    private SimulationClock() {
        time = 0;
    }

    /**
     * Gets the singleton instance of the simulation clock.
     *
     * @return the SimulationClock instance
     */
    public static SimulationClock getInstance() {
        return instance;
    }

    /**
     * Sets the current simulation time.
     *
     * @param time the new simulation time
     */
    public synchronized void setTime(double time) {
        this.time = time;
    }

    /**
     * Gets the current simulation time.
     *
     * @return the current time
     */
    public synchronized double getTime() {
        return time;
    }

    /**
     * Advances the simulation time by a given amount.
     *
     * @param dt the time increment
     */
    public synchronized void advance(double dt) {
        this.time += dt;
    }

    /**
     * Resets the simulation time to zero.
     */
    public synchronized void reset() {
        this.time = 0;
    }
}