package model.simulation;

import java.util.PriorityQueue;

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



    public boolean isEmpty() {
        return events.isEmpty();
    }
}
