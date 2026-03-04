package model.simulation;

import controller.IControllerMtoV;
import model.dao.MachineDao;
import model.dao.PartDao;
import model.entity.Machine;
import model.entity.Part;

import java.util.ArrayList;
import java.util.List;

public class ProcessEngine extends Engine {
    private List<Part> parts;
    private List<Machine> machines;

    public ProcessEngine(IControllerMtoV controller) {
        super(controller);

        PartDao partDao = new PartDao();
        MachineDao machineDao = new MachineDao();
        machines = machineDao.getAllMachines();
        System.out.println("=== RAW MACHINES FROM DB ===");
        for (Machine m : machines) {
            System.out.println(m.getName() + " (" + m.getType() + ")");
        }
        System.out.println("============================");

        List<Machine> expanded = new ArrayList<>();

        for (Machine m : machines) {
            if (m.getType().equals("Lathe")) {
                expanded.add(new Machine(m.getName() + " #1", m.getType(), m.getSpeed(), m.getFeed(), m.getDepth(), m.getPower(), m.getEfficiency()));
                expanded.add(new Machine(m.getName() + " #2", m.getType(), m.getSpeed(), m.getFeed(), m.getDepth(), m.getPower(), m.getEfficiency()));
                expanded.add(new Machine(m.getName() + " #3", m.getType(), m.getSpeed(), m.getFeed(), m.getDepth(), m.getPower(), m.getEfficiency()));
                expanded.add(new Machine(m.getName() + " #4", m.getType(), m.getSpeed(), m.getFeed(), m.getDepth(), m.getPower(), m.getEfficiency()));
            }
            else if (m.getType().equals("Milling")) {
                expanded.add(new Machine(m.getName() + " #1", m.getType(), m.getSpeed(), m.getFeed(), m.getDepth(), m.getPower(), m.getEfficiency()));
                expanded.add(new Machine(m.getName() + " #2", m.getType(), m.getSpeed(), m.getFeed(), m.getDepth(), m.getPower(), m.getEfficiency()));
            } else {
                expanded.add(m);
            }
        }

        machines = expanded;

        Part template = partDao.getPart(1);
        template.setRouteTypes(List.of(
                "Lathe",
                "Milling",
                "Drilling",
                "HeatTreatment",
                "Grinding",
                "QualityControl"
        ));


        parts = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Part p = new Part(
                    template.getName(),
                    template.getLength(),
                    template.getDiameter(),
                    template.getJournals(),
                    template.getDiff(),
                    template.getHoles(),
                    template.getHardness() );

            p.setRouteTypes(template.getRouteTypes());
            parts.add(p);
        }
    }

    @Override
    protected void initialization() {
        for (Machine m : machines) {
            processingPointsByType
                    .computeIfAbsent(m.getType(), t -> new ArrayList<>())
                    .add(new ProcessingPoint(null, m, eventList, EventType.FINISH));
        }

        System.out.println("=== MACHINE CONFIGURATION ===");
        for (String type : processingPointsByType.keySet()) {
            List<ProcessingPoint> list = processingPointsByType.get(type);
            System.out.println(type + ": " + list.size() + " machines");
            for (ProcessingPoint p : list) {
                System.out.println(" - " + p.getMachine().getName());
            }
        }
        System.out.println("=============================");

        eventList.add(new Event(EventType.ARRIVAL, 0, null));
    }

    @Override
    protected void runEvent(Event e) {

        switch ((EventType) e.getType()) {

            case ARRIVAL:

                Part arrivingPart = getNextPart();
                if (arrivingPart != null) {

                    String firstType = arrivingPart.getRouteTypes().get(0);

                    ProcessingPoint firstPoint = chooseProcessingPoint(firstType);

                    firstPoint.addQueue(arrivingPart);

                    eventList.add(new Event(EventType.ARRIVAL,
                            SimulationClock.getInstance().getTime() + 1, null));
                }
                break;


            case FINISH:
                ProcessingPoint currentPoint = e.getPoint();

                Part finishedPart = currentPoint.removeQueue();

                Machine nextMachine = getNextMachine(finishedPart, currentPoint.getMachine());

                if (nextMachine != null) {
                    System.out.println( "ROUTING: Part " + finishedPart.getId() + " goes from " + currentPoint.getMachine().getName() + " to " + nextMachine.getName() );
                    ProcessingPoint nextPoint = chooseProcessingPoint(nextMachine.getType());
                    nextPoint.addQueue(finishedPart);

                    if (!nextPoint.isReserved()) {
                        nextPoint.beginService();
                    }

                } else {
                    System.out.println( "COMPLETE: Part " + finishedPart.getId() + " finished all operations at time " + SimulationClock.getInstance().getTime() );
                    finishedPart.setFinishTime(SimulationClock.getInstance().getTime());
                    finishedPart.reportResults();
                }
                break;
        }
    }

    @Override
    protected void results() {
        controller.showEndTime(SimulationClock.getInstance().getTime());
    }

    private Part getNextPart() {
        if (parts.isEmpty()) return null;
        return parts.remove(0);
    }

    private ProcessingPoint chooseProcessingPoint(String type) {
        List<ProcessingPoint> list = processingPointsByType.get(type);

        if (list == null || list.isEmpty()) {
            throw new RuntimeException("No machines found for type: " + type);
        }

        ProcessingPoint best = list.get(0);

        for (ProcessingPoint p : list) {
            if (!p.isReserved()) return p;
            if (p.getQueueSize() < best.getQueueSize()) best = p;
        }

        return best;
    }


    private Machine getNextMachine(Part part, Machine currentMachine) {
        List<String> route = part.getRouteTypes();
        String currentType = currentMachine.getType();
        int index = route.indexOf(currentType);

        if (index == -1) {
            throw new RuntimeException("Current machine type not found in route: " + currentType);
        }

        if (index == route.size() - 1) return null;

        String nextType = route.get(index + 1);
        return chooseProcessingPoint(nextType).getMachine();
    }

}
