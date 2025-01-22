package de.techfak.se.jrossmanith.view_and_controller;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import de.techfak.se.jrossmanith.R;
import de.techfak.se.jrossmanith.model.Connection;
import de.techfak.se.jrossmanith.model.Model;
import de.techfak.se.jrossmanith.model.PointOfInterest;

/**
 * The class Startansicht manages the game activity.
 */
public class Startansicht extends AppCompatActivity implements PropertyChangeListener {
    /**
     * list of GeoPoints for visualization.
     */
    static List<GeoPoint> geoPoints = new ArrayList<>();
    /**
     * map of Bielefeld.
     */
    static MapView map = null;
    /**
     * marker of the detective.
     */
    static Marker marker;
    /**
     * this is the random starting point.
     */
    PointOfInterest poiStart;
    /**
     * spinner which contains the destinations of the current position.
     */
    Spinner spinnerCon;
    /**
     * current start for the line to be drawn.
     */
    private PointOfInterest poiTBD;
    /**
     * current target for the line to be drawn.
     */
    private PointOfInterest targetTBD;
    /**
     * Model for MVC.
     */
    private Model model = new Model();
    /**
     * Tag for Logging.
     */
    private String tag = "Startansicht";
    /**
     * marker of MX.
     */
    private Marker markerMX;
    /**
     * String okay for communication via logging
     */
    private String okay = "Okay";
    /**
     * String komma for communication via logging
     */
    private String komma = ",";
    /**
     * The methode onCreate initiates the game.
     * @param savedInstanceState If the activity is being re-initialized after
     *                           previously being shut down then this Bundle contains the data it most
     *                           recently supplied in {@link #onSaveInstanceState}.
     *                           <b><i>Note: Otherwise it is null.</i></b>
     */
    @SuppressLint({"SetTextI18n", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.startansicht);
        model.addObservers(this);
        // display map
        map = findViewById(R.id.map);
        Context ctx = getApplicationContext();
        IConfigurationProvider provider = Configuration.getInstance();
        provider.setUserAgentValue(ctx.getOpPackageName());
        provider.load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        // MAPNIK ist die Datenquelle
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        // read in file
        String json = "maps/" + getIntent().getStringExtra("Json");
        BufferedReader br = new BufferedReader(new InputStreamReader(getFileInputStream(json)));
        String jsonContent = br.lines().collect(Collectors.joining());
        model.getRoot().setModel(model);
        model.getGraph().setModel(model);
        model.getCounter().setModel(model);
        // reads tickets, reads in graph, check for corrupt graph and set random starting point
        // and creates bot
        model.getRoot().setRoot(jsonContent);
        // display starting point visibly
        model.setRandomStart();
        // display all connections visibly
        model.getGraph().drawGraph();
        // hier Anzahl Tickets anzeigen
        model.setTickets();
        // set icon
        marker.setIcon(ResourcesCompat.getDrawable(getResources(),
                org.osmdroid.library.R.drawable.person, null));
        // center to selected point
        map.getOverlays().add(marker);
        Log.i(tag, "Starting position of MX: " + model.getMxPlayer().getPosition());
    }
    /**
     * OnClick for the Button Zurück.
     */
    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Möchtest du das Spiel beenden?")
                .setMessage("Wähle bitte Ja oder Nein aus.")
                .setPositiveButton("Ja", ((dialog, id) -> {
                    // remove all properties of the game
                    model.removeObservers(this);
                    map.getOverlays().remove(marker);
                    geoPoints.clear();
                    finish();
                }))
                .setNegativeButton("Nein", ((dialog, which) -> {}));
        AlertDialog alert = builder.create();
        alert.show();
    }

    /**
     * reads in a geojson file.
     * @param path path to file
     * @return InputStream of file
     */
    public InputStream getFileInputStream(String path) {
        if (path == null) {
            return null;
        }
        try {
            return getAssets().open(path);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * ends the move and refreshes the POI, and the map.
     * @param view View
     */
    public void endMove(View view) {
        Log.i(tag, "Click!");
        // increment counter of rounds
        model.getCounter().incValue();
        // take MX's turn and catch NoTicketException
        model.takeTurnMX();
        //Log.i(tag, "Position of MX: " + model.getMxPlayer().getPosition());
        // check if the detective still has tickets and if yes, take the detectives turn
        model.takeTurn();
    }

    /**
     * method for the usual normal turn of MX and the detective.
     */
    public void normalTurn() {
        // get selected element
        String chosen = spinnerCon.getSelectedItem().toString();
        String ticketType = chosen.split(": | ->")[1];
        // determine the type of the ticket. MX gets the ticket of the detectives.
        // AND reduce the ticket amount of the chosen transportation by 1
        model.determineType(ticketType);
        // this is the target position
        chosen = chosen.split("-> ")[1];
        model.setChosen(chosen);
        Log.i(tag, "Ticket type chosen by the detective: " + ticketType);
        // hier Anzahl Tickets anzeigen
        model.setTickets();
        // overwrite starting point, but first check if the target is different to the current position
        isValidTurn(chosen);
    }

    public void isValidTurn(String chosen) {
        TextView start = findViewById(R.id.startingpoint);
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

    /**
     * method which is called when the game ends.
     * @param winner
     */
    public void gameEnds(String winner) {
        // display position of MX visibly
        showMX();
        // display who has won
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(winner + " has won the game.")
                .setMessage("If you want to end the game, click on the back button!")
                .setPositiveButton("Nice", ((dialog, id) -> {}));
        AlertDialog alert = builder.create();
        alert.show();
        // show the second dialog when the first one is closed
        alert.setOnDismissListener(dialog -> onBackPressed());

    }

    /**
     * onResume.
     */
    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
    }

    /**
     * onPause.
     */
    @Override
    protected void onPause() {
        super.onPause();
        map.onPause();
    }

    /**
     * onDestroy.
     */
    @Override
    protected void onDestroy() {
        model.removeObservers(this);
        super.onDestroy();
    }

    /**
     * Manual View.
     * @param view
     */
    public void manualCentering(View view) {
        // center to selected point
        IMapController mapController = map.getController();
        map.post(() -> mapController.setCenter(geoPoints.get(1)));
        map.getOverlays().remove(marker);
        marker.setPosition(geoPoints.get(1));
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(marker);
    }
    public void showMX() {
        model.getMXPosition();
    }

    /**
     * The methode handles all MVC stuff.
     * @param evt A PropertyChangeEvent object describing the event source
     *            and the property that has changed.
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        String mx = "MX";
        switch (evt.getPropertyName()) {
            case "value":
                int newValue = (int) evt.getNewValue();
                TextView counterTextView = findViewById(R.id.counterTextView);
                counterTextView.setText(String.valueOf(newValue));
                // display MX in specific rounds
                final int[] visibleRounds = {3, 8, 13, 18};
                final int[] afterVisibleRounds = {4, 9, 14, 19};
                if (Arrays.stream(visibleRounds).anyMatch(x -> x == newValue)) {
                    model.getMXPosition();
                } else if (Arrays.stream(afterVisibleRounds).anyMatch(x -> x == newValue)) {
                    map.getOverlays().remove(markerMX);
                }
                break;
            case "MapCorrupt":
                mapCorrupt();
                break;
            case "getDetectiveBusTickets":
                TextView busTicket = findViewById(R.id.busTicket);
                busTicket.setText(evt.getNewValue().toString());
                break;
            case "getDetectiveScooterTickets":
                TextView scooterTicket = findViewById(R.id.scooterTicket);
                scooterTicket.setText(evt.getNewValue().toString());
                break;
            case "getDetectiveTramTickets":
                TextView tramTicket = findViewById(R.id.tramTicket);
                tramTicket.setText(evt.getNewValue().toString());
                break;
            case "RandomStart":
                randomStart(evt);

                break;
            case "NoFreePosition":
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                Intent intent = new Intent(this, MainActivity.class);
                builder.setTitle("Alle Standorte auf der Karte sind durch Detectives belegt"
                                + "und damit ist kein freier Startpunkt mehr für M. X verfügbar.")
                        .setPositiveButton(okay, ((dialog, id) -> startActivity(intent)));
                AlertDialog alert = builder.create();
                alert.show();
                break;
            case "MXWins":
                // game ends...
                gameEnds(mx);
                break;
            case "DetWins":
                // center on detective
                manualCentering(findViewById(R.id.map));
                // game ends...
                gameEnds("The detective");
                break;
            case "ZeroTicketException":
                zeroTicket();
                break;
            case "isNegative":
                Log.i(tag, "Detective hat kein Ticket mehr.");
                gameEnds(mx);
                onBackPressed();
                break;
            case "normalTurn":
                Log.i(tag, "MX Scooter: " + model.getMxPlayer().getScooterTickets()
                        + " Tram: " + model.getMxPlayer().getTramTickets() + " Bus: "
                        + model.getMxPlayer().getBusTickets());
                normalTurn();
                break;
            case "NoTicketAvailable":
                noTicketAvailable();
                break;
            case "getMXPosition":
                String str = (String) evt.getNewValue();
                String[] vr = str.split(komma);
                PointOfInterest poi = model.getGraph().getPoiMap().get(vr[0]);
                double lat = Objects.requireNonNull(poi).getLatitude().doubleValue();
                double lon = poi.getLongitude().doubleValue();
                // set marker for the start position
                markerMX = new Marker(map);
                markerMX.setPosition(new GeoPoint(lat, lon));
                markerMX.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                markerMX.setTitle(mx);
                markerMX.setIcon(ResourcesCompat.getDrawable(getResources(),
                        org.osmdroid.library.R.drawable.person, null));
                map.getOverlays().add(markerMX);
                break;
            case "DrawPoint":
                drawPoint(evt);
                break;
            case "DrawLine":
                String helper = evt.getNewValue().toString();
                String[] hSplit = helper.split(";");
                final int cTRANSPORT = 3;
                final String transport = hSplit[cTRANSPORT];
                poiTBD = model.getGraph().getPoiMap().get(hSplit[0]);
                targetTBD = model.getGraph().getPoiMap().get(hSplit[1]);
                GeoPoint geoPointOne = new GeoPoint(Objects.requireNonNull(poiTBD).getLatitude().doubleValue(),
                        poiTBD.getLongitude().doubleValue());
                GeoPoint geoPointTwo = new GeoPoint(Objects.requireNonNull(targetTBD).getLatitude().doubleValue(),
                        targetTBD.getLongitude().doubleValue());
                List<GeoPoint> gp = new ArrayList<>();
                gp.add(geoPointOne);
                gp.add(geoPointTwo);
                Polyline line = new Polyline();
                line.setPoints(gp);
                Paint paint = line.getOutlinePaint();
                float width = (float) 2 * Integer.parseInt(hSplit[2]);
                paint.setStrokeWidth(width);
                switch (transport) {
                    case "escooter" -> paint.setColor(Color.RED);
                    case "tram" -> paint.setColor(Color.GREEN);
                    case "bus" -> paint.setColor(Color.BLUE);
                    default ->
                            throw new IllegalStateException(transport);
                }
                // add line to map
                map.getOverlays().add(line);
                gp.remove(0);
                gp.remove(0);
                break;
            case "getPoint":
                String st = evt.getOldValue().toString();
                String uv = (String) evt.getNewValue();
                String[] wr = uv.split(komma);
                if (st.equals("target")) {
                    targetTBD = model.getGraph().getPoiMap().get(wr[0]);
                } else if (st.equals("poi")) {
                    poiTBD = model.getGraph().getPoiMap().get(wr[0]);
                }
                break;
            case "getStartingPoint":
                poiStart = model.getGraph().getPoiMap().get(model.getGraph().getStartingPoint());
                break;
            case "JSONParseException":
                parseException();
                break;
            case "updateMap":
                updateMap(evt);
                break;
            case "MXTransport":
                Log.i(tag, "MX verwendete " + evt.getNewValue() + ".");
                break;
            case "MXPosition":
                Log.i(tag, "MX befindet sich in " + evt.getNewValue() + ".");
                break;
            case "InvalidConnectionException":
                invalidConnection();
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + evt.getPropertyName());
        }
    }

    private void randomStart(PropertyChangeEvent evt) {
        // set starting point
        TextView start = findViewById(R.id.startingpoint);
        String rnew = (String) evt.getNewValue();
        String[] rnewSplit = rnew.split(komma);
        start.setText(rnewSplit[0]);
        // display all available POIs
        double lat = Double.parseDouble(rnewSplit[1]);
        double ln = Double.parseDouble(rnewSplit[2]);
        Log.i(tag, "Lat und lon of the detective: " + lat + komma + " " + ln);
        Log.i(tag, "Position of the detective: " + rnewSplit[0]);
        final double latUni = 52.0367271;
        final double lonUni = 8.4930526;
        geoPoints.add(new GeoPoint(latUni, lonUni));
        geoPoints.add(new GeoPoint(lat, ln));
        // center and zoom to selected point
        IMapController mapController = map.getController();
        map.post(() -> {
            map.zoomToBoundingBox(BoundingBox.fromGeoPointsSafe(geoPoints), false);
            mapController.setCenter(geoPoints.get(1));
        });
        // set marker for the start position
        marker = new Marker(map);
        marker.setPosition(geoPoints.get(1));
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(marker);
        poiStart = model.getGraph().getPoiMap().get(model.getGraph().getStartingPoint());
        // set icon
        marker.setIcon(ResourcesCompat.getDrawable(getResources(),
                org.osmdroid.library.R.drawable.person, null));
        // set new connections
        List<Connection> conStart = poiStart.getConnections();
        spinnerCon = findViewById(R.id.connection_start);
        ArrayAdapter adapter = new ArrayAdapter(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, conStart.toArray());
        spinnerCon.setAdapter(adapter);
        spinnerCon.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // a new element was chosen.
            }
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void invalidConnection() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Invalide Verbindung ausgewählt.")
                .setPositiveButton(okay, ((dialog, id) -> {
                }));
        AlertDialog alert = builder.create();
        alert.show();
    }

    private void parseException() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        Intent intent = new Intent(this, MainActivity.class);
        builder.setTitle("Bei dem Verarbeiten der Geojson ist ein Fehler aufgetreten.")
                .setPositiveButton(okay, ((dialog, id) -> startActivity(intent)));
        AlertDialog alert = builder.create();
        alert.show();
    }

    /**
     * Draws on the map.
     *  @noinspection SuspiciousMethodCalls
     *  */
    private void drawPoint(PropertyChangeEvent evt) {
        PointOfInterest poi = model.getGraph().getPoiMap().get(evt.getNewValue());
        double la = Objects.requireNonNull(poi).getLatitude().doubleValue();
        double lo = poi.getLongitude().doubleValue();
        GeoPoint geoP = new GeoPoint(la, lo);
        // set marker for the start position
        Marker ma = new Marker(map);
        ma.setPosition(geoP);
        ma.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        ma.setTitle(poi.getName());
        map.getOverlays().add(ma);
    }

    private void noTicketAvailable() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("MX verwendete kein Verkehrsmittel und bleibt auf dem bisherigen Feld stehen.")
                .setPositiveButton(okay, ((dialog, id) -> {
                }));
        AlertDialog alert = builder.create();
        alert.show();
    }

    private void zeroTicket() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Der Detektiv besitzt für das gewählte Verkehrsmittel keine Tickets mehr.")
                .setPositiveButton(okay, ((dialog, id) -> {
                }));
        AlertDialog alert = builder.create();
        alert.show();
    }

    private void mapCorrupt() {
        Log.e(tag, "CorruptedMapException");
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Die Karte ist korrupt. Bitte wähle eine andere!")
                .setPositiveButton(okay, ((dialog, id) -> finish()));
        AlertDialog alert = builder.create();
        alert.show();
    }

    private void updateMap(PropertyChangeEvent evt) {
        String str;
        String[] vr;
        ArrayAdapter adapter;
        List<Connection> conStart;
        str = (String) evt.getNewValue();
        vr = str.split(komma);
        PointOfInterest poiChosen = model.getGraph().getPoiMap().get(vr[0]);
        // update map
        GeoPoint gpOne = new GeoPoint(Objects.requireNonNull(poiChosen).getLatitude().doubleValue(),
                poiChosen.getLongitude().doubleValue());
        // remove old point
        geoPoints.remove(0);
        // add new point
        geoPoints.add(gpOne);
        // center to selected point
        IMapController finalMapController = map.getController();
        map.post(() -> finalMapController.setCenter(geoPoints.get(1)));
        map.getOverlays().remove(marker);
        marker.setPosition(geoPoints.get(1));
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(marker);
        // get the next chosen point
        conStart = poiChosen.getConnections();
        Spinner spinnerCon = findViewById(R.id.connection_start);
        adapter = new ArrayAdapter(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item,
                conStart.toArray());
        spinnerCon.setAdapter(adapter);
        spinnerCon.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            }
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }
}
