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

    private final Group root = new Group();      // ← единственный корневой контейнер
    private final Group sceneRoot = new Group(); // ← всё масштабируется внутри него

    private Canvas backgroundCanvas;
    private Canvas dynamicCanvas;

    private GraphicsContext bg;
    private GraphicsContext dg;

    private final Map<String, Point2D> nodeCoords = new HashMap<>();
    private final Map<String, Label> queueLabels = new HashMap<>();
    private final Map<String, Label> machineLabels = new HashMap<>();

    private final List<MovingPart> movingParts = new ArrayList<>();

    private AnimationTimer timer;

    private static final double BASE_WIDTH = 1300;
    private static final double BASE_HEIGHT = 650;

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
        startAnimation();
    }

    // === ROOT ===
    private void initRoot() {

        backgroundCanvas = new Canvas(BASE_WIDTH, BASE_HEIGHT);
        dynamicCanvas = new Canvas(BASE_WIDTH, BASE_HEIGHT);

        bg = backgroundCanvas.getGraphicsContext2D();
        dg = dynamicCanvas.getGraphicsContext2D();

        sceneRoot.getChildren().addAll(backgroundCanvas, dynamicCanvas);

        root.getChildren().add(sceneRoot); // ← только один контейнер
    }

    public Pane getRoot() {
        return new Pane(root); // ← Pane только как оболочка для FXML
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

        sceneRoot.setScaleX(scale);
        sceneRoot.setScaleY(scale);

        sceneRoot.setLayoutX(0);
        sceneRoot.setLayoutY(0);
    }

    // === ФОН ===
    private void loadBackground() {
        Image img = new Image("img/process.png");
        bg.drawImage(img, 0, 0);
    }

    // === КООРДИНАТЫ ===
    private void defineLayout() {

        nodeCoords.put("Queue1", new Point2D(125, 255));
        nodeCoords.put("Queue2", new Point2D(300, 255));
        nodeCoords.put("Queue3", new Point2D(480, 255));
        nodeCoords.put("Queue4", new Point2D(480, 315));
        nodeCoords.put("Queue5", new Point2D(660, 255));
        nodeCoords.put("Queue6", new Point2D(840, 255));
        nodeCoords.put("Queue7", new Point2D(1020, 255));

        nodeCoords.put("Lathe",    new Point2D(125, 175));
        nodeCoords.put("Milling",  new Point2D(300, 175));
        nodeCoords.put("Drilling", new Point2D(480, 175));
        nodeCoords.put("Heating",  new Point2D(660, 175));
        nodeCoords.put("Grinding", new Point2D(840, 175));
        nodeCoords.put("Quality",  new Point2D(1020, 175));

        nodeCoords.put("Ready", new Point2D(1180, 130));
        nodeCoords.put("Scrap", new Point2D(1180, 230));
    }

    // === LABELS ===
    private void placeLabels() {

        for (String key : nodeCoords.keySet()) {

            Point2D p = nodeCoords.get(key);

            Label label = new Label("0");
            label.setStyle("-fx-border-color: black; -fx-background-color: white; -fx-padding: 3;");

            label.setLayoutX(p.getX() + 5);
            label.setLayoutY(p.getY() - 10);

            sceneRoot.getChildren().add(label);

            if (key.startsWith("Queue") || key.equals("Ready") || key.equals("Scrap")) {
                queueLabels.put(key, label);
            } else {
                machineLabels.put(key, label);
                label.setText("—");
            }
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

    public void setMachineProcessing(String machineName, Part p) {
        Label l = machineLabels.get(machineName);
        if (l != null) l.setText(p == null ? "—" : "P" + p.getId());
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
}
