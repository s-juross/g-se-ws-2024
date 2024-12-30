package de.techfak.se.jrossmanith.model;

import com.fasterxml.jackson.databind.JsonNode;

public class Ticket {
    /**
     * @see Model
     */
    Model model;
    /**
     * The variable contains the amount of bus tickets.
     */
    int busTickets = 0;
    /**
     * The variable contains the amount of scooter tickets.
     */
    int scooterTickets = 0;
    /**
     * The variable contains the amount of tram tickets.
     */
    int tramTickets = 0;

    /**
     * @see Root
     */
    JsonNode root;
    /**
     * The variable is used to extract the ticket out of the geojson file.
     */
    String wer;
    public Ticket(JsonNode root, String wer) {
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
    public void readInAllTickets() {
        JsonNode jn = root.get("metadata");
        String types = "types";
        // read type
        String featureTypeBus = jn.get(types).get("bus").get(wer).toString();
        featureTypeBus = featureTypeBus.substring(1, featureTypeBus.length() - 1);
        busTickets = Integer.parseInt((featureTypeBus));
        // read type
        String featureTypeSc = jn.get(types).get("escooter").get(wer).toString();
        featureTypeSc = featureTypeSc.substring(1, featureTypeSc.length() - 1);
        scooterTickets = Integer.parseInt((featureTypeSc));
        // read type
        String featureType = jn.get(types).get("tram").get(wer).toString();
        featureType = featureType.substring(1, featureType.length() - 1);
        tramTickets = Integer.parseInt((featureType));    }
    public boolean isPositive() {
        if (busTickets >= 0 && scooterTickets >= 0 && tramTickets >= 0) {
            return (true);
        } else {
            return (false);
        }
    }
    public void reduceTickets(String trans) {
        if (trans.equals("Bus")) {
            setBusTickets(busTickets - 1);
        } else if (trans.equals("eScooter")) {
            setScooterTickets(scooterTickets - 1);
        } else {
            setTramTickets(tramTickets - 1);
        }
    }
    public void setModel(Model model) {
        this.model = model;
    }
}
