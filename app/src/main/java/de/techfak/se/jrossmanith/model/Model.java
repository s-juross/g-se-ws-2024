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
    public PropertyChangeSupport observers = new PropertyChangeSupport(this);
    public Root root = new Root();
    public Counter counter = new Counter();
    public MX mxPlayer;
    // they are initialized when the root is set
    public Ticket ticketDetective = null;
    public Ticket ticketMX = null;
    // directly read in graph
    public POIGraph graph = new POIGraph();
    String chosen;

    /**
     * This method checks if a given file is a geojson file.
     * Returns a boolean value.
     * @return boolean
     * @param filename file name
     */
    public Boolean isGeojson(String filename) {
        int index = filename.lastIndexOf('.');
        String type = filename.substring(index + 1);
        observers.firePropertyChange("isGeojson", false, type.equals("geojson"));
        return type.equals("geoJson");
    }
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
                String name1 = routePoints.get("p1").asText();
                String name2 = routePoints.get("p2").asText();
                JsonNode transportation;
                transportation = property.get("typeId");
                for (JsonNode vehicle : transportation) {
                    // in both directions
                    String shortVehicle = String.valueOf(vehicle).substring(1, String.valueOf(vehicle).length() - 1);
                    graph.addConnection(name1, name2, shortVehicle);
                    graph.addConnection(name2, name1, shortVehicle);
                }
            }
        }
    }
    public void setRandomStart() {
        PointOfInterest p = graph.poiMap.get(graph.startingPoint);
        assert p != null;
        observers.firePropertyChange("RandomStart", "",
                p.getName() + ","+p.getLatitude()+","+p.getLongitude());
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
           observers.firePropertyChange("NoFreePosition","","no");
        } catch (JSONParseException e) {
            observers.firePropertyChange("JSONParseException","","no");
        }
    }
    public void gameEndsCheck() {
        int max = 23;
        if(counter.getValue() == max || !hasTurn()) {
            observers.firePropertyChange("MXWins",true,false);
        } else if (mxPlayer.getPosition().equals(chosen)) {
            observers.firePropertyChange("DetWins",true,false);
        }
    }
    public void hasTurnMX() {
        // check for every connection of the chosen target if there is a possible transportation
        int tram = mxPlayer.getTramTickets();
        int bus = mxPlayer.getBusTickets();
        int scooter = mxPlayer.getScooterTickets();
        String position = mxPlayer.getPosition();
        boolean b=false;
        try {
            if (tram > 0) {
                PointOfInterest poi = graph.poiMap.get(position);
                for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                    if (connection.getTransportMode().equals("tram")) {
                        b = true;
                        // MX takes the turn
                        /*Turn turn = mxPlayer.getTurn();
                        observers.firePropertyChange("MXTransport","",turn.ticketType());
                        observers.firePropertyChange("MXPosition","",turn.target());*/
                        break;
                    }
                }
            } else if (bus > 0) {
                PointOfInterest poi = graph.poiMap.get(position);
                for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                    if (connection.getTransportMode().equals("bus")) {
                        b = true;
                        // MX takes the turn
                        /*Turn turn = mxPlayer.getTurn();
                        observers.firePropertyChange("MXTransport","",turn.ticketType());
                        observers.firePropertyChange("MXPosition","",turn.target());*/
                        break;
                    }
                }
            } else if (scooter > 0) {
                PointOfInterest poi = graph.poiMap.get(position);
                for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                    if (connection.getTransportMode().equals("scooter")) {
                        b = true;
                        // MX takes the turn
                        /*Turn turn = mxPlayer.getTurn();
                        observers.firePropertyChange("MXTransport","",turn.ticketType());
                        observers.firePropertyChange("MXPosition","",turn.target());*/
                        break;
                    }
                }
            }
            if(b) {
                // MX takes the turn
                Turn turn = mxPlayer.getTurn();
                observers.firePropertyChange("MXTransport","",turn.ticketType());
                observers.firePropertyChange("MXPosition","",turn.target());
            } else {
                throw new NoTicketAvailableException();
            }
        } catch (NoTicketAvailableException e) {
            observers.firePropertyChange("NoTicketAvailable", "", "");
        }
    }
    public void getMXPosition() {
        String position = mxPlayer.getPosition();
        PointOfInterest poi = graph.poiMap.get(position);
        assert poi != null;
        observers.firePropertyChange("getMXPosition",mxPlayer.getPosition(),
                position + "," + poi.getLatitude() + "," + poi.getLongitude()
                );
    }
    public void addObservers(PropertyChangeListener observer) {
        observers.addPropertyChangeListener(observer);
    }
    public void determineType(String t) {
        // determine the type of the ticket
        // MX gets the ticket of the detectives
        TicketType ticketType;
        try {
            if (t.equals("escooter")) {
                // check if there are tickets
                if (ticketDetective.getScooterTickets()>=1) {
                    ticketType = TicketType.SCOOTER;
                    mxPlayer.giveScooterTicket();
                } else {
                    throw new ZeroTicketException("escooter");
                }
            } else if (t.equals("bus")) {
                // check if there are tickets
                if (ticketDetective.getBusTickets()>=1) {
                    ticketType = TicketType.BUS;
                    mxPlayer.giveBusTicket();
                } else {
                    throw new ZeroTicketException("bus");
                }
            } else {
                // check if there are tickets
                if (ticketDetective.getTramTickets()>=1) {
                    ticketType = TicketType.TRAM;
                    mxPlayer.giveTramTicket();
                } else {
                    throw new ZeroTicketException("tram");
                }
            }
            ticketDetective.reduceTickets(String.valueOf(ticketType));
        } catch (ZeroTicketException e) {
            observers.firePropertyChange("ZeroTicketException","","");
        }
    }
    public boolean hasTurn() {
        // check for every connection of the chosen target if there is a possible transportation
        int tram = ticketDetective.getTramTickets();
        int bus = ticketDetective.getBusTickets();
        int scooter = ticketDetective.getScooterTickets();
        if (tram>0) {
            PointOfInterest poi = graph.poiMap.get(chosen);
            for(Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals("tram")) {
                    return(true);
                }
            }
        }
        if (bus>0) {
            PointOfInterest poi = graph.poiMap.get(chosen);
            for(Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals("bus")) {
                    return(true);
                }
            }
        }
        if (scooter>0) {
            PointOfInterest poi = graph.poiMap.get(chosen);
            for(Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals("scooter")) {
                    return(true);
                }
            }
        }
        return false;
    }
    public void setChosen(String chosen) {
        this.chosen = chosen;
    }
    public void takeTurn() {
        if(ticketDetective.IsPositive()) {
            observers.firePropertyChange("NormalTurn",false,true);
        } else {
            observers.firePropertyChange("isNegative",true,false);
        }
    }
    public void checkConnection() {
        observers.firePropertyChange("InvalidConnectionException", "",
                "exception");
    }
    public void checkNoMap() {
        observers.firePropertyChange("NoMapSelectedException", "",
                "exception");
    }
}
