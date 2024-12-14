package de.techfak.se.jrossmanith.model;

public class ZeroTicketException extends RuntimeException {
    public ZeroTicketException(String message) {
        super(message);
    }
    /* Wenn eine unzulässige Verbindung gewählt wird, wird eine eigens für diesen Zweck definierte
    Exception-Klasse InvalidConnectionException geworfen, an geeigneter Stelle behandelt und
    es wird eine entsprechende sinnvolle Fehlermeldung angezeigt. 1
    1 -> Hierzu kann bspw. eine Snackbar verwendet werden.
     */
}
