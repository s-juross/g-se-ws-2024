package de.techfak.se.jrossmanith.test;

/**
 * Akzeptanzkriterium: (2.1) Ein Spielzug ist nur dann valide, wenn ein neuer Zielort,
 * der verschieden vom aktuellen Standort, ausgewählt wurde.
 * <p>
 * Äquivalenzklasse: Ein neuer Zielort, der verschieden ist vom aktuellen Standort. (Normalablauf)
 * <p>
 * Ausgangszustand:
 * <br>
 * Spielkarte: map_small
 * <br>
 * Aktueller eigener Standort: Ishara
 * <br>
 * Aktueller Standort von M.X: Bahnhofstraße
 * <br>
 * Aktuelle Ticketanzahl: (Bus:5, Stadtbahn:3, eScooter:1)
 * <p>
 * Zug: (Zielort: Stadthalle Bielefeld, Verkehrsmittel: Bus)
 * <p>
 * Erwartete Exception: Keine
 */
/*
public class ZielortTest {
    if (start.getText().equals(chosen)) {
            Log.e(tag, "InvalidConnection");
            //model.checkConnection();
        } else {
            // display new target
            start.setText(chosen);
            // display icon on the new chosen position
            model.getGraph().updateMap(chosen);
            // check if game ends
            model.gameEndsCheck();
        }
}
*/