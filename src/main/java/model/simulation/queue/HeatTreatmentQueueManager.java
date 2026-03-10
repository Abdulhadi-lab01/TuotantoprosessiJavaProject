package model.simulation.queue;

import model.entity.Part;
import model.simulation.SimulationClock;
import model.simulation.SimulationListener;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Queue manager for the heat treatment processing station.
 * Manages the queue of parts waiting for batch heat treatment operations.
 * Logs all queue events for simulation tracking.
 */
public class HeatTreatmentQueueManager {

    private final Queue<Part> queue = new LinkedList<>();
    private final List<SimulationListener> listeners;

    /**
     * Constructs a new HeatTreatmentQueueManager.
     *
     * @param listeners list of simulation listeners to notify of queue events
     */
    public HeatTreatmentQueueManager(List<SimulationListener> listeners) {
        this.listeners = listeners;
    }

    /**
     * Logs a message to the console and notifies all simulation listeners.
     *
     * @param msg the message to log
     */
    private void log(String msg) {
        System.out.println(msg);
        double t = SimulationClock.getInstance().getTime();
        for (SimulationListener l : listeners) {
            l.onLogEvent(msg, t);
        }
    }

    /**
     * Adds a part to the heat treatment queue and logs the event.
     *
     * @param part the part to enqueue
     */
    public void enqueue(Part part) {
        log("HEAT_QUEUE IN: Part " + part.getId()
                + " entered HEAT queue at time " + SimulationClock.getInstance().getTime());
        queue.add(part);
    }

    /**
     * Removes and returns the next part from the heat treatment queue.
     * Logs the event if a part is dequeued.
     *
     * @return the next part, or null if queue is empty
     */
    public Part dequeue() {
        Part p = queue.poll();
        if (p != null) {
            log("HEAT_QUEUE OUT: Part " + p.getId()
                    + " left HEAT queue at time " + SimulationClock.getInstance().getTime());
        }
        return p;
    }

    /**
     * Checks if the heat treatment queue is empty.
     *
     * @return true if the queue is empty, false otherwise
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    /**
     * Returns the current size of the heat treatment queue.
     *
     * @return the number of parts waiting in the queue
     */
    public int size() {
        return queue.size();
    }
}
