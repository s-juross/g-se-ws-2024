package de.techfak.se.jrossmanith.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import de.techfak.gse24.botlib.MX;
import de.techfak.gse24.botlib.PlayerFactory;
import de.techfak.gse24.botlib.exceptions.JSONParseException;
import de.techfak.gse24.botlib.exceptions.NoFreePositionException;

public class Model {
    PropertyChangeSupport observers = new PropertyChangeSupport(this);
    public MyOwnMapper mapper;
    Root root;
    public Counter counter = new Counter();
    MX mxPlayer;
    public Ticket ticketDetective = new Ticket(root.getRoot(), "Ticketanzahl Detectives");
    Ticket ticketMX = new Ticket(root.getRoot(), "Ticketanzahl M. X");
    // directly read in graph
    POIGraph graph = new POIGraph(root.getRoot());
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
        mapper.checkForCorruptMap(jsonContent);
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
    public PointOfInterest getStartingPoint() {
        observers.firePropertyChange("getStartingPoint", "",
                graph.getStartingPoint());
        return graph.getStartingPoint();
    }
    public void setStartingPoint() {
        observers.firePropertyChange("RandomStart", "", graph.setStartingPoint());
        graph.setStartingPoint();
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
            mxPlayer = playerFactory.createMx(ticketMX.getBusTickets(),
                    ticketMX.getScooterTickets(), ticketMX.getTramTickets());
        } catch (NoFreePositionException e) {
           observers.firePropertyChange("NoFreePosition",
                    false, true);
        } catch (JSONParseException e) {
            throw new RuntimeException(e);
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
        observers.firePropertyChange("getGraph", "", (POIGraph) graph);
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
