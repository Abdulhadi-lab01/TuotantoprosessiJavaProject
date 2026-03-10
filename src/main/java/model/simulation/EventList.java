package model.simulation;

import java.util.PriorityQueue;
import java.util.stream.Stream;

/**
 * Manages the list of future events in the simulation.
 * Uses a priority queue to maintain events in time order.
 * Supports discrete-event simulation by providing the next event to process.
 */
public class EventList {
    private PriorityQueue<Event> events = new PriorityQueue<Event>();

    /**
     * Constructs a new empty EventList.
     */
    public EventList() {
    }

    /**
     * Removes and returns the next event from the list.
     *
     * @return the next event (earliest time)
     */
    public Event remove(){
        Event e = events.remove();
        return e;
    }

    /**
     * Adds an event to the list.
     * Events are automatically ordered by time.
     *
     * @param t the event to add
     */
    public void add(Event t){
        events.add(t);
    }

    /**
     * Returns the time of the next event without removing it.
     *
     * @return the time of the next event, or null if no events exist
     */
    public Double getNextTime() {
        Event e = events.peek();
        if (e == null) return null;
        return e.getTime();
    }

    /**
     * Returns a stream of all events in the list.
     *
     * @return a stream of events
     */
    public Stream<Event> stream() {
        return events.stream();
    }

    /**
     * Removes and returns the next event from the list.
     *
     * @return the next event, or null if list is empty
     */
    public Event poll() {
        return events.poll();
    }

    /**
     * Checks if the event list is empty.
     *
     * @return true if no events are scheduled, false otherwise
     */
    public boolean isEmpty() {
        return events.isEmpty();
    }
}
