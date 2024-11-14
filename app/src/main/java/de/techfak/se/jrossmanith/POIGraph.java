package de.techfak.se.jrossmanith;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.util.Log;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

// Klasse für den Graphen, der die POIs und deren Verbindungen speichert
class POIGraph {
    Map<String, PointOfInterest> poiMap;

    public POIGraph() {
        poiMap = new HashMap<>();
    }

    // Methode zum Hinzufügen eines neuen POIs
    public void addPointOfInterest(String name, BigDecimal latitude, BigDecimal longitude) {
        if (!poiMap.containsKey(name)) {
            PointOfInterest poi = new PointOfInterest(name, latitude, longitude);
            poiMap.put(name, poi);
        }
    }

    // Methode zum Hinzufügen einer Verbindung zwischen zwei POIs
    public void addConnection(String fromPOIName, String toPOIName, String transportMode) {
        PointOfInterest fromPOI = poiMap.get(fromPOIName);
        PointOfInterest toPOI = poiMap.get(toPOIName);
        if (fromPOI != null && toPOI != null) {
            Connection connection;
            connection = new Connection(transportMode, toPOI);
            fromPOI.addConnection(connection);
        }
    }

    // Methode zur Anzeige aller POIs und ihrer Verbindungen
    public void displayGraph(String tag, String name) throws CorruptedMapException{
            if (name.equals("corrupted")) {
                Log.i(tag, "Diese POIs aus der corrupted.geojson Datei besitzen keine Verbindungen:");
                for (PointOfInterest poi : poiMap.values()) {
                    if (poi.getConnections().isEmpty()) {
                        Log.i(tag, poi.toString());
                    }
                }
            } else {
                Log.i(tag, "Graph aus Datei " + name);
                for (PointOfInterest poi : poiMap.values()) {
                    Log.i(tag, poi.toString());
                    if (!poi.getConnections().isEmpty()) {
                        for (Connection connection : poi.getConnections()) {
                            Log.i(tag, connection.toString());
                        }
                    } else {
                        Log.i(tag, "Es gibt keine Verbindungen.");
                    }
                }
            }

    }
}

