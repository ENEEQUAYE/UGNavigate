package model;

import java.util.*;

public class CampusMap {
    private Map<String, Location> locations;
    private Map<String, List<Edge>> adjacencyList;
    private Map<String, List<String>> landmarks; // Location ID to Landmark names
    
    public CampusMap() {
        locations = new HashMap<>();
        adjacencyList = new HashMap<>();
        landmarks = new HashMap<>();
    }
    
    public void addLocation(Location location) {
        locations.put(location.getId(), location);
        adjacencyList.put(location.getId(), new ArrayList<>());
    }
    
    public void addPath(String fromId, String toId, double distance) {
        if (locations.containsKey(fromId) && locations.containsKey(toId)) {
            adjacencyList.get(fromId).add(new Edge(toId, distance));
            // For undirected paths:
            adjacencyList.get(toId).add(new Edge(fromId, distance));
        }
    }
    
    public List<Location> getAdjacentLocations(String locationId) {
        List<Location> adjacent = new ArrayList<>();
        for (Edge edge : adjacencyList.get(locationId)) {
            adjacent.add(locations.get(edge.getToId()));
        }
        return adjacent;
    }
    
    public double getDistanceBetween(String fromId, String toId) {
        for (Edge edge : adjacencyList.get(fromId)) {
            if (edge.getToId().equals(toId)) {
                return edge.getDistance();
            }
        }
        return Double.POSITIVE_INFINITY;
    }
    
    public Set<String> getAllLocationIds() {
        return locations.keySet();
    }
    
    public Location getLocation(String locationId) {
        return locations.get(locationId);
    }
    
    public List<String> getAdjacentLocationIds(String locationId) {
        List<String> adjacentIds = new ArrayList<>();
        if (adjacencyList.containsKey(locationId)) {
            for (Edge edge : adjacencyList.get(locationId)) {
                adjacentIds.add(edge.getToId());
            }
        }
        return adjacentIds;
    }
    
    public List<Edge> getAdjacentEdges(String locationId) {
        return adjacencyList.getOrDefault(locationId, Collections.emptyList());
    }
    
    public void addLandmark(String locationId, String landmarkName) {
        landmarks.computeIfAbsent(locationId, k -> new ArrayList<>()).add(landmarkName);
    }
    
    public List<String> getLandmarksAtLocation(String locationId) {
        return landmarks.getOrDefault(locationId, Collections.emptyList());
    }
    
    public List<String> getLandmarksForLocation(String locationId) {
        return getLandmarksAtLocation(locationId);
    }
    
    public Map<String, List<String>> getAllLandmarks() {
        return new HashMap<>(landmarks);
    }
    
    public List<String> getConnectedLocations(String locationId) {
        return getAdjacentLocationIds(locationId);
    }
    
    public List<String> findLocationsWithLandmark(String landmarkName) {
        List<String> locationIds = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : landmarks.entrySet()) {
            if (entry.getValue().contains(landmarkName)) {
                locationIds.add(entry.getKey());
            }
        }
        return locationIds;
    }
    
    // Method to find all paths that pass through specific landmarks
    public List<List<String>> findAllPathsViaLandmarks(String startId, String endId, 
                                                     List<String> requiredLandmarks) {
        List<List<String>> allPaths = new ArrayList<>();
        List<String> currentPath = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        
        dfsFindPathsWithLandmarks(startId, endId, requiredLandmarks, visited, currentPath, allPaths);
        
        return allPaths;
    }
    
    private void dfsFindPathsWithLandmarks(String currentId, String endId, 
                                         List<String> requiredLandmarks, 
                                         Set<String> visited, 
                                         List<String> currentPath,
                                         List<List<String>> allPaths) {
        visited.add(currentId);
        currentPath.add(currentId);
        
        if (currentId.equals(endId)) {
            // Check if path contains all required landmarks
            if (containsAllLandmarks(currentPath, requiredLandmarks)) {
                allPaths.add(new ArrayList<>(currentPath));
            }
        } else {
            for (Edge edge : adjacencyList.get(currentId)) {
                if (!visited.contains(edge.getToId())) {
                    dfsFindPathsWithLandmarks(edge.getToId(), endId, requiredLandmarks, 
                                           visited, currentPath, allPaths);
                }
            }
        }
        
        visited.remove(currentId);
        currentPath.remove(currentPath.size() - 1);
    }
    
    private boolean containsAllLandmarks(List<String> path, List<String> requiredLandmarks) {
        if (requiredLandmarks.isEmpty()) return true;
        
        Set<String> foundLandmarks = new HashSet<>();
        for (String locationId : path) {
            for (String landmark : landmarks.getOrDefault(locationId, Collections.emptyList())) {
                if (requiredLandmarks.contains(landmark)) {
                    foundLandmarks.add(landmark);
                }
            }
        }
        return foundLandmarks.size() == requiredLandmarks.size();
    }
    
    public static class Edge {
        private String toId;
        private double distance;
        
        public Edge(String toId, double distance) {
            this.toId = toId;
            this.distance = distance;
        }
        
        public String getToId() {
            return toId;
        }
        
        public double getDistance() {
            return distance;
        }
    }
}