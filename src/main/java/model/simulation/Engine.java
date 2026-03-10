package model.simulation;

import controller.IControllerMtoV;
import controller.IControllerMtoV;
import model.entity.Part;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Abstract base class for discrete-event simulation engines.
 * Manages simulation execution as a separate thread with support for
 * start, stop, pause, and resume operations.
 * Subclasses must implement specific simulation logic and event handling.
 */
public abstract class Engine extends Thread {

    private final IControllerMtoV controller;
    private double simulationTime = 0;
    private long delay = 0;

    protected EventList eventList;
    protected Map<String, List<ProcessingPoint>> processingPointsByType = new HashMap<>();

    private volatile boolean running = false;
    private volatile boolean paused = false;
    private boolean interruptedByUser = false;
    private final Object pauseLock = new Object();

    /**
     * Constructs a new Engine with a controller for output.
     *
     * @param controller the controller for sending results to UI
     */
    public Engine(IControllerMtoV controller) {
        this.controller = controller;
        this.eventList = new EventList();
    }

    // -----------------------------
    // Thread management
    // -----------------------------

    /**
     * Starts the simulation thread.
     * Does nothing if simulation is already running.
     */
    @Override
    public synchronized void start() {
        if (running) return;
        running = true;
        super.start();
    }

    /**
     * Stops the simulation.
     * Sets running flag to false and interrupts the simulation thread.
     */
    public void stopSimulation() {
        System.out.println("[ENGINE] STOP requested by user");

        running = false;
        paused = false;

        synchronized (pauseLock) {
            pauseLock.notifyAll();
        }

        this.interrupt(); // interrupts sleep() and wait()

        System.out.println("[ENGINE] Interrupt sent to simulation thread");
    }

    /**
     * Pauses the simulation execution.
     * Can be resumed with resumeSimulation().
     */
    public void pauseSimulation() {
        if (!paused) {
            paused = true;
            System.out.println("[ENGINE] Simulation PAUSED");
        }
    }

    /**
     * Resumes the simulation after being paused.
     */
    public void resumeSimulation() {
        if (paused) {
            paused = false;
            synchronized (pauseLock) {
                pauseLock.notifyAll();
            }
            System.out.println("[ENGINE] Simulation RESUMED");
        }
    }


    /**
     * Sets the delay between simulation steps for animation purposes.
     *
     * @param delay the delay in milliseconds
     */
    public void setDelay(long delay) {
        this.delay = delay;
    }

    /**
     * Gets the current animation delay.
     *
     * @return the delay in milliseconds
     */
    public long getDelay() {
        return delay;
    }

    /**
     * Checks if the simulation is currently paused.
     *
     * @return true if paused, false otherwise
     */
    public boolean isPaused() {
        return paused;
    }

    /**
     * Checks if the simulation is currently running.
     *
     * @return true if running, false otherwise
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Gets the pause lock object for synchronization.
     *
     * @return the pause lock
     */
    protected Object getPauseLock() {
        return pauseLock;
    }


    /**
     * Sets the current simulation time.
     *
     * @param time the simulation time
     */
    public void setSimulationTime(double time) {
        this.simulationTime = time;
    }

    /**
     * Gets the current simulation time.
     *
     * @return the simulation time
     */
    public double getSimulationTime() {
        return simulationTime;
    }

    /**
     * Waits until the simulation thread finishes execution.
     */
    public void waitUntilFinished() {
        try {
            this.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // -----------------------------
    // Main Engine thread
    // -----------------------------

    /**
     * Main execution method for the simulation thread.
     * Handles initialization, pause/resume control, simulation execution, and results.
     */
    @Override
    public void run() {

        initialization();

        // Wait if simulation is paused
        synchronized (pauseLock) {
            while (paused) {
                try {
                    pauseLock.wait();
                } catch (InterruptedException ignored) {}
            }
        }

        // IMPORTANT: calls simulate() from ProcessEngine
        simulate();

        if (running) {
            results();
        }
        running = false;
    }

    // -----------------------------
    // Abstract methods
    // -----------------------------

    /**
     * Performs simulation initialization.
     * Must be implemented by subclasses to set up initial state.
     */
    protected abstract void initialization();

    /**
     * Processes a single event.
     * Must be implemented by subclasses to define event handling logic.
     *
     * @param e the event to process
     */
    protected abstract void runEvent(Event e);

    /**
     * Processes and displays simulation results.
     * Must be implemented by subclasses.
     */
    protected abstract void results();

    /**
     * Main simulation loop.
     * Must be implemented by subclasses to define simulation execution logic.
     */
    protected abstract void simulate();

    /**
     * Adds a listener to receive simulation events.
     *
     * @param simulationListener the listener to add
     */
    public abstract void addListener(SimulationListener simulationListener);


    /**
     * Starts the simulation.
     * Must be implemented by subclasses.
     */
    public abstract void startSimulation();

    /**
     * Sets the part template for the simulation.
     *
     * @param selectedTemplate the template part to use
     */
    public abstract void setPartTemplate(Part selectedTemplate);
}