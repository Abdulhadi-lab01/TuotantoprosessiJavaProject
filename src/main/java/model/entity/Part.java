package model.entity;

import java.util.List;


/**
 * Represents a manufacturing part that goes through various production stages.
 * Tracks the part's properties, production route, timing, and completion status.
 */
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

    /**
     * Constructs a new Part with the specified physical and material properties.
     * Automatically assigns a unique ID and sets up the default production route.
     *
     * @param name the name/identifier of the part
     * @param length the length in millimeters
     * @param diameter the main diameter in millimeters
     * @param journals the number of journals
     * @param diff the difficulty coefficient
     * @param holes the number of holes to be drilled
     * @param hardness the hardness in HRC (Rockwell C scale)
     */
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

    /**
     * Gets the name of the part.
     *
     * @return the part name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the unique identifier of the part.
     *
     * @return the part ID
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the length of the part in millimeters.
     *
     * @return the length in mm
     */
    public int getLength() {
        return length;
    }

    /**
     * Gets the main diameter of the part in millimeters.
     *
     * @return the diameter in mm
     */
    public int getDiameter() {
        return diameter;
    }

    /**
     * Gets the number of journals.
     *
     * @return the number of journals
     */
    public int getJournals() {
        return journals;
    }

    /**
     * Gets the difficulty coefficient.
     *
     * @return the difficulty coefficient
     */
    public double getDiff() {
        return diff;    }

    /**
     * Gets the number of holes to be drilled.
     *
     * @return the number of holes
     */
    public int getHoles() {
        return holes;}

    /**
     * Gets the hardness rating in HRC (Rockwell C scale).
     *
     * @return the hardness in HRC
     */
    public int getHardness() {
        return hardness;}


    /**
     * Sets the production route types for this part.
     *
     * @param routeTypes list of route type names
     */
    public void setRouteTypes(List<String> routeTypes) { this.routeTypes = routeTypes; }

    /**
     * Gets the production route types for this part.
     *
     * @return list of route type names
     */
    public List<String> getRouteTypes() { return routeTypes; }

    /**
     * Sets the finish time of the part.
     *
     * @param time the finish time
     */
    public void setFinishTime(double time) {
        this.finishTime = time;
    }

    /**
     * Checks if the part was recycled during production.
     *
     * @return true if the part was recycled, false otherwise
     */
    public boolean wasRecycled() {
        return wasRecycled;
    }

    /**
     * Sets the recycled status of the part.
     *
     * @param recycled true if the part was recycled, false otherwise
     */
    public void setRecycled(boolean recycled) {
        this.wasRecycled = recycled;
    }

    /**
     * Gets the start time of the part's production.
     *
     * @return the start time
     */
    public double getStartTime() {
        return startTime;
    }

    /**
     * Sets the start time of the part's production.
     *
     * @param startTime the start time
     */
    public void setStartTime(double startTime) {
        this.startTime = startTime;
    }

    /**
     * Gets the finish time of the part's production.
     *
     * @return the finish time
     */
    public double getFinishTime() {
        return finishTime;
    }

    /**
     * Advances the part to the next production stage.
     */
    public void advanceStage() {
        routeIndex++;
    }

    /**
     * Gets the next production stage for the part.
     *
     * @return the name of the next stage
     */
    public String getNextStage() {
        return routeTypes.get(routeIndex);
    }

    /**
     * Checks if the part has completed all production stages.
     *
     * @return true if completed, false otherwise
     */
    public boolean isCompleted() {
        return completed;
    }

    /**
     * Marks the part as completed.
     */
    public void markCompleted() {
        this.completed = true;
    }

    /**
     * Checks if milling operation is done.
     *
     * @return true if milling is done, false otherwise
     */
    public boolean isMillingDone() { return millingDone; }

    /**
     * Checks if drilling operation is done.
     *
     * @return true if drilling is done, false otherwise
     */
    public boolean isDrillingDone() { return drillingDone; }

    /**
     * Marks the milling operation as done.
     */
    public void setMillingDone() { millingDone = true; }

    /**
     * Marks the drilling operation as done.
     */
    public void setDrillingDone() { drillingDone = true; }

    /**
     * Resets the static counter used for generating part IDs.
     */
    public static void resetCounter() {
        counter = 0;
    }

    /**
     * Returns the string representation of the part.
     *
     * @return the part name
     */
    @Override
    public String toString() {
        return name;
    }

    /**
     * Prints the production results for this part, including finish time.
     */
    public void reportResults() {
        System.out.println("Part " + name + " finished at time " + finishTime);
    }
}

