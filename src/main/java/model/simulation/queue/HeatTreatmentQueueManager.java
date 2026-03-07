package model.simulation.queue;

import model.entity.Part;
import model.simulation.SimulationClock;

import java.util.LinkedList;
import java.util.Queue;

public class HeatTreatmentQueueManager {

    private final Queue<Part> queue = new LinkedList<>();

    public void enqueue(Part part) {
        System.out.println(
                "HEAT_QUEUE IN: Part " + part.getId() +
                        " entered HEAT queue at time " + SimulationClock.getInstance().getTime()
        );
        queue.add(part);
    }

    public Part dequeue() {
        Part p = queue.poll();
        if (p != null) {
            System.out.println(
                    "HEAT_QUEUE OUT: Part " + p.getId() +
                            " left HEAT queue at time " + SimulationClock.getInstance().getTime()
            );
        }
        return p;
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }
}
