package model.simulation;
/**
 * QueueModel manages the waiting line of parts for a machine,
 * tracking queued parts, FIFO order, and relevant statistics such as average wait time.
 */
import model.entity.Part;

import java.util.LinkedList;

public class QueueModel {
    // LinkedList is used to maintain the order of parts in the queue, allowing for efficient addition and removal of parts.
    private LinkedList<Part> queue = new LinkedList<>();

    // Method to add a part to the end of the queue.
    public void add(Part part) {
        queue.addLast(part);
    }

    // Method to remove and return the next part in line (the first part in the queue).
    public Part next() {
        if (queue.isEmpty()) return null;
        return queue.removeFirst();
    }

    // Method to get the current size of the queue.
    public int size() {
        return queue.size();
    }

    // Method to peek at the next part in line without removing it from the queue.
    public Part peek() {
        if (queue.isEmpty()) return null;
        return queue.getFirst();
    }
}