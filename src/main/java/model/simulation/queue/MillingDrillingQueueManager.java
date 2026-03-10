package model.simulation.queue;

import model.entity.Part;
import model.simulation.SimulationClock;
import model.simulation.SimulationListener;
import model.simulation.ProcessEngine;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Queue manager for milling and drilling operations.
 * Manages three internal queues:
 * - queue2: intermediate queue after lathe processing
 * - millingQueue: parts waiting for milling
 * - drillingQueue: parts waiting for drilling
 * Implements intelligent dispatching from queue2 to either milling or drilling based on machine availability.
 */
public class MillingDrillingQueueManager {

    private final Queue<Part> queue2 = new LinkedList<>();
    private final Queue<Part> millingQueue = new LinkedList<>();
    private final Queue<Part> drillingQueue = new LinkedList<>();

    private final List<SimulationListener> listeners;
    private final ProcessEngine engine;

    /**
     * Constructs a new MillingDrillingQueueManager.
     *
     * @param listeners list of simulation listeners to notify of queue events
     * @param engine the process engine to check machine availability
     */
    public MillingDrillingQueueManager(List<SimulationListener> listeners, ProcessEngine engine) {
        this.listeners = listeners;
        this.engine = engine;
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
     * Adds a part to queue2 after lathe processing.
     * Parts in queue2 wait to be dispatched to either milling or drilling.
     *
     * @param part the part coming from lathe
     */
    public void enqueueAfterLathe(Part part) {
        log("QUEUE2 IN: Part " + part.getId() + " entered Queue2 at time " +
                SimulationClock.getInstance().getTime());
        queue2.add(part);
    }

    /**
     * Attempts to dispatch a part from queue2 to either milling or drilling queue.
     * Dispatch logic:
     * - If queue2 is empty, nothing to do
     * - If milling or drilling queues have parts, wait
     * - If milling machine is free, dispatch to milling
     * - If drilling machine is free, dispatch to drilling
     * - If both are busy, wait
     */
    public void tryDispatch() {

        // If no parts in Queue2, nothing to do
        if (queue2.isEmpty()) return;

        // If parts exist in working queues, wait
        if (!millingQueue.isEmpty() || !drillingQueue.isEmpty()) {
            return;
        }

        Part p = queue2.peek(); // don't remove yet

        boolean millingFree = engine.isAnyMillingFree();
        boolean drillingFree = engine.isAnyDrillingFree();

        // If Milling is free, send there
        if (millingFree) {
            queue2.poll();
            log("QUEUE2 OUT: Part " + p.getId() + " left Queue2 at time " +
                    SimulationClock.getInstance().getTime());
            enqueueForMilling(p);
            return;
        }

        // If Drilling is free, send there
        if (drillingFree) {
            queue2.poll();
            log("QUEUE2 OUT: Part " + p.getId() + " left Queue2 at time " +
                    SimulationClock.getInstance().getTime());
            enqueueForDrilling(p);
            return;
        }

        // both are busy, wait
    }


    /**
     * Adds a part to the milling queue and logs the event.
     *
     * @param part the part to enqueue for milling
     */
    public void enqueueForMilling(Part part) {
        log("MD_MILL IN: Part " + part.getId() + " entered MILLING queue at time " +
                SimulationClock.getInstance().getTime());
        millingQueue.add(part);
    }

    /**
     * Removes and returns the next part from the milling queue.
     * Logs the event if a part is dequeued.
     *
     * @return the next part for milling, or null if queue is empty
     */
    public Part nextForMilling() {
        Part p = millingQueue.poll();
        if (p != null) {
            log("MD_MILL OUT: Part " + p.getId() + " left MILLING queue at time " +
                    SimulationClock.getInstance().getTime());
        }
        return p;
    }

    /**
     * Checks if there are parts waiting for milling.
     *
     * @return true if milling queue has parts, false otherwise
     */
    public boolean hasForMilling() {
        return !millingQueue.isEmpty();
    }

    /**
     * Adds a part to the drilling queue and logs the event.
     *
     * @param part the part to enqueue for drilling
     */
    public void enqueueForDrilling(Part part) {
        log("MD_DRILL IN: Part " + part.getId() + " entered DRILLING queue at time " +
                SimulationClock.getInstance().getTime());
        drillingQueue.add(part);
    }

    /**
     * Removes and returns the next part from the drilling queue.
     * Logs the event if a part is dequeued.
     *
     * @return the next part for drilling, or null if queue is empty
     */
    public Part nextForDrilling() {
        Part p = drillingQueue.poll();
        if (p != null) {
            log("MD_DRILL OUT: Part " + p.getId() + " left DRILLING queue at time " +
                    SimulationClock.getInstance().getTime());
        }
        return p;
    }

    /**
     * Checks if there are parts waiting for drilling.
     *
     * @return true if drilling queue has parts, false otherwise
     */
    public boolean hasForDrilling() {
        return !drillingQueue.isEmpty();
    }

    /**
     * Checks if all three queues (queue2, milling, drilling) are empty.
     *
     * @return true if all queues are empty, false otherwise
     */
    public boolean isEmpty() {
        return queue2.isEmpty() && millingQueue.isEmpty() && drillingQueue.isEmpty();
    }
}
