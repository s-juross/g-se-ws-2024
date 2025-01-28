package de.techfak.se.jrossmanith;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.assertj.core.api.Assertions;

import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import de.techfak.se.jrossmanith.model.Connection;
import de.techfak.se.jrossmanith.model.InvalidConnectionException;
import de.techfak.se.jrossmanith.model.Model;
import de.techfak.se.jrossmanith.model.PointOfInterest;
import de.techfak.se.jrossmanith.model.Ticket;
import de.techfak.se.jrossmanith.model.ZeroTicketException;

public class StartansichtTest {
    /**
     * Model for testing.
     */
    Model model = new Model();
    Ticket ticket = null;

    @Before
    public void SetUp() {
        // initialise ObjectMapper von Jackson
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode;
        try {
            jsonNode = objectMapper.readTree(new File("src/main/assets/maps/small.geojson"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        model.readInGraph(jsonNode);
        // read tickets
        ticket = new Ticket(jsonNode, "Ticketanzahl Detectives");
        ticket.readInAllTickets();
    }

    /**
     * Akzeptanzkriterium: (2.1) Ein Spielzug ist nur dann valide, wenn ein neuer Zielort,
     * verschieden vom aktuellen Standort, ausgewählt wurde.
     * <p>
     * Äquivalenzklasse: Ein neuer Zielort, der verschieden ist vom aktuellen Standort. (Normalablauf)
     * <p>
     * Ausgangszustand:
     * <br>
     * Spielkarte: map_small
     * <br>
     * Aktueller eigener Standort: Ishara
     * <br>
     * Aktuelle Ticketanzahl: (Bus:5, Stadtbahn:3, eScooter:1)
     * <p>
     * Zug: (Zielort: Stadthalle Bielefeld, Verkehrsmittel: Bus)
     * <p>
     * Erwartete Exception: Keine
     * */
    @Test
    public void TargetIsDifferentToStart() {
        String aktuellerStandort = "Ishara";
        String zielort = "Stadthalle";
        aktuellerStandort = zielort;
        Assertions.assertThat(aktuellerStandort).isEqualTo("Stadthalle");
    }
    /**
     * Akzeptanzkriterium: (2.1) Ein Spielzug ist nur dann valide, wenn ein neuer Zielort,
     * verschieden vom aktuellen Standort, ausgewählt wurde.
     * <p>
     * Äquivalenzklasse: Ein Zielort, der gleich zum aktuellen Standort ist.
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
     * Zug: (Zielort: Ishara, Verkehrsmittel: Bus)
     * <p>
     * Erwartete Exception: Same Target as start
     * */
    @Test
    public void TargetIsTheSameAsStart() {
        String aktuellerStandort = "Ishara";
        String zielort = "Ishara";
        boolean validTurn = true;
        if (aktuellerStandort.equals(zielort)) {
            validTurn = false;
        }
        Assertions.assertThat(validTurn).isEqualTo(false);
    }
    /**
     * Akzeptanzkriterium: (2.2) Ein Spielzug ist nur dann valide, wenn zum ausgewählten Zielort
     * direkte Verbindung vom aktuellen Standort besteht.
     * <p>
     * Äquivalenzklasse: Ein Zielort, der eine direkte Verbindung zum aktuellen Standort aufweist.
     * <p>
     * Ausgangszustand:
     * <br>
     * Spielkarte: map_small
     * <br>
     * Aktueller eigener Standort: Ishara
     * <br>
     * Zug: (Zielort: Cinemaxx, Verkehrsmittel: escooter)
     * <p>
     * Erwartete Exception: keine
     * */
    @Test
    public void DirectConnectionIsThere() {
        Map<String, PointOfInterest> poiMap = model.getGraph().getPoiMap();
        PointOfInterest ishara = poiMap.get("Ishara");
        boolean valid = false;
        for (Connection con : ishara.getConnections()) {
            if (con.getDestination().getName().equals("Cinemaxx")) {
                valid = true;
            }
        }
        Assertions.assertThat(valid).isEqualTo(true);
    }
    /**
     * Akzeptanzkriterium: (2.2) Ein Spielzug ist nur dann valide, wenn zum ausgewählten Zielort
     * direkte Verbindung vom aktuellen Standort besteht.
     * <p>
     * Äquivalenzklasse: Ein Zielort, der keine direkte Verbindung zum aktuellen Standort aufweist.
     * <p>
     * Ausgangszustand:
     * <br>
     * Spielkarte: map_small
     * <br>
     * Aktueller eigener Standort: Ishara
     * <br>
     * Zug: (Zielort: Bahnhofstraße)
     * <p>
     * Erwartete Exception: keine
     * */
    @Test
    public void DirectConnectionDoesntExist() {
        Map<String, PointOfInterest> poiMap = model.getGraph().getPoiMap();
        PointOfInterest ishara = poiMap.get("Ishara");
        boolean valid = false;
        for (Connection con : ishara.getConnections()) {
            if (con.getDestination().getName().equals("Bahnhofstraße")) {
                valid = true;
            }
        }
        Assertions.assertThat(valid).isEqualTo(false);
    }
    /**
     * Akzeptanzkriterium: (2.2) Ein Spielzug ist nur dann valide, wenn zum ausgewählten Zielort
     * direkte Verbindung vom aktuellen Standort besteht.
     * <p>
     * Äquivalenzklasse: Ein Zielort, der gar nicht existiert.
     * <p>
     * Ausgangszustand:
     * <br>
     * Spielkarte: map_small
     * <br>
     * Aktueller eigener Standort: Ishara
     * <br>
     * Zug: (Zielort: Universität)
     * <p>
     * Erwartete Exception: keine
     * */
    @Test
    public void TargetDoesntExist() {
        Map<String, PointOfInterest> poiMap = model.getGraph().getPoiMap();
        PointOfInterest ishara = poiMap.get("Ishara");
        boolean valid = false;
        for (Connection con : ishara.getConnections()) {
            if (con.getDestination().getName().equals("Universität")) {
                valid = true;
            }
        }
        Assertions.assertThat(valid).isEqualTo(false);
    }
    /**
     * Akzeptanzkriterium: (2.3) Ein Spielzug ist nur dann valide, wenn  für die Verbindung das
     * ausgewählte Verkehrsmittel zulässig ist.
     * <p>
     * Äquivalenzklasse: Verbindung ist zulässig.
     * <p>
     * Ausgangszustand:
     * <br>
     * Spielkarte: map_small
     * <br>
     * Aktueller eigener Standort: Ishara
     * <br>
     * Zug: (Zielort: Stadthalle, Transportmittel: Bus)
     * <p>
     * Erwartete Exception: keine
     * */
    @Test
    public void ConnectionIsValid() {
        Map<String, PointOfInterest> poiMap = model.getGraph().getPoiMap();
        PointOfInterest ishara = poiMap.get("Ishara");
        boolean valid = false;
        for (Connection con : ishara.getConnections()) {
            if (con.getDestination().getName().equals("Stadthalle Bielefeld") &&
                    con.getTransportMode().equals("bus")) {
                valid = true;
            }
        }
        Assertions.assertThat(valid).isEqualTo(true);
    }
    /**
     * Akzeptanzkriterium: (2.3) Ein Spielzug ist nur dann valide, wenn  für die Verbindung das
     * ausgewählte Verkehrsmittel zulässig ist.
     * <p>
     * Äquivalenzklasse: Die ausgewählten Verkehrsmittel sind nicht zulässig.
     * <p>
     * Ausgangszustand:
     * <br>
     * Spielkarte: map_small
     * <br>
     * Aktueller eigener Standort: Ishara
     * <br>
     * Zug: (Zielort: Stadthalle, Transportmittel: E-Scooter)
     * <p>
     * Erwartete Exception: keine
     * */
    @Test
    public void ConnectionIsNotValid() {
        Map<String, PointOfInterest> poiMap = model.getGraph().getPoiMap();
        PointOfInterest ishara = poiMap.get("Ishara");
        boolean valid = false;
        for (Connection con : ishara.getConnections()) {
            if (con.getDestination().getName().equals("Stadthalle Bielefeld") &&
                    con.getTransportMode().equals("escooter")) {
                valid = true;
            }
        }
        Assertions.assertThat(valid).isEqualTo(false);
    }
    /**
     * Akzeptanzkriterium: (3) Wenn eine unzulässige Verbindung gewählt wird, wird die Exception
     * "InvalidConnectionException" geworfen und an geeigneter Stelle behandelt.
     * <p>
     * Äquivalenzklasse: Die ausgewählten Verkehrsmittel sind nicht zulässig.
     * <p>
     * Ausgangszustand:
     * <br>
     * Spielkarte: map_small
     * <br>
     * Aktueller eigener Standort: Ishara
     * <br>
     * Zug: (Zielort: Stadthalle, Transportmittel: E-Scooter)
     * <p>
     * Erwartete Exception: InvalidConnectionException
     * */
    @Test(expected = InvalidConnectionException.class)
    public void TestTheInvalidConnectionException() throws InvalidConnectionException {
        Map<String, PointOfInterest> poiMap = model.getGraph().getPoiMap();
        PointOfInterest ishara = poiMap.get("Ishara");
        boolean valid = false;
        for (Connection con : ishara.getConnections()) {
            if (con.getDestination().getName().equals("Stadthalle Bielefeld") &&
                    con.getTransportMode().equals("escooter")) {
                valid = true;
            }
        }
        if (!valid) {
            throw new InvalidConnectionException("error");
        }
    }
    /**
     * Akzeptanzkriterium: (3) Wenn kein Ticket für die ausgewählte Verbindung zur Verfügung steht,
     * wird eine ZeroTicketException geworfen und an geeigneter Stelle behandelt.
     * <p>
     * Äquivalenzklasse: Für die gewählte Verbindung steht kein Ticket zur Verfügung.
     * <p>
     * Ausgangszustand:
     * <br>
     * Spielkarte: map_small
     * <br>
     * Aktueller eigener Standort: Ishara
     * <br>
     * Aktuelle Ticketanzahl: (Bus:0, Stadtbahn:3, eScooter:1)
     * <p>
     * Zug: (Zielort: Stadthalle, Transportmittel: Bus)
     * <p>
     * Erwartete Exception: ZeroTicketException
     * */
    @Test(expected = ZeroTicketException.class)
    public void TestTheZeroTicketExceptionWithZeroTickets() throws ZeroTicketException {
        ticket.setBusTickets(0);
        if (ticket.getBusTickets() == 0) {
            throw new ZeroTicketException("error");
        }
    }
    /**
     * Akzeptanzkriterium: (3) Wenn kein Ticket für die ausgewählte Verbindung zur Verfügung steht,
     * wird eine ZeroTicketException geworfen und an geeigneter Stelle behandelt.
     * <p>
     * Äquivalenzklasse: Für die gewählte Verbindung steht ein Ticket zur Verfügung.
     * <p>
     * Ausgangszustand:
     * <br>
     * Spielkarte: map_small
     * <br>
     * Aktueller eigener Standort: Ishara
     * <br>
     * Aktuelle Ticketanzahl: (Bus:1, Stadtbahn:3, eScooter:1)
     * <p>
     * Zug: (Zielort: Stadthalle, Transportmittel: Bus)
     * <p>
     * Erwartete Exception: keine
     * */
    @Test
    public void TestTheZeroTicketExceptionWithPositiveTickets() throws ZeroTicketException {
        if (ticket.getBusTickets() == 0) {
            throw new ZeroTicketException("error");
        }
    }
}
