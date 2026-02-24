package app;

import module.dao.MachineDao;
import module.dao.PartDao;
import module.datasource.DatabaseInitializer;
import module.entity.Machine;
import module.entity.Part;
import java.util.List;

public class Main {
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

        // Terminate the database connection when the application is shutting down
        module.datasource.DatabaseConnection.terminate();
    }
}
