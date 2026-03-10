/**
 * Main entry point for the Production Simulation application.
 *
 * <p>JavaFX Installation Instructions (adapted from https://openjfx.io/openjfx-docs/):
 * <ol>
 *   <li>Open Module Settings</li>
 *   <li>Libraries → Add</li>
 *   <li>From Maven: openjfx.javafx.fxml:19.0.2 (includes all necessary JavaFX libraries)</li>
 *   <li>Run Configuration → Edit</li>
 *   <li>Modify Options → Add VM options</li>
 *   <li>Add: --module-path "lib" --add-modules javafx.controls,javafx.fxml</li>
 * </ol>
 */

import javafx.application.Application;

/**
 * Main class that launches the Production Simulation application.
 * Delegates to the App class for JavaFX application initialization.
 */
public class Main {
    /**
     * Main entry point of the application.
     * Launches the JavaFX application using the App class.
     *
     * @param args command line arguments passed to the application
     */
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
