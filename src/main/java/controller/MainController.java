package controller;

import model.simulation.Engine;
import model.simulation.ProcessEngine;

/**
 * MainController serves as the central controller for the application,
 * managing general UI interactions, navigation, and high-level user commands,
 * while acting as a bridge between the View and Service layers.
 */
public class MainController implements IControllerMtoV, IControllerVtoM {
    private Engine engine;

    public MainController() {
        engine = ProcessEngine.getInstance(this);
        engine.setDelay(10);
    }

    @Override
    public void visualiseCustomer() {
        System.out.println("Part arrived");
    }

    @Override
    public void showEndTime(double time) {
        System.out.println("Simulation finished at time: " + time);
    }

    @Override
    public void startSimulation() {

    }

    @Override
    public void increaseSpeed() {
        long d = engine.getDelay();
        engine.setDelay(Math.max(0, d - 50));
    }

    @Override
    public void decreaseSpeed() {
        long d = engine.getDelay();
        engine.setDelay(d + 50);
    }

    @Override
    public int getPartAmount(){
        return 100;
    }

    @Override
    public int getLatheCount() { return 2; }

    @Override
    public int getMillingCount() { return 3; }

    @Override
    public int getDrillingCount() { return 1; }

    @Override
    public int getGrindingCount() { return 1; }

    @Override
    public int getHeatTreatmentCount() { return 1; }

    @Override
    public int getQualityControlCount() { return 1; }

    public int getMachineCountForType(String type) {
        return switch (type) {
            case "Lathe" -> getLatheCount();
            case "Milling" -> getMillingCount();
            case "Drilling" -> getDrillingCount();
            case "Grinding" -> getGrindingCount();
            case "HeatTreatment" -> 1;
            case "QualityControl" -> 1;
            default -> 1;
        };
    }



}
