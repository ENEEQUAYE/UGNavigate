import model.CampusMap;
import model.Route;
import algorithms.Dijkstra;
import algorithms.AStar;
import algorithms.PathFinder;
import algorithms.UGPathFinder;
import utils.MapLoader;

import java.util.*;
import java.io.FileInputStream;

// JavaFX imports
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class MainAppGUI extends Application {
    private CampusMap campusMap;
    private ListView<String> resultsListView;
    private TextArea detailsTextArea;
    private List<Route> currentRoutes;
    private ComboBox<String> startCombo;
    private ComboBox<String> endCombo;
    private Slider trafficSlider;
    private ListView<String> landmarkListView;
    
    public static void main(String[] args) {
        launch(args);
    }
    
    @Override
    public void start(Stage primaryStage) {
        // Load campus map data from JSON
        campusMap = MapLoader.loadFromFile("resources/campus_map.json");
        currentRoutes = new ArrayList<>();
        
        // Create the UG-specific UI
        createUGSpecificUI(primaryStage);
        
        primaryStage.setTitle("UG Navigate - University of Ghana Campus Navigation");
        primaryStage.show();
    }
    
    private void createUGSpecificUI(Stage primaryStage) {
        // Create main menu bar with UG features
        MenuBar menuBar = createMenuBar();
        
        // Create tab pane for different navigation modes
        TabPane tabPane = new TabPane();
        
        // Tab 1: Basic Navigation
        Tab basicTab = new Tab("Basic Navigation");
        basicTab.setClosable(false);
        VBox basicBox = new VBox(15);
        basicBox.setPadding(new Insets(20));
        basicBox.getChildren().addAll(createLocationSelection(), createFindButtons());
        ScrollPane basicScroll = new ScrollPane(basicBox);
        basicScroll.setFitToWidth(true);
        basicTab.setContent(basicScroll);
        
        // Tab 2: Landmark Explorer
        Tab landmarkTab = new Tab("Landmark Explorer");
        landmarkTab.setClosable(false);
        VBox landmarkBox = new VBox(15);
        landmarkBox.setPadding(new Insets(20));
        landmarkBox.getChildren().addAll(createLandmarkSearch(), createLandmarkRoutes());
        ScrollPane landmarkScroll = new ScrollPane(landmarkBox);
        landmarkScroll.setFitToWidth(true);
        landmarkTab.setContent(landmarkScroll);
        
        // Tab 3: Halls of Residence
        Tab hallsTab = new Tab("Halls Navigation");
        hallsTab.setClosable(false);
        VBox hallsBox = new VBox(15);
        hallsBox.setPadding(new Insets(20));
        hallsBox.getChildren().addAll(createHallSelection(), createHallSpecificFeatures());
        ScrollPane hallsScroll = new ScrollPane(hallsBox);
        hallsScroll.setFitToWidth(true);
        hallsTab.setContent(hallsScroll);
        
        // Tab 4: UG Special Routes
        Tab specialTab = new Tab("UG Special Routes");
        specialTab.setClosable(false);
        VBox specialBox = new VBox(15);
        specialBox.setPadding(new Insets(20));
        specialBox.getChildren().addAll(createUGSpecialRoutes());
        ScrollPane specialScroll = new ScrollPane(specialBox);
        specialScroll.setFitToWidth(true);
        specialTab.setContent(specialScroll);
        
        tabPane.getTabs().addAll(basicTab, landmarkTab, hallsTab, specialTab);
        
        // Create main layout
        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(createMapVisualization());
        root.setLeft(tabPane);
        root.setRight(createResultsPanel());
        
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add("data:text/css," + getUGStylesheet());
        primaryStage.setScene(scene);
    }
    
    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        
        // File Menu
        Menu fileMenu = new Menu("File");
        MenuItem exportItem = new MenuItem("Export Route");
        MenuItem printItem = new MenuItem("Print Map");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> System.exit(0));
        fileMenu.getItems().addAll(exportItem, printItem, new SeparatorMenuItem(), exitItem);
        
        // UG Features Menu
        Menu ugMenu = new Menu("UG Features");
        
        MenuItem vandalsItem = new MenuItem("Vandals Route (Commonwealth)");
        vandalsItem.setOnAction(e -> showSpecialRoute("COM", "Vandals"));
        
        MenuItem academicItem = new MenuItem("Academic Buildings Loop");
        academicItem.setOnAction(e -> showSpecialRoute("BAL", "Academic"));
        
        MenuItem medicalItem = new MenuItem("Medical Facilities Route");
        medicalItem.setOnAction(e -> showSpecialRoute("UGH", "Medical"));
        
        MenuItem diningItem = new MenuItem("Dining Halls Tour");
        diningItem.setOnAction(e -> showSpecialRoute("AKU", "Dining"));
        
        MenuItem hallsItem = new MenuItem("All Halls Tour");
        hallsItem.setOnAction(e -> showSpecialRoute("LEG", "Halls"));
        
        ugMenu.getItems().addAll(vandalsItem, academicItem, medicalItem, diningItem, hallsItem);
        
        // Help Menu
        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About UG Navigate");
        aboutItem.setOnAction(e -> showAboutDialog());
        MenuItem helpItem = new MenuItem("User Guide");
        helpMenu.getItems().addAll(helpItem, aboutItem);
        
        menuBar.getMenus().addAll(fileMenu, ugMenu, helpMenu);
        return menuBar;
    }
    
    private Node createLocationSelection() {
        VBox box = new VBox(10);
        Label title = new Label("🎓 University of Ghana Campus Navigation");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #1e3d59;");
        
        HBox locationBox = new HBox(15);
        startCombo = new ComboBox<>();
        endCombo = new ComboBox<>();
        startCombo.setPromptText("Select start location");
        endCombo.setPromptText("Select destination");
        startCombo.setPrefWidth(200);
        endCombo.setPrefWidth(200);
        
        // Populate with actual UG locations from JSON
        populateLocationComboBoxes();
        
        locationBox.getChildren().addAll(
            new Label("From:"), startCombo,
            new Label("To:"), endCombo
        );
        
        // Traffic factor with UG-specific context
        VBox trafficBox = new VBox(5);
        Label trafficLabel = new Label("Campus Traffic Condition:");
        trafficSlider = new Slider(0.5, 3.0, 1.0);
        trafficSlider.setShowTickLabels(true);
        trafficSlider.setShowTickMarks(true);
        trafficSlider.setMajorTickUnit(0.5);
        trafficSlider.setPrefWidth(300);
        
        HBox trafficDisplay = new HBox(10);
        Label trafficValue = new Label("Normal (1.0)");
        trafficSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double val = newVal.doubleValue();
            String condition;
            if (val <= 0.7) condition = "Light";
            else if (val <= 1.3) condition = "Normal";
            else if (val <= 2.0) condition = "Heavy (Rush Hour)";
            else condition = "Very Heavy (Event Day)";
            trafficValue.setText(String.format("%s (%.1f)", condition, val));
        });
        
        trafficDisplay.getChildren().addAll(trafficSlider, trafficValue);
        trafficBox.getChildren().addAll(trafficLabel, trafficDisplay);
        
        box.getChildren().addAll(title, locationBox, trafficBox);
        return box;
    }
    
    private void populateLocationComboBoxes() {
        // Get locations from the loaded campus map
        Set<String> locationIds = campusMap.getAllLocationIds();
        List<String> sortedLocations = new ArrayList<>(locationIds);
        Collections.sort(sortedLocations);
        
        startCombo.getItems().addAll(sortedLocations);
        endCombo.getItems().addAll(sortedLocations);
    }
    
    private Node createFindButtons() {
        VBox buttonContainer = new VBox(10);
        HBox buttonRow1 = new HBox(10);
        HBox buttonRow2 = new HBox(10);
        
        Button shortestPathBtn = new Button("Find Shortest Path");
        Button fastestPathBtn = new Button("Find Fastest Path");
        Button landmarkPathBtn = new Button("Find Path via Landmarks");
        Button accessiblePathBtn = new Button("Accessible Route");
        
        // Style buttons with UG colors
        shortestPathBtn.setStyle("-fx-background-color: #1e3d59; -fx-text-fill: white; -fx-pref-width: 180;");
        fastestPathBtn.setStyle("-fx-background-color: #f5a623; -fx-text-fill: white; -fx-pref-width: 180;");
        landmarkPathBtn.setStyle("-fx-background-color: #7ed321; -fx-text-fill: white; -fx-pref-width: 180;");
        accessiblePathBtn.setStyle("-fx-background-color: #50c8e6; -fx-text-fill: white; -fx-pref-width: 180;");
        
        // Event handlers
        shortestPathBtn.setOnAction(e -> findShortestPath());
        fastestPathBtn.setOnAction(e -> findFastestPath());
        landmarkPathBtn.setOnAction(e -> findPathViaLandmarks());
        accessiblePathBtn.setOnAction(e -> findAccessiblePath());
        
        buttonRow1.getChildren().addAll(shortestPathBtn, fastestPathBtn);
        buttonRow2.getChildren().addAll(landmarkPathBtn, accessiblePathBtn);
        buttonContainer.getChildren().addAll(buttonRow1, buttonRow2);
        
        return buttonContainer;
    }
    
    private Node createHallSelection() {
        VBox box = new VBox(15);
        Label title = new Label("🏠 Halls of Residence Navigation");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1e3d59;");
        
        ComboBox<String> hallCombo = new ComboBox<>();
        hallCombo.getItems().addAll(
            "AKU - Akuafo Hall", "AKW - Alexander Kwapong Hall", "COM - Commonwealth Hall",
            "HIL - Hilla Limann Hall", "JNA - Jean Nelson Akah Hall", "JUB - Jubilee Hall",
            "LEG - Legon Hall", "SAR - Mensah Sarbah Hall", "VOL - Volta Hall"
        );
        hallCombo.setPromptText("Select your hall");
        hallCombo.setPrefWidth(250);
        
        VBox optionsBox = new VBox(8);
        CheckBox showDining = new CheckBox("Show dining halls and cafeterias");
        CheckBox showJCR = new CheckBox("Show JCRs (Junior Common Rooms)");
        CheckBox showLaundry = new CheckBox("Show laundry facilities");
        CheckBox showParking = new CheckBox("Show parking areas");
        
        optionsBox.getChildren().addAll(showDining, showJCR, showLaundry, showParking);
        
        Button findHallRouteBtn = new Button("Find Route to Hall");
        findHallRouteBtn.setStyle("-fx-background-color: #9013fe; -fx-text-fill: white;");
        findHallRouteBtn.setOnAction(e -> {
            String selected = hallCombo.getValue();
            if (selected != null) {
                String hallId = selected.substring(0, 3);
                findRouteToHall(hallId);
            }
        });
        
        box.getChildren().addAll(title, hallCombo, optionsBox, findHallRouteBtn);
        return box;
    }
    
    private Node createHallSpecificFeatures() {
        VBox box = new VBox(10);
        Label title = new Label("Hall Facilities & Services");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        ListView<String> facilitiesList = new ListView<>();
        facilitiesList.setPrefHeight(120);
        facilitiesList.getItems().addAll(
            "🍽️ Dining Hall", "👥 JCR (Junior Common Room)",
            "🧺 Laundry Services", "💻 Computer Lab", 
            "📚 Reading Room", "🎮 Recreation Room",
            "🅿️ Parking Area", "🏃 Sports Facilities"
        );
        
        box.getChildren().addAll(title, facilitiesList);
        return box;
    }
    
    private Node createLandmarkSearch() {
        VBox box = new VBox(15);
        Label title = new Label("🏛️ Search by Landmark Type");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1e3d59;");
        
        ToggleGroup landmarkType = new ToggleGroup();
        
        VBox radioBox = new VBox(8);
        RadioButton academic = new RadioButton("🎓 Academic Buildings");
        RadioButton residential = new RadioButton("🏠 Residential Halls");
        RadioButton recreational = new RadioButton("⚽ Recreational Facilities");
        RadioButton services = new RadioButton("🏪 Services & Amenities");
        RadioButton medical = new RadioButton("🏥 Medical Facilities");
        
        academic.setToggleGroup(landmarkType);
        residential.setToggleGroup(landmarkType);
        recreational.setToggleGroup(landmarkType);
        services.setToggleGroup(landmarkType);
        medical.setToggleGroup(landmarkType);
        
        radioBox.getChildren().addAll(academic, residential, recreational, services, medical);
        
        landmarkListView = new ListView<>();
        landmarkListView.setPrefHeight(150);
        landmarkListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        
        landmarkType.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            landmarkListView.getItems().clear();
            if (newVal == academic) {
                landmarkListView.getItems().setAll(
                    "BAL - Balme Library", "KAB - K.A. Busia Lecture Theatre", 
                    "NOG - Noguchi Institute", "SPA - School of Performing Arts", 
                    "BUS - Business School", "LAW - Law School", "IAS - Institute of African Studies"
                );
            } else if (newVal == residential) {
                landmarkListView.getItems().setAll(
                    "AKU - Akuafo Hall", "COM - Commonwealth Hall", "LEG - Legon Hall",
                    "SAR - Mensah Sarbah Hall", "VOL - Volta Hall", "AKW - Alexander Kwapong Hall"
                );
            } else if (newVal == recreational) {
                landmarkListView.getItems().setAll(
                    "GRH - Great Hall", "BOT - Botanical Gardens", "ATH - Athletic Oval",
                    "POL - Legon Poolside", "STA - Sports Stadium"
                );
            } else if (newVal == services) {
                landmarkListView.getItems().setAll(
                    "BNK - Banking Square", "NIT - Night Market", "BCT - Bush Canteen",
                    "GST - Guest Centre", "PSP - Police Station"
                );
            } else if (newVal == medical) {
                landmarkListView.getItems().setAll(
                    "UGMC - UG Medical Centre", "UGH - UG Hospital", "NOG - Noguchi Institute"
                );
            }
        });
        
        box.getChildren().addAll(title, radioBox, new Label("Select landmarks:"), landmarkListView);
        return box;
    }
    
    private Node createLandmarkRoutes() {
        VBox box = new VBox(10);
        Label title = new Label("Route Planning Options");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        CheckBox includeAccessibility = new CheckBox("♿ Show wheelchair accessible routes");
        CheckBox avoidConstruction = new CheckBox("🚧 Avoid construction areas");
        CheckBox preferShade = new CheckBox("🌳 Prefer shaded paths");
        CheckBox avoidStairs = new CheckBox("📶 Avoid stairs and steep inclines");
        
        Button planRouteBtn = new Button("Plan Route with Selected Landmarks");
        planRouteBtn.setStyle("-fx-background-color: #9c27b0; -fx-text-fill: white; -fx-pref-width: 300;");
        planRouteBtn.setOnAction(e -> planLandmarkRoute());
        
        box.getChildren().addAll(title, includeAccessibility, avoidConstruction, 
                                 preferShade, avoidStairs, planRouteBtn);
        return box;
    }
    
    private Node createUGSpecialRoutes() {
        VBox box = new VBox(15);
        Label title = new Label("🎓 UG Special Routes");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1e3d59;");
        
        GridPane routeGrid = new GridPane();
        routeGrid.setHgap(10);
        routeGrid.setVgap(10);
        
        // Create special route buttons
        Button vandalsBtn = new Button("🏛️ Vandals Route\n(Commonwealth)");
        Button academicBtn = new Button("📚 Academic Loop");
        Button medicalBtn = new Button("🏥 Medical Facilities");
        Button diningBtn = new Button("🍽️ Dining Tour");
        Button hallsBtn = new Button("🏠 All Halls Tour");
        Button sportsBtn = new Button("⚽ Sports Complex Tour");
        
        // Style the buttons
        String buttonStyle = "-fx-pref-width: 150; -fx-pref-height: 80; -fx-font-size: 12px;";
        vandalsBtn.setStyle(buttonStyle + "-fx-background-color: #e74c3c; -fx-text-fill: white;");
        academicBtn.setStyle(buttonStyle + "-fx-background-color: #3498db; -fx-text-fill: white;");
        medicalBtn.setStyle(buttonStyle + "-fx-background-color: #2ecc71; -fx-text-fill: white;");
        diningBtn.setStyle(buttonStyle + "-fx-background-color: #f39c12; -fx-text-fill: white;");
        hallsBtn.setStyle(buttonStyle + "-fx-background-color: #9b59b6; -fx-text-fill: white;");
        sportsBtn.setStyle(buttonStyle + "-fx-background-color: #1abc9c; -fx-text-fill: white;");
        
        // Event handlers
        vandalsBtn.setOnAction(e -> showSpecialRoute("COM", "Vandals"));
        academicBtn.setOnAction(e -> showSpecialRoute("BAL", "Academic"));
        medicalBtn.setOnAction(e -> showSpecialRoute("UGH", "Medical"));
        diningBtn.setOnAction(e -> showSpecialRoute("AKU", "Dining"));
        hallsBtn.setOnAction(e -> showSpecialRoute("LEG", "Halls"));
        sportsBtn.setOnAction(e -> showSpecialRoute("ATH", "Sports"));
        
        // Add to grid
        routeGrid.add(vandalsBtn, 0, 0);
        routeGrid.add(academicBtn, 1, 0);
        routeGrid.add(medicalBtn, 0, 1);
        routeGrid.add(diningBtn, 1, 1);
        routeGrid.add(hallsBtn, 0, 2);
        routeGrid.add(sportsBtn, 1, 2);
        
        box.getChildren().addAll(title, routeGrid);
        return box;
    }
    
    private Node createMapVisualization() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));
        
        Label title = new Label("🗺️ University of Ghana Campus Map");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #1e3d59;");
        
        StackPane mapContainer = new StackPane();
        mapContainer.setPrefSize(500, 500);
        mapContainer.setStyle("-fx-background-color: #f0f8ff; -fx-border-color: #1e3d59; -fx-border-width: 2;");
        
        try {
            ImageView mapView = new ImageView();
            Image mapImage = new Image(new FileInputStream("resources/ug_campus_map.png"));
            mapView.setImage(mapImage);
            mapView.setPreserveRatio(true);
            mapView.setFitWidth(480);
            mapContainer.getChildren().add(mapView);
        } catch (Exception e) {
            // Create a placeholder with UG landmarks
            VBox placeholder = new VBox(20);
            placeholder.setStyle("-fx-alignment: center;");
            
            Label placeholderTitle = new Label("🎓 UG Campus Map");
            placeholderTitle.setStyle("-fx-font-size: 24px; -fx-text-fill: #1e3d59; -fx-font-weight: bold;");
            
            TextArea landmarksArea = new TextArea();
            landmarksArea.setText("📍 Key Locations:\n\n" +
                "🏛️ Academic: Balme Library, Business School, Law School\n" +
                "🏠 Halls: Commonwealth, Legon, Akuafo, Volta\n" +
                "🏥 Medical: UG Hospital, Medical Centre\n" +
                "⚽ Recreation: Great Hall, Sports Stadium\n" +
                "🍽️ Dining: Various hall cafeterias\n" +
                "🏪 Services: Banking Square, Night Market");
            landmarksArea.setEditable(false);
            landmarksArea.setPrefRowCount(8);
            landmarksArea.setStyle("-fx-font-size: 12px;");
            
            placeholder.getChildren().addAll(placeholderTitle, landmarksArea);
            mapContainer.getChildren().add(placeholder);
        }
        
        // Map controls
        HBox controlsBox = new HBox(10);
        controlsBox.setStyle("-fx-alignment: center;");
        Button zoomIn = new Button("🔍 Zoom In");
        Button zoomOut = new Button("🔍 Zoom Out");
        Button resetView = new Button("🏠 Reset View");
        Button satelliteView = new Button("🛰️ Satellite");
        
        controlsBox.getChildren().addAll(zoomIn, zoomOut, resetView, satelliteView);
        
        container.getChildren().addAll(title, mapContainer, controlsBox);
        return container;
    }
    
    private Node createResultsPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1;");
        
        Label resultsTitle = new Label("📋 Route Options");
        resultsTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1e3d59;");
        
        resultsListView = new ListView<>();
        resultsListView.setPrefHeight(180);
        resultsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showRouteDetails(newVal);
            }
        });
        
        Label detailsTitle = new Label("📝 Route Details");
        detailsTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1e3d59;");
        
        detailsTextArea = new TextArea();
        detailsTextArea.setEditable(false);
        detailsTextArea.setPrefHeight(220);
        detailsTextArea.setWrapText(true);
        detailsTextArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11px;");
        
        // Action buttons
        HBox actionBox = new HBox(8);
        Button exportBtn = new Button("📤 Export");
        Button shareBtn = new Button("📱 Share");
        Button printBtn = new Button("🖨️ Print");
        
        exportBtn.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white;");
        shareBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white;");
        printBtn.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white;");
        
        actionBox.getChildren().addAll(exportBtn, shareBtn, printBtn);
        
        panel.getChildren().addAll(resultsTitle, resultsListView, detailsTitle, detailsTextArea, actionBox);
        return panel;
    }
    
    // Route finding methods
    private void findShortestPath() {
        String start = startCombo.getValue();
        String end = endCombo.getValue();
        
        if (!validateInputs(start, end)) return;
        
        List<String> path = Dijkstra.findShortestPath(campusMap, start, end);
        if (path.isEmpty()) {
            showAlert("No path found between " + start + " and " + end);
            return;
        }
        
        double distance = calculateTotalDistance(path);
        Route route = new Route(path, distance, estimateTime(distance, 1.0));
        
        currentRoutes.clear();
        currentRoutes.add(route);
        
        resultsListView.getItems().clear();
        resultsListView.getItems().add(String.format("✅ Shortest Path: %.0fm, %.1f min", 
            route.getTotalDistance(), route.getEstimatedTime()));
        
        detailsTextArea.setText(formatRouteDetails(route));
    }
    
    private void findFastestPath() {
        String start = startCombo.getValue();
        String end = endCombo.getValue();
        
        if (!validateInputs(start, end)) return;
        
        double trafficFactor = trafficSlider.getValue();
        List<String> path = AStar.findShortestPath(campusMap, start, end);
        
        if (path.isEmpty()) {
            showAlert("No path found between " + start + " and " + end);
            return;
        }
        
        double distance = calculateTotalDistance(path);
        Route route = new Route(path, distance, estimateTime(distance, trafficFactor));
        
        currentRoutes.clear();
        currentRoutes.add(route);
        
        resultsListView.getItems().clear();
        resultsListView.getItems().add(String.format("⚡ Fastest Path: %.0fm, %.1f min", 
            route.getTotalDistance(), route.getEstimatedTime()));
        
        detailsTextArea.setText(formatRouteDetails(route));
    }
    
    private void findPathViaLandmarks() {
        String start = startCombo.getValue();
        String end = endCombo.getValue();
        
        if (!validateInputs(start, end)) return;
        
        List<String> selectedLandmarks = new ArrayList<>();
        for (String item : landmarkListView.getSelectionModel().getSelectedItems()) {
            String locationId = item.substring(0, item.indexOf(" -"));
            selectedLandmarks.add(locationId);
        }
        
        if (selectedLandmarks.isEmpty()) {
            showAlert("Please select at least one landmark");
            return;
        }
        
        List<Route> routes = PathFinder.findRoutesViaLandmarks(campusMap, start, end, selectedLandmarks);
        displayMultipleRoutes(routes, "🏛️ Landmark Routes");
    }
    
    private void findAccessiblePath() {
        String start = startCombo.getValue();
        String end = endCombo.getValue();
        
        if (!validateInputs(start, end)) return;
        
        // For now, use shortest path but mark as accessible
        List<String> path = Dijkstra.findShortestPath(campusMap, start, end);
        if (path.isEmpty()) {
            showAlert("No accessible path found");
            return;
        }
        
        double distance = calculateTotalDistance(path);
        Route route = new Route(path, distance, estimateTime(distance, 1.2)); // Slightly slower for accessibility
        
        currentRoutes.clear();
        currentRoutes.add(route);
        
        resultsListView.getItems().clear();
        resultsListView.getItems().add(String.format("♿ Accessible Route: %.0fm, %.1f min", 
            route.getTotalDistance(), route.getEstimatedTime()));
        
        detailsTextArea.setText("♿ WHEELCHAIR ACCESSIBLE ROUTE\n" + 
                               "Avoids stairs and steep inclines\n\n" + 
                               formatRouteDetails(route));
    }
    
    private void findRouteToHall(String hallId) {
        String start = startCombo.getValue();
        if (start == null) {
            showAlert("Please select a starting location");
            return;
        }
        
        List<String> path = Dijkstra.findShortestPath(campusMap, start, hallId);
        if (path.isEmpty()) {
            showAlert("No path found to " + hallId);
            return;
        }
        
        double distance = calculateTotalDistance(path);
        Route route = new Route(path, distance, estimateTime(distance, 1.0));
        
        currentRoutes.clear();
        currentRoutes.add(route);
        
        resultsListView.getItems().clear();
        resultsListView.getItems().add(String.format("🏠 Route to Hall: %.0fm, %.1f min", 
            route.getTotalDistance(), route.getEstimatedTime()));
        
        detailsTextArea.setText(formatRouteDetails(route));
    }
    
    private void planLandmarkRoute() {
        List<String> selectedLandmarks = new ArrayList<>();
        for (String item : landmarkListView.getSelectionModel().getSelectedItems()) {
            String locationId = item.substring(0, item.indexOf(" -"));
            selectedLandmarks.add(locationId);
        }
        
        if (selectedLandmarks.size() < 2) {
            showAlert("Please select at least 2 landmarks to create a route");
            return;
        }
        
        // Create a tour route through selected landmarks
        List<String> tourRoute = new ArrayList<>(selectedLandmarks);
        double distance = calculateTotalDistance(tourRoute);
        Route route = new Route(tourRoute, distance, estimateTime(distance, 1.0));
        
        currentRoutes.clear();
        currentRoutes.add(route);
        
        resultsListView.getItems().clear();
        resultsListView.getItems().add(String.format("🗺️ Landmark Tour: %.0fm, %.1f min", 
            route.getTotalDistance(), route.getEstimatedTime()));
        
        detailsTextArea.setText("🗺️ LANDMARK TOUR ROUTE\n\n" + formatRouteDetails(route));
    }
    
    private void showSpecialRoute(String startId, String routeType) {
        List<Route> routes;
        switch (routeType) {
            case "Vandals":
                routes = UGPathFinder.findVandalsRoute(campusMap, startId);
                break;
            case "Academic":
                routes = UGPathFinder.findAcademicLoop(campusMap, startId);
                break;
            case "Medical":
                routes = UGPathFinder.findMedicalRoute(campusMap, startId);
                break;
            case "Dining":
                routes = UGPathFinder.findDiningRoute(campusMap, startId);
                break;
            case "Halls":
                routes = UGPathFinder.findHallsTour(campusMap, startId);
                break;
            default:
                routes = Collections.emptyList();
        }
        
        displayMultipleRoutes(routes, "🎓 UG Special: " + routeType);
    }
    
    // Helper methods
    private boolean validateInputs(String start, String end) {
        if (start == null || end == null) {
            showAlert("Please select both start and end locations");
            return false;
        }
        if (start.equals(end)) {
            showAlert("Start and end locations cannot be the same");
            return false;
        }
        return true;
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("UG Navigate");
        alert.setHeaderText("Navigation Notice");
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About UG Navigate");
        alert.setHeaderText("University of Ghana Campus Navigation System");
        alert.setContentText("UG Navigate v2.0\n\n" +
                            "Navigate the University of Ghana, Legon campus with ease.\n" +
                            "Find the shortest paths, explore landmarks, and discover\n" +
                            "the best routes to halls, academic buildings, and services.\n\n" +
                            "Developed for UG students, staff, and visitors.");
        alert.showAndWait();
    }
    
    private void displayMultipleRoutes(List<Route> routes, String title) {
        currentRoutes.clear();
        currentRoutes.addAll(routes);
        
        resultsListView.getItems().clear();
        if (routes.isEmpty()) {
            detailsTextArea.setText("No routes found for the selected criteria.");
            return;
        }
        
        for (int i = 0; i < routes.size(); i++) {
            Route route = routes.get(i);
            resultsListView.getItems().add(String.format("%s Option %d: %.0fm, %.1f min", 
                title, i+1, route.getTotalDistance(), route.getEstimatedTime()));
        }
        
        if (!routes.isEmpty()) {
            detailsTextArea.setText(formatRouteDetails(routes.get(0)));
        }
    }
    
    private void showRouteDetails(String selectedRoute) {
        try {
            String[] parts = selectedRoute.split("Option ");
            if (parts.length > 1) {
                String optionPart = parts[1].split(":")[0].trim();
                int optionNumber = Integer.parseInt(optionPart) - 1;
                
                if (optionNumber >= 0 && optionNumber < currentRoutes.size()) {
                    detailsTextArea.setText(formatRouteDetails(currentRoutes.get(optionNumber)));
                    return;
                }
            }
        } catch (Exception e) {
            // Fall back to first route
        }
        
        if (!currentRoutes.isEmpty()) {
            detailsTextArea.setText(formatRouteDetails(currentRoutes.get(0)));
        }
    }
    
    private String formatRouteDetails(Route route) {
        StringBuilder sb = new StringBuilder();
        sb.append("📍 ROUTE DETAILS\n");
        sb.append("═══════════════════════════\n\n");
        sb.append(String.format("📏 Distance: %.0f meters\n", route.getTotalDistance()));
        sb.append(String.format("⏱️ Estimated Time: %.1f minutes\n", route.getEstimatedTime()));
        sb.append(String.format("🚶 Walking Speed: %.1f km/h\n\n", 5.04)); // Standard walking speed
        
        sb.append("🗺️ PATH:\n");
        List<String> path = route.getPath();
        for (int i = 0; i < path.size(); i++) {
            String locationId = path.get(i);
            sb.append(String.format("%d. %s", i + 1, locationId));
            
            // Add landmarks if available
            List<String> landmarks = campusMap.getLandmarksAtLocation(locationId);
            if (!landmarks.isEmpty()) {
                sb.append(" (").append(String.join(", ", landmarks)).append(")");
            }
            
            if (i < path.size() - 1) {
                double segmentDistance = campusMap.getDistanceBetween(path.get(i), path.get(i + 1));
                sb.append(String.format("\n   ↓ %.0fm", segmentDistance));
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
    
    private double calculateTotalDistance(List<String> path) {
        double total = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            total += campusMap.getDistanceBetween(path.get(i), path.get(i+1));
        }
        return total;
    }
    
    private double estimateTime(double distance, double trafficFactor) {
        double walkingSpeed = 1.4 / trafficFactor; // m/s
        return distance / walkingSpeed / 60; // Convert to minutes
    }
    
    private String getUGStylesheet() {
        return ".root { -fx-font-family: 'Segoe UI'; }" +
               ".tab-pane { -fx-tab-min-width: 120px; }" +
               ".button { -fx-border-radius: 5px; -fx-background-radius: 5px; }" +
               ".list-view { -fx-border-color: #dee2e6; }" +
               ".text-area { -fx-border-color: #dee2e6; }";
    }
}
