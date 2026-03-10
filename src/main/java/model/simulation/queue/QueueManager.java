package model.simulation.queue;

import model.entity.Part;

/**
 * Interface for managing part queues in the simulation.
 * Defines basic queue operations for parts waiting at processing stations.
 */
public interface QueueManager {
    /**
     * Adds a part to the queue.
     *
     * @param part the part to enqueue
     */
    void enqueue(Part part);

    /**
     * Removes and returns the next part from the queue.
     *
     * @return the next part, or null if queue is empty
     */
    Part dequeue();

    /**
     * Returns the current size of the queue.
     *
     * @return the number of parts in the queue
     */
    int size();

    /**
     * Checks if the queue is empty.
     *
     * @return true if the queue is empty, false otherwise
     */
    boolean isEmpty();
}
