import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import controller.SimulationController;

/**
 * Alternative JavaFX Application launcher for the Production Simulation.
 * Provides a standalone entry point with custom window configuration.
 * Loads the simulation view and sets up the primary stage with specific dimensions.
 */
public class Launcher extends Application {

    /**
     * Starts the JavaFX application.
     * Loads the SimulationView.fxml file, retrieves the controller,
     * and displays the primary stage with a 1100x600 window.
     *
     * @param primaryStage the primary stage for this application
     * @throws Exception if the FXML file cannot be loaded
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SimulationView.fxml"));
        Parent root = loader.load();
        SimulationController controller = loader.getController();

        primaryStage.setTitle("Production Simulation");
        primaryStage.setScene(new Scene(root, 1100, 600));

        primaryStage.show();
    }

    /**
     * Main entry point for the application when launched directly.
     * Launches the JavaFX application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}