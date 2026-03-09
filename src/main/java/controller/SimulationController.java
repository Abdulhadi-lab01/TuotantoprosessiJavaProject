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

    // карта: id детали → последняя очередь, куда она заходила
    private final Map<Integer, String> lastQueueByPartId = new HashMap<>();

    PartDao partDao = new PartDao();
    List<Part> availableParts = partDao.getAllParts();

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

    private String getUiMachineName(String name) {
        if (name.contains("Lathe")) return "Lathe";
        if (name.contains("Milling")) return "Milling";
        if (name.contains("Drilling")) return "Drilling";
        if (name.contains("Hardening") || name.contains("Heat")) return "Heating";
        if (name.contains("Grinding")) return "Grinding";
        if (name.contains("Quality")) return "Quality";
        return name;
    }


    // === ЗАПУСК СИМУЛЯЦИИ ===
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

        // сброс визуала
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

    // === ОБРАБОТКА ПРИБЫТИЯ НА СТАНОК ===
    private void handleArrival(Part part, Machine machine) {

        if (machine == null) return;

        String machineName = getUiMachineName(machine.getName());

        animationView.setMachineProcessing(machineName, part);

        String fromQueue = lastQueueByPartId.get(part.getId());
        if (fromQueue == null) {
            fromQueue = getQueueForMachine(machineName);
        }

        // Queue2 → Milling/Drilling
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

        // обычное движение
        if (fromQueue != null) {
            animationView.movePart(part, fromQueue, machineName);
            lastQueueByPartId.put(part.getId(), machineName);
        }
    }

    // === ОБРАБОТКА ЗАВЕРШЕНИЯ ОБРАБОТКИ ===
    private void handleFinish(Part part, Machine machine) {
        String machineName = machine.getType();

        animationView.setMachineProcessing(machineName, null);

        switch (machineName) {

            case "Lathe" -> {
                animationView.movePart(part, "Lathe", "Queue2");
                lastQueueByPartId.put(part.getId(), "Queue2");
            }

            case "Milling" -> {
                // Milling закончено — решаем, куда дальше
                if (part.isDrillingDone()) {
                    // Обе операции выполнены → Heating
                    animationView.movePart(part, "Milling", "Queue5");
                    lastQueueByPartId.put(part.getId(), "Queue5");
                } else {
                    // Drilling ещё не было → отправляем в очередь сверловки
                    animationView.movePart(part, "Milling", "Queue4");
                    lastQueueByPartId.put(part.getId(), "Queue4");
                }
            }

            case "Drilling" -> {
                // Drilling закончено — решаем, куда дальше
                if (part.isMillingDone()) {
                    // Обе операции выполнены → Heating
                    animationView.movePart(part, "Drilling", "Queue5");
                    lastQueueByPartId.put(part.getId(), "Queue5");
                } else {
                    // Milling ещё не было → отправляем в очередь фрезеровки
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

                // --- обновляем прогресс ---
                int done = pe.getAcceptedParts().size()
                        + pe.getScrappedParts().size();

                double progress = (double) done / pe.getAllParts();
                progressBar.setProgress(progress);
            }
        }
    }

    // === ОБРАБОТКА ЛОГОВ ОЧЕРЕДЕЙ ===
    private void handleLog(String message) {

        Integer partId = extractPartId(message);

        // LATHE → Queue1
        if (message.startsWith("LATHE_QUEUE IN")) {
            animationView.incrementQueue("Queue1");
            lastQueueByPartId.put(partId, "Queue1");
        } else if (message.startsWith("LATHE_QUEUE OUT")) {
            animationView.decrementQueue("Queue1");
        }

        // Queue2 (виртуальная)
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

    // === КНОПКИ ===
    @Override
    public void increaseSpeed() { adjustSpeed(0.7); }

    @Override
    public void decreaseSpeed() { adjustSpeed(1.3); }

    private void adjustSpeed(double factor) {
        if (engine == null) return;
        engine.setDelay((long)(engine.getDelay() * factor));
    }

    private void togglePause() {
        if (engine == null) return;

        paused = !paused;
        if (paused) engine.pauseSimulation();
        else engine.resumeSimulation();
    }

    private void stopSimulation() {
        if (engine != null) {
            engine.stopSimulation();
            try { engine.join(); } catch (InterruptedException ignored) {}
            engine = null;
        }
        paused = false;
    }

    private void setMachineLabels() {
        animationView.setMachineLabel("Lathe", "x" + latheSpinner.getValue());
        animationView.setMachineLabel("Milling", "x" + millingSpinner.getValue());
        animationView.setMachineLabel("Drilling", "x" + drillingSpinner.getValue());
        animationView.setMachineLabel("Grinding", "x" + grindingSpinner.getValue());
        animationView.setMachineLabel("Heating", "x1");
        animationView.setMachineLabel("Quality", "x1");
    }


    // === ИНТЕРФЕЙСЫ ===
    @Override public int getPartAmount() { return Integer.parseInt(quantityField.getText()); }
    @Override public int getLatheCount() { return latheSpinner.getValue(); }
    @Override public int getMillingCount() { return millingSpinner.getValue(); }
    @Override public int getDrillingCount() { return drillingSpinner.getValue(); }
    @Override public int getGrindingCount() { return grindingSpinner.getValue(); }
    @Override public int getHeatTreatmentCount() { return 1; }
    @Override public int getQualityControlCount() { return 1; }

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

    private void openStatisticsWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/statistics.fxml"));
            Parent root = loader.load();

            // создаём stats
            SimulationStats stats = new SimulationStats((ProcessEngine) engine);

            // передаём в контроллер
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
