package de.techfak.se.jrossmanith.model;

import com.fasterxml.jackson.databind.JsonNode;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class Ticket {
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
            busTickets = busTickets-1;
        } else if (trans.equals("eScooter")) {
            scooterTickets = scooterTickets-1;
        } else tramTickets = tramTickets-1;
    }
    public void addObserver(PropertyChangeListener observer) {
        observers.addPropertyChangeListener(observer);
    }

    public void removeObserver(PropertyChangeListener observer) {
        observers.removePropertyChangeListener(observer);
    }
}
