package de.techfak.se.jrossmanith.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
// It's called Player in Wiki.
public class Player {
    //private final PropertyChangeSupport support;
    private String name;
    private int points = 0;

    /*public Player(String name) {
        this.name = name;
        this.points = 0;
        this.support = new PropertyChangeSupport(this);
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.support.firePropertyChange("name", this.name, name);
        this.name = name;
    }
    public int getPoints() {
        return points;
    }
    public void setPoints(int points) {
        this.points = points;
    }
    public void addListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
    public void removeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
    */
}
