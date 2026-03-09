package model.simulation.queue;

import model.entity.Part;
import model.simulation.SimulationClock;
import model.simulation.SimulationListener;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class LatheQueueManager implements QueueManager {

    private final Queue<Part> queue = new LinkedList<>();
    private final List<SimulationListener> listeners;

    public LatheQueueManager(List<SimulationListener> listeners) {
        this.listeners = listeners;
    }

    private void log(String msg) {
        System.out.println(msg);
        double t = SimulationClock.getInstance().getTime();
        for (SimulationListener l : listeners) {
            l.onLogEvent(msg, t);
        }
    }

    @Override
    public void enqueue(Part part) {
        log("LATHE_QUEUE IN: Part " + part.getId()
                + " entered LATHE queue at time " + SimulationClock.getInstance().getTime());
        queue.add(part);
    }

    @Override
    public Part dequeue() {
        Part p = queue.poll();
        if (p != null) {
            log("LATHE_QUEUE OUT: Part " + p.getId()
                    + " left LATHE queue at time " + SimulationClock.getInstance().getTime());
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
