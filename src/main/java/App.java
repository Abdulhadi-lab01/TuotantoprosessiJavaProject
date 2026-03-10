import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX Application class for the Production Simulation.
 * Loads the main simulation view from FXML and displays it in a window.
 * This is one of the application entry points (used by Main class).
 */
public class App extends Application {

    /**
     * Starts the JavaFX application.
     * Loads the SimulationView.fxml file, creates a scene, and displays the primary stage.
     *
     * @param stage the primary stage for this application
     * @throws Exception if the FXML file cannot be loaded
     */
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/SimulationView.fxml")
        );

        Scene scene = new Scene(loader.load());
        stage.setTitle("Production Simulation");
        stage.setScene(scene);
        stage.show();
    }
}

