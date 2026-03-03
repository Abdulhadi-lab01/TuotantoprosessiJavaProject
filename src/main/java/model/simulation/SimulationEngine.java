package model.simulation;

import java.util.PriorityQueue;

/**
 * SimulationEngine serves as the central controller of the model.simulation,
 * coordinating all events, managing the progression of parts through the production line,
 * and interacting with the SimulationClock and EventScheduler to execute the model.simulation logic.
 */

public class SimulationEngine {

    // PriorityQueue is used to manage events in chronological order based on their scheduled time.
    private PriorityQueue<Event> eventQueue = new PriorityQueue<>();

    // Singleton instance of SimulationClock to keep track of the current model.simulation time.
    private SimulationClock clock = SimulationClock.getInstance();

    private int partCounter = 0;

    // Method to access the SimulationClock instance.
    public SimulationClock getClock() {
        return clock;
    }

    // Method to generate unique part IDs for each new part created in the model.simulation.
    public int getNextPartId() {
        return ++partCounter;
    }

    // Method to schedule an event by adding it to the event queue.
    public void scheduleEvent(Event event) {
        eventQueue.add(event);
    }

    // Main method to run the model.simulation. It processes events in chronological order until the event queue is empty.
    public void run() {
        while (!eventQueue.isEmpty()) {
            Event event = eventQueue.poll();

            clock.setTime(event.getTime());

            event.process(this);
        }

        System.out.println("Simulation finished at time " + clock.getTime());
    }

    // Method to reset the model.simulation engine, clearing the event queue and resetting the clock and part counter.
    public void reset() {
        clock.reset();
        eventQueue.clear();
        partCounter = 0;
    }
}