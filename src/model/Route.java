package model;

import java.util.List;
import java.util.ArrayList;

public class Route {
    private List<String> path;
    private double totalDistance;
    private double estimatedTime;
    private List<String> landmarks;
    
    public Route(List<String> path, double distance, double time) {
        this.path = path;
        this.totalDistance = distance;
        this.estimatedTime = time;
        this.landmarks = new ArrayList<>();
    }
    
    public void addLandmark(String landmark) {
        landmarks.add(landmark);
    }
    
    // Getters
    public List<String> getPath() {
        return path;
    }
    
    public double getTotalDistance() {
        return totalDistance;
    }
    
    public double getEstimatedTime() {
        return estimatedTime;
    }
    
    public List<String> getLandmarks() {
        return landmarks;
    }
    
    // Getters and other methods
    public String toString() {
        return String.format("Distance: %.2fm, Time: %.2f min, Path: %s", 
               totalDistance, estimatedTime, String.join(" -> ", path));
    }
}