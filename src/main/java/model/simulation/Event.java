package model.simulation;
/**
 * Event serves as the base class for all model.simulation events,
 * providing common attributes such as event time and an execute() method,
 * allowing the EventScheduler to manage and process events in a time-ordered manner.
 */

public abstract class Event implements Comparable<Event> {

    protected double time;

    public Event(double time) {
        this.time = time;
    }

    public double getTime() {
        return time;
    }

    /*
        This method is defined as abstract so that subclasses are required to override it. This allows the method to be
        executed differently in different classes at each process step.
     */
    public abstract void process(SimulationEngine engine);

    /*
        This method compares Events based on time, so the Event with the shorter time takes priority.
     */
    @Override
    public int compareTo(Event other) {
        return Double.compare(this.time, other.time);
    }
}