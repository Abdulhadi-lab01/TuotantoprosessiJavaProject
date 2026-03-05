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

    private List<Machine> route;   //not needed
    private List<String> routeTypes;

    private double startTime;
    private double finishTime;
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
        this.id = counter++;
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

    /* not needed
    public List<Machine> getRoute() {
        return route;
    }

    public List<Machine> setRoute(List<Machine> route) {
        this.route = route;
        return route;
    }*/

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

    public boolean isMillingDone() { return millingDone; }

    public boolean isDrillingDone() { return drillingDone; }

    public void setMillingDone(boolean v) { millingDone = v; }

    public void setDrillingDone(boolean v) { drillingDone = v; }

    public void reportResults() {
        System.out.println("Part " + name + " finished at time " + finishTime);
    }
}

