package view;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import model.simulation.ProcessingPoint;
import model.statistics.SimulationStats;
import model.simulation.ProcessEngine;

public class StatisticsController {

    @FXML private Label avgTimeLabel;
    @FXML private Label avgBlockLabel;
    @FXML private Label efficiencyLabel;

    @FXML private BarChart<String, Number> busyChart;
    @FXML private PieChart qcPie;

    private SimulationStats stats;

    public void setStats(SimulationStats stats) {
        this.stats = stats;
        fillData();
    }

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
