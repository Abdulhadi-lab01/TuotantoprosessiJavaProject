package model.entity;

public class Machine {
    private String name;
    private String type;
    private double speed;
    private double feed;
    private double depth;
    private double power;
    private double efficiency;

    public Machine(String name, String type, double speed, double feed, double depth, double power, double efficiency) {
        this.name = name;
        this.type = type;
        this.speed = speed;
        this.feed = feed;
        this.depth = depth;
        this.power = power;
        this.efficiency = efficiency;
    }

    public String getName() {
        return name;
    }
    public double getSpeed(){
        return speed;
    }
    public double getFeed() {
        return feed;
    }
    public double getDepth() {
        return depth;
    }
    public double getPower() {
        return power;
    }
    public double getEfficiency() {
        return efficiency;
    }

    public String getType() {
        return type;
    }

    // TODO: Delete this method and use package "calculation" instead
    // Method to calculate the processing time for a given part based on its length and the machine's speed.
    public double getProcessingTime(Part part) {
        double length = part.getLength();
        return length / speed;
    }
}
