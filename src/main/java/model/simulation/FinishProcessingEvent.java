package model.simulation;
/**
 * FinishProcessingEvent represents the event when a part finishes processing
 * on a machine in the model.simulation. When this event is processed:
 * 1. The part is removed from the machine's queue.
 * 2. The queue size is updated and printed.
 * 3. If there are more parts waiting in the queue, the next part
 *    starts processing immediately, and a new FinishProcessingEvent is scheduled.
 *
 * FinishProcessingEvent simulates the completion of a part's processing and
 * manages the transition to the next part in the machine's queue.
 */
import model.calculations.CalculationService;
import model.entity.Machine;
import model.entity.Part;
import model.util.random.TimeRandomizing;

public class FinishProcessingEvent extends Event {

    private Machine machine;
    private QueueModel queue;
    private Part part;

    public FinishProcessingEvent(double time, Machine machine, QueueModel queue, Part part) {
        super(time);
        this.machine = machine;
        this.queue = queue;
        this.part = part;
    }

    @Override
    public void process(SimulationEngine engine) {
        CalculationService calculationService = new CalculationService();
        TimeRandomizing timeRand = new TimeRandomizing(calculationService.calculate(part, machine).getMinTime(), calculationService.calculate(part, machine).getMaxTime());

        System.out.println("Time " + time + ": Part " + part.getName()
                + " finished processing on " + machine.getName());

        queue.next();

        System.out.println("   -> Queue size: " + queue.size());

        if (queue.size() > 0) {
            Part nextPart = queue.peek();

            double processingTime = timeRand.getBinomial();
            double finishTime = engine.getClock().getTime() + processingTime;
            engine.scheduleEvent(new FinishProcessingEvent(finishTime, machine, queue, nextPart));
        }
    }
}