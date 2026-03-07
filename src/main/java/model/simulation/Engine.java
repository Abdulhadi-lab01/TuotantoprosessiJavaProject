package model.simulation;

import controller.IControllerMtoV;
import controller.MainController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class Engine extends Thread {

    private double simulationTime = 0;

    protected EventList eventList;
    protected Map<String, List<ProcessingPoint>> processingPointsByType = new HashMap<>();
    protected MainController controller;

    private volatile boolean running = false;
    private volatile boolean paused = false;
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

        results();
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

/*import controller.IControllerMtoV;
import controller.MainController;
import model.simulation.queue.LatheQueueManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class Engine extends Thread {

    private volatile boolean running = false;   // идёт ли симуляция
    private volatile boolean paused = false;    // стоит ли на паузе

    private final Object pauseLock = new Object();

    private double simulationTime = 0;
    private long delay = 0;

    protected EventList eventList;
    protected Map<String, List<ProcessingPoint>> processingPointsByType = new HashMap<>();
    protected MainController controller;

    private SimulationClock clock;

    public Engine(IControllerMtoV controller) {
        this.controller = (MainController) controller;
        this.clock = SimulationClock.getInstance();
        this.eventList = new EventList();
    }

    public void setSimulationTime(double time) {
        this.simulationTime = time;
    }

    public void setDelay(long time) {
        this.delay = time;
    }

    public long getDelay() {
        return delay;
    }

    // -----------------------------
    // Управление симуляцией
    // -----------------------------

    @Override
    public synchronized void start() {
        if (running) return;
        running = true;
        super.start(); // запускаем поток Engine
    }

    public void stopSimulation() {
        running = false;
        resumeSimulation(); // на случай, если поток стоит на паузе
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

    // -----------------------------
    // Основной цикл симуляции
    // -----------------------------

    @Override
    public void run() {
        initialization();

        while (running) {

            // Пауза
            synchronized (pauseLock) {
                while (paused) {
                    try {
                        pauseLock.wait();
                    } catch (InterruptedException ignored) {}
                }
            }

            if (eventList.isEmpty() || anyProcessingPointHasQueue() || anyProcessingPointIsBusy()) break;

            delay();

            clock.setTime(currentTime());
            runBEvents();
            tryCEvents();
        }

        results();
        running = false;
    }

    private void delay() {
        try {
            Thread.sleep(delay);
        } catch (InterruptedException ignored) {}
    }

    private double currentTime() {
        return eventList.getNextTime();
    }

    //boolean simulate() {
    //    return !eventList.isEmpty() || anyProcessingPointHasQueue() || anyProcessingPointIsBusy();
    //}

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

    public void waitUntilFinished() {
        try {
            this.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


    protected abstract void initialization();
    protected abstract void runEvent(Event t);
    protected abstract void results();
}*/
