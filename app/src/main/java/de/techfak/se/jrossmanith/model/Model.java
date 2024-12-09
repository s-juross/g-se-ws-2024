package de.techfak.se.jrossmanith.model;

import java.beans.PropertyChangeSupport;

public class Model {
    private final PropertyChangeSupport observers = new PropertyChangeSupport(this);
}
