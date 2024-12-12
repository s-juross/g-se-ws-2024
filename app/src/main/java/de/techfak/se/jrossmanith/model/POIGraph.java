package de.techfak.se.jrossmanith.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Klasse für den Graphen, der die POIs und deren Verbindungen speichert
 */
public class POIGraph {
    private final PropertyChangeSupport observers = new PropertyChangeSupport(this);
    public Map<String, PointOfInterest> poiMap;
    public POIGraph() {
        poiMap = new HashMap<>();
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
     * @param observer PropertyChangeListener
     */
    public void addObserver(PropertyChangeListener observer) {
        observers.addPropertyChangeListener(observer);
    }

    /**
     * @param observer PropertyChangeListener
     */
    public void removeObserver(PropertyChangeListener observer) {
        observers.removePropertyChangeListener(observer);
    }
}

