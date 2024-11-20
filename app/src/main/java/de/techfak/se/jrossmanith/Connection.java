package de.techfak.se.jrossmanith;

/**
 * Class connection is used for administering connections.
 */
public class Connection {
    private String transportMode;
    private PointOfInterest destination;

    public Connection(String transportMode, PointOfInterest destination) {
        this.transportMode = transportMode;
        this.destination = destination;
    }
    public Connection() {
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


