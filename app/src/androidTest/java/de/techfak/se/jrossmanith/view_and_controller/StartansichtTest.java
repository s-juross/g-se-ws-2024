package de.techfak.se.jrossmanith.view_and_controller;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.MatcherAssert.assertThat;

import static java.util.regex.Pattern.matches;

import junit.framework.TestCase;
import org.junit.Test;

public class StartansichtTest extends TestCase {
    String start = "Ishara";
    String target = "Stadthalle Bielefeld";
    Startansicht startansicht;

    /*
    // read small map
    InputStream in = getAssets().open("maps/small.geojson");
    BufferedReader br = new BufferedReader(new InputStreamReader(in));
    String jsonContent = br.lines().collect(Collectors.joining());
    */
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
     * Aktueller Standort von M.X: Bahnhofstraße
     * <br>
     * Aktuelle Ticketanzahl: (Bus:5, Stadtbahn:3, eScooter:1)
     * <p>
     * Zug: (Zielort: Stadthalle Bielefeld, Verkehrsmittel: Bus)
     * <p>
     * Erwartete Exception: Keine
     * */
    @Test
    public void TargetIsDifferentToStart() {
       //assertThat();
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
     * Erwartete Exception: Keine
     * */
    @Test
    public void TargetIsTheSameAsStart() {

    }
    // Vorschlag ChatGPT
    @Test
    public void testForTextViewInvalidConnection() {
        // Beispiel für das Testen eines TextViews
        onView(withId(R.id.startingpoint)) // Greife auf das TextView mit der ID zu
                .perform(click()) // Simuliere einen Klick
                .check(matches(withText("InvalidConnection"))); // Überprüfe den Text
    }
}