package model.util.random;


public class TimeRandomaizing {
    private  double min;
    private double max;

    // Here we take the min time and the max time and we will randomize the time between them using a binomial distribution
    public TimeRandomaizing(double min, double max) {
        this.min = min;
        this.max = max;
    }
    public double getBinomial() {
        double x = 0;
        for(int i = 0; i < max; i++) {
            if(Math.random() < 0.5)
                // the 0.5 is the probability of success in each trial, you can adjust it to get different shapes of the distribution
                x++;
        }
        if (min > x) {
            x = x / max * (max - min) + min;
            //if the we get a value less than the min we will scale it to be between min and max
        }
        return x;
    }

    public static void main(String[] args) {
        TimeRandomaizing timeRandomaizing = new TimeRandomaizing(10, 20);
        for (int i = 0; i < 10; i++) {
            System.out.println(timeRandomaizing.getBinomial());
        }
    }
}
