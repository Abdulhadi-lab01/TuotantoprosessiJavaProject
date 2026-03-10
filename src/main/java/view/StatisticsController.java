package view;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import model.simulation.ProcessingPoint;
import model.statistics.SimulationStats;
import model.simulation.ProcessEngine;

/**
 * Controller for the statistics view displaying simulation results.
 * Manages the visualization of simulation metrics including:
 * - Average part completion time
 * - Scrap count
 * - Factory efficiency
 * - Machine busy time bar chart
 * - Quality control pie chart (accepted vs scrapped)
 */
public class StatisticsController {

    /** Label displaying average part completion time */
    @FXML private Label avgTimeLabel;

    /** Label displaying scrap count */
    @FXML private Label avgBlockLabel;

    /** Label displaying factory efficiency */
    @FXML private Label efficiencyLabel;

    /** Bar chart showing busy time for each machine */
    @FXML private BarChart<String, Number> busyChart;

    /** Pie chart showing quality control results (accepted vs scrapped) */
    @FXML private PieChart qcPie;

    private SimulationStats stats;

    /**
     * Sets the simulation statistics and populates the view with data.
     *
     * @param stats the simulation statistics to display
     */
    public void setStats(SimulationStats stats) {
        this.stats = stats;
        fillData();
    }

    /**
     * Fills the view components with data from simulation statistics.
     * Updates labels, bar chart, and pie chart with current simulation results.
     */
    private void fillData() {

        ProcessEngine engine = stats.getEngine();

        // === LABELS ===
        avgTimeLabel.setText("Avg part completion time: " + String.format("%.3f", stats.getAvgTotalTime()));
        avgBlockLabel.setText("Scrap count: " + stats.getScrapCount());
        efficiencyLabel.setText("Factory efficiency: " + String.format("%.3f", stats.getEfficiency()));

        // === BUSY TIME BAR CHART ===
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Busy time");

        for (ProcessingPoint point : engine.getAllProcessingPoints()) {
            series.getData().add(new XYChart.Data<>(
                    point.getMachine().getName(),
                    point.getTotalActualTime()
            ));
        }

        busyChart.getData().clear();
        busyChart.getData().add(series);

        // === QC PIE CHART ===
        int accepted = engine.getAcceptedParts().size();
        int scrapped = engine.getScrappedParts().size();

        qcPie.getData().clear();
        qcPie.getData().add(new PieChart.Data("Accepted", accepted));
        qcPie.getData().add(new PieChart.Data("Scrapped", scrapped));
    }


}
