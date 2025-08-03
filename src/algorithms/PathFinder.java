package algorithms;

import model.CampusMap;
import model.Route;

import java.util.*;

public class PathFinder {
    public static Route findShortestPath(CampusMap map, String startId, String endId) {
        // Use Dijkstra algorithm for shortest path
        List<String> path = Dijkstra.findShortestPath(map, startId, endId);
        if (path.isEmpty()) {
            return null;
        }
        
        double distance = calculateTotalDistance(map, path);
        double time = estimateTime(distance, 1.0);
        return new Route(path, distance, time);
    }
    
    public static List<Route> findRoutesViaLandmarks(CampusMap map, String startId, String endId,
                                                  List<String> landmarkNames) {
        List<Route> routes = new ArrayList<>();
        
        // Find all paths that pass through the required landmarks
        List<List<String>> allPaths = map.findAllPathsViaLandmarks(startId, endId, landmarkNames);
        
        // Convert paths to Route objects
        for (List<String> path : allPaths) {
            double distance = calculateTotalDistance(map, path);
            double time = estimateTime(distance, 1.0); // Default traffic factor
            Route route = new Route(path, distance, time);
            
            // Add landmarks along this route
            for (String locationId : path) {
                for (String landmark : map.getLandmarksAtLocation(locationId)) {
                    route.addLandmark(landmark);
                }
            }
            
            routes.add(route);
        }
        
        // Sort by distance
        RouteSorter.sortByDistance(routes);
        
        return routes;
    }
    
    protected static double calculateTotalDistance(CampusMap map, List<String> path) {
        double total = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            total += map.getDistanceBetween(path.get(i), path.get(i+1));
        }
        return total;
    }
    
    protected static double estimateTime(double distance, double trafficFactor) {
        double walkingSpeed = 1.4 / trafficFactor; // m/s
        return distance / walkingSpeed / 60; // Convert to minutes
    }
    
    public static Route findShortestPath(CampusMap map, String startId, String endId) {
        // Use Dijkstra as default implementation
        List<String> path = Dijkstra.findShortestPath(map, startId, endId);
        if (path.isEmpty()) {
            return null;
        }
        double distance = calculateTotalDistance(map, path);
        return new Route(path, distance, estimateTime(distance, 1.0));
    }
}

// UG-specific pathfinding logic
class UGPathFinder extends PathFinder {
    
    // Static methods for getting predefined routes (without requiring start location)
    public static List<String> getVandalsRoute() {
        List<String> route = new ArrayList<>();
        route.add("COM"); // Commonwealth Hall
        route.add("BCT"); // Bush Canteen
        route.add("NIT"); // Night Market
        route.add("BNK"); // Banking Square
        route.add("COM"); // Back to Commonwealth
        return route;
    }
    
    public static List<String> getAcademicLoop() {
        List<String> route = new ArrayList<>();
        route.add("BAL"); // Balme Library
        route.add("KAB"); // K.A. Busia
        route.add("BUS"); // Business School
        route.add("LAW"); // Law School
        route.add("NOG"); // Noguchi Institute
        route.add("BAL"); // Back to library
        return route;
    }
    
    public static List<String> getMedicalFacilitiesRoute() {
        List<String> route = new ArrayList<>();
        route.add("UGH"); // UG Hospital
        route.add("UGMC"); // Medical Centre
        route.add("NOG"); // Noguchi Institute
        return route;
    }
    
    public static List<String> getLibraryCircuit() {
        List<String> route = new ArrayList<>();
        route.add("BAL"); // Balme Library
        route.add("LAW"); // Law Library
        route.add("BUS"); // Business School Library
        return route;
    }
    
    // Special routes for UG campus (these require start location)
    public static List<Route> findVandalsRoute(CampusMap map, String startId) {
        // Special pathfinding logic for Commonwealth Hall students
        List<String> vandalsRoute = new ArrayList<>();
        vandalsRoute.add(startId);
        vandalsRoute.add("BCT"); // Bush Canteen
        vandalsRoute.add("NIT"); // Night Market
        vandalsRoute.add("BNK"); // Banking Square
        
        double distance = calculateTotalDistance(map, vandalsRoute);
        Route route = new Route(vandalsRoute, distance, estimateTime(distance, 1.0));
        route.addLandmark("Vandals Square");
        route.addLandmark("Popular Student Hangouts");
        
        return Collections.singletonList(route);
    }
    
    public static List<Route> findAcademicLoop(CampusMap map, String startId) {
        // Standard academic buildings loop
        List<String> academicRoute = new ArrayList<>();
        academicRoute.add(startId);
        academicRoute.add("BAL"); // Balme Library
        academicRoute.add("KAB"); // K.A. Busia
        academicRoute.add("BUS"); // Business School
        academicRoute.add("LAW"); // Law School
        
        double distance = calculateTotalDistance(map, academicRoute);
        Route route = new Route(academicRoute, distance, estimateTime(distance, 1.0));
        route.addLandmark("Main Academic Buildings");
        
        return Collections.singletonList(route);
    }
    
    public static List<Route> findMedicalRoute(CampusMap map, String startId) {
        // Route optimized for medical facilities
        List<String> medicalRoute = new ArrayList<>();
        medicalRoute.add(startId);
        medicalRoute.add("UGH"); // UG Hospital
        medicalRoute.add("UGMC"); // Medical Centre
        medicalRoute.add("NOG"); // Noguchi Institute
        
        double distance = calculateTotalDistance(map, medicalRoute);
        Route route = new Route(medicalRoute, distance, estimateTime(distance, 1.0));
        route.addLandmark("Medical Facilities");
        
        return Collections.singletonList(route);
    }
    
    public static List<Route> findHallSpecificRoute(CampusMap map, String startId, String hallType) {
        // Route based on hall affiliation and common destinations
        List<String> hallRoute = new ArrayList<>();
        hallRoute.add(startId);
        
        switch (hallType.toUpperCase()) {
            case "COMMONWEALTH":
                // Vandals route - night life focused
                hallRoute.add("BCT"); // Bush Canteen
                hallRoute.add("NIT"); // Night Market
                hallRoute.add("JCR"); // JCR
                break;
            case "LEGON":
                // Academic focused route
                hallRoute.add("BAL"); // Balme Library
                hallRoute.add("KAB"); // K.A. Busia
                hallRoute.add("GCB"); // Great Hall
                break;
            case "AKUAFO":
                // Social and recreational focused
                hallRoute.add("GYM"); // Gymnasium
                hallRoute.add("SRC"); // SRC
                hallRoute.add("CAF"); // Cafeteria
                break;
            case "VOLTA":
                // Cultural and arts focused
                hallRoute.add("SPA"); // School of Performing Arts
                hallRoute.add("MUS"); // Music Department
                hallRoute.add("ART"); // Art Gallery
                break;
            default:
                // Default route to main facilities
                hallRoute.add("BAL"); // Balme Library
                hallRoute.add("CAF"); // Cafeteria
                hallRoute.add("ADM"); // Administration
                break;
        }
        
        double distance = calculateTotalDistance(map, hallRoute);
        Route route = new Route(hallRoute, distance, estimateTime(distance, 1.0));
        route.addLandmark(hallType + " Hall Special Route");
        
        return Collections.singletonList(route);
    }
    
    public static List<Route> findTimeBasedRoute(CampusMap map, String startId, String timeOfDay) {
        // Routes optimized for different times of day
        List<String> timeRoute = new ArrayList<>();
        timeRoute.add(startId);
        
        switch (timeOfDay.toLowerCase()) {
            case "morning":
                // Morning classes route
                timeRoute.add("BAL"); // Library opens early
                timeRoute.add("CAF"); // Breakfast
                timeRoute.add("KAB"); // Morning lectures
                break;
            case "afternoon":
                // Afternoon activities
                timeRoute.add("BUS"); // Business school
                timeRoute.add("LAW"); // Law school
                timeRoute.add("SRC"); // Student activities
                break;
            case "evening":
                // Evening social route
                timeRoute.add("GYM"); // Evening sports
                timeRoute.add("NIT"); // Night market
                timeRoute.add("BCT"); // Bush canteen
                break;
            case "night":
                // Night study route
                timeRoute.add("BAL"); // 24-hour library sections
                timeRoute.add("24H"); // 24-hour study areas
                timeRoute.add("SEC"); // Security checkpoints
                break;
            default:
                // Default daytime route
                timeRoute.add("BAL");
                timeRoute.add("CAF");
                timeRoute.add("ADM");
                break;
        }
        
        double distance = calculateTotalDistance(map, timeRoute);
        Route route = new Route(timeRoute, distance, estimateTime(distance, 1.0));
        route.addLandmark("Optimized for " + timeOfDay);
        
        return Collections.singletonList(route);
    }
    
    public static List<Route> findFreshmanRoute(CampusMap map, String startId) {
        // Essential locations for new students
        List<String> freshmanRoute = new ArrayList<>();
        freshmanRoute.add(startId);
        freshmanRoute.add("ADM"); // Administration - Registration
        freshmanRoute.add("BAL"); // Library - Essential facility
        freshmanRoute.add("BNK"); // Banking - Financial services
        freshmanRoute.add("CAF"); // Cafeteria - Meals
        freshmanRoute.add("SRC"); // SRC - Student services
        freshmanRoute.add("UGMC"); // Medical centre - Health services
        
        double distance = calculateTotalDistance(map, freshmanRoute);
        Route route = new Route(freshmanRoute, distance, estimateTime(distance, 1.0));
        route.addLandmark("Freshman Orientation Route");
        route.addLandmark("Essential Campus Services");
        
        return Collections.singletonList(route);
    }
    
    public static List<Route> findDiningRoute(CampusMap map, String startId) {
        // Route focused on dining and food options
        List<String> diningRoute = new ArrayList<>();
        diningRoute.add(startId);
        diningRoute.add("CAF"); // Main Cafeteria
        diningRoute.add("BCT"); // Bush Canteen
        diningRoute.add("NIT"); // Night Market
        diningRoute.add("COM"); // Commonwealth Dining
        diningRoute.add("LEG"); // Legon Hall Dining
        
        double distance = calculateTotalDistance(map, diningRoute);
        Route route = new Route(diningRoute, distance, estimateTime(distance, 1.0));
        route.addLandmark("Food and Dining Options");
        route.addLandmark("Student-Friendly Prices");
        route.addLandmark("Variety of Cuisines");
        
        return Collections.singletonList(route);
    }
    
    public static List<Route> findHallTourRoute(CampusMap map, String startId) {
        // Tour of all major halls of residence
        List<String> hallTourRoute = new ArrayList<>();
        hallTourRoute.add(startId);
        hallTourRoute.add("COM"); // Commonwealth Hall
        hallTourRoute.add("LEG"); // Legon Hall
        hallTourRoute.add("AKU"); // Akuafo Hall
        hallTourRoute.add("VOL"); // Volta Hall
        hallTourRoute.add("MEN"); // Mensah Sarbah Hall
        
        double distance = calculateTotalDistance(map, hallTourRoute);
        Route route = new Route(hallTourRoute, distance, estimateTime(distance, 1.0));
        route.addLandmark("Hall of Residence Tour");
        route.addLandmark("Traditional Halls Experience");
        route.addLandmark("Hall Culture and History");
        
        return Collections.singletonList(route);
    }
}