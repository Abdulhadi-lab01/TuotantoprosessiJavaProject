package model.util.random;


/**
 * Generates random time values using a binomial distribution.
 * Creates variability in processing times by randomizing between minimum and maximum bounds.
 * The binomial distribution provides a more realistic simulation of manufacturing time variations
 * compared to uniform random distribution.
 */
public class TimeRandomizing {
    private  double min;
    private double max;

    /**
     * Constructs a new TimeRandomizing generator.
     * Sets the bounds for time randomization using a binomial distribution.
     *
     * @param min the minimum time value
     * @param max the maximum time value
     */
    public TimeRandomizing(double min, double max) {
        this.min = min;
        this.max = max;
    }

    /**
     * Generates a random time value using a binomial distribution.
     * The binomial distribution creates a bell-curve pattern around the mean,
     * making values near the center more likely than extreme values.
     *
     * @return a randomized time value between min and max
     */
    public double getBinominal() {
        double x = 0;
        for (int i = 0; i < max; i++) {
            if (Math.random() < 0.5) x++;
        }
        return min + (x / max) * (max - min);
    }

    /**
     * Main method for testing the TimeRandomizing distribution.
     * Generates 10 random time values to demonstrate the distribution.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        TimeRandomizing timeRandomizing = new TimeRandomizing(10, 20);
        for (int i = 0; i < 10; i++) {
            System.out.println(timeRandomizing.getBinominal());
        }
    }
}
