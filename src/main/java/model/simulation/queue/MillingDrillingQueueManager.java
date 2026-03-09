package model.simulation.queue;

import model.entity.Part;
import model.simulation.SimulationClock;
import model.simulation.SimulationListener;
import model.simulation.ProcessEngine;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class MillingDrillingQueueManager {

    private final Queue<Part> queue2 = new LinkedList<>();
    private final Queue<Part> millingQueue = new LinkedList<>();
    private final Queue<Part> drillingQueue = new LinkedList<>();

    private final List<SimulationListener> listeners;
    private final ProcessEngine engine;

    public MillingDrillingQueueManager(List<SimulationListener> listeners, ProcessEngine engine) {
        this.listeners = listeners;
        this.engine = engine;
    }

    private void log(String msg) {
        System.out.println(msg);
        double t = SimulationClock.getInstance().getTime();
        for (SimulationListener l : listeners) {
            l.onLogEvent(msg, t);
        }
    }

    // === LATHE → QUEUE2 ===
    public void enqueueAfterLathe(Part part) {
        log("QUEUE2 IN: Part " + part.getId() + " entered Queue2 at time " +
                SimulationClock.getInstance().getTime());
        queue2.add(part);
    }

    // === Попытка отправить деталь из Queue2 в Milling/Drilling ===
    public void tryDispatch() {

        // Если нет деталей в Queue2 — нечего делать
        if (queue2.isEmpty()) return;

        // Если есть детали в рабочих очередях — ждем
        if (!millingQueue.isEmpty() || !drillingQueue.isEmpty()) {
            return;
        }

        Part p = queue2.peek(); // пока не удаляем

        boolean millingFree = engine.isAnyMillingFree();
        boolean drillingFree = engine.isAnyDrillingFree();

        // Если Milling свободен — отправляем туда
        if (millingFree) {
            queue2.poll();
            log("QUEUE2 OUT: Part " + p.getId() + " left Queue2 at time " +
                    SimulationClock.getInstance().getTime());
            enqueueForMilling(p);
            return;
        }

        // Если Drilling свободен — отправляем туда
        if (drillingFree) {
            queue2.poll();
            log("QUEUE2 OUT: Part " + p.getId() + " left Queue2 at time " +
                    SimulationClock.getInstance().getTime());
            enqueueForDrilling(p);
            return;
        }

        // оба заняты → ждем
    }


    // === MILLING ===
    public void enqueueForMilling(Part part) {
        log("MD_MILL IN: Part " + part.getId() + " entered MILLING queue at time " +
                SimulationClock.getInstance().getTime());
        millingQueue.add(part);
    }

    public Part nextForMilling() {
        Part p = millingQueue.poll();
        if (p != null) {
            log("MD_MILL OUT: Part " + p.getId() + " left MILLING queue at time " +
                    SimulationClock.getInstance().getTime());
        }
        return p;
    }

    public boolean hasForMilling() {
        return !millingQueue.isEmpty();
    }

    // === DRILLING ===
    public void enqueueForDrilling(Part part) {
        log("MD_DRILL IN: Part " + part.getId() + " entered DRILLING queue at time " +
                SimulationClock.getInstance().getTime());
        drillingQueue.add(part);
    }

    public Part nextForDrilling() {
        Part p = drillingQueue.poll();
        if (p != null) {
            log("MD_DRILL OUT: Part " + p.getId() + " left DRILLING queue at time " +
                    SimulationClock.getInstance().getTime());
        }
        return p;
    }

    public boolean hasForDrilling() {
        return !drillingQueue.isEmpty();
    }

    public boolean isEmpty() {
        return queue2.isEmpty() && millingQueue.isEmpty() && drillingQueue.isEmpty();
    }
}
