package de.techfak.se.jrossmanith.model;

import com.fasterxml.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Klasse für den Graphen, der die POIs und deren Verbindungen speichert
 */
public class POIGraph {
    public String startingPoint;
    public Map<String, PointOfInterest> poiMap;
    public POIGraph() {
        poiMap = new HashMap<>();
    }
    public POIGraph(JsonNode root) {
        readInGraph(root);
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

    /**
     * Methode zur Anzeige aller POIs und ihrer Verbindungen
     * @param tag String
     * @param name String
     */
    public void displayGraph(String tag, String name) {
        if (name.equals("corrupted")) {
            //Log.i(tag, "Diese POIs aus der corrupted.geojson Datei besitzen keine Verbindungen:");
            for (PointOfInterest poi : poiMap.values()) {
                if (poi.getConnections().isEmpty()) {
                    //Log.i(tag, poi.toString());
                }
            }
        } else {
            //Log.i(tag, "Graph aus Datei " + name);
            for (PointOfInterest poi : poiMap.values()) {
                //Log.i(tag, poi.toString());
                if (!poi.getConnections().isEmpty()) {
                    for (Connection connection : poi.getConnections()) {
                        //Log.i(tag, connection.toString());
                    }
                } else {
                    //Log.i(tag, "Es gibt keine Verbindungen.");
                }
            }
        }
    }
    /**
     * @param root JsonNode
     */
    private void readInGraph(JsonNode root) {
        POIGraph graph = new POIGraph();
        // iterate over every point and line
        for (JsonNode jn : root.get("features")) {
            // read type
            String featureType = jn.get("geometry").get("type").asText();
            if (featureType.equals("Point")) {
                //  read coordinates
                BigDecimal lat = jn.get("geometry").get("coordinates").get(1).decimalValue();
                BigDecimal lon = jn.get("geometry").get("coordinates").get(0).decimalValue();
                // read names
                String name = jn.get("properties").get("name").asText();
                // add point to data structure
                graph.addPointOfInterest(name, lat, lon);
            } else if (featureType.equals("LineString")) {
                String name1 = jn.get("properties").get("routePoints").get("p1").asText();
                String name2 = jn.get("properties").get("routePoints").get("p2").asText();
                JsonNode transportation;
                transportation = jn.get("properties").get("typeId");
                for (JsonNode vehicle : transportation) {
                    // in both directions
                    String shortVehicle = String.valueOf(vehicle).substring(1, String.valueOf(vehicle).length() - 1);
                    graph.addConnection(name1, name2, shortVehicle);
                    graph.addConnection(name2, name1, shortVehicle);
                }
            }
        }
    }
    public PointOfInterest getStartingPoint() {
        PointOfInterest poi_start = poiMap.get(startingPoint);
        return(poi_start);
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
}

