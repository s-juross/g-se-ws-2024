package de.techfak.se.jrossmanith.model;

import android.util.Log;

import com.fasterxml.jackson.databind.JsonNode;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.math.BigDecimal;

import de.techfak.gse24.botlib.MX;
import de.techfak.gse24.botlib.PlayerFactory;
import de.techfak.gse24.botlib.exceptions.JSONParseException;
import de.techfak.gse24.botlib.exceptions.NoFreePositionException;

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
        return type.equals("geojson");
    }
    public void checkForCorruptMap(String jsonContent) {
        root.checkForCorruptMap(jsonContent);
    }
    public void readInAllTickets() {
        setTickets();
        // read in tickets for detective
        ticketDetective.readInAllTickets();
        observers.firePropertyChange("getMXBusTickets",
                this.ticketMX.getBusTickets(), ticketMX.getBusTickets());
        observers.firePropertyChange("getMXScooterTickets",
                this.ticketMX.getScooterTickets(), ticketMX.getScooterTickets());
        observers.firePropertyChange("getMXTramTickets",
                this.ticketMX.getTramTickets(), ticketMX.getTramTickets());
        // read in tickets for MX
        ticketMX.readInAllTickets();
    }
    public void readInGraph(JsonNode root) {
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
    public void setStartingPoint() {
        PointOfInterest p = graph.poiMap.get(graph.startingPoint);
        observers.firePropertyChange("RandomStart", "noStart",
                p.getName() + ","+p.getLatitude()+","+p.getLongitude());
    }
    public void setTickets() {
        observers.firePropertyChange("getDetectiveBusTickets",
                this.ticketDetective.getBusTickets(), ticketDetective.getBusTickets());
        observers.firePropertyChange("getDetectiveScooterTickets",
                this.ticketDetective.getScooterTickets(), ticketDetective.getScooterTickets());
        observers.firePropertyChange("getDetectiveTramTickets",
                this.ticketDetective.getTramTickets(), ticketDetective.getTramTickets());
    }
    public void createBot(String jsonContent) {
        // create the bot aka the player
        try {
            GamePlayer player = new GamePlayer(graph.setStartingPoint());
            PlayerFactory playerFactory = new PlayerFactory(jsonContent, player);
            this.mxPlayer = playerFactory.createMx(ticketMX.getBusTickets(),
                    ticketMX.getScooterTickets(), ticketMX.getTramTickets());
            Log.i("Startansicht","Busticket: " + mxPlayer.getPosition());
        } catch (NoFreePositionException e) {
           observers.firePropertyChange("NoFreePosition","","");
        } catch (JSONParseException e) {
            observers.firePropertyChange("JSONParseException","","");
        }

    }
    public void hasTurn() {
        if(counter.getValue()==23 || !ticketDetective.hasTurn()) {
            observers.firePropertyChange("MXWins",true,false);
        } else if (mxPlayer.getPosition().equals(chosen)) {
            observers.firePropertyChange("DetWins",true,false);
        }
    }
    public void hasTurnMX() {
        if(ticketMX.hasTurnMX()) {
            observers.firePropertyChange("NoTicketAvailableException", "", "");
        }
    }
    public void getMXPosition() {
        String position = mxPlayer.getPosition();
        observers.firePropertyChange("getMXPosition",mxPlayer.getPosition(),
                graph.poiMap.get(position));
    }
    public void getGraph() {
        observers.firePropertyChange("getGraph", "", graph);
    }
    public void determineType(String t) {ticketDetective.determineType(t);}
    public void addObservers(PropertyChangeListener observer) {
        observers.addPropertyChangeListener(observer);
    }
    public void setChosen(String chosen) {
        this.chosen = chosen;
    }
    public void isPositive() {
        observers.firePropertyChange("isPositive", false,(boolean) ticketDetective.IsPositive());
    }
}
