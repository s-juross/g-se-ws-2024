package de.techfak.se.jrossmanith.model;

import de.techfak.gse24.botlib.Player;

public class GamePlayer implements Player {
    private int busTickets;
    private int scooterTickets;
    private int tramTickets;
    private String position;
    public GamePlayer(String position) {
        this.position = position;
    }

    @Override
    public int getBusTickets() {
        return busTickets;
    }

    @Override
    public int getScooterTickets() {
        return scooterTickets;
    }

    @Override
    public int getTramTickets() {
        return tramTickets;
    }

    @Override
    public String getPosition() {
        return position;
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

    public void setPosition(String position) {
        this.position = position;
    }
}
