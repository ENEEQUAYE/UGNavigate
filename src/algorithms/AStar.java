package algorithms;

import model.CampusMap;
import model.Location;

import java.util.*;

public class AStar {
    public static List<String> findShortestPath(CampusMap map, String startId, String endId) {
        Map<String, Double> gScore = new HashMap<>(); // Known distances
        Map<String, Double> fScore = new HashMap<>(); // gScore + heuristic
        Map<String, String> cameFrom = new HashMap<>();
        
        PriorityQueue<String> openSet = new PriorityQueue<>(
            Comparator.comparingDouble(fScore::get)
        );
        
        // Initialize
        for (String id : map.getAllLocationIds()) {
            gScore.put(id, Double.POSITIVE_INFINITY);
            fScore.put(id, Double.POSITIVE_INFINITY);
        }
        
        gScore.put(startId, 0.0);
        fScore.put(startId, heuristicEstimate(map, startId, endId));
        openSet.add(startId);
        
        while (!openSet.isEmpty()) {
            String current = openSet.poll();
            
            if (current.equals(endId)) {
                return buildPath(cameFrom, current);
            }
            
            for (CampusMap.Edge edge : map.getAdjacentEdges(current)) {
                String neighbor = edge.getToId();
                double tentativeGScore = gScore.get(current) + edge.getDistance();
                
                if (tentativeGScore < gScore.get(neighbor)) {
                    cameFrom.put(neighbor, current);
                    gScore.put(neighbor, tentativeGScore);
                    fScore.put(neighbor, gScore.get(neighbor) + heuristicEstimate(map, neighbor, endId));
                    
                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    }
                }
            }
        }
        
        return Collections.emptyList(); // No path found
    }
    
    private static double heuristicEstimate(CampusMap map, String fromId, String toId) {
        Location from = map.getLocation(fromId);
        Location to = map.getLocation(toId);
        return from.distanceTo(to);
    }
    
    private static List<String> buildPath(Map<String, String> cameFrom, String current) {
        List<String> path = new ArrayList<>();
        path.add(current);
        while (cameFrom.containsKey(current)) {
            current = cameFrom.get(current);
            path.add(0, current);
        }
        return path;
    }
}