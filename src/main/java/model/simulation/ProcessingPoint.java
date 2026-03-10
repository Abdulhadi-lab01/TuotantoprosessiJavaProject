package model.simulation;

import model.calculations.CalculationService;
import model.entity.Machine;
import model.entity.Part;
import java.util.LinkedList;

/**
 * Represents a processing point (machine station) in the manufacturing system.
 * Manages the queue of parts waiting at this station, tracks machine state,
 * and collects statistics about processing times and efficiency.
 */
public class ProcessingPoint {

    private LinkedList<Part> queue = new LinkedList<>();
    private boolean reserved = false;

    private Machine machine;
    private EventList eventList;
    private EventType finishEventType;

    private double busyTime = 0.0;
    private double lastStartTime = 0.0;

    private double totalActualTime = 0.0;
    private double totalIdealTime = 0.0;
    private int processedParts = 0;

    /**
     * Constructs a new ProcessingPoint.
     *
     * @param initialPart the initial part in the queue (may be null)
     * @param machine the machine at this processing point
     * @param eventList the event list for scheduling finish events
     * @param finishEventType the type of event to create when processing finishes
     */
    public ProcessingPoint(Part initialPart, Machine machine, EventList eventList, EventType finishEventType) {
        this.machine = machine;
        this.eventList = eventList;
        this.finishEventType = finishEventType;

        if (initialPart != null) {
            queue.add(initialPart);
        }
    }

    /**
     * Adds a part to the end of this processing point's queue.
     *
     * @param part the part to add
     */
    public void addQueue(Part part) {
        queue.addLast(part);
    }

    /**
     * Finishes processing the current part and removes it from the queue.
     * Marks the processing point as no longer reserved.
     *
     * @return the part that finished processing
     */
    public Part finishService() {
        reserved = false;
        Part p = queue.pollFirst();
        return p;
    }

    /**
     * Checks if there are parts waiting in the queue.
     *
     * @return true if queue is not empty, false otherwise
     */
    public boolean isOnQueue() {
        return !queue.isEmpty();
    }

    /**
     * Checks if the processing point is currently reserved (processing a part).
     *
     * @return true if reserved, false if available
     */
    public boolean isReserved() {
        return reserved;
    }

    /**
     * Begins processing the first part in the queue.
     * Marks the point as reserved, calculates processing time, and schedules finish event.
     */
    public void beginService() {
        reserved = true;
        lastStartTime = SimulationClock.getInstance().getTime();

        Part currentPart = queue.peekFirst();

        CalculationService calc = new CalculationService();
        double processingTime = calc.calculateProcessingTime(currentPart, machine);

        double finishTime = SimulationClock.getInstance().getTime() + processingTime;

        System.out.println( "BEGIN SERVICE: Part " + currentPart.getId() + " on machine " + machine.getName() + " at time " + SimulationClock.getInstance().getTime() + " processingTime=" + processingTime + " finish at " + finishTime );

        eventList.add(new Event(finishEventType, finishTime, this));

    }

    /**
     * Increments the count of parts processed at this point.
     */
    public void incrementProcessedParts() {
        processedParts++;
    }

    /**
     * Gets the machine at this processing point.
     *
     * @return the machine
     */
    public Machine getMachine() {
        return machine;
    }

    /**
     * Gets the event type scheduled for this processing point.
     *
     * @return the finish event type
     */
    public EventType getEventTypeScheduled() {
        return finishEventType;
    }

    /**
     * Gets the current size of the queue.
     *
     * @return the number of parts waiting
     */
    public int getQueueSize() {
        return queue.size();
    }

    /**
     * Gets the time when the last service started.
     *
     * @return the last start time
     */
    public double getLastStartTime() {
        return lastStartTime;
    }

    /**
     * Adds time to the total actual busy time.
     *
     * @param t the time to add
     */
    public void addBusyTime(double t) {
        totalActualTime += t;
    }

    /**
     * Adds time to the total ideal processing time.
     *
     * @param t the time to add
     */
    public void addIdealTime(double t) {
        totalIdealTime += t;
    }

    /**
     * Gets the total number of parts processed at this point.
     *
     * @return the number of processed parts
     */
    public int getProcessedParts() { return processedParts; }

    /**
     * Gets the total actual processing time.
     *
     * @return the total actual time
     */
    public double getTotalActualTime() { return totalActualTime; }

    /**
     * Gets the total ideal processing time.
     *
     * @return the total ideal time
     */
    public double getTotalIdealTime() { return totalIdealTime; }

    /**
     * Calculates the machine efficiency at this point.
     * Efficiency is the ratio of ideal time to actual time.
     *
     * @return the efficiency ratio (0.0 to 1.0+)
     */
    public double getMachineEfficiency() {
        if (totalActualTime == 0) return 0;
        return totalIdealTime / totalActualTime;
    }

    /**
     * Gets the total busy time of the machine.
     *
     * @return the busy time
     */
    public double getBusyTime() { return busyTime; }
}