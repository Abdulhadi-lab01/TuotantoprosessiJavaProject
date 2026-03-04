package controller;
/**
 * MainController serves as the central controller for the application,
 * managing general UI interactions, navigation, and high-level user commands,
 * while acting as a bridge between the View and Service layers.
 */
public class MainController implements IControllerMtoV {
    @Override
    public void visualiseCustomer() {
        System.out.println("Part arrived");
    }

    @Override
    public void showEndTime(double time) {
        System.out.println("Simulation finished at time: " + time);
    }
}
