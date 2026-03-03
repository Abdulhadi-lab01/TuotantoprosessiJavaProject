package app;

import model.util.random.TimeRandomaizing;
import model.dao.MachineDao;
import model.dao.PartDao;
import model.dao.StatisticsDao;
import model.datasource.DatabaseInitializer;
import model.entity.Machine;
import model.entity.Part;
import model.entity.QueueModel;
import model.statistics.SimulationStats;
import model.simulation.ArrivalEvent;
import model.simulation.SimulationEngine;

import java.util.List;
import java.util.Random;

public class TestFile {
    public static void main(String[] args) {
        // Initialize the database (create tables, insert initial data, etc.)
        DatabaseInitializer.initialize();
        System.out.println("Application started.");

        // Check the creation of the DB table "statistics"
        StatisticsDao statDao = new StatisticsDao();
        SimulationStats stats = new SimulationStats();

        // Check if the database connection works by fetching all parts and machines and printing their names
        PartDao partDao = new PartDao();
        MachineDao machineDao = new MachineDao();

        // Parts
        List<Part> parts = partDao.getAllParts();

        // Machines
        List<Machine> machines = machineDao.getAllMachines();

        // Check calculation service
        model.calculations.CalculationService calculationService = new model.calculations.CalculationService();
        Part testPart = partDao.getPart(1);
        Machine lathe = machineDao.getMachine(1);
        Machine mill = machineDao.getMachine(2);
        Machine drill = machineDao.getMachine(3);
        Machine heat = machineDao.getMachine(4);
        Machine grind = machineDao.getMachine(5);
        Machine qc = machineDao.getMachine(6);

        SimulationEngine engine = new SimulationEngine();
        QueueModel machineQueue = new QueueModel();

        TimeRandomaizing timeRandom = new TimeRandomaizing(1, 5);

        double currentTime = 0.0;
        int totalParts = 50;
        for (int i = 0; i < totalParts; i++) {
            Part randomPart = parts.get(new Random().nextInt(parts.size()));

            double interArrivalTime = timeRandom.getBinomial();
            currentTime += interArrivalTime;

            ArrivalEvent arrival = new ArrivalEvent(
                    currentTime,
                    lathe,
                    machineQueue,
                    randomPart
            );

            engine.scheduleEvent(arrival);
        }

        System.out.println("\n--- Starting model.simulation ---");
        engine.run();
        System.out.println("--- Simulation finished ---\n");

        // Save the stats to the database
        statDao.save(stats);

        model.datasource.DatabaseConnection.terminate();
    }
}