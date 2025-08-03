package model;

public class Location {
    private String id;
    private String name;
    private double xCoord; // for A* heuristic
    private double yCoord;
    
    // Constructor, getters, setters
    public Location(String id, String name, double x, double y) {
        this.id = id;
        this.name = name;
        this.xCoord = x;
        this.yCoord = y;
    }
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public double getXCoord() {
        return xCoord;
    }
    
    public double getYCoord() {
        return yCoord;
    }
    
    // Euclidean distance for A* heuristic
    public double distanceTo(Location other) {
        double dx = xCoord - other.xCoord;
        double dy = yCoord - other.yCoord;
        return Math.sqrt(dx*dx + dy*dy);
    }
}