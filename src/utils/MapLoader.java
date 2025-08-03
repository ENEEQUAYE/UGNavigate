package utils;

import model.CampusMap;
import model.Location;

public class MapLoader {
    public static CampusMap loadFromFile(String filename) {
        // Load UG campus map based on the JSON structure
        CampusMap map = new CampusMap();
        
        loadUGLocations(map);
        loadUGPaths(map);
        loadUGLandmarks(map);
        
        return map;
    }
    
    private static void loadUGLocations(CampusMap map) {
        // Halls of Residence (from JSON)
        map.addLocation(new Location("AKU", "Akuafo Hall", 5.650, -0.187));
        map.addLocation(new Location("AKW", "Alexander Kwapong Hall", 5.653, -0.183));
        map.addLocation(new Location("COM", "Commonwealth Hall", 5.647, -0.190));
        map.addLocation(new Location("HIL", "Hilla Limann Hall", 5.655, -0.180));
        map.addLocation(new Location("JNA", "Jean Nelson Akah Hall", 5.657, -0.177));
        map.addLocation(new Location("JUB", "Jubilee Hall", 5.659, -0.175));
        map.addLocation(new Location("LEG", "Legon Hall", 5.645, -0.185));
        map.addLocation(new Location("SAR", "Mensah Sarbah Hall", 5.643, -0.188));
        map.addLocation(new Location("VOL", "Volta Hall", 5.640, -0.182));
        
        // Academic Buildings (from JSON)
        map.addLocation(new Location("BAL", "Balme Library", 5.650, -0.175));
        map.addLocation(new Location("KAB", "K.A. Busia Lecture Theatre", 5.652, -0.173));
        map.addLocation(new Location("NOG", "Noguchi Institute", 5.655, -0.170));
        map.addLocation(new Location("SPA", "School of Performing Arts", 5.647, -0.165));
        map.addLocation(new Location("BUS", "Business School", 5.660, -0.172));
        map.addLocation(new Location("LAW", "Law School", 5.662, -0.168));
        map.addLocation(new Location("IAS", "Institute of African Studies", 5.645, -0.160));
        map.addLocation(new Location("UGMC", "UG Medical Centre", 5.670, -0.165));
        map.addLocation(new Location("UGH", "UG Hospital", 5.648, -0.178));
        
        // Other Important Locations (from JSON)
        map.addLocation(new Location("GRH", "Great Hall", 5.650, -0.170));
        map.addLocation(new Location("BOT", "Legon Botanical Gardens", 5.635, -0.195));
        map.addLocation(new Location("ATH", "Athletic Oval", 5.640, -0.175));
        map.addLocation(new Location("POL", "Legon Poolside", 5.642, -0.172));
        map.addLocation(new Location("STA", "Sports Stadium", 5.638, -0.180));
        map.addLocation(new Location("BNK", "Banking Square", 5.652, -0.178));
        map.addLocation(new Location("NIT", "Night Market", 5.647, -0.185));
        map.addLocation(new Location("MOS", "Legon Mosque", 5.655, -0.168));
        map.addLocation(new Location("GST", "UG Guest Centre", 5.658, -0.162));
        map.addLocation(new Location("PSP", "Legon Police Station", 5.653, -0.182));
        map.addLocation(new Location("BCT", "Bush Canteen", 5.645, -0.190));
    }
    
    private static void loadUGPaths(CampusMap map) {
        // Paths from JSON data
        map.addPath("AKU", "BAL", 350);
        map.addPath("AKU", "BNK", 200);
        map.addPath("AKW", "KAB", 150);
        map.addPath("COM", "SAR", 180);
        map.addPath("COM", "BCT", 50);
        map.addPath("HIL", "JNA", 120);
        map.addPath("JUB", "BUS", 250);
        map.addPath("LEG", "GRH", 300);
        map.addPath("VOL", "BAL", 280);
        map.addPath("BAL", "KAB", 100);
        map.addPath("BAL", "GRH", 150);
        map.addPath("KAB", "BUS", 200);
        map.addPath("NOG", "UGMC", 400);
        map.addPath("SPA", "IAS", 180);
        map.addPath("BUS", "LAW", 150);
        map.addPath("UGMC", "UGH", 500);
        map.addPath("GRH", "ATH", 250);
        map.addPath("BOT", "NIT", 300);
        map.addPath("ATH", "STA", 100);
        map.addPath("BNK", "PSP", 80);
        map.addPath("NIT", "BCT", 70);
        map.addPath("MOS", "GST", 120);
        
        // Additional connecting paths for better navigation
        map.addPath("BAL", "BNK", 180);
        map.addPath("GRH", "BNK", 200);
        map.addPath("COM", "LEG", 120);
        map.addPath("AKU", "VOL", 220);
        map.addPath("LAW", "NOG", 180);
        map.addPath("SPA", "GRH", 160);
        map.addPath("ATH", "POL", 90);
        map.addPath("POL", "STA", 140);
        map.addPath("SAR", "COM", 180);
        map.addPath("LEG", "VOL", 150);
        map.addPath("AKW", "HIL", 100);
        map.addPath("JNA", "JUB", 80);
    }
    
    private static void loadUGLandmarks(CampusMap map) {
        // Landmarks from JSON data
        
        // Halls landmarks
        map.addLandmark("AKU", "Akuafo Dining Hall");
        map.addLandmark("AKU", "Akuafo Annex");
        map.addLandmark("AKW", "Kwapong Junior Common Room");
        map.addLandmark("COM", "Vandals Square");
        map.addLandmark("COM", "JCR");
        map.addLandmark("HIL", "Limann Cafeteria");
        map.addLandmark("JUB", "Jubilee Cafeteria");
        map.addLandmark("LEG", "Legon JCR");
        map.addLandmark("LEG", "Senior Common Room");
        map.addLandmark("SAR", "Sarbah Field");
        map.addLandmark("SAR", "Vandal City");
        map.addLandmark("VOL", "Volta Dining Hall");
        
        // Academic landmarks
        map.addLandmark("BAL", "Main Library");
        map.addLandmark("BAL", "Graduate Studies");
        map.addLandmark("KAB", "Central Lecture Halls");
        map.addLandmark("NOG", "Medical Research Center");
        map.addLandmark("SPA", "Dance Studio");
        map.addLandmark("SPA", "Theatre");
        map.addLandmark("BUS", "MBA Block");
        map.addLandmark("BUS", "Executive Education");
        map.addLandmark("LAW", "Law Library");
        map.addLandmark("LAW", "Moot Court");
        map.addLandmark("IAS", "Nkrumah Museum");
        map.addLandmark("UGMC", "Teaching Hospital");
        map.addLandmark("UGMC", "Emergency Ward");
        map.addLandmark("UGH", "University Clinic");
        
        // Other landmarks
        map.addLandmark("GRH", "Convocation Square");
        map.addLandmark("BOT", "Botanical Lake");
        map.addLandmark("BOT", "Canopy Walkway");
        map.addLandmark("ATH", "Running Track");
        map.addLandmark("ATH", "Football Field");
        map.addLandmark("POL", "Olympic-size Pool");
        map.addLandmark("STA", "Main Stadium");
        map.addLandmark("BNK", "GT Bank");
        map.addLandmark("BNK", "Ecobank");
        map.addLandmark("BNK", "Ghana Commercial Bank");
        map.addLandmark("NIT", "Night Food Vendors");
        map.addLandmark("MOS", "Prayer Hall");
        map.addLandmark("GST", "Guest Rooms");
        map.addLandmark("GST", "Conference Center");
        map.addLandmark("PSP", "Police Post");
        map.addLandmark("BCT", "Popular Food Joint");
    }
}