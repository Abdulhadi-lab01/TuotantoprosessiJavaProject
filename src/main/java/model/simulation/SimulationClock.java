package model.simulation;

/**
 * SimulationClock maintains and advances the model.simulation time,
 * supporting discrete-event model.simulation by providing the current time
 * and enabling control over model.simulation speed and step-by-step execution.
 */

public class SimulationClock {
    private double time;
    private static final SimulationClock instance = new SimulationClock();

    private SimulationClock() {
        time = 0;
    }

    public static SimulationClock getInstance() {
        return instance;
    }

    public synchronized void setTime(double time) {
        this.time = time;
    }

    public synchronized double getTime() {
        return time;
    }

    public synchronized void advance(double dt) {
        this.time += dt;
    }

    public synchronized void reset() {
        this.time = 0;
    }
}