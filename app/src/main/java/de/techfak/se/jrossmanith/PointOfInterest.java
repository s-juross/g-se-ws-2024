package de.techfak.se.jrossmanith;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Klasse für die Points of Interest (POIs)
public class PointOfInterest {
    private String name;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private List<Connection> connections;

    public PointOfInterest(String name, BigDecimal latitude, BigDecimal longitude) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.connections = new ArrayList<>();

    }

    public String getName() {
        return name;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public List<Connection> getConnections() {
        return connections;
    }

    public void addConnection(Connection connection) {
        connections.add(connection);
    }

    @Override
    public String toString() {
        return "POI: " + name + " (" + latitude + ", " + longitude + ")";
    }
}

class Connection {
    private String transportMode;
    private PointOfInterest destination;

    public Connection(String transportMode, PointOfInterest destination) {
        this.transportMode = transportMode;
        this.destination = destination;
    }

    public String getTransportMode() {
        return transportMode;
    }

    public PointOfInterest getDestination() {
        return destination;
    }

    @Override
    public String toString() {
        return "Verbindungen: " + transportMode + " -> " + destination.getName();
    }
}

