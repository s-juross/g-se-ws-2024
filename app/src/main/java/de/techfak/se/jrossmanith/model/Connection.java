package de.techfak.se.jrossmanith.model;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Class connection is used for administering connections.
 */
public class Connection {
    private Model model;
    private String transportMode;
    private PointOfInterest destination;

    /**
     * constructor for connection
     * @param transportMode transportMode
     * @param destination destination
     */
    public Connection(String transportMode, PointOfInterest destination) {
        this.transportMode = transportMode;
        this.destination = destination;
    }

    /**
     * constructor for connection
     */
    public Connection() {
    }

    /**
     * get transport mode of the connection
     * @return String
     */
    public String getTransportMode() {
        return transportMode;
    }

    /**
     * get destination of the connection
     * @return PointOfInterest
     */
    public PointOfInterest getDestination() {
        return destination;
    }

    /**
     * translate to String
     * @return String
     */
    @Override
    public String toString() {
        return "Verbindungen: " + transportMode + " -> " + destination.getName();
    }

}


