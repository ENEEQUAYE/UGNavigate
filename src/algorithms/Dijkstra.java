package algorithms;

import model.CampusMap;
import model.Location;

import java.util.*;

public class Dijkstra {
    public static List<String> findShortestPath(CampusMap map, String startId, String endId) {
        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<String> queue = new PriorityQueue<>(
            Comparator.comparingDouble(distances::get)
        );
        
        // Initialize distances
        for (String locationId : map.getAllLocationIds()) {
            distances.put(locationId, Double.POSITIVE_INFINITY);
            previous.put(locationId, null);
        }
        distances.put(startId, 0.0);
        queue.add(startId);
        
        while (!queue.isEmpty()) {
            String currentId = queue.poll();
            
            if (currentId.equals(endId)) {
                break; // Found the destination
            }
            
            for (CampusMap.Edge edge : map.getAdjacentEdges(currentId)) {
                String neighborId = edge.getToId();
                double newDist = distances.get(currentId) + edge.getDistance();
                
                if (newDist < distances.get(neighborId)) {
                    distances.put(neighborId, newDist);
                    previous.put(neighborId, currentId);
                    queue.add(neighborId);
                }
            }
        }
        
        // Reconstruct path
        return buildPath(previous, endId);
    }
    
    private static List<String> buildPath(Map<String, String> previous, String endId) {
        List<String> path = new LinkedList<>();
        for (String at = endId; at != null; at = previous.get(at)) {
            path.add(0, at);
        }
        return path;
    }
}