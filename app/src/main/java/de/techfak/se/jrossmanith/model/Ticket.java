package de.techfak.se.jrossmanith.model;

import com.fasterxml.jackson.databind.JsonNode;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

import de.techfak.gse24.botlib.TicketType;
import de.techfak.gse24.botlib.Turn;
import de.techfak.gse24.botlib.exceptions.NoTicketAvailableException;

public class Ticket {
    Model model;
    private final PropertyChangeSupport observers = new PropertyChangeSupport(this);
    int busTickets=0;
    int scooterTickets=0;
    int tramTickets=0;
    JsonNode root;
    String wer;
    public Ticket (JsonNode root, String wer) {
        this.root = root;
        this.wer = wer;
    }
    public int getBusTickets() {
        return busTickets;
    }
    public int getScooterTickets() {
        return scooterTickets;
    }
    public int getTramTickets() {
        return tramTickets;
    }
    public void setBusTickets(int busTickets) {
        this.busTickets = busTickets;
    }
    public void setScooterTickets(int scooterTickets) {
        this.scooterTickets = scooterTickets;
    }
    public void setTramTickets(int tramTickets) {
        this.tramTickets = tramTickets;
    }
    public void readInBusTickets() {
        JsonNode jn = root.get("metadata");
        // read type
        String featureType = jn.get("types").get("bus").get(wer).toString();
        featureType = featureType.substring(1, featureType.length() - 1);
        busTickets = Integer.parseInt((featureType));
    }
    public void readInScooterTickets() {
        JsonNode jn = root.get("metadata");
        // read type
        String featureType = jn.get("types").get("escooter").get(wer).toString();
        featureType = featureType.substring(1, featureType.length() - 1);
        scooterTickets = Integer.parseInt((featureType));
    }
    public void readInTramTickets() {
        JsonNode jn = root.get("metadata");
        // read type
        String featureType = jn.get("types").get("tram").get(wer).toString();
        featureType = featureType.substring(1, featureType.length() - 1);
        tramTickets = Integer.parseInt((featureType));
    }
    public void readInAllTickets() {
        readInBusTickets();
        readInScooterTickets();
        readInTramTickets();
    }
    public boolean IsPositive() {
        return busTickets >= 0 && scooterTickets >= 0 && tramTickets >= 0;
    }
    public void reduceTickets(String trans) {
        if (trans.equals("Bus")) {
            setBusTickets(busTickets-1);
        } else if (trans.equals("eScooter")) {
            setScooterTickets(scooterTickets-1);
        } else setTramTickets(tramTickets-1);
    }
    public boolean hasTurn() {
        // check for every connection of the chosen target if there is a possible transportation
        int tram = model.ticketDetective.getTramTickets();
        int bus = model.ticketDetective.getBusTickets();
        int scooter = model.ticketDetective.getScooterTickets();
        if (tram>0) {
            PointOfInterest poi = model.graph.poiMap.get(model.chosen);
            for(Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals("tram")) {
                    return(true);
                }
            }
        }
        if (bus>0) {
            PointOfInterest poi = model.graph.poiMap.get(model.chosen);
            for(Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals("bus")) {
                    return(true);
                }
            }
        }
        if (scooter>0) {
            PointOfInterest poi = model.graph.poiMap.get(model.chosen);
            for(Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals("scooter")) {
                    return(true);
                }
            }
        }
        return false;
    }
    public boolean hasTurnMX() {
        // check for every connection of the chosen target if there is a possible transportation
        int tram = model.mxPlayer.getTramTickets();
        int bus = model.mxPlayer.getBusTickets();
        int scooter = model.mxPlayer.getScooterTickets();
        String position = model.mxPlayer.getPosition();
        try {
            if (tram > 0) {
                PointOfInterest poi = model.graph.poiMap.get(position);
                for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                    if (connection.getTransportMode().equals("tram")) {
                        return (true);
                    }
                }
            }
            if (bus > 0) {
                PointOfInterest poi = model.graph.poiMap.get(position);
                for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                    if (connection.getTransportMode().equals("bus")) {
                        return (true);
                    }
                }
            }
            if (scooter > 0) {
                PointOfInterest poi = model.graph.poiMap.get(position);
                for (Connection connection : Objects.requireNonNull(poi).getConnections()) {
                    if (connection.getTransportMode().equals("scooter")) {
                        // MX takes the turn
                        Turn turn = model.mxPlayer.getTurn();
                        return (true);
                    }
                }
            }
            throw new NoTicketAvailableException();
        } catch (NoTicketAvailableException e) {
            observers.firePropertyChange("NoTicketAvailableException", "", "");
            return false;
        }
    }
    public void addObserver(PropertyChangeListener observer) {
        observers.addPropertyChangeListener(observer);
    }
    public void removeObserver(PropertyChangeListener observer) {
        observers.removePropertyChangeListener(observer);
    }
    public void determineType(String t) {
        // determine the type of the ticket
        // MX gets the ticket of the detectives
        TicketType ticketType = null;
        try {
            if (t.equals("escooter")) {
                // check if there are tickets
                if (model.ticketDetective.getScooterTickets()>=1) {
                    ticketType = TicketType.SCOOTER;
                    model.mxPlayer.giveScooterTicket();
                }
                else {
                    throw new ZeroTicketException("escooter");
                }
            } else if (t.equals("bus")) {
                // check if there are tickets
                if (model.ticketDetective.getBusTickets()>=1) {
                    ticketType = TicketType.BUS;
                    model.mxPlayer.giveBusTicket();
                }
                else throw new ZeroTicketException("bus");
            } else {
                // check if there are tickets
                if(model.ticketDetective.getTramTickets()>=1) {
                    ticketType = TicketType.TRAM;
                    model.mxPlayer.giveTramTicket();
                }
                else throw new ZeroTicketException("tram");
            }
        } catch (ZeroTicketException e) {
            observers.firePropertyChange("ZeroTicketException","","");
        }
        reduceTickets(String.valueOf(ticketType));
    }

    public void setModel(Model model) {
        this.model = model;
    }
}
