import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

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

