package model.simulation;

/**
 * Represents a discrete event in the simulation.
 * Events are scheduled at specific times and associated with processing points.
 * Implements Comparable to allow time-ordered scheduling in the event list.
 */
public class Event implements Comparable<Event> {
    private ProcessingPoint point;
    private EventType type;
    private double time;

    /**
     * Constructs a new Event.
     *
     * @param type the type of event
     * @param time the simulation time when this event occurs
     * @param point the processing point associated with this event (may be null)
     */
    public Event(EventType type, double time, ProcessingPoint point) {
        this.type = type;
        this.time = time;
        this.point = point;
    }

    /**
     * Sets the event type.
     *
     * @param type the event type
     */
    public void setType(EventType type) {
        this.type = type;
    }

    /**
     * Gets the event type.
     *
     * @return the event type
     */
    public EventType getType() {
        return type;
    }

    /**
     * Sets the event time.
     *
     * @param time the simulation time
     */
    public void setTime(double time) {
        this.time = time;
    }

    /**
     * Gets the event time.
     *
     * @return the simulation time when this event occurs
     */
    public double getTime() {
        return time;
    }

    /**
     * Gets the processing point associated with this event.
     *
     * @return the processing point, or null if not associated with a specific point
     */
    public ProcessingPoint getPoint() { return point; }

    /**
     * Compares this event with another based on time.
     * Used for time-ordered scheduling in the priority queue.
     *
     * @param arg the event to compare with
     * @return negative if this event is earlier, positive if later, 0 if same time
     */
    @Override
    public int compareTo(Event arg) {
        if (this.time < arg.time) return -1;
        else if (this.time > arg.time) return 1;
        return 0;
    }
}