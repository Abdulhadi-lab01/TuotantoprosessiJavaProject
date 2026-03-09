package view;

import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import model.entity.Part;

import java.util.*;

public class SimulationAnimationView {

    private final Group root = new Group();      // всё, что масштабируется
    private final Pane labelsLayer = new Pane(); // слой для лейблов поверх Canvas

    private Canvas backgroundCanvas;
    private Canvas dynamicCanvas;

    private GraphicsContext bg;
    private GraphicsContext dg;

    private final Map<String, Point2D> nodeCoords = new HashMap<>();
    private final Map<String, Label> queueLabels = new HashMap<>();
    private final Map<String, Label> machineLabels = new HashMap<>();

    private final List<MovingPart> movingParts = new ArrayList<>();

    private AnimationTimer timer;

    // Реальный размер твоей картинки
    private static final double BASE_WIDTH = 761;
    private static final double BASE_HEIGHT = 641;

    private static class MovingPart {
        double x, y;
        double tx, ty;
        Part part;

        MovingPart(double x, double y, double tx, double ty, Part p) {
            this.x = x;
            this.y = y;
            this.tx = tx;
            this.ty = ty;
            this.part = p;
        }
    }

    public SimulationAnimationView() {
        initRoot();
        loadBackground();
        defineLayout();
        placeLabels();
        placeMachineLabels();
        startAnimation();
    }

    // === ROOT ===
    private void initRoot() {

        backgroundCanvas = new Canvas(BASE_WIDTH, BASE_HEIGHT);
        dynamicCanvas = new Canvas(BASE_WIDTH, BASE_HEIGHT);

        bg = backgroundCanvas.getGraphicsContext2D();
        dg = dynamicCanvas.getGraphicsContext2D();

        root.getChildren().addAll(backgroundCanvas, dynamicCanvas, labelsLayer);
    }

    public Group getRoot() {
        return root; // ← больше НИКАКИХ Pane поверх root
    }

    public void bindToPane(Pane pane) {
        pane.widthProperty().addListener((obs, oldVal, newVal) -> updateScale(pane));
        pane.heightProperty().addListener((obs, oldVal, newVal) -> updateScale(pane));
    }

    private void updateScale(Pane pane) {

        double scale = Math.min(
                pane.getWidth() / BASE_WIDTH,
                pane.getHeight() / BASE_HEIGHT
        );

        root.setScaleX(scale);
        root.setScaleY(scale);

        root.setLayoutX(0);
        root.setLayoutY(0);
    }

    // === ФОН ===
    private void loadBackground() {
        Image img = new Image("img/process.png");
        bg.drawImage(img, 0, 0, BASE_WIDTH, BASE_HEIGHT);
    }

    // === КООРДИНАТЫ ===
    private void defineLayout() {

        // Очереди
        nodeCoords.put("Queue1", new Point2D(65, 120));
        nodeCoords.put("Queue2", new Point2D(305, 120));
        nodeCoords.put("Queue3", new Point2D(385, 120));
        nodeCoords.put("Queue4", new Point2D(466, 120));
        nodeCoords.put("Queue5", new Point2D(585, 120));
        nodeCoords.put("Queue6", new Point2D(705, 120));
        nodeCoords.put("Queue7", new Point2D(705, 340));

// Станки
        nodeCoords.put("Lathe",    new Point2D(147, 149));
        nodeCoords.put("Milling",  new Point2D(444, 10));
        nodeCoords.put("Drilling", new Point2D(444, 237));
        nodeCoords.put("Heating",  new Point2D(704, 10));
        nodeCoords.put("Grinding", new Point2D(704, 227));
        nodeCoords.put("Quality",  new Point2D(704, 447));

// Финальные
        nodeCoords.put("Ready", new Point2D(570, 447));
        nodeCoords.put("Scrap", new Point2D(694, 565));

    }

    // === LABELS ===
    private void placeLabels() {

        for (String key : nodeCoords.keySet()) {

            Point2D p = nodeCoords.get(key);

            Label label = new Label("0");
            label.setStyle("-fx-border-color: black; -fx-background-color: white; -fx-padding: 3;");

            label.setLayoutX(p.getX() + 5);
            label.setLayoutY(p.getY() - 10);

            labelsLayer.getChildren().add(label);

            if (key.startsWith("Queue") || key.equals("Ready") || key.equals("Scrap")) {
                queueLabels.put(key, label);
                label.setText("0");
            }
        }
    }

    private void placeMachineLabels() {
        for (String key : List.of("Lathe", "Milling", "Drilling", "Heating", "Grinding", "Quality")) {

            Point2D p = nodeCoords.get(key);

            Label label = new Label("—");
            label.setStyle("-fx-border-color: black; -fx-background-color: white; -fx-padding: 3;");
            label.setLayoutX(p.getX() + 5);
            label.setLayoutY(p.getY() - 10);

            labelsLayer.getChildren().add(label);
            machineLabels.put(key, label);
        }
    }


    // === АНИМАЦИЯ ===
    private void startAnimation() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();
                draw();
            }
        };
        timer.start();
    }

    private void update() {
        Iterator<MovingPart> it = movingParts.iterator();
        while (it.hasNext()) {
            MovingPart mp = it.next();

            double dx = mp.tx - mp.x;
            double dy = mp.ty - mp.y;
            double dist = Math.sqrt(dx * dx + dy * dy);

            if (dist < 2) {
                it.remove();
                continue;
            }

            mp.x += dx / dist * 3;
            mp.y += dy / dist * 3;
        }
    }

    private void draw() {
        dg.clearRect(0, 0, dynamicCanvas.getWidth(), dynamicCanvas.getHeight());

        dg.setFill(Color.ORANGE);
        for (MovingPart mp : movingParts) {
            dg.fillRect(mp.x - 5, mp.y - 5, 10, 10);
        }
    }

    // === ПУБЛИЧНЫЕ МЕТОДЫ ===

    public void movePart(Part part, String fromNode, String toNode) {
        Point2D start = nodeCoords.get(fromNode);
        Point2D end = nodeCoords.get(toNode);

        movingParts.add(new MovingPart(start.getX(), start.getY(), end.getX(), end.getY(), part));
    }

    public void setMachineProcessing(String machineName, Part p) {}

    public void setMachineLabel(String machineName, String text) {
        Label label = machineLabels.get(machineName);
        if (label != null) {
            label.setText(text);
        }
    }

    public void setQueueCount(String queueName, int count) {
        Label l = queueLabels.get(queueName);
        if (l != null) l.setText(String.valueOf(count));
    }

    public void incrementReady() {
        Label l = queueLabels.get("Ready");
        l.setText(String.valueOf(Integer.parseInt(l.getText()) + 1));
    }

    public void incrementScrap() {
        Label l = queueLabels.get("Scrap");
        l.setText(String.valueOf(Integer.parseInt(l.getText()) + 1));
    }

    public void incrementQueue(String queueName) {
        Label lbl = queueLabels.get(queueName);
        if (lbl == null) return;

        int current = parseIntSafe(lbl.getText());
        lbl.setText(String.valueOf(current + 1));
    }

    public void decrementQueue(String queueName) {
        Label lbl = queueLabels.get(queueName);
        if (lbl == null) return;

        int current = parseIntSafe(lbl.getText());
        int next = Math.max(0, current - 1); // защита от отрицательных значений
        lbl.setText(String.valueOf(next));
    }

    private int parseIntSafe(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    public void resetAll() {
        // очереди и финальные
        for (Label l : queueLabels.values()) {
            l.setText("0");
        }
        movingParts.clear();
    }
}
