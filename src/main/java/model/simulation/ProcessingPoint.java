package model.simulation;

import model.calculations.CalculationService;
import model.entity.Machine;
import model.entity.Part;
import java.util.LinkedList;

public class ProcessingPoint {

    private LinkedList<Part> queue = new LinkedList<>();
    private boolean reserved = false;

    private Machine machine;
    private EventList eventList;
    private EventType finishEventType;

    public ProcessingPoint(Part initialPart, Machine machine, EventList eventList, EventType finishEventType) {
        this.machine = machine;
        this.eventList = eventList;
        this.finishEventType = finishEventType;

        if (initialPart != null) {
            queue.add(initialPart);
        }
    }

    public void addQueue(Part part) {
        queue.addLast(part);
    }

    public Part removeQueue() {
        reserved = false;
        Part p = queue.pollFirst();

        System.out.println( "FINISH SERVICE: Part " + p.getId() + " leaving machine " + machine.getName() + " at time " + SimulationClock.getInstance().getTime() );
        return p;
    }

    public boolean isOnQueue() {
        return !queue.isEmpty();
    }

    public boolean isReserved() {
        return reserved;
    }

    public void beginService() {
        reserved = true;

        Part currentPart = queue.peekFirst();

        CalculationService calc = new CalculationService();
        double processingTime = calc.calculateProcessingTime(currentPart, machine);

        double finishTime = SimulationClock.getInstance().getTime() + processingTime;

        System.out.println( "BEGIN SERVICE: Part " + currentPart.getId() + " on machine " + machine.getName() + " at time " + SimulationClock.getInstance().getTime() + " processingTime=" + processingTime + " finish at " + finishTime );

        eventList.add(new Event(finishEventType, finishTime, this));

    }

    public Machine getMachine() {
        return machine;
    }

    public EventType getEventTypeScheduled() {
        return finishEventType;
    }

    public int getQueueSize() {
        return queue.size();
    }
}