package model.entity;

public class Part {
    private String name;
    private int length;
    private int diameter;
    private int journals;
    private int cams;
    private int holes;
    private int hardness;

    public Part(String name, int length, int diameter, int journals, int cams, int holes, int hardness) {
        this.name = name;
        this.length = length;
        this.diameter = diameter;
        this.journals = journals;
        this.cams = cams;
        this.holes = holes;
        this.hardness = hardness;
    }

    // Getters
    public String getName() {
        return name;
    }
}
