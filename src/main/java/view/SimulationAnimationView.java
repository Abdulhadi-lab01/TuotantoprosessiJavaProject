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

/**
 * JavaFX view component for animating the manufacturing simulation.
 * Provides visual representation of:
 * - Manufacturing process flow diagram with background image
 * - Moving parts animated between stations
 * - Queue counts at each station
 * - Machine processing status labels
 * - Real-time updates synchronized with simulation events
 * Uses canvas-based rendering with automatic scaling to fit the parent pane.
 */
public class SimulationAnimationView {

    private final Group root = new Group();      // everything that scales
    private final Pane labelsLayer = new Pane(); // layer for labels on top of Canvas

    private Canvas backgroundCanvas;
    private Canvas dynamicCanvas;

    private GraphicsContext bg;
    private GraphicsContext dg;

    private final Map<String, Point2D> nodeCoords = new HashMap<>();
    private final Map<String, Label> queueLabels = new HashMap<>();
    private final Map<String, Label> machineLabels = new HashMap<>();

    private final List<MovingPart> movingParts = new ArrayList<>();

    private AnimationTimer timer;

    /** Actual width of the background image */
    private static final double BASE_WIDTH = 761;

    /** Actual height of the background image */
    private static final double BASE_HEIGHT = 641;

    /**
     * Inner class representing a part moving between stations in the animation.
     * Tracks current position and target position for smooth animation.
     */
    private static class MovingPart {
        double x, y;      // current position
        double tx, ty;    // target position
        Part part;

        /**
         * Constructs a new MovingPart.
         *
         * @param x starting x coordinate
         * @param y starting y coordinate
         * @param tx target x coordinate
         * @param ty target y coordinate
         * @param p the part being moved
         */
        MovingPart(double x, double y, double tx, double ty, Part p) {
            this.x = x;
            this.y = y;
            this.tx = tx;
            this.ty = ty;
            this.part = p;
        }
    }

    /**
     * Constructs a new SimulationAnimationView.
     * Initializes all components, loads the background, sets up layout,
     * places labels, and starts the animation timer.
     */
    public SimulationAnimationView() {
        initRoot();
        loadBackground();
        defineLayout();
        placeLabels();
        placeMachineLabels();
        startAnimation();
    }

    /**
     * Initializes the root group with canvas layers.
     * Creates background and dynamic canvases and adds them to the root group.
     */
    private void initRoot() {

        backgroundCanvas = new Canvas(BASE_WIDTH, BASE_HEIGHT);
        dynamicCanvas = new Canvas(BASE_WIDTH, BASE_HEIGHT);

        bg = backgroundCanvas.getGraphicsContext2D();
        dg = dynamicCanvas.getGraphicsContext2D();

        root.getChildren().addAll(backgroundCanvas, dynamicCanvas, labelsLayer);
    }

    /**
     * Gets the root group containing all visual elements.
     *
     * @return the root Group (no additional Pane on top)
     */
    public Group getRoot() {
        return root; // no additional Pane on top of root
    }

    /**
     * Binds the animation view to a pane for automatic scaling.
     * Updates scale whenever the pane size changes to maintain aspect ratio.
     *
     * @param pane the parent pane to bind to
     */
    public void bindToPane(Pane pane) {
        pane.widthProperty().addListener((obs, oldVal, newVal) -> updateScale(pane));
        pane.heightProperty().addListener((obs, oldVal, newVal) -> updateScale(pane));
    }

    /**
     * Updates the scale of the root group to fit the pane while maintaining aspect ratio.
     *
     * @param pane the parent pane
     */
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

    /**
     * Loads and draws the background process image.
     */
    private void loadBackground() {
        Image img = new Image("img/process.png");
        bg.drawImage(img, 0, 0, BASE_WIDTH, BASE_HEIGHT);
    }

    /**
     * Defines the layout by setting coordinates for all nodes (queues, machines, and final destinations).
     * Maps logical node names to their visual positions on the process diagram.
     */
    private void defineLayout() {

        // Queues
        nodeCoords.put("Queue1", new Point2D(65, 120));
        nodeCoords.put("Queue2", new Point2D(305, 120));
        nodeCoords.put("Queue3", new Point2D(385, 120));
        nodeCoords.put("Queue4", new Point2D(466, 120));
        nodeCoords.put("Queue5", new Point2D(585, 120));
        nodeCoords.put("Queue6", new Point2D(705, 120));
        nodeCoords.put("Queue7", new Point2D(705, 340));

        // Machines
        nodeCoords.put("Lathe",    new Point2D(147, 149));
        nodeCoords.put("Milling",  new Point2D(444, 10));
        nodeCoords.put("Drilling", new Point2D(444, 237));
        nodeCoords.put("Heating",  new Point2D(704, 10));
        nodeCoords.put("Grinding", new Point2D(704, 227));
        nodeCoords.put("Quality",  new Point2D(704, 447));

        // Final destinations
        nodeCoords.put("Ready", new Point2D(570, 447));
        nodeCoords.put("Scrap", new Point2D(694, 565));

    }

    /**
     * Places labels at all node positions.
     * Creates and positions labels for queues and final destinations (Ready, Scrap).
     */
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

    /**
     * Places status labels at each machine position.
     * Creates labels to display machine processing status.
     */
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


    /**
     * Starts the animation timer for continuous rendering.
     * The timer updates and redraws the animation on each frame.
     */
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

    /**
     * Updates the positions of all moving parts.
     * Moves parts toward their targets and removes them when they arrive.
     */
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

    /**
     * Draws all moving parts on the dynamic canvas.
     * Clears the canvas and redraws all parts as orange rectangles.
     */
    private void draw() {
        dg.clearRect(0, 0, dynamicCanvas.getWidth(), dynamicCanvas.getHeight());

        dg.setFill(Color.ORANGE);
        for (MovingPart mp : movingParts) {
            dg.fillRect(mp.x - 5, mp.y - 5, 10, 10);
        }
    }

    // === PUBLIC METHODS ===

    /**
     * Animates a part moving from one node to another.
     *
     * @param part the part to move
     * @param fromNode the starting node name
     * @param toNode the destination node name
     */
    public void movePart(Part part, String fromNode, String toNode) {
        Point2D start = nodeCoords.get(fromNode);
        Point2D end = nodeCoords.get(toNode);

        movingParts.add(new MovingPart(start.getX(), start.getY(), end.getX(), end.getY(), part));
    }

    /**
     * Sets the machine processing status (currently not implemented).
     *
     * @param machineName the machine name
     * @param p the part being processed
     */
    public void setMachineProcessing(String machineName, Part p) {}

    /**
     * Updates the text label for a machine.
     *
     * @param machineName the machine name
     * @param text the text to display
     */
    public void setMachineLabel(String machineName, String text) {
        Label label = machineLabels.get(machineName);
        if (label != null) {
            label.setText(text);
        }
    }

    /**
     * Sets the queue count label for a specific queue.
     *
     * @param queueName the queue name
     * @param count the number of parts in the queue
     */
    public void setQueueCount(String queueName, int count) {
        Label l = queueLabels.get(queueName);
        if (l != null) l.setText(String.valueOf(count));
    }

    /**
     * Increments the Ready counter.
     */
    public void incrementReady() {
        Label l = queueLabels.get("Ready");
        l.setText(String.valueOf(Integer.parseInt(l.getText()) + 1));
    }

    /**
     * Increments the Scrap counter.
     */
    public void incrementScrap() {
        Label l = queueLabels.get("Scrap");
        l.setText(String.valueOf(Integer.parseInt(l.getText()) + 1));
    }

    /**
     * Increments the count for a specific queue.
     *
     * @param queueName the queue name
     */
    public void incrementQueue(String queueName) {
        Label lbl = queueLabels.get(queueName);
        if (lbl == null) return;

        int current = parseIntSafe(lbl.getText());
        lbl.setText(String.valueOf(current + 1));
    }

    /**
     * Decrements the count for a specific queue.
     * Prevents negative values.
     *
     * @param queueName the queue name
     */
    public void decrementQueue(String queueName) {
        Label lbl = queueLabels.get(queueName);
        if (lbl == null) return;

        int current = parseIntSafe(lbl.getText());
        int next = Math.max(0, current - 1); // protection against negative values
        lbl.setText(String.valueOf(next));
    }

    /**
     * Safely parses an integer from text, returning 0 if parsing fails.
     *
     * @param text the text to parse
     * @return the parsed integer, or 0 if parsing fails
     */
    private int parseIntSafe(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Resets all counters and clears all moving parts.
     * Sets all queue labels and final destination labels to "0".
     */
    public void resetAll() {
        // queues and final destinations
        for (Label l : queueLabels.values()) {
            l.setText("0");
        }
        movingParts.clear();
    }
}
