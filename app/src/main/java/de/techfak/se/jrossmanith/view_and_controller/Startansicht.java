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
    List<GeoPoint> geoPoints = new ArrayList<>();
    // this is the random starting point
    PointOfInterest poiStart;
    Spinner spinnerCon;
    private PointOfInterest poiTBD;
    private PointOfInterest targetTBD;
    private final Model model = new Model();
    private final String tag = "Startansicht";
    private MapView map = null;
    private Marker marker;
    private Marker markerMX;
    /**
     * @param savedInstanceState If the activity is being re-initialized after
     *                           previously being shut down then this Bundle contains the data it most
     *                           recently supplied in {@link #onSaveInstanceState}.
     *                           <b><i>Note: Otherwise it is null.</i></b>
     */
    @SuppressLint({"SetTextI18n", "MissingInflatedId"})
    @Override
    protected void onCreate (Bundle savedInstanceState) {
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
        Log.i(tag, "Contents of Geojson file " + json + ":");
        BufferedReader br = new BufferedReader(new InputStreamReader(getFileInputStream(json)));
        String jsonContent = br.lines().collect(Collectors.joining());
        model.root.setModel(model);
        model.graph.setModel(model);
        model.counter.setModel(model);
        model.root.setRoot(jsonContent);
        // display all connections visibly
        model.setRandomStart();
        // display all connections visibly
        model.graph.drawGraph();
        // hier Anzahl Tickets anzeigen
        model.setTickets();
        // set icon
        marker.setIcon(ResourcesCompat.getDrawable(getResources(),
                org.osmdroid.library.R.drawable.person, null));
        // center to selected point
        map.getOverlays().add(marker);
        Log.i(tag, "Position of MX: " + model.mxPlayer.getPosition());
        Log.i(tag, "onCreate abgeschlossen!");
    }
    /**
     * OnClick for the Button Zurück
     */
    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Möchtest du das Spiel beenden?")
                .setMessage("Wähle bitte Ja oder Nein aus.")
                .setPositiveButton("Ja", ((dialog, id) -> finish()))
                .setNegativeButton("Nein", ((dialog, which) -> {}));
        AlertDialog alert = builder.create();
        alert.show();
    }

    /**
     * reads in a geojson file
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
     * ends the move and refreshes the POI, and the map
     * @param view View
     */
    public void endMove(View view) {
        // increment counter of rounds
        model.counter.incValue();
        // take MX's turn and catch NoTicketException
        model.hasTurnMX();
        // check if the detective still has tickets and if yes, take the detectives turn
        model.takeTurn();
        Log.i(tag, "endMove abgeschlossen!");
    }
    public void normalTurn() {
        // get selected element
        String chosen = spinnerCon.getSelectedItem().toString();
        String tr = chosen.split(": | ->")[1];
        // determine the type of the ticket. MX gets the ticket of the detectives.
        // AND reduce the ticket amount of the chosen transportation by 1
        model.determineType(tr);
        // this is the target position
        chosen = chosen.split("-> ")[1];
        model.setChosen(chosen);
        Log.i(tag, "Ticket type chosen by the detective: " + tr);
        // hier Anzahl Tickets anzeigen
        model.setTickets();
        // overwrite starting point
        TextView start = findViewById(R.id.startingpoint);
        // check if the target is different to the current position
        if (start.getText().equals(chosen)) {
            Log.e(tag, "InvalidConnection");
            //model.checkConnection();
        } else {
            // display new target
            start.setText(chosen);
            // display icon on the new chosen position
            model.graph.updateMap(chosen);
            // check if game ends
            model.gameEndsCheck();
        }
        Log.i(tag, "normalTurn abgeschlossen!");
    }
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
        // Zeige den zweiten Dialog, wenn der erste geschlossen wird
        alert.setOnDismissListener(dialog -> onBackPressed());

    }

    /**
     * onResume
     */
    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
    }

    /**
     * onPause
     */
    @Override
    protected void onPause() {
        super.onPause();
        map.onPause();
    }

    /**
     * Manual View
     * @param view
     * .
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
     * @param evt A PropertyChangeEvent object describing the event source
     *            and the property that has changed.
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case "value":
                if ("value".equals(evt.getPropertyName())) {
                    int newValue = (int) evt.getNewValue();
                    TextView counterTextView = findViewById(R.id.counterTextView);
                    counterTextView.setText(String.valueOf(newValue));
                    // display MX in specific rounds
                    int[] visibleRounds = {3, 8, 13, 18};
                    if (Arrays.stream(visibleRounds).anyMatch(x -> x == newValue)) {
                        model.getMXPosition();
                    } else if (Arrays.stream(visibleRounds).anyMatch(x -> x == newValue + 1)) {
                        map.getOverlays().remove(markerMX);
                    }
                }
                break;
            case "MapCorrupt":
                if ("MapCorrupt".equals(evt.getPropertyName())) {
                    Log.e(tag, "CorruptedMapException");
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setTitle("Die Karte ist korrupt. Bitte wähle eine andere!")
                            .setPositiveButton("Okay", ((dialog, id) -> finish()));
                    AlertDialog alert = builder.create();
                    alert.show();
                }
                break;
            case "getDetectiveBusTickets":
                if ("getDetectiveBusTickets".equals(evt.getPropertyName())) {
                    TextView busTicket = findViewById(R.id.busTicket);
                    busTicket.setText(evt.getNewValue().toString());
                }
                break;
            case "getDetectiveScooterTickets":
                if ("getDetectiveScooterTickets".equals(evt.getPropertyName())) {
                    TextView scooterTicket = findViewById(R.id.scooterTicket);
                    scooterTicket.setText(evt.getNewValue().toString());
                }
                break;
            case "getDetectiveTramTickets":
                if ("getDetectiveTramTickets".equals(evt.getPropertyName())) {
                    TextView tramTicket = findViewById(R.id.tramTicket);
                    tramTicket.setText(evt.getNewValue().toString());
                }
                break;
            case "RandomStart":
                if ("RandomStart".equals(evt.getPropertyName())) {
                    // set starting point
                    TextView start = findViewById(R.id.startingpoint);
                    String rnew = (String) evt.getNewValue();
                    String[] re = rnew.split(",");
                    start.setText(re[0]);
                    // display all available POIs
                    double lat = new Double(re[1]);
                    double ln = new Double(re[2]);
                    Log.i(tag, "lat und lon: " + lat + ", " + ln);
                    double latUni = 52.0367271;
                    double lonUni = 8.4930526;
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
                    String str = evt.getNewValue().toString();
                    String[] vr = str.split(",");
                    poiStart = model.graph.poiMap.get(model.graph.startingPoint);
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
                break;
            case "NoFreePosition":
                if ("NoFreePosition".equals(evt.getPropertyName())) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    Intent intent = new Intent(this, MainActivity.class);
                    builder.setTitle("Alle Standorte auf der Karte sind durch Detectives belegt"
                                    + "und damit ist kein freier Startpunkt mehr für M. X verfügbar.")
                            .setPositiveButton("Okay", ((dialog, id) -> startActivity(intent)));
                    AlertDialog alert = builder.create();
                    alert.show();
                }
                break;
            case "MXWins":
                if ("MXWins".equals(evt.getPropertyName())) {
                    // game ends...
                    gameEnds("MX");
                }
                break;
            case "DetWins":
                if ("DetWins".equals(evt.getPropertyName())) {
                    // game ends...
                    gameEnds("The detective");
                }
                break;
            case "ZeroTicketException":
                if ("ZeroTicketException".equals(evt.getPropertyName())) {
                    Log.e(tag, "ZeroTicketException");
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setTitle("Der Detektiv besitzt für das gewählte Verkehrsmittel keine Tickets mehr.")
                            .setPositiveButton("Okay", ((dialog, id) -> {
                            }));
                    AlertDialog alert = builder.create();
                    alert.show();
                }
                break;
            case "isNegative":
                if ("isNegative".equals(evt.getPropertyName())) {
                    // later noch dialog window create.
                    Log.i(tag, "Detective hat kein Ticket mehr.");
                    gameEnds("MX");
                    onBackPressed();
                }
                break;
            case "normalTurn":
                if ("normalTurn".equals(evt.getPropertyName())) {
                    Log.i(tag, "Scooter MX " + model.mxPlayer.getScooterTickets());
                    Log.i(tag, "Tram MX " + model.mxPlayer.getTramTickets());
                    Log.i(tag, "Bus MX " + model.mxPlayer.getBusTickets());
                    normalTurn();
                }
                break;
            case "NoTicketAvailable":
                if ("NoTicketAvailable".equals(evt.getPropertyName())) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setTitle("MX verwendete kein Verkehrsmittel und bleibt auf dem bisherigen Feld stehen.")
                            .setPositiveButton("Okay", ((dialog, id) -> {
                            }));
                    AlertDialog alert = builder.create();
                    alert.show();
                }
                break;
            case "getMXPosition":
                if ("getMXPosition".equals(evt.getPropertyName())) {
                    Log.i(tag, "getMXPosition PropertyChangeEvent von: " + evt.getPropertyName());
                    String str = (String) evt.getNewValue();
                    String[] vr = str.split(",");
                    PointOfInterest poi = model.graph.poiMap.get(vr[0]);
                    double lat = Objects.requireNonNull(poi).getLatitude().doubleValue();
                    double lon = poi.getLongitude().doubleValue();
                    // set marker for the start position
                    markerMX = new Marker(map);
                    markerMX.setPosition(new GeoPoint(lat, lon));
                    markerMX.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                    markerMX.setTitle("MX");
                    markerMX.setIcon(ResourcesCompat.getDrawable(getResources(),
                            org.osmdroid.library.R.drawable.person, null));
                    map.getOverlays().add(markerMX);
                }
                break;
            case "DrawPoint":
                if ("DrawPoint".equals(evt.getPropertyName())) {
                    PointOfInterest poi = model.graph.poiMap.get(evt.getNewValue());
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
                break;
            case "DrawLine":
                if ("DrawLine".equals(evt.getPropertyName())) {
                    //Log.i(tag, "DrawLine PropertyChangeEvent von: " + evt.getPropertyName());
                    String helper = evt.getNewValue().toString();
                    String[] hSplit = helper.split(";");
                    poiTBD = model.graph.poiMap.get(hSplit[0]);
                    targetTBD = model.graph.poiMap.get(hSplit[1]);
                    GeoPoint geoPointOne = new GeoPoint(poiTBD.getLatitude().doubleValue(),
                            poiTBD.getLongitude().doubleValue());
                    GeoPoint geoPointTwo = new GeoPoint(targetTBD.getLatitude().doubleValue(),
                            targetTBD.getLongitude().doubleValue());
                    List<GeoPoint> gp = new ArrayList<>();
                    gp.add(geoPointOne);
                    gp.add(geoPointTwo);
                    Polyline line = new Polyline();
                    line.setPoints(gp);
                    Paint paint = line.getOutlinePaint();
                    float width = (float) 2 * Integer.parseInt(hSplit[2]);
                    paint.setStrokeWidth(width);
                    String transport = hSplit[3];
                    switch (transport) {
                        case "escooter" -> paint.setColor(Color.RED);
                        case "tram" -> paint.setColor(Color.GREEN);
                        case "bus" -> paint.setColor(Color.BLUE);
                        default ->
                                throw new IllegalStateException("Unexpected value: " + transport);
                    }
                    // add line to map
                    map.getOverlays().add(line);
                    gp.remove(0);
                    gp.remove(0);
                }
                break;
            case "getPoint":
                if ("getPoint".equals(evt.getPropertyName())) {
                    String st = evt.getOldValue().toString();
                    String uv = (String) evt.getNewValue();
                    String[] wr = uv.split(",");
                    if (st.equals("target")) {
                        targetTBD = model.graph.poiMap.get(wr[0]);
                    } else if (st.equals("poi")) {
                        poiTBD = model.graph.poiMap.get(wr[0]);
                    }
                }
                break;
            case "getStartingPoint":
                    if ("getStartingPoint".equals(evt.getPropertyName())) {
                        poiStart = model.graph.poiMap.get(model.graph.startingPoint);
                    }
                break;
            case "JSONParseException":
                if ("JSONParseException".equals(evt.getPropertyName())) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    Intent intent = new Intent(this, MainActivity.class);
                    builder.setTitle("Bei dem Verarbeiten der Geojson ist ein Fehler aufgetreten.")
                            .setPositiveButton("Okay", ((dialog, id) -> startActivity(intent)));
                    AlertDialog alert = builder.create();
                    alert.show();
                    }
                break;
            case "updateMap":
                if ("updateMap".equals(evt.getPropertyName())) {
                    String str = (String) evt.getNewValue();
                    String[] vr = str.split(",");
                    PointOfInterest poiChosen = model.graph.poiMap.get(vr[0]);
                    //Log.i(tag, "name poi chosen " + poiChosen.getName());
                    // update map
                    GeoPoint gpOne = new GeoPoint(poiChosen.getLatitude().doubleValue(),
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
                    List<Connection> conStart = poiChosen.getConnections();
                    spinnerCon = findViewById(R.id.connection_start);
                    ArrayAdapter adapter = new ArrayAdapter(this,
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
                break;
            case "MXTransport":
                if ("MXTransport".equals(evt.getPropertyName())) {
                    Log.i(tag, "MX verwendete " + evt.getNewValue() + ".");
                }
                break;
            case "MXPosition":
                if ("MXPosition".equals(evt.getPropertyName())) {
                    Log.i(tag, "MX befindet sich in " + evt.getNewValue() + ".");
                }
                break;
            case "InvalidConnectionException":
                if ("InvalidConnectionException".equals(evt.getPropertyName())) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setTitle("Invalide Verbindung ausgewählt.")
                            .setPositiveButton("Okay", ((dialog, id) -> {
                            }));
                    AlertDialog alert = builder.create();
                    alert.show();
                }
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + evt.getPropertyName());
        }
    }
}
