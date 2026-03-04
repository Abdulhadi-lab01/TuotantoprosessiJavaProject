package app;

import model.util.random.TimeRandomizing;
import model.dao.MachineDao;
import model.dao.PartDao;
import model.dao.StatisticsDao;
import model.datasource.DatabaseInitializer;
import model.entity.Machine;
import model.entity.Part;
import model.statistics.SimulationStats;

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


        // Save the stats to the database
        statDao.save(stats);

        model.datasource.DatabaseConnection.terminate();
    }
}