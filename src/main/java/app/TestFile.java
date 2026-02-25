package app;

import model.dao.MachineDao;
import model.dao.PartDao;
import model.datasource.DatabaseInitializer;
import model.entity.Machine;
import model.entity.Part;

import java.util.List;

public class TestFile {
    public static void main(String[] args) {
        // Initialize the database (create tables, insert initial data, etc.)
        DatabaseInitializer.initialize();
        System.out.println("Application started.");

        // Check if the database connection works by fetching all parts and machines and printing their names
        PartDao partDao = new PartDao();
        MachineDao machineDao = new MachineDao();

        // Parts
        List<Part> parts = partDao.getAllParts();
        System.out.println();
        for (Part p : parts) {
            System.out.println(p.getName());
        }

        Part p = partDao.getPart(1);
        System.out.println();
        System.out.println("First part: " + p.getName());

        // Machines
        List<Machine> machines = machineDao.getAllMachines();
        System.out.println();
        for (Machine m : machines) {
            System.out.println(m.getName());
        }

        Machine m = machineDao.getMachine(1);
        System.out.println();
        System.out.println(m.getName() + ": " + m.getType());

        // Check calculation service
        controller.calculations.CalculationService calculationService = new controller.calculations.CalculationService();
        Part testPart = partDao.getPart(1);
        Machine testMachine = machineDao.getMachine(1);
        controller.calculations.TimeRange timeRange = calculationService.calculate(testPart, testMachine);
        double averageTime = (timeRange.getMinTime() + timeRange.getMaxTime()) / 2;
        System.out.println();
        System.out.println("Processing time for " + testPart.getName() + " on " + testMachine.getName() + ": " + averageTime);


        // Terminate the database connection when the application is shutting down
        model.datasource.DatabaseConnection.terminate();
    }
}
