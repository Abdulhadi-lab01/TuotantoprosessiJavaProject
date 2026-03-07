package model.simulation.queue;

import model.entity.Part;
import model.simulation.SimulationClock;

import java.util.LinkedList;
import java.util.Queue;

public class MillingDrillingQueueManager {

    private final Queue<Part> common = new LinkedList<>();
    private final Queue<Part> needMilling = new LinkedList<>();
    private final Queue<Part> needDrilling = new LinkedList<>();

    public void enqueueFromLathe(Part part) {
        System.out.println("MD_COMMON IN: Part " + part.getId()
                + " entered common MD queue at time " + SimulationClock.getInstance().getTime());
        common.add(part);
    }

    public void enqueueNeedMilling(Part part) {
        System.out.println("MD_NEED_MILLING IN: Part " + part.getId()
                + " entered needMilling queue at time " + SimulationClock.getInstance().getTime());
        needMilling.add(part);
    }

    public void enqueueNeedDrilling(Part part) {
        System.out.println("MD_NEED_DRILLING IN: Part " + part.getId()
                + " entered needDrilling queue at time " + SimulationClock.getInstance().getTime());
        needDrilling.add(part);
    }

    public boolean hasForMilling() {
        return !needMilling.isEmpty() || !common.isEmpty();
    }

    public boolean hasForDrilling() {
        return !needDrilling.isEmpty() || !common.isEmpty();
    }

    public Part nextForMilling() {
        Part p;
        if (!needMilling.isEmpty()) {
            p = needMilling.poll();
            System.out.println("MD_NEED_MILLING OUT: Part " + p.getId()
                    + " left needMilling queue at time " + SimulationClock.getInstance().getTime());
        } else {
            p = common.poll();
            if (p != null) {
                System.out.println("MD_COMMON OUT: Part " + p.getId()
                        + " left common MD queue at time " + SimulationClock.getInstance().getTime());
            }
        }
        return p;
    }

    public Part nextForDrilling() {
        Part p;
        if (!needDrilling.isEmpty()) {
            p = needDrilling.poll();
            System.out.println("MD_NEED_DRILLING OUT: Part " + p.getId()
                    + " left needDrilling queue at time " + SimulationClock.getInstance().getTime());
        } else {
            p = common.poll();
            if (p != null) {
                System.out.println("MD_COMMON OUT: Part " + p.getId()
                        + " left common MD queue at time " + SimulationClock.getInstance().getTime());
            }
        }
        return p;
    }

    public boolean isEmpty() {
        return common.isEmpty() && needMilling.isEmpty() && needDrilling.isEmpty();
    }

}
