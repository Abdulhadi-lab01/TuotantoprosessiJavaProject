package controller;

/* interface for the UI */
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
