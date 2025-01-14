package de.techfak.se.jrossmanith.model;

public class Counter {
    Model model;
    private int value = 1;
    public void incValue() {
        int oldValue = value;
        value++;
        model.getObservers().firePropertyChange("value", oldValue, value);
    }

    public int getValue() {
        return value;
    }
    public void setModel(Model model) {
        this.model = model;
    }
}
