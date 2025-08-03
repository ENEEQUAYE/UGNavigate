package algorithms;

import model.Route;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

public class RouteSorter {
    public static void sortByDistance(List<Route> routes) {
        Collections.sort(routes, Comparator.comparingDouble(Route::getTotalDistance));
    }
    
    public static void sortByTime(List<Route> routes) {
        Collections.sort(routes, Comparator.comparingDouble(Route::getEstimatedTime));
    }
    
    public static void sortByLandmarks(List<Route> routes, final List<String> preferredLandmarks) {
        Collections.sort(routes, new Comparator<Route>() {
            @Override
            public int compare(Route r1, Route r2) {
                int count1 = countMatchingLandmarks(r1, preferredLandmarks);
                int count2 = countMatchingLandmarks(r2, preferredLandmarks);
                return Integer.compare(count2, count1); // Descending order
            }
            
            private int countMatchingLandmarks(Route route, List<String> landmarks) {
                int count = 0;
                for (String landmark : landmarks) {
                    if (route.getLandmarks().contains(landmark)) {
                        count++;
                    }
                }
                return count;
            }
        });
    }
}