package de.techfak.se.jrossmanith.viewAndController;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.DashPathEffect;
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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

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
import java.util.Random;
import java.util.stream.Collectors;

import de.techfak.gse24.botlib.*;
import de.techfak.gse24.botlib.exceptions.JSONParseException;
import de.techfak.gse24.botlib.exceptions.NoFreePositionException;
import de.techfak.gse24.botlib.exceptions.NoTicketAvailableException;
import de.techfak.se.jrossmanith.R;
import de.techfak.se.jrossmanith.model.Connection;
import de.techfak.se.jrossmanith.model.CorruptedMapException;
import de.techfak.se.jrossmanith.model.Counter;
import de.techfak.se.jrossmanith.model.GamePlayer;
import de.techfak.se.jrossmanith.model.InvalidConnectionException;
import de.techfak.se.jrossmanith.model.POIGraph;
import de.techfak.se.jrossmanith.model.PointOfInterest;
import de.techfak.se.jrossmanith.model.Ticket;
import de.techfak.se.jrossmanith.model.ZeroTicketException;

/**
 * The class Startansicht manages the game activity.
 */
public class Startansicht extends AppCompatActivity implements PropertyChangeListener {
    String tag = "Startansicht";
    private MapView map = null;
    private final List<GeoPoint> geoPoints = new ArrayList<>();
    private Marker marker;
    private Marker markerMX;
    private static JsonNode root;
    private final Counter counter = new Counter();
    private MX mxPlayer;
    private Ticket ticketDetective;
    private POIGraph graph;
    private String chosen;

    /**
     * you can set the JsonNode root
     * @param root JsonNode
     */
    public static void setRoot(JsonNode root) {
        Startansicht.root = root;
    }
    /**
     * returns root as JsonNode
     * @return JsonNode
     */
    public static JsonNode getRoot() {
        return root;
    }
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
        //model.addObservers(this);
        // set up the counter with UI
        counter.addObserver(this);
        View counterTextView = findViewById(R.id.counterTextView);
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

        // initiate Object Mapper
        ObjectMapper om = new ObjectMapper();
        try {
            JsonNode root = om.readTree(jsonContent);
            setRoot(root);
            graph = readInGraph(root);
            // Graph von anzeigen
            // graph.displayGraph(tag, "Graph");
            try {
                // test for corrupted POIs and try/catch them.
                graph.poiMap.values().stream().filter(poi -> poi.getConnections().isEmpty()).forEach(poi -> {
                    throw new CorruptedMapException("Die Karte ist korrupt.");
                });
                // set starting point
                TextView start = findViewById(R.id.startingpoint);
                // g contains all POIs
                ArrayList<String> g = new ArrayList<>(graph.poiMap.keySet());
                Random random = new Random();
                int r = random.nextInt(g.size());
                String s = g.get(r);
                start.setText(s);
                // display all available POIs
                PointOfInterest poi_start = graph.poiMap.get(s);
                double lat = Objects.requireNonNull(poi_start).getLatitude().doubleValue();
                double ln = poi_start.getLongitude().doubleValue();
                geoPoints.add(new GeoPoint(52.0367271, 8.4930526));
                geoPoints.add(new GeoPoint(lat,ln));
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
                // set markers for all POIs of the map
                for(int i = 0; i<g.size(); i++) {
                    // display all available POIs
                    PointOfInterest poi = graph.poiMap.get(g.get(i));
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
                marker.setIcon(ResourcesCompat.getDrawable(getResources(), org.osmdroid.library.R.drawable.person, null));
                // display all connections visibly
                createConnections();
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
                        String selectedItem = spinner_con.getSelectedItem().toString();
                    }

                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });
                // create the bot aka the player
                GamePlayer player = new GamePlayer(s);
                PlayerFactory playerFactory = new PlayerFactory(jsonContent, player);
                ticketDetective = new Ticket(root, "Ticketanzahl Detectives");
                Ticket ticketMX = new Ticket(root, "Ticketanzahl M. X");
                // read tickets from geojson
                ticketDetective.readInAllTickets();
                // display the value of available tickets
                TextView busTicket = findViewById(R.id.busTicket);
                TextView scooterTicket = findViewById(R.id.scooterTicket);
                TextView tramTicket = findViewById(R.id.tramTicket);
                busTicket.setText(String.valueOf(ticketDetective.getBusTickets()));
                scooterTicket.setText(String.valueOf(ticketDetective.getScooterTickets()));
                tramTicket.setText(String.valueOf(ticketDetective.getTramTickets()));
                // read in MX's tickets
                ticketMX.readInAllTickets();
                // create MX bot
                mxPlayer = playerFactory.createMx(ticketMX.getBusTickets(),
                        ticketMX.getScooterTickets(), ticketMX.getTramTickets());
                Log.i(tag, "Position of the first player: " + player.getPosition());
                Log.i(tag, "Position of MX: " + mxPlayer.getPosition());
            } catch(CorruptedMapException c) {
                Log.e(tag, "CorruptedMapException");
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("Die Karte ist korrupt. Bitte wähle eine andere!")
                        .setPositiveButton("Okay", ((dialog, id) -> finish()));
                AlertDialog alert = builder.create();
                alert.show();
            } catch (JSONParseException e) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                Intent intent = new Intent(this, MainActivity.class);
                builder.setTitle("Bei dem Verarbeiten der Geojson ist ein Fehler aufgetreten.")
                        .setPositiveButton("Okay", ((dialog, id) -> startActivity(intent)));
                AlertDialog alert = builder.create();
                alert.show();
            }
            catch (NoFreePositionException e) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                Intent intent = new Intent(this, MainActivity.class);
                builder.setTitle("Alle Standorte auf der Karte sind durch Detectives belegt" +
                        "und damit ist kein freier Startpunkt mehr für M. X verfügbar.")
                        .setPositiveButton("Okay", ((dialog, id) -> startActivity(intent)));
                AlertDialog alert = builder.create();
                alert.show();
            }
        } catch (JsonProcessingException e) {
            Log.e(tag, "Die Geojson-Datei ist leer!");
        }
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
            counter.incValue();
            int value = counter.getValue();
            // display MX in specific rounds
            if (value == 3 || value == 8 || value == 13 || value == 18) ShowMX();
            else if (value == 4 || value == 9 || value == 14 || value == 19) {
                map.getOverlays().remove(markerMX);
            }
            // catch NoTicketException
            if (mxPlayer.getTramTickets() == 0 || mxPlayer.getScooterTickets() == 0 ||
                    mxPlayer.getBusTickets() == 0) {
                Log.i(tag, "MX verwendete kein Verkehrsmittel.");
                throw new NoTicketAvailableException();
            } else {
                // MX takes the turn
                Turn turn = mxPlayer.getTurn();
                // Logging of MX's new position and used transportation
                Log.i(tag, "Position of MX after turn is " + mxPlayer.getPosition() +
                        " and the used transportation was: " + turn.ticketType().toString());
            }
            // check if the detective still has tickets
            if (ticketDetective.IsPositive()) {
                // get the next chosen point
                Spinner spinner_con = findViewById(R.id.connection_start);
                chosen = spinner_con.getSelectedItem().toString();
                String t = chosen.split(": | ->")[1];
                TicketType ticketType = null;
                // determine the type of the ticket
                // MX gets the ticket of the detectives
                if (t.equals("escooter")) {
                    // check if there are tickets
                    if (ticketDetective.getScooterTickets()>=1) {
                        ticketType = TicketType.SCOOTER;
                        mxPlayer.giveScooterTicket();
                    }
                    else throw new ZeroTicketException("escooter");
                } else if (t.equals("bus")) {
                    // check if there are tickets
                    if (ticketDetective.getBusTickets()>=1) {
                        ticketType = TicketType.BUS;
                        mxPlayer.giveBusTicket();
                    }
                    else throw new ZeroTicketException("bus");
                } else {
                    // check if there are tickets
                    if(ticketDetective.getTramTickets()>=1) {
                        ticketType = TicketType.TRAM;
                        mxPlayer.giveTramTicket();
                    }
                    else throw new ZeroTicketException("tram");
                }
                // this is the target position
                chosen = chosen.split("-> ")[1];
                // reduce the ticket amount of the chosen transportation by 1
                ticketDetective.reduceTickets(String.valueOf(ticketType));
                Log.i(tag, "Ticket type chosen by the detective: " +
                        Objects.requireNonNull(ticketType));
                Log.i(tag, "Scooter MX " + mxPlayer.getScooterTickets());
                Log.i(tag, "Tram MX " + mxPlayer.getTramTickets());
                Log.i(tag, "Bus MX " + mxPlayer.getBusTickets());
                // display the value of available tickets
                TextView busTicket = findViewById(R.id.busTicket);
                TextView scooterTicket = findViewById(R.id.scooterTicket);
                TextView tramTicket = findViewById(R.id.tramTicket);
                busTicket.setText(String.valueOf(ticketDetective.getBusTickets()));
                scooterTicket.setText(String.valueOf(ticketDetective.getScooterTickets()));
                tramTicket.setText(String.valueOf(ticketDetective.getTramTickets()));
                // overwrite starting point
                TextView start = findViewById(R.id.startingpoint);
                // check if the target if different to the current position
                if (start.getText().equals(chosen)) {
                    Log.e(tag, "InvalidConnection");
                    throw new InvalidConnectionException("InvalidConnection");
                } else {
                    start.setText(chosen);
                    // overwrite connection_start
                    POIGraph graph;
                    JsonNode r = getRoot();
                    graph = readInGraph(r);
                    PointOfInterest poi_start = graph.poiMap.get(chosen);
                    // update map
                    double lat = Objects.requireNonNull(poi_start).getLatitude().doubleValue();
                    double ln = poi_start.getLongitude().doubleValue();
                    // previous version
                    GeoPoint gp = new GeoPoint(lat, ln);
                    // remove old point
                    geoPoints.remove(0);
                    // add new point
                    geoPoints.add(gp);
                    // center to selected point
                    IMapController mapController = map.getController();
                    map.post(() -> mapController.setCenter(geoPoints.get(1)));
                    map.getOverlays().remove(marker);
                    marker.setPosition(geoPoints.get(1));
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                    map.getOverlays().add(marker);

                    List<Connection> con_start = poi_start.getConnections();
                    ArrayAdapter adapter = new ArrayAdapter(this,
                            androidx.appcompat.R.layout.support_simple_spinner_dropdown_item,
                            con_start.toArray());
                    spinner_con.setAdapter(adapter);
                    spinner_con.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            // a new element was chosen.
                            String selectedItem = spinner_con.getSelectedItem().toString();
                        }

                        public void onNothingSelected(AdapterView<?> parent) {
                        }
                    });
                    // check if game ends
                    if (mxPlayer.getPosition().equals(chosen)) {
                        gameEnds("The detective");
                    } else if (counter.getValue()==23 || !hasTurn()){
                        gameEnds("MX");
                    }
                }
            } else {
                // later noch dialog window create.
                Log.i(tag, "Detective hat kein Ticket mehr.");
                gameEnds("MX");
                onBackPressed();
            }
        } catch (NoTicketAvailableException e) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("MX verwendete kein Verkehrsmittel und bleibt auf dem bisherigen Feld stehen.")
                    .setPositiveButton("Okay", ((dialog, id) -> {}));
            AlertDialog alert = builder.create();
            alert.show();
        } catch (InvalidConnectionException e) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Invalide Verbindung ausgewählt.")
                    .setPositiveButton("Okay", ((dialog, id) -> {}));
            AlertDialog alert = builder.create();
            alert.show();
        }
        catch (ZeroTicketException e) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Der Detektiv besitzt für das gewählte Verkehrsmittel keine Tickets mehr.")
                    .setPositiveButton("Okay", ((dialog, id) -> {
                    }));
            AlertDialog alert = builder.create();
            alert.show();
        }
    }
    public void gameEnds(String winner) {
        // display position of MX visibly
        ShowMX();
        // display who has won
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(winner + " has won the game.")
                .setPositiveButton("Nice", ((dialog, id) -> {}));
        AlertDialog alert = builder.create();
        alert.show();
    }

    public boolean hasTurn() {
        // check for every connection of the chosen target if there is a possible transportation
        int tram = ticketDetective.getTramTickets();
        int bus = ticketDetective.getBusTickets();
        int scooter = ticketDetective.getScooterTickets();
        if (tram>0) {
            PointOfInterest poi = graph.poiMap.get(chosen);
            for(Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals("tram")) {
                    return(true);
                }
            }
        }
        if (bus>0) {
            PointOfInterest poi = graph.poiMap.get(chosen);
            for(Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals("bus")) {
                    return(true);
                }
            }
        }
        if (scooter>0) {
            PointOfInterest poi = graph.poiMap.get(chosen);
            for(Connection connection : Objects.requireNonNull(poi).getConnections()) {
                if (connection.getTransportMode().equals("scooter")) {
                    return(true);
                }
            }
        }
        return false;
    }
    /**
     * @param root JsonNode
     * @return POIGraph
     * reads in graph
     */
    private POIGraph readInGraph(JsonNode root) {
        POIGraph graph = new POIGraph();
        // iterate over every point and line
        for (JsonNode jn : root.get("features")) {
            // read type
            String featureType = jn.get("geometry").get("type").asText();
            if (featureType.equals("Point")) {
                //  read coordinates
                BigDecimal lat = jn.get("geometry").get("coordinates").get(1).decimalValue();
                BigDecimal lon = jn.get("geometry").get("coordinates").get(0).decimalValue();
                // read names
                String name = jn.get("properties").get("name").asText();
                // add point to data structure
                graph.addPointOfInterest(name, lat, lon);
            } else if (featureType.equals("LineString")) {
                String name1 = jn.get("properties").get("routePoints").get("p1").asText();
                String name2 = jn.get("properties").get("routePoints").get("p2").asText();
                JsonNode transportation;
                transportation = jn.get("properties").get("typeId");
                for (JsonNode vehicle : transportation) {
                    // in both directions
                    String shortVehicle = String.valueOf(vehicle).substring(1, String.valueOf(vehicle).length() - 1);
                    graph.addConnection(name1, name2, shortVehicle);
                    graph.addConnection(name2, name1, shortVehicle);
                }
            }
        }
        return(graph);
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
        setRoot(root);
        POIGraph graph = readInGraph(root);
        // get connection for every single POI
        /*for (PointOfInterest poi : graph.poiMap.values()) {
            for (PointOfInterest poi2 : graph.poiMap.values()) {
                for (Connection connection : poi.getConnections()) {
                    int nConnections = connection.getDestination().which(poi2);
                }
            }
        }*/
        for (PointOfInterest poi : graph.poiMap.values()) {
            //Log.i(tag, "Connections from " + poi + " = " + poi.getConnections());
            List<Connection> connections = poi.getConnections();
            //List<PointOfInterest> destinations = poi.getDestinationsOfConnections();
            //Log.i(tag, destinations.toString());
            int nConnections = connections.size();
            //Log.i(tag, "amount of Connections: " + nConnections);
                for (Connection connection : connections) {
                    // counter has the information if the connection "connection" is occupied by
                    // multiple transports (if >1)
                    int counter = 1;
                    List<String> vehicles = null;
                    //vehicles.add(connection.getTransportMode());
                    /*for (int i=1; i<connections.size(); i++) {
                        if (connection.equals(connections.get(i))) {
                            Log.i(tag, "I now remove " + connections.get(i));
                            counter += 1;
                            vehicles.add(connections.get(i).getTransportMode());
                            connections.remove(i);
                        }
                    }
                    for (String vehicle : vehicles) {
                        //DrawLine(poi, connection, counter, vehicle);
                    }*/

                }
            }
        }

    /**
     * @param poi starting point
     * @param connection line to be drawn
     * @param counter for eventual parallel lines
     * @param transportMode transport mode
     */
    public void DrawLine(PointOfInterest poi, Connection connection, int counter, String transportMode) {
        GeoPoint geoPoint1 = new GeoPoint(poi.getLatitude().doubleValue(),
                poi.getLongitude().doubleValue());
        GeoPoint geoPoint2 = new GeoPoint(connection.getDestination().getLatitude().doubleValue(),
                connection.getDestination().getLongitude().doubleValue());
        //Log.i(tag, String.valueOf(geoPoint1));
        //Log.i(tag, String.valueOf(geoPoint2));
        List<GeoPoint> gp = new ArrayList<>();
        gp.add(geoPoint1);
        gp.add(geoPoint2);
        Polyline line = new Polyline();
        line.setPoints(gp);
        Paint paint = line.getOutlinePaint();
        line.getOutlinePaint().setPathEffect(new DashPathEffect(new float[]{10, 20}, 0));
        float width = (float) 5*counter;
        paint.setStrokeWidth(width);
        //Log.i(tag, "transportMode: " + transportMode);
        switch (transportMode) {
            case "escooter" -> paint.setColor(Color.RED);
            case "tram" -> paint.setColor(Color.MAGENTA);
            case "bus" -> paint.setColor(Color.BLUE);
        } // hier noch gucken, wie man den Fall abdeckt, dass mehrere Verkehrsmittel eine Verbindung bedienen.
        // add line to map
        map.getOverlays().add(line);
        gp.remove(0);
        gp.remove(0);
    }
    public void ShowMX() {
        String position = mxPlayer.getPosition();
        PointOfInterest poi = graph.poiMap.get(position);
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
    /**
     * @param evt A PropertyChangeEvent object describing the event source
     *            and the property that has changed.
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("value".equals(evt.getPropertyName())) {
            int newValue = (int) evt.getNewValue();
            TextView counterTextView = findViewById(R.id.counterTextView);
            counterTextView.setText(String.valueOf(newValue));
        }
    }
    public void setStartingPoint() {
        // set starting point
        TextView start = findViewById(R.id.startingpoint);
        // g contains all POIs
        ArrayList<String> g = new ArrayList<>(graph.poiMap.keySet());
        Random random = new Random();
        int r = random.nextInt(g.size());
        String s = g.get(r);
        start.setText(s);
    }
}


