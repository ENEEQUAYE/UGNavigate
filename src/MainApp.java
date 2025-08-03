import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.CampusMap;
import model.Route;
import model.Location;
import algorithms.Dijkstra;
import algorithms.AStar;
import algorithms.PathFinder;
import algorithms.UGPathFinder;
import utils.MapLoader;
import java.util.*;

public class MainApp extends Application {
    private CampusMap campusMap;
    private ListView<String> resultsArea;
    
    public static void main(String[] args) {
        launch(args);
    }
    
    @Override
    public void start(Stage primaryStage) {
        // Load the campus map
        campusMap = MapLoader.loadFromFile("resources/campus_map.json");
        
        primaryStage.setTitle("UG Navigate - Campus Route Finder");
        
        // Create main layout
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));
        
        // Create tab pane for different modes
        TabPane tabPane = new TabPane();
        
        // Add tabs
        tabPane.getTabs().addAll(
            createBasicNavigationTab(),
            createLandmarkExplorerTab(),
            createUGSpecialRoutesTab(),
            createHallsNavigationTab()
        );
        
        // Results area (shared across tabs)
        resultsArea = new ListView<>();
        resultsArea.setPrefHeight(200);
        
        root.getChildren().addAll(
            new Label("University of Ghana Campus Navigation System"),
            tabPane,
            new Label("Results:"),
            resultsArea
        );
        
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private Tab createBasicNavigationTab() {
        Tab tab = new Tab("Basic Navigation");
        tab.setClosable(false);
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        
        // Source and destination selection
        ComboBox<String> sourceCombo = new ComboBox<>();
        ComboBox<String> destCombo = new ComboBox<>();
        ComboBox<String> algorithmCombo = new ComboBox<>();
        
        // Populate location combos
        List<String> locations = campusMap.getAllLocationIds();
        sourceCombo.getItems().addAll(locations);
        destCombo.getItems().addAll(locations);
        
        // Algorithm selection
        algorithmCombo.getItems().addAll("Dijkstra", "A* (A-Star)", "PathFinder");
        algorithmCombo.setValue("Dijkstra");
        
        Button findRouteBtn = new Button("Find Route");
        findRouteBtn.setOnAction(e -> {
            String source = sourceCombo.getValue();
            String dest = destCombo.getValue();
            String algorithm = algorithmCombo.getValue();
            
            if (source != null && dest != null) {
                findRoute(source, dest, algorithm);
            } else {
                showAlert("Please select both source and destination");
            }
        });
        
        content.getChildren().addAll(
            new Label("Source Location:"), sourceCombo,
            new Label("Destination Location:"), destCombo,
            new Label("Algorithm:"), algorithmCombo,
            findRouteBtn
        );
        
        tab.setContent(content);
        return tab;
    }
    
    private Tab createLandmarkExplorerTab() {
        Tab tab = new Tab("Landmark Explorer");
        tab.setClosable(false);
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        
        ComboBox<String> locationCombo = new ComboBox<>();
        locationCombo.getItems().addAll(campusMap.getAllLocationIds());
        
        Button exploreLandmarksBtn = new Button("Explore Landmarks");
        exploreLandmarksBtn.setOnAction(e -> {
            String location = locationCombo.getValue();
            if (location != null) {
                exploreLandmarks(location);
            } else {
                showAlert("Please select a location");
            }
        });
        
        Button showAllLandmarksBtn = new Button("Show All Campus Landmarks");
        showAllLandmarksBtn.setOnAction(e -> showAllLandmarks());
        
        content.getChildren().addAll(
            new Label("Select Location to Explore:"), locationCombo,
            exploreLandmarksBtn,
            showAllLandmarksBtn
        );
        
        tab.setContent(content);
        return tab;
    }
    
    private Tab createUGSpecialRoutesTab() {
        Tab tab = new Tab("UG Special Routes");
        tab.setClosable(false);
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        
        Button vandalsRouteBtn = new Button("Vandals Route (Commonwealth Circuit)");
        vandalsRouteBtn.setOnAction(e -> showVandalsRoute());
        
        Button academicLoopBtn = new Button("Academic Loop");
        academicLoopBtn.setOnAction(e -> showAcademicLoop());
        
        Button medicalFacilitiesBtn = new Button("Medical Facilities Tour");
        medicalFacilitiesBtn.setOnAction(e -> showMedicalFacilities());
        
        Button libraryCircuitBtn = new Button("Library Circuit");
        libraryCircuitBtn.setOnAction(e -> showLibraryCircuit());
        
        content.getChildren().addAll(
            new Label("Select a UG Special Route:"),
            vandalsRouteBtn,
            academicLoopBtn,
            medicalFacilitiesBtn,
            libraryCircuitBtn
        );
        
        tab.setContent(content);
        return tab;
    }
    
    private Tab createHallsNavigationTab() {
        Tab tab = new Tab("Halls Navigation");
        tab.setClosable(false);
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        
        ComboBox<String> hallCombo = new ComboBox<>();
        hallCombo.getItems().addAll("COM", "LEG", "AKU", "VOL", "SAR", "AKW", "HIL", "JNA", "JUB");
        
        Button hallInfoBtn = new Button("Get Hall Information");
        hallInfoBtn.setOnAction(e -> {
            String hall = hallCombo.getValue();
            if (hall != null) {
                showHallInfo(hall);
            } else {
                showAlert("Please select a hall");
            }
        });
        
        Button allHallsBtn = new Button("Show All Halls");
        allHallsBtn.setOnAction(e -> showAllHalls());
        
        Button nearestHallBtn = new Button("Find Nearest Hall");
        nearestHallBtn.setOnAction(e -> findNearestHall());
        
        content.getChildren().addAll(
            new Label("Select Hall:"), hallCombo,
            hallInfoBtn,
            allHallsBtn,
            nearestHallBtn
        );
        
        tab.setContent(content);
        return tab;
    }
    
    // Route finding methods
    private void findRoute(String source, String dest, String algorithm) {
        resultsArea.getItems().clear();
        resultsArea.getItems().add("Finding route from " + getLocationName(source) + " to " + getLocationName(dest));
        resultsArea.getItems().add("Using algorithm: " + algorithm);
        resultsArea.getItems().add("");
        
        Route route = switch (algorithm) {
            case "Dijkstra" -> Dijkstra.findShortestPath(campusMap, source, dest);
            case "A* (A-Star)" -> AStar.findShortestPath(campusMap, source, dest);
            case "PathFinder" -> PathFinder.findShortestPath(campusMap, source, dest);
            default -> null;
        };
        
        if (route != null) {
            resultsArea.getItems().add("Route found! Total distance: " + String.format("%.1f", route.getTotalDistance()) + " meters");
            resultsArea.getItems().add("Path:");
            for (String locationId : route.getPath()) {
                resultsArea.getItems().add("  → " + getLocationName(locationId));
            }
        } else {
            resultsArea.getItems().add("No route found between these locations.");
        }
    }
    
    private void exploreLandmarks(String locationId) {
        resultsArea.getItems().clear();
        resultsArea.getItems().add("Exploring landmarks at: " + getLocationName(locationId));
        resultsArea.getItems().add("");
        
        List<String> landmarks = campusMap.getLandmarksForLocation(locationId);
        if (!landmarks.isEmpty()) {
            resultsArea.getItems().add("Landmarks found:");
            landmarks.forEach(landmark -> resultsArea.getItems().add("  • " + landmark));
        } else {
            resultsArea.getItems().add("No specific landmarks recorded for this location.");
        }
    }
    
    private void showAllLandmarks() {
        resultsArea.getItems().clear();
        resultsArea.getItems().add("All Campus Landmarks:");
        resultsArea.getItems().add("");
        
        campusMap.getAllLandmarks().forEach((locationId, landmarks) -> {
            if (!landmarks.isEmpty()) {
                resultsArea.getItems().add(getLocationName(locationId) + ":");
                landmarks.forEach(landmark -> resultsArea.getItems().add("  • " + landmark));
                resultsArea.getItems().add("");
            }
        });
    }
    
    // Special routes display methods
    private void showVandalsRoute() {
        displayRoute("Vandals Route (Commonwealth Hall Circuit)", 
                   "A historic route connecting key Commonwealth Hall areas",
                   UGPathFinder.getVandalsRoute());
    }
    
    private void showAcademicLoop() {
        displayRoute("Academic Loop", 
                   "A comprehensive tour of major academic buildings",
                   UGPathFinder.getAcademicLoop());
    }
    
    private void showMedicalFacilities() {
        displayRoute("Medical Facilities Tour", 
                   "Route covering all medical and health facilities",
                   UGPathFinder.getMedicalFacilitiesRoute());
    }
    
    private void showLibraryCircuit() {
        displayRoute("Library Circuit", 
                   "Tour of library and study facilities",
                   UGPathFinder.getLibraryCircuit());
    }
    
    private void displayRoute(String title, String description, List<String> route) {
        resultsArea.getItems().clear();
        resultsArea.getItems().add(title + ":");
        resultsArea.getItems().add(description);
        resultsArea.getItems().add("");
        
        for (int i = 0; i < route.size(); i++) {
            resultsArea.getItems().add((i + 1) + ". " + getLocationName(route.get(i)));
        }
    }
    
    // Halls information methods
    private void showHallInfo(String hallId) {
        resultsArea.getItems().clear();
        resultsArea.getItems().add("Hall Information: " + getLocationName(hallId));
        resultsArea.getItems().add("");
        
        // Show landmarks for the hall
        List<String> landmarks = campusMap.getLandmarksForLocation(hallId);
        if (!landmarks.isEmpty()) {
            resultsArea.getItems().add("Facilities and Landmarks:");
            landmarks.forEach(landmark -> resultsArea.getItems().add("  • " + landmark));
        }
        
        // Show connected locations
        resultsArea.getItems().add("");
        resultsArea.getItems().add("Nearby Locations:");
        campusMap.getConnectedLocations(hallId)
                .forEach(connection -> resultsArea.getItems().add("  → " + getLocationName(connection)));
    }
    
    private void showAllHalls() {
        resultsArea.getItems().clear();
        resultsArea.getItems().add("All University of Ghana Halls of Residence:");
        resultsArea.getItems().add("");
        
        Arrays.asList("COM", "LEG", "AKU", "VOL", "SAR", "AKW", "HIL", "JNA", "JUB")
              .forEach(hall -> resultsArea.getItems().add("• " + getLocationName(hall)));
    }
    
    private void findNearestHall() {
        resultsArea.getItems().clear();
        resultsArea.getItems().add("Nearest Hall Finder");
        resultsArea.getItems().add("Feature coming soon - requires current location input");
    }
    
    // Utility methods
    private String getLocationName(String locationId) {
        Location location = campusMap.getLocation(locationId);
        return location != null ? location.getName() : locationId;
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("UG Navigate");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}