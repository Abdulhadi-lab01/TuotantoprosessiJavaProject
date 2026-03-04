package model.simulation;

import model.entity.Part;

import java.util.List;

public class Event implements Comparable<Event> {
    private ProcessingPoint point;
    private EventType type;
    private double time;

    public Event(EventType type, double time, ProcessingPoint point) {
        this.type = type;
        this.time = time;
        this.point = point;
    }

    public void setType(EventType type) {
        this.type = type;
    }
    public EventType getType() {
        return type;
    }
    public void setTime(double time) {
        this.time = time;
    }
    public double getTime() {
        return time;
    }
    public ProcessingPoint getPoint() { return point; }

    @Override
    public int compareTo(Event arg) {
        if (this.time < arg.time) return -1;
        else if (this.time > arg.time) return 1;
        return 0;
    }
}