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

import de.techfak.gse24.botlib.exceptions.NoTicketAvailableException;
import de.techfak.se.jrossmanith.R;
import de.techfak.se.jrossmanith.model.Connection;
import de.techfak.se.jrossmanith.model.InvalidConnectionException;
import de.techfak.se.jrossmanith.model.Model;
import de.techfak.se.jrossmanith.model.PointOfInterest;
import de.techfak.se.jrossmanith.model.ZeroTicketException;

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
    private PointOfInterest poi_start;// = new PointOfInterest(null,null,null);
    private PointOfInterest poiTBD;// = new PointOfInterest(null, null, null);
    private PointOfInterest targetTBD;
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
        //model.ticketDetective.setModel(model);
        //model.ticketMX.setModel(model);
        model.root.setRoot(jsonContent);
        // initiate Object Mapper
        // display all connections visibly
        model.setStartingPoint();
        createConnections();
        //model.readInAllTickets();
        // create MX bot
        //model.createBot(jsonContent);
        //Log.i(tag, "Position of the first player: " + player.getPosition());
        //Log.i(tag, "Position of MX: " + mxPlayer.getPosition());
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
    public void endMove(View view)
            throws NoTicketAvailableException, InvalidConnectionException, ZeroTicketException {
        try {
            // increment counter of rounds
            model.counter.incValue();
            // catch NoTicketException
            model.hasTurnMX();
            // check if the detective still has tickets
            model.isPositive();
        } catch (InvalidConnectionException e) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Invalide Verbindung ausgewählt.")
                    .setPositiveButton("Okay", ((dialog, id) -> {}));
            AlertDialog alert = builder.create();
            alert.show();
        }
    }
    public void NormalTurn() {
        Spinner spinner_con = findViewById(R.id.connection_start);
        // get selected element
        String chosen = spinner_con.getSelectedItem().toString();
        String t = chosen.split(": | ->")[1];
        // determine the type of the ticket. MX gets the ticket of the detectives.
        // AND reduce the ticket amount of the chosen transportation by 1
        model.determineType(t);
        // this is the target position
        chosen = chosen.split("-> ")[1];
        model.setChosen(chosen);
        //Log.i(tag, "Ticket type chosen by the detective: " + ticketType);
        //Log.i(tag, "Scooter MX " + mxPlayer.getScooterTickets());
        //Log.i(tag, "Tram MX " + mxPlayer.getTramTickets());
        //Log.i(tag, "Bus MX " + mxPlayer.getBusTickets());
        // hier Anzahl Tickets anzeigen
        model.setTickets();
        // overwrite starting point
        TextView start = findViewById(R.id.startingpoint);
        // check if the target if different to the current position
        if (start.getText().equals(chosen)) {
            Log.e(tag, "InvalidConnection");
            throw new InvalidConnectionException("InvalidConnection");
        } else {
            // display new target
            start.setText(chosen);
            // display all available POIs
            model.graph.updateMap(chosen);
            // check if game ends
            model.hasTurn();
        }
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
    public void createConnections() {
        model.graph.DrawGraph();
    }

    /**
     * @param poi starting point
     * @param target target point
     * @param counter for eventual parallel lines
     * @param transportMode transport mode
     */
    public void DrawLine(String poi, String target, String counter, String transportMode) {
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

    public void ShowMX() {
        model.getMXPosition();
    }

    /**
     * @param evt A PropertyChangeEvent object describing the event source
     *            and the property that has changed.
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        AlertDialog alert = builder.create();

        switch (evt.getPropertyName()) {
            case "value":
                int newValue = (int) evt.getNewValue();
                TextView counterTextView = findViewById(R.id.counterTextView);
                counterTextView.setText(String.valueOf(newValue));
                // display MX in specific rounds
                if (newValue == 3 || newValue == 8 || newValue == 13 || newValue == 18) ShowMX();
                else if (newValue == 4 || newValue == 9 || newValue == 14 || newValue == 19) {
                    map.getOverlays().remove(markerMX);
                }
            case "MapCorrupt":
                Log.e(tag, "CorruptedMapException");
                builder.setTitle("Die Karte ist korrupt. Bitte wähle eine andere!")
                        .setPositiveButton("Okay", ((dialog, id) -> finish()));
                alert.show();
            case "getDetectiveBusTickets":
                TextView busTicket = findViewById(R.id.busTicket);
                busTicket.setText(evt.getNewValue().toString());
            case "getDetectiveScooterTickets":
                TextView scooterTicket = findViewById(R.id.scooterTicket);
                scooterTicket.setText(evt.getNewValue().toString());
            case "getDetectiveTramTickets":
                TextView tramTicket = findViewById(R.id.tramTicket);
                tramTicket.setText(evt.getNewValue().toString());
            case "RandomStart":
                // set starting point
                TextView start = findViewById(R.id.startingpoint);
                String r = (String) evt.getNewValue();
                String[] re = r.split(",");
                start.setText(re[0]);
                // display all available POIs
                double lat = new Double(re[1]);
                double ln = new Double(re[2]);
                Log.i(tag, "lat und lon: " + lat +", "+ ln);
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

                // ab hier macht es keinen Sinn mehr, dass das in dieser Methode ist.
                // set markers for all POIs of the map
                //model.graph.getListElementOfPOIs();

                // display all available POIs
                /*r = (String) evt.getNewValue();
                re = r.split(",");
                start.setText(re[0]);
                // display all available POIs
                double lo = new Double(re[1]);
                double la = new Double(re[2]);
                GeoPoint geoP = new GeoPoint(la, lo);
                // set marker for the start position
                Marker m = new Marker(map);
                m.setPosition(geoP);
                m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                m.setTitle(poiL.getName());
                map.getOverlays().add(m);

                // set icon
                marker.setIcon(ResourcesCompat.getDrawable(getResources(),
                        org.osmdroid.library.R.drawable.person, null));
                // set new connections
                List<Connection> con_start = poi_start.getConnections();
                Spinner spinner_con = findViewById(R.id.connection_start);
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

                 */
            case "NoFreePosition":
                builder = new AlertDialog.Builder(this);
                Intent intent = new Intent(this, MainActivity.class);
                Intent finalIntent = intent;
                builder.setTitle("Alle Standorte auf der Karte sind durch Detectives belegt" +
                                "und damit ist kein freier Startpunkt mehr für M. X verfügbar.")
                        .setPositiveButton("Okay", ((dialog, id) -> startActivity(finalIntent)));
                alert = builder.create();
                alert.show();
            case "MXWins":
                // game ends...
                gameEnds("MX");
            case "DetWins":
                // game ends...
                gameEnds("The detective");
            case "ZeroTicketException":
                builder = new AlertDialog.Builder(this);
                builder.setTitle("Der Detektiv besitzt für das gewählte Verkehrsmittel keine Tickets mehr.")
                        .setPositiveButton("Okay", ((dialog, id) -> {
                        }));
                alert = builder.create();
                alert.show();
            case "isPositive":
                if ((boolean) evt.getNewValue()) {
                    NormalTurn();
                } else {
                    // later noch dialog window create.
                    Log.i(tag, "Detective hat kein Ticket mehr.");
                    gameEnds("MX");
                    onBackPressed();
                }
            case "hasTurnMX":
                if ((boolean) evt.getNewValue()) {
                    Log.i(tag, "MX verwendete kein Verkehrsmittel.");
                }
            case "NoTicketAvailable":
                builder = new AlertDialog.Builder(this);
                builder.setTitle("MX verwendete kein Verkehrsmittel und bleibt auf dem bisherigen Feld stehen.")
                        .setPositiveButton("Okay", ((dialog, id) -> {
                        }));
                alert = builder.create();
                alert.show();
            case "getMXPosition":
                PointOfInterest poi = (PointOfInterest) evt.getNewValue();
                lat = Objects.requireNonNull(poi).getLatitude().doubleValue();
                double lon = poi.getLongitude().doubleValue();
                // set marker for the start position
                markerMX = new Marker(map);
                markerMX.setPosition(new GeoPoint(lat, lon));
                markerMX.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                markerMX.setTitle("MX");
                markerMX.setIcon(ResourcesCompat.getDrawable(getResources(),
                        org.osmdroid.library.R.drawable.person, null));
                map.getOverlays().add(markerMX);
            case "DrawLine":
                String h = evt.getNewValue().toString();
                String[] hSplit = h.split(",");
                Log.i(tag, String.valueOf(hSplit.length));
                DrawLine(hSplit[0], hSplit[1], hSplit[2], hSplit[3]);
            case "getPoint":
                String st = evt.getOldValue().toString();
                String uv = (String) evt.getNewValue();
                String[] w = uv.split(",");
                Log.i(tag, "st soll " +st);
                BigDecimal biggi1 = new BigDecimal(w[1]);
                BigDecimal biggi2 = new BigDecimal(w[2]);
                Log.i(tag, w[1] + " und " + w[2]);
                if(st.equals("target")) {
                    targetTBD = new PointOfInterest(w[0],
                            biggi1, biggi2);
                } else if (st.equals("poi")) {
                    poiTBD = new PointOfInterest(w[0],
                            biggi1,
                            biggi2);
                }
            case "getStartingPoint":
                String u = (String) evt.getNewValue();
                String[] v = u.split(",");
                BigDecimal bigg1 = new BigDecimal(v[1]);
                BigDecimal bigg2 = new BigDecimal(v[2]);
                poi_start = new PointOfInterest(v[0], bigg1, bigg2);
            /*case "getListElementOfPOIs":
                // display all available POIs
                PointOfInterest poiL = (PointOfInterest) evt.getNewValue();
                double lo = poiL.getLongitude().doubleValue();
                double la = Objects.requireNonNull(poiL).getLatitude().doubleValue();
                GeoPoint geoP = new GeoPoint(la, lo);
                // set marker for the start position
                Marker m = new Marker(map);
                m.setPosition(geoP);
                m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                m.setTitle(poiL.getName());
                map.getOverlays().add(m);*/
            case "JSONParseException":
                builder = new AlertDialog.Builder(this);
                intent = new Intent(this, MainActivity.class);
                Intent finalIntent1 = intent;
                builder.setTitle("Bei dem Verarbeiten der Geojson ist ein Fehler aufgetreten.")
                        .setPositiveButton("Okay", ((dialog, id) -> startActivity(finalIntent1)));
                alert = builder.create();
                alert.show();
            case "updateMap":
                u = (String) evt.getNewValue();
                v = u.split(",");
                bigg1 = new BigDecimal(v[1]);
                bigg2 = new BigDecimal(v[2]);
                PointOfInterest poi_chosen = new PointOfInterest(v[0], bigg1, bigg2);
                Log.i(tag, "name poi chosen " + poi_chosen.getName());
                // update map
                GeoPoint gp = new GeoPoint(poi_chosen.getLatitude().doubleValue(),
                        poi_chosen.getLongitude().doubleValue());
                // remove old point
                geoPoints.remove(0);
                // add new point
                geoPoints.add(gp);
                // center to selected point
                mapController = map.getController();
                IMapController finalMapController = mapController;
                map.post(() -> finalMapController.setCenter(geoPoints.get(1)));
                map.getOverlays().remove(marker);
                marker.setPosition(geoPoints.get(1));
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                map.getOverlays().add(marker);
                // get the next chosen point
                List<Connection> con_start = poi_start.getConnections();
                Spinner spinner_con = findViewById(R.id.connection_start);
                ArrayAdapter adapter = new ArrayAdapter(this,
                        androidx.appcompat.R.layout.support_simple_spinner_dropdown_item,
                        con_start.toArray());
                spinner_con.setAdapter(adapter);
                spinner_con.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {}
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });
        }
    }
}
