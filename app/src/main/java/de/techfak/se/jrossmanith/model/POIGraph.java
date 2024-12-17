package de.techfak.se.jrossmanith.model;

import android.util.Log;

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
    Model model;
    public String startingPoint;
    public Map<String, PointOfInterest> poiMap;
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
    public void DrawGraph() {
        ArrayList<PointOfInterest> a = new ArrayList<>();
        for (PointOfInterest poiP : poiMap.values()) {
            // check if there is already a connection drawn for this poi
            if(!a.contains(poiP)) {
                int numberTargets = poiP.getDestinationsOfConnections().size();
                for (PointOfInterest target : poiP.getDestinationsOfConnections()) {
                    int count = 1;
                    for (Connection con : Objects.requireNonNull(poiP.getConnections())) {
                        if (con.getDestination().equals(target)) {
                            int newNumber = numberTargets-count+1;
                            String newValue = poiP.getName() + "," + target.getName() + "," +
                                     newNumber + "," + con.getTransportMode();
                            Log.i("Startansicht", newValue);
                            model.observers.firePropertyChange("DrawLine","",
                                    newValue);
                            // now you found the right connections
                            count++;
                        }
                    }
                }
                a.add(poiP);
            }
        }
    }
    public void updateMap(String s) {
        String name = poiMap.get(s).getName();
        BigDecimal lat = poiMap.get(s).getLatitude();
        BigDecimal ln =  poiMap.get(s).getLongitude();
        model.observers.firePropertyChange("updateMap","which",name + "," + lat.toString() + "," + ln.toString());
    }
    public String setStartingPoint() {
        // g contains all POIs
        ArrayList<String> g = new ArrayList<>(poiMap.keySet());
        // create random object
        Random random = new Random();
        int r = random.nextInt(g.size());
        this.startingPoint = g.get(r);
        // set random starting point
        return(g.get(r));
    }
    public void getListElementOfPOIs() {
        // g contains all POIs
        ArrayList<String> g = new ArrayList<>(poiMap.keySet());
        for(int i = 0; i<g.size(); i++) {
            model.observers.firePropertyChange("getListElementOfPOIs", "",
                    poiMap.get(g.get(i)));
        }
    }
    public void getPoint(String s, String which) {
        String name = poiMap.get(s).getName();
        BigDecimal lat = poiMap.get(s).getLatitude();
        BigDecimal ln =  poiMap.get(s).getLongitude();
        Log.i("Startansicht", ln +"bevor");
        model.observers.firePropertyChange("getPoint",which,name + "," + lat.toString() + "," + ln.toString());
    }
    public void setModel(Model model) {
        this.model = model;
    }
}
