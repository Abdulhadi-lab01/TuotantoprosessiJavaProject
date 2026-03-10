package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import model.dao.PartDao;
import model.entity.Machine;
import model.entity.Part;
import model.simulation.Engine;
import model.simulation.ProcessEngine;
import model.simulation.SimulationListener;
import model.statistics.SimulationStats;
import view.SimulationAnimationView;
import view.StatisticsController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JavaFX controller that coordinates simulation setup, execution, UI animation updates,
 * queue visualization, and statistics window handling.
 * <p>
 * The controller bridges view-to-model and model-to-view interactions, listens to
 * simulation events, and updates JavaFX components on the UI thread.
 */
public class SimulationController implements IControllerVtoM, IControllerMtoV, SimulationListener {

    @FXML private ComboBox<Part> detailTypeCombo;
    @FXML private TextField quantityField;

    @FXML private Spinner<Integer> latheSpinner;
    @FXML private Spinner<Integer> millingSpinner;
    @FXML private Spinner<Integer> drillingSpinner;
    @FXML private Spinner<Integer> grindingSpinner;

    @FXML private Button startBtn;
    @FXML private Button accelBtn;
    @FXML private Button slowBtn;
    @FXML private Button pauseBtn;
    @FXML private Button stopBtn;
    @FXML private Button statsBtn;

    @FXML private ProgressBar progressBar;

    @FXML private Pane animationPane;
    private SimulationAnimationView animationView;

    private Engine engine;
    private boolean paused = false;

    /**
     * Maps part id to the last queue or station identifier used by the animation layer.
     */
    private final Map<Integer, String> lastQueueByPartId = new HashMap<>();

    PartDao partDao = new PartDao();
    List<Part> availableParts = partDao.getAllParts();

    /**
     * Initializes UI controls, default values, button actions, and animation view bindings.
     */
    @FXML
    public void initialize() {
        availableParts = partDao.getAllParts();
        detailTypeCombo.getItems().addAll(availableParts);
        detailTypeCombo.getSelectionModel().selectFirst();
        quantityField.setText("10");

        latheSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));
        millingSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));
        drillingSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));
        grindingSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));

        startBtn.setOnAction(e -> startSimulation());
        accelBtn.setOnAction(e -> increaseSpeed());
        slowBtn.setOnAction(e -> decreaseSpeed());
        pauseBtn.setOnAction(e -> togglePause());
        stopBtn.setOnAction(e -> stopSimulation());
        statsBtn.setOnAction(e -> openStatisticsWindow());
        statsBtn.setDisable(true);

        animationView = new SimulationAnimationView();
        animationPane.getChildren().add(animationView.getRoot());
        animationView.bindToPane(animationPane);
    }

    /**
     * Normalizes machine names from simulation/domain naming to UI node naming.
     *
     * @param name raw machine name
     * @return UI-compatible machine name
     */
    private String getUiMachineName(String name) {
        if (name.contains("Lathe")) return "Lathe";
        if (name.contains("Milling")) return "Milling";
        if (name.contains("Drilling")) return "Drilling";
        if (name.contains("Hardening") || name.contains("Heat")) return "Heating";
        if (name.contains("Grinding")) return "Grinding";
        if (name.contains("Quality")) return "Quality";
        return name;
    }


    /**
     * Starts a new simulation run or resumes a paused one.
     */
    public void startSimulation() {

        if (engine != null && engine.isPaused()) {
            paused = false;
            engine.resumeSimulation();
            return;
        }

        Part selectedTemplate = detailTypeCombo.getValue();
        if (selectedTemplate == null) {
            return;
        }

        stopSimulation();
        paused = false;

        // Reset animation state.
        animationView.resetAll();
        lastQueueByPartId.clear();

        setMachineLabels();
        progressBar.setProgress(0.0);

        ProcessEngine.reset();
        engine = ProcessEngine.getInstance(this, this);
        engine.setDelay(300);
        engine.setPartTemplate(selectedTemplate);

        engine.addListener(new SimulationListener() {

            @Override
            public void onPartArrived(Part part, Machine machine, double time) {
                Platform.runLater(() -> handleArrival(part, machine));
            }

            @Override
            public void onPartFinished(Part part, Machine machine, double time) {
                Platform.runLater(() -> handleFinish(part, machine));
            }

            @Override
            public void onLogEvent(String message, double time) {
                Platform.runLater(() -> handleLog(message));
            }
        });

        engine.startSimulation();
    }

    // Arrival handling
    /**
     * Handles part arrival at a machine and updates movement/processing animation.
     *
     * @param part part that arrived
     * @param machine target machine
     */
    private void handleArrival(Part part, Machine machine) {

        if (machine == null) return;

        String machineName = getUiMachineName(machine.getName());

        animationView.setMachineProcessing(machineName, part);

        String fromQueue = lastQueueByPartId.get(part.getId());
        if (fromQueue == null) {
            fromQueue = getQueueForMachine(machineName);
        }

        // Queue2 routes to either Milling or Drilling.
        if ("Queue2".equals(fromQueue)) {

            if ("Milling".equals(machineName)) {
                animationView.movePart(part, "Queue2", "Milling");
                lastQueueByPartId.put(part.getId(), machineName);
            } else if ("Drilling".equals(machineName)) {
                animationView.movePart(part, "Queue2", "Drilling");
                lastQueueByPartId.put(part.getId(), machineName);
            }

            return;
        }

        if ("Queue5".equals(fromQueue) && "Heating".equals(machineName)) {
            animationView.movePart(part, "Queue5", "Heating");
            lastQueueByPartId.put(part.getId(), machineName);
            return;
        }

        // Default movement from the remembered source queue.
        if (fromQueue != null) {
            animationView.movePart(part, fromQueue, machineName);
            lastQueueByPartId.put(part.getId(), machineName);
        }
    }

    // Processing completion handling
    /**
     * Handles part processing completion and routes the part to the next queue/stage.
     *
     * @param part processed part
     * @param machine machine that finished processing
     */
    private void handleFinish(Part part, Machine machine) {
        String machineName = machine.getType();

        animationView.setMachineProcessing(machineName, null);

        switch (machineName) {

            case "Lathe" -> {
                animationView.movePart(part, "Lathe", "Queue2");
                lastQueueByPartId.put(part.getId(), "Queue2");
            }

            case "Milling" -> {
                // Milling completed: decide the next destination.
                if (part.isDrillingDone()) {
                    // Both operations are completed -> Heating.
                    animationView.movePart(part, "Milling", "Queue5");
                    lastQueueByPartId.put(part.getId(), "Queue5");
                } else {
                    // Drilling not done yet -> route to drilling queue.
                    animationView.movePart(part, "Milling", "Queue4");
                    lastQueueByPartId.put(part.getId(), "Queue4");
                }
            }

            case "Drilling" -> {
                // Drilling completed: decide the next destination.
                if (part.isMillingDone()) {
                    // Both operations are completed -> Heating.
                    animationView.movePart(part, "Drilling", "Queue5");
                    lastQueueByPartId.put(part.getId(), "Queue5");
                } else {
                    // Milling not done yet -> route to milling queue.
                    animationView.movePart(part, "Drilling", "Queue3");
                    lastQueueByPartId.put(part.getId(), "Queue3");
                }
            }

            case "HeatTreatment" -> {
                animationView.movePart(part, "Heating", "Queue6");
                lastQueueByPartId.put(part.getId(), "Queue6");
            }

            case "Grinding" -> {
                animationView.movePart(part, "Grinding", "Queue7");
                lastQueueByPartId.put(part.getId(), "Queue7");
            }

            case "QualityControl" -> {
                ProcessEngine pe = (ProcessEngine) engine;

                if (pe.isAccepted(part)) {
                    animationView.incrementReady();
                    animationView.movePart(part, "Quality", "Ready");
                }
                else if (pe.isScrapped(part)) {
                    animationView.incrementScrap();
                    animationView.movePart(part, "Quality", "Scrap");
                }
                else if (pe.isRecycled(part)) {
                    animationView.movePart(part, "Quality", "Queue6");
                }

                // Update progress
                // Update completion progress (accepted + scrapped only).
                int done = pe.getAcceptedParts().size()
                        + pe.getScrappedParts().size();

                double progress = (double) done / pe.getAllParts();
                progressBar.setProgress(progress);
            }
        }
    }

    // Queue log handling
    /**
     * Handles queue log messages and synchronizes queue counters in the UI.
     *
     * @param message simulation log message
     */
    private void handleLog(String message) {

        Integer partId = extractPartId(message);

        // LATHE → Queue1
        if (message.startsWith("LATHE_QUEUE IN")) {
            animationView.incrementQueue("Queue1");
            lastQueueByPartId.put(partId, "Queue1");
        } else if (message.startsWith("LATHE_QUEUE OUT")) {
            animationView.decrementQueue("Queue1");
        }

        // Queue2 (virtual queue).
        if (message.startsWith("QUEUE2 IN")) {
            animationView.incrementQueue("Queue2");
            lastQueueByPartId.put(partId, "Queue2");
        } else if (message.startsWith("QUEUE2 OUT")) {
            animationView.decrementQueue("Queue2");
        }

        // MILLING → Queue4
        if (message.startsWith("MD_MILL IN")) {
            animationView.incrementQueue("Queue4");
            lastQueueByPartId.put(partId, "Queue4");
        } else if (message.startsWith("MD_MILL OUT")) {
            animationView.decrementQueue("Queue4");
        }

        // DRILLING → Queue3
        if (message.startsWith("MD_DRILL IN")) {
            animationView.incrementQueue("Queue3");
            lastQueueByPartId.put(partId, "Queue3");
        } else if (message.startsWith("MD_DRILL OUT")) {
            animationView.decrementQueue("Queue3");
        }

        // HEAT → Queue5
        if (message.startsWith("HEAT_QUEUE IN")) {
            animationView.incrementQueue("Queue5");
            lastQueueByPartId.put(partId, "Queue5");
        } else if (message.startsWith("HEAT_QUEUE OUT")) {
            animationView.decrementQueue("Queue5");
        }

        // GRIND → Queue6
        if (message.startsWith("GRIND_QUEUE IN")) {
            animationView.incrementQueue("Queue6");
            lastQueueByPartId.put(partId, "Queue6");
        } else if (message.startsWith("GRIND_QUEUE OUT")) {
            animationView.decrementQueue("Queue6");
        }

        // QC → Queue7
        if (message.startsWith("QC_QUEUE IN")) {
            animationView.incrementQueue("Queue7");
            lastQueueByPartId.put(partId, "Queue7");
        } else if (message.startsWith("QC_QUEUE OUT")) {
            animationView.decrementQueue("Queue7");
        }
    }


    /**
     * Extracts part id from a log message containing the token "Part <id>".
     *
     * @param msg source message
     * @return parsed part id or {@code null} when missing/invalid
     */
    private Integer extractPartId(String msg) {
        int idx = msg.indexOf("Part ");
        if (idx < 0) return null;

        int start = idx + 5;
        int end = start;
        while (end < msg.length() && Character.isDigit(msg.charAt(end))) end++;

        try {
            return Integer.parseInt(msg.substring(start, end));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Returns the default queue name associated with a machine name.
     *
     * @param machineName UI machine name
     * @return queue identifier or {@code null} when unknown
     */
    private String getQueueForMachine(String machineName) {
        return switch (machineName) {
            case "Lathe" -> "Queue1";
            case "Milling" -> "Queue2";
            case "Drilling" -> "Queue3";
            case "Heating" -> "Queue5";
            case "Grinding" -> "Queue6";
            case "QualityControl" -> "Queue7";
            default -> null;
        };
    }

    // Control actions
    /**
     * Increases simulation speed by reducing delay between simulation ticks.
     */
    @Override
    public void increaseSpeed() { adjustSpeed(0.7); }

    /**
     * Decreases simulation speed by increasing delay between simulation ticks.
     */
    @Override
    public void decreaseSpeed() { adjustSpeed(1.3); }

    /**
     * Multiplies current engine delay by the given factor.
     *
     * @param factor delay multiplier
     */
    private void adjustSpeed(double factor) {
        if (engine == null) return;
        engine.setDelay((long)(engine.getDelay() * factor));
    }

    /**
     * Toggles simulation paused/running state.
     */
    private void togglePause() {
        if (engine == null) return;

        paused = !paused;
        if (paused) engine.pauseSimulation();
        else engine.resumeSimulation();
    }

    /**
     * Stops the simulation thread and resets controller runtime state.
     */
    private void stopSimulation() {
        if (engine != null) {
            engine.stopSimulation();
            try { engine.join(); } catch (InterruptedException ignored) {}
            engine = null;
        }
        paused = false;
    }

    /**
     * Updates machine count labels shown in the animation view.
     */
    private void setMachineLabels() {
        animationView.setMachineLabel("Lathe", "x" + latheSpinner.getValue());
        animationView.setMachineLabel("Milling", "x" + millingSpinner.getValue());
        animationView.setMachineLabel("Drilling", "x" + drillingSpinner.getValue());
        animationView.setMachineLabel("Grinding", "x" + grindingSpinner.getValue());
        animationView.setMachineLabel("Heating", "x1");
        animationView.setMachineLabel("Quality", "x1");
    }


    /**
     * Returns number of parts requested by the user.
     *
     * @return requested part amount
     */
    @Override public int getPartAmount() { return Integer.parseInt(quantityField.getText()); }
    @Override public int getLatheCount() { return latheSpinner.getValue(); }
    @Override public int getMillingCount() { return millingSpinner.getValue(); }
    @Override public int getDrillingCount() { return drillingSpinner.getValue(); }
    @Override public int getGrindingCount() { return grindingSpinner.getValue(); }
    @Override public int getHeatTreatmentCount() { return 1; }
    @Override public int getQualityControlCount() { return 1; }

    /**
     * Returns configured machine count for a specific machine type.
     *
     * @param type machine type key
     * @return machine count for the given type, or {@code 1} when unknown
     */
    @Override
    public int getMachineCountForType(String type) {
        return switch (type) {
            case "Lathe" -> getLatheCount();
            case "Milling" -> getMillingCount();
            case "Drilling" -> getDrillingCount();
            case "Grinding" -> getGrindingCount();
            case "HeatTreatment" -> getHeatTreatmentCount();
            case "QualityControl" -> getQualityControlCount();
            default -> 1;
        };
    }

    /**
     * Receives simulation end time and enables statistics button.
     *
     * @param time simulation completion timestamp
     */
    @Override
    public void showEndTime(double time) {
        System.out.println("Simulation finished at: " + time);
        statsBtn.setDisable(false);
    }

    @Override
    public void visualiseCustomer() {}

    @Override
    public void onPartFinished(Part part, Machine machine, double time) {

    }

    @Override
    public void onPartArrived(Part part, Machine machine, double time) {
        Platform.runLater(() -> handleArrival(part, machine));
    }


    @Override
    public void onLogEvent(String message, double time) {

    }

    /**
     * Opens the statistics window and injects calculated simulation statistics.
     */
    private void openStatisticsWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/statistics.fxml"));
            Parent root = loader.load();

            // Create statistics object.
            SimulationStats stats = new SimulationStats((ProcessEngine) engine);

            // Pass statistics to controller.
            StatisticsController controller = loader.getController();
            controller.setStats(stats);

            Stage stage = new Stage();
            stage.setTitle("Simulation Statistics");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


}
