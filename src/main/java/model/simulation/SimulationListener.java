package model.simulation;

import model.entity.Machine;
import model.entity.Part;

/**
 * Interface for listening to simulation events.
 * Allows UI and logging components to be notified of simulation progress.
 */
public interface SimulationListener {

    /**
     * Called when a part arrives in the simulation.
     *
     * @param part the part that arrived
     * @param machine the machine where the part arrived (may be null)
     * @param time the simulation time when the part arrived
     */
    void onPartArrived(Part part, Machine machine, double time);

    /**
     * Called when a part finishes processing at a machine.
     *
     * @param part the part that finished
     * @param machine the machine that processed the part
     * @param time the simulation time when processing finished
     */
    void onPartFinished(Part part, Machine machine, double time);

    /**
     * Called when a log event occurs during simulation.
     *
     * @param message the log message
     * @param time the simulation time when the event occurred
     */
    void onLogEvent(String message, double time);
}
