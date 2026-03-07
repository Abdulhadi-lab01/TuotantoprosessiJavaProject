package model.simulation;

import java.util.PriorityQueue;
import java.util.stream.Stream;

public class EventList {
    private PriorityQueue<Event> events = new PriorityQueue<Event>();

    public EventList() {
    }

    public Event remove(){
        Event e = events.remove();
        return e;
    }

    public void add(Event t){
        events.add(t);
    }

    public Double getNextTime() {
        Event e = events.peek();
        if (e == null) return null;
        return e.getTime();
    }

    public Stream<Event> stream() {
        return events.stream();
    }

    public Event poll() {
        return events.poll();
    }

    public boolean isEmpty() {
        return events.isEmpty();
    }
}
