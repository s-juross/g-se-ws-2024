package de.techfak.se.jrossmanith.model;

import com.fasterxml.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * Klasse für den Graphen, der die POIs und deren Verbindungen speichert
 */
public class POIGraph {
    private String startingPoint;
    private Map<String, PointOfInterest> poiMap;
    Model model;
    String komma = ",";
    public POIGraph() {
        poiMap = new HashMap<>();
    }
    public POIGraph(JsonNode root) {
        model.readInGraph(root);
    }
    /**
     * Methode zum Hinzufügen eines neuen POIs
     * @param name String
     * @param latitude BigDecimal
     * @param longitude BigDecimal
     */
    public void addPointOfInterest(String name, BigDecimal latitude, BigDecimal longitude) {
        if (!poiMap.containsKey(name)) {
            PointOfInterest poi = new PointOfInterest(name, latitude, longitude);
            poiMap.put(name, poi);
        }
    }
    /**
     * @param fromPOIName String
     * @param toPOIName String
     * @param transportMode String
     * Methode zum Hinzufügen einer Verbindung zwischen zwei POIs
     */
    public void addConnection(String fromPOIName, String toPOIName, String transportMode) {
        PointOfInterest fromPOI = poiMap.get(fromPOIName);
        PointOfInterest toPOI = poiMap.get(toPOIName);
        if (fromPOI != null && toPOI != null) {
            Connection connection;
            connection = new Connection(transportMode, toPOI);
            fromPOI.addConnection(connection);
        }
    }
    public void drawGraph() {
        String helper = ";";
        ArrayList<PointOfInterest> array = new ArrayList<>();
        for (PointOfInterest poiP : poiMap.values()) {
            // check if there is already array connection drawn for this poi
            if (!array.contains(poiP)) {
                int numberTargets = poiP.getDestinationsOfConnections().size();
                for (PointOfInterest target : poiP.getDestinationsOfConnections()) {
                    int count = 1;
                    for (Connection con : Objects.requireNonNull(poiP.getConnections())) {
                        if (con.getDestination().equals(target)) {
                            int newNumber = numberTargets - count + 1;
                            String newValue = poiP.getName() + helper + target.getName() + helper
                            + newNumber + helper + con.getTransportMode();
                            model.observers.firePropertyChange("DrawLine", "",
                                    newValue);
                            // now you found the right connections
                            count++;
                        }
                    }
                }
                array.add(poiP);
            }
        }
        for (PointOfInterest poi : array) {
            // Draw the poi on the map
            model.observers.firePropertyChange("DrawPoint", "", poi.getName());
        }
    }
    public void updateMap(String str) {
        String name = poiMap.get(str).getName();
        BigDecimal lat = poiMap.get(str).getLatitude();
        BigDecimal ln =  poiMap.get(str).getLongitude();
        model.observers.firePropertyChange("updateMap", "which", name
                + komma + lat.toString() + komma + ln.toString());
    }
    public void setStartingPoint() {
        // array contains all POIs
        ArrayList<String> array = new ArrayList<>(poiMap.keySet());
        // create random object
        Random random = new Random();
        int rand = random.nextInt(array.size());
        this.startingPoint = array.get(rand);
        // set random starting point
    }
    public String getStartingPoint() {
        return (startingPoint);
    }
    public Map<String, PointOfInterest> getPoiMap() {
        return poiMap;
    }
    public void getPoint(String str, String which) {
        String name = poiMap.get(str).getName();
        BigDecimal lat = poiMap.get(str).getLatitude();
        BigDecimal ln =  poiMap.get(str).getLongitude();
        model.observers.firePropertyChange("getPoint", which, name + komma + lat.toString() + komma + ln.toString());
    }
    public void setModel(Model model) {
        this.model = model;
    }
}
