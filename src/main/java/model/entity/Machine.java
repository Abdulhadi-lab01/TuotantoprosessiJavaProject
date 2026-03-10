package model.entity;

/**
 * Represents a manufacturing machine/equipment in the production system.
 * Contains specifications such as speed, feed, depth, power, and efficiency.
 */
public class Machine {
    private String name;
    private String type;
    private double speed;
    private double feed;
    private double depth;
    private double power;
    private double efficiency;

    /**
     * Constructs a new Machine with the specified parameters.
     *
     * @param name the name of the machine
     * @param type the type/category of the machine
     * @param speed the cutting speed of the machine
     * @param feed the feed rate of the machine
     * @param depth the depth of cut
     * @param power the power of the cut
     * @param efficiency the efficiency rating of the machine
     */
    public Machine(String name, String type, double speed, double feed, double depth, double power, double efficiency) {
        this.name = name;
        this.type = type;
        this.speed = speed;
        this.feed = feed;
        this.depth = depth;
        this.power = power;
        this.efficiency = efficiency;
    }

    /**
     * Gets the name of the machine.
     *
     * @return the machine name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the cutting speed of the machine.
     *
     * @return the cutting speed
     */
    public double getSpeed(){
        return speed;
    }

    /**
     * Gets the feed rate of the machine.
     *
     * @return the feed rate
     */
    public double getFeed() {
        return feed;
    }

    /**
     * Gets the depth of cut.
     *
     * @return the depth of cut
     */
    public double getDepth() {
        return depth;
    }

    /**
     * Gets the power of the cut.
     *
     * @return the power of cut
     */
    public double getPower() {
        return power;
    }

    /**
     * Gets the efficiency rating of the machine.
     *
     * @return the efficiency rating
     */
    public double getEfficiency() {
        return efficiency;
    }

    /**
     * Gets the type/category of the machine.
     *
     * @return the machine type
     */
    public String getType() {
        return type;
    }
}
