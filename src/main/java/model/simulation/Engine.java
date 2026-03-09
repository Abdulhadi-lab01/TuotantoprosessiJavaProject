package model.simulation;

import controller.IControllerMtoV;
import controller.IControllerMtoV;
import model.entity.Part;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public Engine(IControllerMtoV controller) {
        this.controller = controller;
        this.eventList = new EventList();
    }

    // -----------------------------
    // Управление потоком
    // -----------------------------

    @Override
    public synchronized void start() {
        if (running) return;
        running = true;
        super.start();
    }

    public void stopSimulation() {
        System.out.println("[ENGINE] STOP requested by user");

        running = false;
        paused = false;

        synchronized (pauseLock) {
            pauseLock.notifyAll();
        }

        this.interrupt(); // прерывает sleep() и wait()

        System.out.println("[ENGINE] Interrupt sent to simulation thread");
    }

    public void pauseSimulation() {
        if (!paused) {
            paused = true;
            System.out.println("[ENGINE] Simulation PAUSED");
        }
    }

    public void resumeSimulation() {
        if (paused) {
            paused = false;
            synchronized (pauseLock) {
                pauseLock.notifyAll();
            }
            System.out.println("[ENGINE] Simulation RESUMED");
        }
    }


    public void setDelay(long delay) {
        this.delay = delay;
    }

    public long getDelay() {
        return delay;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isRunning() {
        return running;
    }

    protected Object getPauseLock() {
        return pauseLock;
    }


    public void setSimulationTime(double time) {
        this.simulationTime = time;
    }

    public double getSimulationTime() {
        return simulationTime;
    }

    public void waitUntilFinished() {
        try {
            this.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // -----------------------------
    // Главный поток Engine
    // -----------------------------

    @Override
    public void run() {

        initialization();

        // Ждём, если симуляция на паузе
        synchronized (pauseLock) {
            while (paused) {
                try {
                    pauseLock.wait();
                } catch (InterruptedException ignored) {}
            }
        }

        // 🔥 ВАЖНО: вызываем simulate() из ProcessEngine
        simulate();

        if (running) {
            results();
        }
        running = false;
    }

    // -----------------------------
    // Абстрактные методы
    // -----------------------------

    protected abstract void initialization();
    protected abstract void runEvent(Event e);
    protected abstract void results();

    // 🔥 simulate() теперь обязан быть реализован в ProcessEngine
    protected abstract void simulate();

    public abstract void addListener(SimulationListener simulationListener);

    public abstract void startSimulation();

    public abstract void setPartTemplate(Part selectedTemplate);
}