package model.simulation;

import model.util.random.TimeRandomizing;

public class ArrivalProcess {
    private TimeRandomizing timer;
    private EventList eventList;
    private EventType type;

    public ArrivalProcess(TimeRandomizing timer, EventList eventList, EventType eventType) {
        this.timer = timer;
        this.eventList = eventList;
        this.type = eventType;
    }

    public void generateNext() {
        //Event t = new Event(type, SimulationClock.getInstance().getTime() + timer.getBinominal());
        //eventList.add(t);
    }

}
