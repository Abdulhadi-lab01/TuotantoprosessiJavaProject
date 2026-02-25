package controller.calculations;
import model.entity.Machine;
import model.entity.Part;

public class DrillingStrategy implements ProcessingStrategy {
  /*
  * Drilling time is based on the classical formula:
  *    T = L / (f * N)
  *
  * However, real drilling includes positioning, tool approach/withdrawal,
  * possible spot drilling and retraction. For shaft oil channels and
  * similar holes, a practical estimation is 1–2 minutes per hole.
  * Therefore:
  *    T = numberOfHoles * timePerHole
  *
  * For 6 holes, the realistic range becomes 6–15 minutes.
  */

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        // For drilling, we consider the number of holes and the feed rate
        double holes = part.getHoles();
        double feed = machine.getFeed();
        double eff = machine.getEfficiency();

        double tMax = holes / feed;
        double tMin = holes / (feed * eff);

        return new TimeRange(tMin, tMax);
    }
}