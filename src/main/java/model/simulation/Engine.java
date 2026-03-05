package model.simulation;

import controller.IControllerMtoV;
import controller.MainController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public abstract class Engine extends Thread {
    private Thread simulationThread;
    private double simulationTime = 0;	// time when the simulation will be stopped
    private long delay = 0;
    private SimulationClock clock;				// in order to simplify the code (clock.getClock() instead Clock.getInstance().getClock())

    protected EventList eventList;
    protected Map<String, List<ProcessingPoint>> processingPointsByType = new HashMap<>();
    protected MainController controller; // NEW

    public Engine(IControllerMtoV controller) {	// NEW
        this.controller = (MainController) controller;  			// NEW
        clock = SimulationClock.getInstance();
        eventList = new EventList();
        /* Service Points are created in simu.model-package's class who is inheriting the Engine class */
    }

    public void setSimulationTime(double time) {
        simulationTime = time;
    }

    public void setDelay(long time) {
        this.delay = time;
    }

    public long getDelay() {
        return delay;
    }

    public void start() {
        simulationThread = new Thread(this::run);
        simulationThread.start();
    }


    public void run() {
        initialization(); // creating, e.g., the first event

        while (true) {

            if (!simulate()) break;
            delay();
            clock.setTime(currentTime());
            runBEvents();
            tryCEvents();
        }


        results();
    }

    public void waitUntilFinished() {
        try {
            if (simulationThread != null) {
                simulationThread.join();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void runBEvents() {
        if (eventList.isEmpty()) return;

        Double nextTime = eventList.getNextTime();
        if (nextTime == null) return;

        while (!eventList.isEmpty() && nextTime.equals(clock.getTime())) {
            runEvent(eventList.remove());

            if (!eventList.isEmpty()) {
                nextTime = eventList.getNextTime();
                if (nextTime == null) break;
            }
        }
    }


    private void tryCEvents() {
        for (List<ProcessingPoint> list : processingPointsByType.values()) {
            for (ProcessingPoint p : list) {
                if (!p.isReserved() && p.isOnQueue()) {
                    p.beginService();
                }
            }
        }
    }

    private double currentTime(){
        return eventList.getNextTime();
    }

    private boolean simulate() {
        Trace.out(Trace.Level.INFO, "Time is: " + clock.getTime());
        return !eventList.isEmpty() || anyProcessingPointHasQueue() || anyProcessingPointIsBusy();
    }

    private void delay() { // NEW
        //Trace.out(Trace.Level.INFO, "Delay " + delay);
        try {
            sleep(delay);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private boolean anyProcessingPointHasQueue() {
        for (List<ProcessingPoint> list : processingPointsByType.values()) {
            for (ProcessingPoint p : list) {
                if (p.isOnQueue()) return true;
            }
        }
        return false;
    }

    private boolean anyProcessingPointIsBusy() {
        for (List<ProcessingPoint> list : processingPointsByType.values()) {
            for (ProcessingPoint p : list) {
                if (p.isReserved() && p.isOnQueue()) return true;
            }
        }
        return false;
    }

    protected List<ProcessingPoint> getProcessingPointsOfType(String type) {
        return processingPointsByType.get(type);
    }

    protected abstract void initialization(); 	// Defined in simu.model-package's class who is inheriting the Engine class
    protected abstract void runEvent(Event t);	// Defined in simu.model-package's class who is inheriting the Engine class
    protected abstract void results(); 			// Defined in simu.model-package's class who is inheriting the Engine class

}