package model.simulation;
/**
 * ArrivalEvent represents the arrival of a new part into the model.simulation,
 * creating the part instance and directing it to its initial process node
 * at the scheduled model.simulation time.
 */

import model.calculations.CalculationService;
import model.entity.Part;
import model.entity.Machine;
import model.util.random.TimeRandomizing;

public class ArrivalEvent extends Event {

    private Machine machine;
    private QueueModel queue;
    private Part part;

    public ArrivalEvent(double time, Machine machine, QueueModel queue, Part part) {
        super(time);
        this.machine = machine;
        this.queue = queue;
        this.part = part;
    }

    /**
     * When a part arrives, the following steps occur:
     * 1. Adds the arriving part to the machine's queue.
     * 2. If the queue size becomes 1 after adding this part,
     *    it means the machine is currently idle and can start processing the part immediately.
     *    In this case, a FinishProcessingEvent is scheduled.
     * 3. If the queue has more than 1 part, the machine is busy,
     *    and the new part waits in the queue until previous parts finish processing.
     *
     * @param engine the model.simulation engine controlling the events and model.simulation time
     */
    @Override
    public void process(SimulationEngine engine) {
        CalculationService calculationService = new CalculationService();
        TimeRandomizing timeRand = new TimeRandomizing(calculationService.calculate(part, machine).getMinTime(), calculationService.calculate(part, machine).getMaxTime());
        System.out.println("Time " + time + ": Part " + part.getName() + " arrived at machine " + machine.getName());

        queue.add(part);

        if (queue.size() == 1) {
            double processingTime = timeRand.getBinomial();
            double finishTime = engine.getClock().getTime() + processingTime;
            engine.scheduleEvent(new FinishProcessingEvent(finishTime, machine, queue, part));
        }
    }
}