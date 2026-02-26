package model.entity;

public class Part {
    private static int id = 0;
    private String name;
    private int length;
    private int diameter;
    private int journals;
    private double diff;
    private int holes;
    private int hardness;

    public Part(String name, int length, int diameter, int journals, double diff, int holes, int hardness) {
        this.name = name;
        this.length = length;
        this.diameter = diameter;
        this.journals = journals;
        this.diff = diff;
        this.holes = holes;
        this.hardness = hardness;
        this.id++;
    }

    // Getters
    public String getName() {
        return name;
    }
    public int getId() {
        return id;
    }
    public int getLength() {
        return length;
    }
    public int getDiameter() {
        return diameter;
    }
    public int getJournals() {
        return journals;
    }
    public double getDiff() {
        return diff;    }
    public int getHoles() {
        return holes;}
    public int getHardness() {
        return hardness;}

}

