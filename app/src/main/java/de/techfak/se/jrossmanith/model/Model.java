package de.techfak.se.jrossmanith.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class Model {
    private final PropertyChangeSupport observers = new PropertyChangeSupport(this);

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

    public void addObservers(PropertyChangeListener observer) {
        observers.addPropertyChangeListener(observer);
    }
    public void removeObserver(PropertyChangeListener observer) {
        observers.removePropertyChangeListener(observer);
    }
}
