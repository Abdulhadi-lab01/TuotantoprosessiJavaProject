package model.simulation;

import controller.IControllerMtoV;
import controller.MainController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class Engine extends Thread {

    private double simulationTime = 0;
    private long delay = 0;

    protected EventList eventList;
    protected Map<String, List<ProcessingPoint>> processingPointsByType = new HashMap<>();
    protected MainController controller;

    private volatile boolean running = false;
    private volatile boolean paused = false;
    private boolean interruptedByUser = false;
    private final Object pauseLock = new Object();

    public Engine(IControllerMtoV controller) {
        this.controller = (MainController) controller;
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
        interruptedByUser = true;
        running = false;
        resumeSimulation();
    }

    public void pauseSimulation() {
        paused = true;
    }

    public void resumeSimulation() {
        synchronized (pauseLock) {
            paused = false;
            pauseLock.notifyAll();
        }
    }

    public void setDelay(long delay) {
        this.delay = delay;
    }

    public long getDelay() {
        return delay;
    }

    protected boolean isPaused() {
        return paused;
    }

    protected boolean isRunning() {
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
}