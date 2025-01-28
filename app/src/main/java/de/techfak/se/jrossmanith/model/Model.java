package de.techfak.se.jrossmanith.model;

import com.fasterxml.jackson.databind.JsonNode;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.math.BigDecimal;
import java.util.Objects;

import de.techfak.gse24.botlib.MX;
import de.techfak.gse24.botlib.PlayerFactory;
import de.techfak.gse24.botlib.TicketType;
import de.techfak.gse24.botlib.Turn;
import de.techfak.gse24.botlib.exceptions.JSONParseException;
import de.techfak.gse24.botlib.exceptions.NoFreePositionException;
import de.techfak.gse24.botlib.exceptions.NoTicketAvailableException;

public class Model {
    String chosen;
    // they are initialized when the root is set
    Ticket ticketDetective = null;
    Ticket ticketMX = null;
    String komma = ",";
    String tram = "tram";
    String bus = "bus";
    String scooter = "escooter";
    private PropertyChangeSupport observers = new PropertyChangeSupport(this);
    // directly read in graph
    private POIGraph graph = new POIGraph();
    private Root root = new Root();
    private Counter counter = new Counter();
    private MX mxPlayer;
    public void readInGraph(JsonNode root) {
        // iterate over every point and line
        for (JsonNode jn : root.get("features")) {
            JsonNode geometry = jn.get("geometry");
            JsonNode property = jn.get("properties");
            // read type
            String featureType = geometry.get("type").asText();
            if (featureType.equals("Point")) {
                //  read coordinates
                JsonNode coordinate = geometry.get("coordinates");
                BigDecimal lat = coordinate.get(1).decimalValue();
                BigDecimal lon = coordinate.get(0).decimalValue();
                // read names
                String name = property.get("name").asText();
                // add point to data structure
                graph.addPointOfInterest(name, lat, lon);
            } else if (featureType.equals("LineString")) {
                JsonNode routePoints = property.get("routePoints");
                String nameOne = routePoints.get("p1").asText();
                String nameTwo = routePoints.get("p2").asText();
                JsonNode transportation;
                transportation = property.get("typeId");
                for (JsonNode vehicle : transportation) {
                    // in both directions
                    String shortVehicle = String.valueOf(vehicle).substring(1, String.valueOf(vehicle).length() - 1);
                    graph.addConnection(nameOne, nameTwo, shortVehicle);
                    graph.addConnection(nameTwo, nameOne, shortVehicle);
                }
            }
        }
    }
    public void setRandomStart() {
        PointOfInterest poi = graph.getPoiMap().get(graph.getStartingPoint());
        assert poi != null;
        observers.firePropertyChange("RandomStart", "",
                poi.getName() + komma + poi.getLatitude() + komma + poi.getLongitude());
    }
    public void setTickets() {
        observers.firePropertyChange("getDetectiveBusTickets",
                "", ticketDetective.getBusTickets());
        observers.firePropertyChange("getDetectiveScooterTickets",
                "", ticketDetective.getScooterTickets());
        observers.firePropertyChange("getDetectiveTramTickets",
                "", ticketDetective.getTramTickets());
    }
    public void createBot(String jsonContent) {
        // create the bot aka the player
        try {
            GamePlayer player = new GamePlayer(graph.getStartingPoint());
            PlayerFactory playerFactory = new PlayerFactory(jsonContent, player);
            this.mxPlayer = playerFactory.createMx(ticketMX.getBusTickets(),
                    ticketMX.getScooterTickets(), ticketMX.getTramTickets());
        } catch (NoFreePositionException e) {
           observers.firePropertyChange("NoFreePosition", "", "no");
        } catch (JSONParseException e) {
            observers.firePropertyChange("JSONParseException", "", "neo");
        }
    }
    public void gameEndsCheck() {
        final int max = 23;
        if (counter.getValue() == max || !hasTurn()) {
            observers.firePropertyChange("MXWins", true, false);
        } else if (mxPlayer.getPosition().equals(chosen)) {
            observers.firePropertyChange("DetWins", true, false);
        }
    }
    public void takeTurnMX() {
        // check for every connection of the chosen target if there is a possible transportation
        int tramTicket = mxPlayer.getTramTickets();
        int busTicket = mxPlayer.getBusTickets();
        int scooterTicket = mxPlayer.getScooterTickets();
        String position = mxPlayer.getPosition();
        boolean boo = false;
        try {
            if (tramTicket > 0) {
                PointOfInterest poi = graph.getPoiMap().get(position);
                for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                    if (connection.getTransportMode().equals(tram)) {
                        boo = true;
                        break;
                    }
                }
            } else if (busTicket > 0) {
                PointOfInterest poi = graph.getPoiMap().get(position);
                for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                    if (connection.getTransportMode().equals(bus)) {
                        boo = true;
                        break;
                    }
                }
            } else if (scooterTicket > 0) {
                PointOfInterest poi = graph.getPoiMap().get(position);
                for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                    if (connection.getTransportMode().equals(scooter)) {
                        boo = true;
                        break;
                    }
                }
            }
            if (boo) {
                // MX takes the turn
                Turn turn = mxPlayer.getTurn();
                observers.firePropertyChange("MXTransport", "", turn.ticketType());
                observers.firePropertyChange("MXPosition", "", turn.target());
            } else {
                throw new NoTicketAvailableException();
            }
        } catch (NoTicketAvailableException e) {
            observers.firePropertyChange("NoTicketAvailable", "", "");
        }
    }
    public void getMXPosition() {
        String position = mxPlayer.getPosition();
        PointOfInterest poi = graph.getPoiMap().get(position);
        assert poi != null;
        observers.firePropertyChange("getMXPosition", mxPlayer.getPosition(),
                position + komma + poi.getLatitude() + komma + poi.getLongitude()
                );
    }
    public void addObservers(PropertyChangeListener observer) {
        observers.addPropertyChangeListener(observer);
    }
    public void removeObservers(PropertyChangeListener observer) {
        observers.removePropertyChangeListener(observer);
    }
    public PropertyChangeSupport getObservers() {
        return (observers);
    }
    public void determineType(String type) {
        // determine the type of the ticket
        // MX gets the ticket of the detectives
        TicketType ticketType;
        try {
            if (type.equals(scooter)) {
                // check if there are tickets
                if (ticketDetective.getScooterTickets() >= 1) {
                    ticketType = TicketType.SCOOTER;
                    mxPlayer.giveScooterTicket();
                } else {
                    throw new ZeroTicketException("es");
                }
            } else if (type.equals(bus)) {
                // check if there are tickets
                if (ticketDetective.getBusTickets() >= 1) {
                    ticketType = TicketType.BUS;
                    mxPlayer.giveBusTicket();
                } else {
                    throw new ZeroTicketException("bu");
                }
            } else {
                // check if there are tickets
                if (ticketDetective.getTramTickets() >= 1) {
                    ticketType = TicketType.TRAM;
                    mxPlayer.giveTramTicket();
                } else {
                    throw new ZeroTicketException("tr");
                }
            }
            ticketDetective.reduceTickets(String.valueOf(ticketType));
        } catch (ZeroTicketException e) {
            observers.firePropertyChange("ZeroTicketException", "", "");
        }
    }
    public boolean hasTurn() {
        // check for every connection of the chosen target if there is a possible transportation
        int tramTicket = ticketDetective.getTramTickets();
        int busTicket = ticketDetective.getBusTickets();
        int scooterTicket = ticketDetective.getScooterTickets();
        if (tramTicket > 0) {
            PointOfInterest poi = graph.getPoiMap().get(chosen);
            for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals(tram)) {
                    return (true);
                }
            }
        }
        if (busTicket > 0) {
            PointOfInterest poi = graph.getPoiMap().get(chosen);
            for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals(bus)) {
                    return (true);
                }
            }
        }
        if (scooterTicket > 0) {
            PointOfInterest poi = graph.getPoiMap().get(chosen);
            for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals(scooter)) {
                    return (true);
                }
            }
        }
        return false;
    }
    public void setChosen(String chosen) {
        this.chosen = chosen;
    }
    public void takeTurn() {
        if (ticketDetective.isPositive()) {
            observers.firePropertyChange("normalTurn", false, true);
        } else {
            observers.firePropertyChange("isNegative", true, false);
        }
    }
    public void checkConnection() {
        observers.firePropertyChange("InvalidConnectionException", "",
                "invalid");
    }
    public void checkNoMap() {
        observers.firePropertyChange("NoMapSelectedException", "",
                "no map");
    }
    public Root getRoot() {
        return root;
    }
    public Counter getCounter() {
        return counter;
    }
    public MX getMxPlayer() {
        return mxPlayer;
    }
    public POIGraph getGraph() {
        return graph;
    }
    public Ticket getTicketDetective() {
        return ticketDetective;
    }

}
