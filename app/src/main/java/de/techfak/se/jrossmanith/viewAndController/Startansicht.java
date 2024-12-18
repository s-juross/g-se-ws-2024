package de.techfak.se.jrossmanith.viewAndController;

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
import java.math.BigDecimal;
import java.util.ArrayList;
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
    private final String tag = "Startansicht";
    private MapView map = null;
    public List<GeoPoint> geoPoints = new ArrayList<>();
    private Marker marker;
    private Marker markerMX;
    // this is the random starting point
    private String s;
    public PointOfInterest poi_start;// = new PointOfInterest(null,null,null);
    private PointOfInterest poiTBD;// = new PointOfInterest(null, null, null);
    private PointOfInterest targetTBD;
    public Spinner spinner_con;// = findViewById(R.id.connection_start);

    private final Model model = new Model();

    /**
     * @param savedInstanceState If the activity is being re-initialized after
     *                           previously being shut down then this Bundle contains the data it most
     *                           recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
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
        model.graph.DrawGraph();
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
    public void NormalTurn() {
        // get selected element
        String chosen = spinner_con.getSelectedItem().toString();
        String t = chosen.split(": | ->")[1];
        // determine the type of the ticket. MX gets the ticket of the detectives.
        // AND reduce the ticket amount of the chosen transportation by 1
        model.determineType(t);
        // this is the target position
        chosen = chosen.split("-> ")[1];
        model.setChosen(chosen);
        Log.i(tag, "Ticket type chosen by the detective: " + t);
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
        Log.i(tag, "NormalTurn abgeschlossen!");
    }
    public void gameEnds(String winner) {
        // display position of MX visibly
        ShowMX();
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

    /**
     * Alle Verbindungen zwischen den Points of Interest werden visuell auf der Kartendarstellung
     * angezeigt.
     */
    /*public void DrawLine(String poi, String target, String counter, String transportMode) {
        Log.i(tag, "poiTBD " + poi);
        model.graph.getPoint(poi,"poi");
        model.graph.getPoint(target,"target");

        GeoPoint geoPoint1 = new GeoPoint(poiTBD.getLatitude().doubleValue(),
                poiTBD.getLongitude().doubleValue());
        GeoPoint geoPoint2 = new GeoPoint(targetTBD.getLatitude().doubleValue(),
                targetTBD.getLongitude().doubleValue());
        List<GeoPoint> gp = new ArrayList<>();
        gp.add(geoPoint1);
        gp.add(geoPoint2);
        Polyline line = new Polyline();
        line.setPoints(gp);
        Paint paint = line.getOutlinePaint();
        float width = (float) 2 * Integer.parseInt(counter);
        paint.setStrokeWidth(width);
        switch (transportMode) {
            case "escooter" -> paint.setColor(Color.RED);
            case "tram" -> paint.setColor(Color.GREEN);
            case "bus" -> paint.setColor(Color.BLUE);
        }
        // add line to map
        map.getOverlays().add(line);
        gp.remove(0);
        gp.remove(0);
    }
*/
    public void ShowMX() {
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
                    if (newValue == 3 || newValue == 8 || newValue == 13 || newValue == 18) {
                        Log.i(tag, "er geht hier rein.");
                        //ShowMX();
                        model.getMXPosition();
                    }
                    else if (newValue == 4 || newValue == 9 || newValue == 14 || newValue == 19) {
                        map.getOverlays().remove(markerMX);
                    }
                }
            case "MapCorrupt":
                if ("MapCorrupt".equals(evt.getPropertyName())) {
                    Log.e(tag, "CorruptedMapException");
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setTitle("Die Karte ist korrupt. Bitte wähle eine andere!")
                            .setPositiveButton("Okay", ((dialog, id) -> finish()));
                    AlertDialog alert = builder.create();
                    alert.show();
                }
            case "getDetectiveBusTickets":
                if ("getDetectiveBusTickets".equals(evt.getPropertyName())) {
                    TextView busTicket = findViewById(R.id.busTicket);
                    busTicket.setText(evt.getNewValue().toString());
                }
            case "getDetectiveScooterTickets":
                if ("getDetectiveScooterTickets".equals(evt.getPropertyName())) {
                    TextView scooterTicket = findViewById(R.id.scooterTicket);
                    scooterTicket.setText(evt.getNewValue().toString());
                }
            case "getDetectiveTramTickets":
                if ("getDetectiveTramTickets".equals(evt.getPropertyName())) {
                    TextView tramTicket = findViewById(R.id.tramTicket);
                    tramTicket.setText(evt.getNewValue().toString());
                }
            case "RandomStart":
                if ("RandomStart".equals(evt.getPropertyName())) {
                    // set starting point
                    TextView start = findViewById(R.id.startingpoint);
                    String r = (String) evt.getNewValue();
                    String[] re = r.split(",");
                    start.setText(re[0]);
                    // display all available POIs
                    double lat = new Double(re[1]);
                    double ln = new Double(re[2]);
                    Log.i(tag, "lat und lon: " + lat + ", " + ln);
                    geoPoints.add(new GeoPoint(52.0367271, 8.4930526));
                    geoPoints.add(new GeoPoint(lat, ln));
                    // center and zoom to selected point
                    IMapController mapController = map.getController();
                    IMapController finalMapController1 = mapController;
                    map.post(() -> {
                        map.zoomToBoundingBox(BoundingBox.fromGeoPointsSafe(geoPoints), false);
                        finalMapController1.setCenter(geoPoints.get(1));
                    });
                    // set marker for the start position
                    marker = new Marker(map);
                    marker.setPosition(geoPoints.get(1));
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                    map.getOverlays().add(marker);

                    String u = evt.getNewValue().toString();
                    String[] v = u.split(",");
                    BigDecimal bigg1 = new BigDecimal(v[1]);
                    BigDecimal bigg2 = new BigDecimal(v[2]);
                    poi_start = model.graph.poiMap.get(model.graph.startingPoint);
                    // set icon
                    marker.setIcon(ResourcesCompat.getDrawable(getResources(),
                            org.osmdroid.library.R.drawable.person, null));
                    // set new connections
                    List<Connection> con_start = poi_start.getConnections();
                    spinner_con = findViewById(R.id.connection_start);
                    ArrayAdapter adapter = new ArrayAdapter(this,
                            androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, con_start.toArray());
                    spinner_con.setAdapter(adapter);
                    spinner_con.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            // a new element was chosen.
                        }
                        public void onNothingSelected(AdapterView<?> parent) {
                        }
                    });
                }
            case "NoFreePosition":
                if ("NoFreePosition".equals(evt.getPropertyName())) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    Intent intent = new Intent(this, MainActivity.class);
                    Intent finalIntent = intent;
                    builder.setTitle("Alle Standorte auf der Karte sind durch Detectives belegt" +
                                    "und damit ist kein freier Startpunkt mehr für M. X verfügbar.")
                            .setPositiveButton("Okay", ((dialog, id) -> startActivity(finalIntent)));
                    AlertDialog alert = builder.create();
                    alert.show();
                }
            case "MXWins":
                if ("MXWins".equals(evt.getPropertyName())) {
                    // game ends...
                    gameEnds("MX");
                }
            case "DetWins":
                if ("DetWins".equals(evt.getPropertyName())) {
                    // game ends...
                    gameEnds("The detective");
                }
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

            case "isNegative":
                if ("isNegative".equals(evt.getPropertyName())) {
                    // later noch dialog window create.
                    Log.i(tag, "Detective hat kein Ticket mehr.");
                    gameEnds("MX");
                    onBackPressed();
                }
            case "NormalTurn":
                if ("NormalTurn".equals(evt.getPropertyName())) {
                    Log.i(tag, "Scooter MX " + model.mxPlayer.getScooterTickets());
                    Log.i(tag, "Tram MX " + model.mxPlayer.getTramTickets());
                    Log.i(tag, "Bus MX " + model.mxPlayer.getBusTickets());
                    NormalTurn();
                }
            case "NoTicketAvailable":
                if ("NoTicketAvailable".equals(evt.getPropertyName())) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setTitle("MX verwendete kein Verkehrsmittel und bleibt auf dem bisherigen Feld stehen.")
                            .setPositiveButton("Okay", ((dialog, id) -> {
                            }));
                    AlertDialog alert = builder.create();
                    alert.show();
                }
            case "getMXPosition":
                if ("getMXPosition".equals(evt.getPropertyName())) {
                    Log.i(tag, "getMXPosition PropertyChangeEvent von: " + evt.getPropertyName());
                    String u = (String) evt.getNewValue();
                    String[] v = u.split(",");
                    BigDecimal bigg1 = new BigDecimal(v[1]);
                    BigDecimal bigg2 = new BigDecimal(v[2]);
                    PointOfInterest poi = model.graph.poiMap.get(v[0]);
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
            case "DrawPoint":
                if ("DrawPoint".equals(evt.getPropertyName())) {
                    PointOfInterest poi = model.graph.poiMap.get(evt.getNewValue());
                    double la = Objects.requireNonNull(poi).getLatitude().doubleValue();
                    double lo = poi.getLongitude().doubleValue();
                    GeoPoint geoP = new GeoPoint(la, lo);
                    // set marker for the start position
                    Marker m = new Marker(map);
                    m.setPosition(geoP);
                    m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                    m.setTitle(poi.getName());
                    map.getOverlays().add(m);
                }
                    case "DrawLine":
                if ("DrawLine".equals(evt.getPropertyName())) {
                    //Log.i(tag, "DrawLine PropertyChangeEvent von: " + evt.getPropertyName());
                    String h = evt.getNewValue().toString();
                    String[] hSplit = h.split(";");
                    poiTBD = model.graph.poiMap.get(hSplit[0]);
                    targetTBD = model.graph.poiMap.get(hSplit[1]);
                    GeoPoint geoPoint1 = new GeoPoint(poiTBD.getLatitude().doubleValue(),
                            poiTBD.getLongitude().doubleValue());
                    GeoPoint geoPoint2 = new GeoPoint(targetTBD.getLatitude().doubleValue(),
                            targetTBD.getLongitude().doubleValue());
                    List<GeoPoint> gp = new ArrayList<>();
                    gp.add(geoPoint1);
                    gp.add(geoPoint2);
                    Polyline line = new Polyline();
                    line.setPoints(gp);
                    Paint paint = line.getOutlinePaint();
                    float width = (float) 2 * Integer.parseInt(hSplit[2]);
                    paint.setStrokeWidth(width);
                    switch (hSplit[3]) {
                        case "escooter" -> paint.setColor(Color.RED);
                        case "tram" -> paint.setColor(Color.GREEN);
                        case "bus" -> paint.setColor(Color.BLUE);
                    }
                    // add line to map
                    map.getOverlays().add(line);
                    gp.remove(0);
                    gp.remove(0);
                }
            case "getPoint":
                if ("getPoint".equals(evt.getPropertyName())) {
                    String st = evt.getOldValue().toString();
                    String uv = (String) evt.getNewValue();
                    String[] w = uv.split(",");
                    if (st.equals("target")) {
                        targetTBD = model.graph.poiMap.get(w[0]);
                    } else if (st.equals("poi")) {
                        poiTBD = model.graph.poiMap.get(w[0]);
                    }
                }
                case "getStartingPoint":
                    if ("getStartingPoint".equals(evt.getPropertyName())) {
                        poi_start = model.graph.poiMap.get(model.graph.startingPoint);
                    }
            case "JSONParseException":
                if ("JSONParseException".equals(evt.getPropertyName())) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    Intent intent = new Intent(this, MainActivity.class);
                    builder.setTitle("Bei dem Verarbeiten der Geojson ist ein Fehler aufgetreten.")
                            .setPositiveButton("Okay", ((dialog, id) -> startActivity(intent)));
                    AlertDialog alert = builder.create();
                    alert.show();
                    }
            case "updateMap":
                if ("updateMap".equals(evt.getPropertyName())) {
                    String u = (String) evt.getNewValue();
                    String[] v = u.split(",");
                    PointOfInterest poi_chosen = model.graph.poiMap.get(v[0]);
                    //Log.i(tag, "name poi chosen " + poi_chosen.getName());
                    // update map
                    GeoPoint gp1 = new GeoPoint(poi_chosen.getLatitude().doubleValue(),
                            poi_chosen.getLongitude().doubleValue());
                    // remove old point
                    geoPoints.remove(0);
                    // add new point
                    geoPoints.add(gp1);
                    // center to selected point
                    IMapController finalMapController = map.getController();
                    map.post(() -> finalMapController.setCenter(geoPoints.get(1)));
                    map.getOverlays().remove(marker);
                    marker.setPosition(geoPoints.get(1));
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                    map.getOverlays().add(marker);
                    // get the next chosen point
                    List<Connection> con_start = poi_chosen.getConnections();
                    spinner_con = findViewById(R.id.connection_start);
                    ArrayAdapter adapter = new ArrayAdapter(this,
                            androidx.appcompat.R.layout.support_simple_spinner_dropdown_item,
                            con_start.toArray());
                    spinner_con.setAdapter(adapter);
                    spinner_con.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        }

                        public void onNothingSelected(AdapterView<?> parent) {
                        }
                    });
                }
            case "MXTransport":
                if("MXTransport".equals(evt.getPropertyName())) {
                    Log.i(tag, "MX verwendete " + evt.getNewValue() +".");
                }
            case "MXPosition":
                if("MXPosition".equals(evt.getPropertyName())) {
                    Log.i(tag, "MX befindet sich in " + evt.getNewValue() +".");
                }
            case "InvalidConnectionException":
                if("InvalidConnectionException".equals(evt.getPropertyName())) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setTitle("Invalide Verbindung ausgewählt.")
                            .setPositiveButton("Okay", ((dialog, id) -> {
                            }));
                    AlertDialog alert = builder.create();
                    alert.show();
                }
        }
    }
}
