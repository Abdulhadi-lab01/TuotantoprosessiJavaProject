package model.simulation.queue;

import model.entity.Part;
import model.simulation.SimulationClock;
import model.simulation.SimulationListener;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Queue manager for the lathe processing station.
 * Manages the queue of parts waiting for lathe operations.
 * Logs all queue events for simulation tracking.
 */
public class LatheQueueManager implements QueueManager {

    private final Queue<Part> queue = new LinkedList<>();
    private final List<SimulationListener> listeners;

    /**
     * Constructs a new LatheQueueManager.
     *
     * @param listeners list of simulation listeners to notify of queue events
     */
    public LatheQueueManager(List<SimulationListener> listeners) {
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
     * Adds a part to the lathe queue and logs the event.
     *
     * @param part the part to enqueue
     */
    @Override
    public void enqueue(Part part) {
        log("LATHE_QUEUE IN: Part " + part.getId()
                + " entered LATHE queue at time " + SimulationClock.getInstance().getTime());
        queue.add(part);
    }

    /**
     * Removes and returns the next part from the lathe queue.
     * Logs the event if a part is dequeued.
     *
     * @return the next part, or null if queue is empty
     */
    @Override
    public Part dequeue() {
        Part p = queue.poll();
        if (p != null) {
            log("LATHE_QUEUE OUT: Part " + p.getId()
                    + " left LATHE queue at time " + SimulationClock.getInstance().getTime());
        }
        return p;
    }

    /**
     * Returns the current size of the lathe queue.
     *
     * @return the number of parts waiting in the queue
     */
    @Override
    public int size() {
        return queue.size();
    }

    /**
     * Checks if the lathe queue is empty.
     *
     * @return true if the queue is empty, false otherwise
     */
    @Override
    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
