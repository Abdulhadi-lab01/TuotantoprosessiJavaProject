import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import controller.SimulationController;

public class Launcher extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SimulationView.fxml"));
        Parent root = loader.load();
        SimulationController controller = loader.getController();

        primaryStage.setTitle("Production Simulation");
        primaryStage.setScene(new Scene(root, 1100, 600));

        /*primaryStage.setOnCloseRequest(e -> {
            // ensure background threads are stopped
            if (controller != null) controller.dispose();
            Platform.exit();
        });*/

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}