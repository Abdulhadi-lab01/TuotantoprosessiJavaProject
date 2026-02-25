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
        Machine lathe = machineDao.getMachine(1);
        Machine mill = machineDao.getMachine(2);
        Machine drill = machineDao.getMachine(3);
        Machine heat = machineDao.getMachine(4);
        Machine grind = machineDao.getMachine(5);
        Machine qc = machineDao.getMachine(6);

        controller.calculations.TimeRange timeRange1 = calculationService.calculate(testPart, lathe);
        double averageTimeLathe = (timeRange1.getMinTime() + timeRange1.getMaxTime()) / 2;
        System.out.println();
        System.out.println("Processing time for " + testPart.getName() + " on " + lathe.getName() + ": " + averageTimeLathe);

        controller.calculations.TimeRange timeRange2 = calculationService.calculate(testPart, mill);
        double averageTimeMill = (timeRange2.getMinTime() + timeRange2.getMaxTime()) / 2;
        System.out.println();
        System.out.println("Processing time for " + testPart.getName() + " on " + mill.getName() + ": " + averageTimeMill);

        controller.calculations.TimeRange timeRange3 = calculationService.calculate(testPart, drill);
        double averageTimeDrill = (timeRange3.getMinTime() + timeRange3.getMaxTime()) / 2;
        System.out.println();
        System.out.println("Processing time for " + testPart.getName() + " on " + drill.getName() + ": " + averageTimeDrill);

        controller.calculations.TimeRange timeRange4 = calculationService.calculate(testPart, heat);
        double averageTimeHeat = (timeRange4.getMinTime() + timeRange4.getMaxTime()) / 2;
        System.out.println();
        System.out.println("Processing time for " + testPart.getName() + " on " + heat.getName() + ": " + averageTimeHeat);

        controller.calculations.TimeRange timeRange5 = calculationService.calculate(testPart, grind);
        double averageTimeGrind = (timeRange5.getMinTime() + timeRange5.getMaxTime()) / 2;
        System.out.println();
        System.out.println("Processing time for " + testPart.getName() + " on " + grind.getName() + ": " + averageTimeGrind);

        controller.calculations.TimeRange timeRange6 = calculationService.calculate(testPart, qc);
        double averageTimeQC = (timeRange6.getMinTime() + timeRange6.getMaxTime()) / 2;
        System.out.println();
        System.out.println("Processing time for " + testPart.getName() + " on " + qc.getName() + ": " + averageTimeQC);

        // Terminate the database connection when the application is shutting down
        model.datasource.DatabaseConnection.terminate();
    }
}
