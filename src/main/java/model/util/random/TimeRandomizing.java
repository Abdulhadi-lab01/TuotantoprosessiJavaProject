package model.util.random;


public class TimeRandomizing {
    private  double min;
    private double max;

    // Here we take the min time and the max time and we will randomize the time between them using a binomial distribution
    public TimeRandomizing(double min, double max) {
        this.min = min;
        this.max = max;
    }
    public double getBinominal() {
        double x = 0;
        for (int i = 0; i < max; i++) {
            if (Math.random() < 0.5) x++;
        }
        return min + (x / max) * (max - min);
    }

    public static void main(String[] args) {
        TimeRandomizing timeRandomizing = new TimeRandomizing(10, 20);
        for (int i = 0; i < 10; i++) {
            System.out.println(timeRandomizing.getBinominal());
        }
    }
}
