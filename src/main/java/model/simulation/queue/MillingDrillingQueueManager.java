package model.simulation.queue;

import model.entity.Part;
import model.simulation.SimulationClock;

import java.util.LinkedList;
import java.util.Queue;

public class MillingDrillingQueueManager {

    private final Queue<Part> millingQueue = new LinkedList<>();
    private final Queue<Part> drillingQueue = new LinkedList<>();

    // === ПОСЛЕ ТОКАРКИ ===
    public void enqueueAfterLathe(Part part, boolean millingFree) {
        if (millingFree) {
            enqueueForMilling(part);
        } else {
            enqueueForDrilling(part);
        }
    }

    // === ПОСЛЕ ФРЕЗЕРОВКИ ===
    public void enqueueAfterMilling(Part part) {
        // Milling выполнена → теперь обязательно Drilling
        enqueueForDrilling(part);
    }

    // === ПОСЛЕ СВЕРЛЕНИЯ ===
    public void enqueueAfterDrilling(Part part) {
        // Drilling выполнена → теперь обязательно Milling
        enqueueForMilling(part);
    }

    // === MILLING ===
    public void enqueueForMilling(Part part) {
        System.out.println("MD_MILL IN: Part " + part.getId()
                + " entered MILLING queue at time " + SimulationClock.getInstance().getTime());
        millingQueue.add(part);
    }

    public Part nextForMilling() {
        Part p = millingQueue.poll();
        if (p != null) {
            System.out.println("MD_MILL OUT: Part " + p.getId()
                    + " left MILLING queue at time " + SimulationClock.getInstance().getTime());
        }
        return p;
    }

    public boolean hasForMilling() {
        return !millingQueue.isEmpty();
    }

    // === DRILLING ===
    public void enqueueForDrilling(Part part) {
        System.out.println("MD_DRILL IN: Part " + part.getId()
                + " entered DRILLING queue at time " + SimulationClock.getInstance().getTime());
        drillingQueue.add(part);
    }

    public Part nextForDrilling() {
        Part p = drillingQueue.poll();
        if (p != null) {
            System.out.println("MD_DRILL OUT: Part " + p.getId()
                    + " left DRILLING queue at time " + SimulationClock.getInstance().getTime());
        }
        return p;
    }

    public boolean hasForDrilling() {
        return !drillingQueue.isEmpty();
    }

    public boolean isEmpty() {
        return millingQueue.isEmpty() && drillingQueue.isEmpty();
    }
}
