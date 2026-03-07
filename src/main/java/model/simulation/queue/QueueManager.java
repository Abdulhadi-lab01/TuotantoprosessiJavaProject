package model.simulation.queue;

import model.entity.Part;

public interface QueueManager {
    void enqueue(Part part);
    Part dequeue();
    int size();
    boolean isEmpty();
}
