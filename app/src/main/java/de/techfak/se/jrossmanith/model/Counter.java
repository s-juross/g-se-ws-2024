package de.techfak.se.jrossmanith.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class Counter {
    private final PropertyChangeSupport observers = new PropertyChangeSupport(this);
    private int value = 1;
    public void incValue() {
        int oldValue = value;
        value++;

        observers.firePropertyChange("value", oldValue, value);
    }

    public int getValue() {
        return value;
    }

    public void addObserver(PropertyChangeListener observer) {
        observers.addPropertyChangeListener(observer);
    }

    public void removeObserver(PropertyChangeListener observer) {
        observers.removePropertyChangeListener(observer);
    }
}
