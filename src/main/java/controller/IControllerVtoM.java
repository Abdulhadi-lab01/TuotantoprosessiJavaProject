package controller;

/* interface for the UI
public interface IControllerVtoM {
    public void startSimulation();
    public void increaseSpeed();
    public void decreaseSpeed();
    public int getPartAmount();
    public int getLatheCount();
    public int getMillingCount();
    public int getDrillingCount();
    public int getHeatTreatmentCount();
    public int getGrindingCount();
    public int getQualityControlCount();

    int getMachineCountForType(String type);
}
*/
/**
 * Defines the contract from the view layer to the model/controller logic.
 * <p>
 * This interface exposes simulation control actions and read\-only access * to machine/part counters used by the UI.
 * </p>
 */
public interface IControllerVtoM {

    /**
     * Starts the simulation process.
     */
    void startSimulation();

    /**
     * Increases the simulation speed.
     */
    void increaseSpeed();

    /**
     * Decreases the simulation speed.
     */
    void decreaseSpeed();

    /**
     * Returns the current total number of parts.
     *
     * @return total part amount */
    int getPartAmount();

    /**
     * Returns the number of lathe machines.
     *
     * @return lathe machine count */
    int getLatheCount();

    /**
     * Returns the number of milling machines.
     *
     * @return milling machine count */
    int getMillingCount();

    /**
     * Returns the number of drilling machines.
     *
     * @return drilling machine count */
    int getDrillingCount();

    /**
     * Returns the number of heat treatment machines.
     *
     * @return heat treatment machine count */
    int getHeatTreatmentCount();

    /**
     * Returns the number of grinding machines.
     *
     * @return grinding machine count */
    int getGrindingCount();

    /**
     * Returns the number of quality control machines.
     *
     * @return quality control machine count */
    int getQualityControlCount();

    /**
     * Returns the machine count for a given machine type.
     *
     * @param type machine type identifier (for example: Lathe, Milling, Drilling)
     * @return machine count for the given type */
    int getMachineCountForType(String type);
}
