package de.techfak.se.jrossmanith.model;

public class ZeroTicketException extends RuntimeException {
    public ZeroTicketException(String message) {
        super(message);
    }
}
