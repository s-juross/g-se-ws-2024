package de.techfak.se.jrossmanith.model;

public class InvalidConnectionException extends RuntimeException {
    public InvalidConnectionException(String message) {
        super(message);
    }

    /* Wenn kein Ticket für die ausgewählte Verbindung zur Verfügung steht, wird eine eigens für
     diesen Zweck definierte Exception-Klasse ZeroTicketException geworfen, an geeigneter Stelle
     behandelt und es wird eine entsprechende sinnvolle Fehlermeldung angezeigt. 1
     1 -> Hierzu kann bspw. eine Snackbar verwendet werden.
     */
}
