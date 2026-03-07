package model.simulation.queue;

import model.entity.Part;
import model.simulation.SimulationClock;

import java.util.LinkedList;
import java.util.Queue;

public class LatheQueueManager implements QueueManager {
    private final Queue<Part> queue = new LinkedList<>();

    @Override
    public void enqueue(Part part) {
        System.out.println(
                "LATHE_QUEUE IN: Part " + part.getId() +
                        " entered LATHE queue at time " + SimulationClock.getInstance().getTime()
        );
        queue.add(part);
    }

    @Override
    public Part dequeue() {
        Part p = queue.poll();
        if (p != null) {
            System.out.println(
                    "LATHE_QUEUE OUT: Part " + p.getId() +
                            " left LATHE queue at time " + SimulationClock.getInstance().getTime()
            );
        }
        return p;
    }

    @Override
    public int size() {
        return queue.size();
    }

    @Override
    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
