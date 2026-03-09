package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import model.entity.Machine;
import model.entity.Part;
import model.simulation.Engine;
import model.simulation.ProcessEngine;
import model.simulation.SimulationListener;
import view.SimulationAnimationView;

public class SimulationController implements IControllerVtoM, IControllerMtoV {

    @FXML private ComboBox<String> detailTypeCombo;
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

    @FXML private ProgressBar progressBar;

    @FXML private Pane animationPane;
    private SimulationAnimationView animationView;

    private Engine engine;
    private boolean paused = false;

    // === ИНИЦИАЛИЗАЦИЯ UI ===
    @FXML
    public void initialize() {
        detailTypeCombo.getItems().addAll("Shaft-A", "Shaft-B", "Shaft-C");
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

        // === ВСТРАИВАЕМ НОВУЮ АНИМАЦИЮ ===
        animationView = new SimulationAnimationView();
        animationPane.getChildren().add(animationView.getRoot());
        animationView.bindToPane(animationPane);
    }


    // === ЗАПУСК СИМУЛЯЦИИ ===
    public void startSimulation() {

        // 1) Если симуляция существует и стоит на паузе — просто продолжаем
        if (engine != null && engine.isPaused()) {
            paused = false;
            engine.resumeSimulation();
            System.out.println("[CONTROLLER] Resume simulation");
            return;
        }

        // 2) Если симуляция идёт — сначала останавливаем её
        stopSimulation();
        paused = false;

        // 3) Запускаем новую симуляцию
        ProcessEngine.reset();
        engine = ProcessEngine.getInstance(this, this);

        engine.setDelay(20);

        // === ПОДКЛЮЧАЕМ СОБЫТИЯ К АНИМАЦИИ ===
        engine.addListener(new SimulationListener() {

            @Override
            public void onPartArrived(Part part, Machine machine, double time) {
                Platform.runLater(() -> handleArrival(part, machine));
            }

            @Override
            public void onPartFinished(Part part, Machine machine, double time) {
                Platform.runLater(() -> handleFinish(part, machine));
            }
        });

        engine.startSimulation();
        System.out.println("[CONTROLLER] New simulation started");
    }

    // === ОБРАБОТКА СОБЫТИЙ ОТ СИМУЛЯТОРА ===

    private void handleArrival(Part part, Machine machine) {
        String machineName = machine.getType();

        // Обновляем рамочку возле станка
        animationView.setMachineProcessing(machineName, part);

        // Двигаем деталь из очереди к станку
        String queueName = getQueueForMachine(machineName);
        if (queueName != null) {
            animationView.movePart(part, queueName, machineName);
        }
    }

    private void handleFinish(Part part, Machine machine) {
        String machineName = machine.getType();

        // Станок освобождается
        animationView.setMachineProcessing(machineName, null);

        // Куда идёт деталь дальше?
        switch (machineName) {
            case "Lathe" -> animationView.movePart(part, "Lathe", "Queue2");
            case "Milling" -> animationView.movePart(part, "Milling", "Queue3");
            case "Drilling" -> animationView.movePart(part, "Drilling", "Queue5");
            case "Heating" -> animationView.movePart(part, "Heating", "Queue6");
            case "Grinding" -> animationView.movePart(part, "Grinding", "Queue7");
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
                    // назад на шлифовку
                    animationView.movePart(part, "Quality", "Queue6");
                }
            }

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
    public void increaseSpeed() {
        adjustSpeed(0.7);
    }

    @Override
    public void decreaseSpeed() {
        adjustSpeed(1.3);
    }

    private void adjustSpeed(double factor) {
        if (engine == null) return;
        long d = engine.getDelay();
        engine.setDelay((long)(d * factor));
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
            try {
                engine.join();
            } catch (InterruptedException ignored) {}
            engine = null;
        }
        paused = false;
    }

    // === РЕАЛИЗАЦИЯ ИНТЕРФЕЙСОВ ===
    @Override
    public int getPartAmount() {
        return Integer.parseInt(quantityField.getText());
    }

    @Override
    public int getLatheCount() {
        return latheSpinner.getValue();
    }

    @Override
    public int getMillingCount() {
        return millingSpinner.getValue();
    }

    @Override
    public int getDrillingCount() {
        return drillingSpinner.getValue();
    }

    @Override
    public int getGrindingCount() {
        return grindingSpinner.getValue();
    }

    @Override
    public int getHeatTreatmentCount() {
        return 1;
    }

    @Override
    public int getQualityControlCount() {
        return 1;
    }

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
    }

    @Override
    public void visualiseCustomer() {
        // если понадобится — добавим
    }
}
