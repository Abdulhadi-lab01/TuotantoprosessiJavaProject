package model.entity;

import java.util.List;


public class Part {
    private static int counter = 0;
    private int id;
    private String name;
    private int length;
    private int diameter;
    private int journals;
    private double diff;
    private int holes;
    private int hardness;

    private List<String> routeTypes;

    private double startTime;
    private double finishTime;

    private int routeIndex = 0;
    private boolean completed = false;

    private boolean millingDone = false;
    private boolean drillingDone = false;
    private boolean wasRecycled = false;

    public Part(String name, int length, int diameter, int journals, double diff, int holes, int hardness) {
        this.name = name;
        this.length = length;
        this.diameter = diameter;
        this.journals = journals;
        this.diff = diff;
        this.holes = holes;
        this.hardness = hardness;
        this.id = ++counter;

        routeTypes = List.of(
                "Lathe",
                "HeatTreatment",
                "Grinding",
                "QualityControl"
        );
    }

    // Getters
    public String getName() {
        return name;
    }
    public int getId() {
        return id;
    }
    public int getLength() {
        return length;
    }
    public int getDiameter() {
        return diameter;
    }
    public int getJournals() {
        return journals;
    }
    public double getDiff() {
        return diff;    }
    public int getHoles() {
        return holes;}
    public int getHardness() {
        return hardness;}


    public void setRouteTypes(List<String> routeTypes) { this.routeTypes = routeTypes; }

    public List<String> getRouteTypes() { return routeTypes; }

    public void setFinishTime(double time) {
        this.finishTime = time;
    }

    public boolean wasRecycled() {
        return wasRecycled;
    }

    public void setRecycled(boolean recycled) {
        this.wasRecycled = recycled;
    }

    public double getStartTime() {
        return startTime;
    }

    public void setStartTime(double startTime) {
        this.startTime = startTime;
    }

    public double getFinishTime() {
        return finishTime;
    }

    public void advanceStage() {
        routeIndex++;
    }

    public String getNextStage() {
        return routeTypes.get(routeIndex);
    }

    public boolean isCompleted() {
        return completed;
    }

    public void markCompleted() {
        this.completed = true;
    }

    public boolean isMillingDone() { return millingDone; }

    public boolean isDrillingDone() { return drillingDone; }

    public void setMillingDone() { millingDone = true; }

    public void setDrillingDone() { drillingDone = true; }

    public static void resetCounter() {
        counter = 0;
    }

    @Override
    public String toString() {
        return name;
    }

    public void reportResults() {
        System.out.println("Part " + name + " finished at time " + finishTime);
    }
}

