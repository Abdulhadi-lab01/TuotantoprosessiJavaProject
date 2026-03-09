package model.simulation.queue;

import model.entity.Part;
import model.simulation.SimulationClock;
import model.simulation.SimulationListener;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class HeatTreatmentQueueManager {

    private final Queue<Part> queue = new LinkedList<>();
    private final List<SimulationListener> listeners;

    public HeatTreatmentQueueManager(List<SimulationListener> listeners) {
        this.listeners = listeners;
    }

    private void log(String msg) {
        System.out.println(msg);
        double t = SimulationClock.getInstance().getTime();
        for (SimulationListener l : listeners) {
            l.onLogEvent(msg, t);
        }
    }

    public void enqueue(Part part) {
        log("HEAT_QUEUE IN: Part " + part.getId()
                + " entered HEAT queue at time " + SimulationClock.getInstance().getTime());
        queue.add(part);
    }

    public Part dequeue() {
        Part p = queue.poll();
        if (p != null) {
            log("HEAT_QUEUE OUT: Part " + p.getId()
                    + " left HEAT queue at time " + SimulationClock.getInstance().getTime());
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
