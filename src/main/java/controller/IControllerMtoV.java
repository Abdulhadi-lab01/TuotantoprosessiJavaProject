package controller;

/* interface for the engine
public interface IControllerMtoV {
    public void showEndTime(double time);
    public void visualiseCustomer();
}
*/
/**
 * Interface used by the model/controller layer to communicate updates to the view.
 * <p>
 * Implementations are responsible for presenting simulation results and customer * visualization data to the user interface.
 */
public interface IControllerMtoV {

    /**
     * Displays the simulation end time in the view.
     *
     * @param time the end time value to present */
    void showEndTime(double time);

    /**
     * Triggers customer visualization in the view.
     * <p>
     * Implementations should refresh or render customer-related visual elements.
     */
    void visualiseCustomer();
}