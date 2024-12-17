package de.techfak.se.jrossmanith.model;

import androidx.annotation.NonNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Klasse für die Points of Interest (POIs)
 */
public class PointOfInterest {
    private final String name;
    private final BigDecimal latitude;
    private final BigDecimal longitude;
    private final ArrayList<Connection> connections;

    /**
     * Constructor
     * @param name Name
     * @param latitude Latitude
     * @param longitude Longitude
     */
    public PointOfInterest(String name, BigDecimal latitude, BigDecimal longitude) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.connections = new ArrayList<>();
    }

    /**
     * returns the Name of the POI
     * @return Name of the POI
     */
    public String getName() {
        return name;
    }

    /**
     * returns the latitude of the POI
     *
     * @return Latitude of the POI
     */
    public BigDecimal getLatitude() {
        return latitude;
    }

    /**
     * returns the longitude of the POI
     *
     * @return Longitude of the POI
     */
    public BigDecimal getLongitude() {
        return longitude;
    }

    /**
     * returns the connections of the POI
     * @return Connections of the POI
     */
    public List<Connection> getConnections() {
        return connections;
    }

    /**
     * Add connection to the POI
     * @param connection Connection
     */
    public void addConnection(Connection connection) {
        connections.add(connection);
    }

    /**
     * @return all destinations of one POI
     */
    public List<PointOfInterest> getDestinationsOfConnections() {
        ArrayList<PointOfInterest> l = new ArrayList<>();
        for (Connection connection : connections) {
            l.add(connection.getDestination());
        }
        return l;
    }
    /**
     * returns a concatenated string with details to the POI
     * @return Detail of the POI (name, latitude, longitude)
     */
    @NonNull
    @Override
    public String toString() {
        return "POI: " + name + " (" + latitude + ", " + longitude + ")";
    }
}
