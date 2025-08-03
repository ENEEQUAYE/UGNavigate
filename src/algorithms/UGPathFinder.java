package algorithms;

import model.CampusMap;
import model.Route;
import model.Location;
import java.util.*;

/**
 * UGPathFinder - University of Ghana specific pathfinding utilities
 * Provides specialized routing for common UG campus routes and scenarios
 */
public class UGPathFinder {
    
    /**
     * Get the popular "Vandals Route" - commonly used path through campus
     */
    public static List<String> getVandalsRoute() {
        return Arrays.asList(
            "main_gate",
            "great_hall", 
            "balme_library",
            "volta_hall",
            "legon_hall"
        );
    }
    
    /**
     * Get the Academic Loop - circuit covering main academic buildings
     */
    public static List<String> getAcademicLoop() {
        return Arrays.asList(
            "balme_library",
            "arts_block",
            "science_block", 
            "engineering_block",
            "law_faculty",
            "business_school",
            "balme_library" // Complete the loop
        );
    }
    
    /**
     * Get route covering medical facilities on campus
     */
    public static List<String> getMedicalFacilitiesRoute() {
        return Arrays.asList(
            "university_hospital",
            "medical_school",
            "dental_school",
            "pharmacy_department",
            "public_health_dept"
        );
    }
    
    /**
     * Get route covering all major student halls
     */
    public static List<String> getHallsRoute() {
        return Arrays.asList(
            "volta_hall",
            "legon_hall", 
            "akuafo_hall",
            "commonwealth_hall",
            "mensah_sarbah_hall",
            "africa_hall"
        );
    }
    
    /**
     * Get Library Circuit - route connecting all libraries
     */
    public static List<String> getLibraryCircuit() {
        return Arrays.asList(
            "balme_library",
            "law_library",
            "medical_library", 
            "science_library",
            "business_library"
        );
    }
    
    /**
     * Get Sports and Recreation route
     */
    public static List<String> getSportsRoute() {
        return Arrays.asList(
            "sports_complex",
            "swimming_pool",
            "tennis_courts",
            "football_field",
            "hockey_pitch"
        );
    }
    
    /**
     * Find shortest path between two locations using specialized UG knowledge
     */
    public static Route findUGOptimizedPath(CampusMap map, String startId, String endId) {
        // First try standard shortest path
        Route standardRoute = PathFinder.findShortestPath(map, startId, endId);
        
        // Apply UG-specific optimizations
        if (standardRoute != null) {
            return optimizeForUGCampus(standardRoute, map);
        }
        
        return standardRoute;
    }
    
    /**
     * Apply UG-specific route optimizations
     */
    private static Route optimizeForUGCampus(Route route, CampusMap map) {
        // Add UG-specific optimizations like:
        // - Avoid construction zones
        // - Prefer shaded paths during hot weather
        // - Account for class schedule congestion
        // - Consider accessibility requirements
        
        // For now, return the original route
        // This can be enhanced with real UG campus data
        return route;
    }
    
    /**
     * Get recommended route based on time of day and purpose
     */
    public static Route getContextualRoute(CampusMap map, String startId, String endId, String purpose, int timeOfDay) {
        switch (purpose.toLowerCase()) {
            case "academic":
                if (timeOfDay >= 8 && timeOfDay <= 17) {
                    // Use academic corridors during class hours
                    return findAcademicRoute(map, startId, endId);
                }
                break;
            case "dining":
                return findDiningRoute(map, startId, endId);
            case "recreation":
                return findRecreationRoute(map, startId, endId);
            case "medical":
                return findMedicalRoute(map, startId, endId);
        }
        
        // Default to standard shortest path
        return PathFinder.findShortestPath(map, startId, endId);
    }
    
    /**
     * Find route optimized for academic purposes
     */
    private static Route findAcademicRoute(CampusMap map, String startId, String endId) {
        // Prefer routes through academic areas
        return PathFinder.findShortestPath(map, startId, endId);
    }
    
    /**
     * Find route to nearest dining facilities
     */
    private static Route findDiningRoute(CampusMap map, String startId, String endId) {
        // Route through dining areas
        return PathFinder.findShortestPath(map, startId, endId);
    }
    
    /**
     * Find route optimized for recreation
     */
    private static Route findRecreationRoute(CampusMap map, String startId, String endId) {
        // Prefer scenic routes
        return PathFinder.findShortestPath(map, startId, endId);
    }
    
    /**
     * Find route to medical facilities
     */
    private static Route findMedicalRoute(CampusMap map, String startId, String endId) {
        // Direct route to medical facilities
        return PathFinder.findShortestPath(map, startId, endId);
    }
    
    /**
     * Check if a location is an academic building
     */
    public static boolean isAcademicBuilding(String locationId) {
        Set<String> academicBuildings = new HashSet<>(Arrays.asList(
            "arts_block", "science_block", "engineering_block", 
            "law_faculty", "business_school", "medical_school",
            "dental_school", "balme_library", "law_library"
        ));
        return academicBuildings.contains(locationId);
    }
    
    /**
     * Check if a location is a student hall
     */
    public static boolean isStudentHall(String locationId) {
        Set<String> halls = new HashSet<>(Arrays.asList(
            "volta_hall", "legon_hall", "akuafo_hall", 
            "commonwealth_hall", "mensah_sarbah_hall", "africa_hall"
        ));
        return halls.contains(locationId);
    }
    
    /**
     * Check if a location is a dining facility
     */
    public static boolean isDiningFacility(String locationId) {
        Set<String> dining = new HashSet<>(Arrays.asList(
            "volta_dining", "legon_dining", "commonwealth_dining",
            "jcr_cafeteria", "night_market"
        ));
        return dining.contains(locationId);
    }
    
    /**
     * Get emergency evacuation route
     */
    public static List<String> getEmergencyRoute(String fromLocation) {
        // Direct route to nearest exit/safe zone
        switch (fromLocation) {
            case "great_hall":
            case "arts_block":
                return Arrays.asList(fromLocation, "main_gate");
            case "science_block":
            case "engineering_block":
                return Arrays.asList(fromLocation, "science_gate");
            default:
                return Arrays.asList(fromLocation, "main_gate");
        }
    }
}
