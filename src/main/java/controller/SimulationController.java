package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import model.entity.Machine;
import model.entity.Part;
import model.simulation.Engine;
import model.simulation.ProcessEngine;
import model.simulation.SimulationListener;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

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
    @FXML private Canvas canvas;

    // === ВИЗУАЛЬНЫЕ ДАННЫЕ ===
    private static class VisualPart {
        double x, y;
        double targetX, targetY;
        boolean finished = false;

        VisualPart(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    private final Map<Part, VisualPart> visualParts = new HashMap<>();
    private final List<VisualPart> activeParts = new CopyOnWriteArrayList<>();
    private final Map<Machine, double[]> machineCoords = new HashMap<>();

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

        drawStatic();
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
        stopSimulation(); // теперь поток гарантированно завершён
        paused = false;

        // 3) Запускаем новую симуляцию
        ProcessEngine.reset();
        engine = ProcessEngine.getInstance(this, this);

        engine.setDelay(20);

        visualParts.clear();
        activeParts.clear();
        machineCoords.clear();

        buildMachineLayout();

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
        startAnimationLoop();

        System.out.println("[CONTROLLER] New simulation started");
    }


    @Override
    public void increaseSpeed() {
        adjustSpeed(0.7);
    }

    @Override
    public void decreaseSpeed() {
        adjustSpeed(1.3);
    }

    // === ОБРАБОТКА СОБЫТИЙ ===
    private void handleArrival(Part part, Machine machine) {
        double[] coords = machineCoords.get(machine);
        if (coords == null) return;

        VisualPart vp = new VisualPart(40, canvas.getHeight() / 2);
        vp.targetX = coords[0];
        vp.targetY = coords[1];

        visualParts.put(part, vp);
        activeParts.add(vp);
    }

    private void handleFinish(Part part, Machine machine) {
        VisualPart vp = visualParts.get(part);
        if (vp != null) vp.finished = true;
    }

    // === АНИМАЦИЯ ===
    private void startAnimationLoop() {
        Thread t = new Thread(() -> {
            while (engine != null && engine.isRunning()) {
                if (!paused) {
                    animateParts();
                    Platform.runLater(this::draw);
                }
                try { Thread.sleep(30); } catch (Exception ignored) {}
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void animateParts() {
        for (VisualPart vp : activeParts) {
            if (vp.finished) {
                activeParts.remove(vp);
                continue;
            }

            double dx = vp.targetX - vp.x;
            double dy = vp.targetY - vp.y;
            double dist = Math.sqrt(dx*dx + dy*dy);

            if (dist > 1) {
                vp.x += dx / dist * 2;
                vp.y += dy / dist * 2;
            }
        }
    }

    // === РИСОВАНИЕ ===
    private void drawStatic() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.LIGHTGRAY);
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setFill(Color.BLACK);
        g.fillText("Press Start to begin simulation", 20, 20);
    }

    private void draw() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.WHITE);
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        g.setFill(Color.LIGHTBLUE);
        for (double[] c : machineCoords.values()) {
            g.fillRoundRect(c[0] - 40, c[1] - 20, 80, 40, 10, 10);
        }

        g.setFill(Color.ORANGE);
        for (VisualPart vp : activeParts) {
            g.fillOval(vp.x - 5, vp.y - 5, 10, 10);
        }
    }

    // === РАЗМЕТКА СТАНКОВ ===
    private void buildMachineLayout() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();

        double[] cols = { w * 0.10, w * 0.30, w * 0.50, w * 0.70, w * 0.90 };

        List<Machine> machines = ((ProcessEngine) engine).getAllMachines();

        int i = 0;
        for (Machine m : machines) {
            double x = cols[Math.min(i, cols.length - 1)];
            double y = h * (0.1 + 0.15 * (i % 5));
            machineCoords.put(m, new double[]{x, y});
            i++;
        }
    }


    // === КНОПКИ ===
    private void adjustSpeed(double factor) {
        long d = engine.getDelay();
        engine.setDelay((long)(d * factor));
    }

    private void togglePause() {
        if (engine == null) return;

        paused = !paused;

        if (paused) {
            engine.pauseSimulation();   // ставим модель на паузу
        } else {
            engine.resumeSimulation();  // продолжаем модель
        }
    }


    private void stopSimulation() {
        if (engine != null) {
            engine.stopSimulation();

            // ЖДЁМ, пока поток завершится
            try {
                engine.join();
            } catch (InterruptedException ignored) {}

            engine = null; // ВАЖНО!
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
