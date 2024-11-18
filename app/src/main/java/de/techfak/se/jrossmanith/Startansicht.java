package de.techfak.se.jrossmanith;

import static android.content.res.Configuration.*;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.osmdroid.config.IConfigurationProvider;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.views.MapView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class Startansicht extends AppCompatActivity {
    String tag = "Startansicht";
    private MapView map = null;
    private static JsonNode root;
    public static void setRoot(JsonNode root) {
        Startansicht.root = root;
    }
    public static JsonNode getRoot() {
        return root;
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate (Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.startansicht);
        // display map
        map = findViewById(R.id.map);
        Context ctx = getApplicationContext();

        IConfigurationProvider provider = org.osmdroid.config.Configuration.getInstance();
        provider.setUserAgentValue(ctx.getPackageName());
        provider.load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        // MAPNIK ist die Datenquelle
        map.setTileSource(TileSourceFactory.MAPNIK);

        String json = "maps/" + getIntent().getStringExtra("Json");
        Log.i(tag, "Contents of Geojson file " + json + ":");
        BufferedReader br = new BufferedReader(new InputStreamReader(getFileInputStream(json)));
        String jsonContent = br.lines().collect(Collectors.joining());
        // initiate Object Mapper
        ObjectMapper om = new ObjectMapper();
        POIGraph graph;
        try {
            JsonNode root = om.readTree(jsonContent);
            setRoot(root);
            graph = readInGraph(root);
            // Graph von  anzeigen
            graph.displayGraph(tag, "Graph");
            try {
                // test for corrupted POIs and try/catch them.
                for (PointOfInterest poi : graph.poiMap.values()) {
                    //Log.i(tag, poi.getConnections().get(0).toString());
                    if (poi.getConnections().isEmpty()) {
                        //Log.i(tag, "Angeblich empty: " + poi.getConnections().get(0).toString());
                        throw new CorruptedMapException("Die Karte ist korrupt.");
                    }
                }
                TextView start = findViewById(R.id.startingpoint);
                ArrayList<String> g = new ArrayList<>(graph.poiMap.keySet());
                Random random = new Random();
                int r = random.nextInt(g.size());
                String s = g.get(r);
                Log.i(tag, "Random point: " + s);
                start.setText(s);
                // nun alle erreichbaren POIs anzeigen
                PointOfInterest poi_start = graph.poiMap.get(s);
                List<Connection> con_start = poi_start.getConnections();
                Spinner spinner_con = findViewById(R.id.connection_start);
                ArrayAdapter adapter = new ArrayAdapter(
                        this,
                        androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, con_start.toArray());
                spinner_con.setAdapter(adapter);
                spinner_con.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        // Ein neues Element wurde ausgewählt.
                        String selectedItem = spinner_con.getSelectedItem().toString();
                    }

                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });

            } catch(CorruptedMapException c) {
                Log.e(tag, "CorruptedMapException");
                //TextView error = findViewById(R.id.error_message);
                //error.setText("Die Karte ist korrupt. Bitte wähle eine andere!");
                //Intent intent = new Intent(this, MainActivity.class);
                //startActivity(intent);
                // jetzt hier noch Alert Dialog einfügen.
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("Die Karte ist korrupt. Bitte wähle eine andere!")
                        .setPositiveButton("Okay", ((dialog, id) -> {
                            finish();
                        }));
                AlertDialog alert = builder.create();
                alert.show();
            }
        } catch (JsonProcessingException e) {
            Log.e(tag, "Die Geojson-Datei ist leer!");
        }
    }

    @Override
    public void onBackPressed() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Möchtest du das Spiel beenden?")
                .setMessage("Wähle bitte Ja oder Nein aus.")
                .setPositiveButton("Ja", ((dialog, id) -> {
                    finish();
                }))
                .setNegativeButton("Nein", ((dialog, which) -> {}));
        AlertDialog alert = builder.create();
        alert.show();
    }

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

    // Getter und Setter für den Zugriff

    public void endMove(View view) {
        // get current point
        Spinner spinner_con = findViewById(R.id.connection_start);
        String current = spinner_con.getSelectedItem().toString();
        current = current.split("-> ")[1];
        // overwrite startingpoint
        TextView start = findViewById(R.id.startingpoint);
        start.setText(current);
        Log.i(tag, "Current point: " + current);
        // overwrite connection_start
        POIGraph graph;
        JsonNode r = getRoot();
        graph = readInGraph(r);
        PointOfInterest poi_start = graph.poiMap.get(current);
        //Log.i(tag, "POI_Start: " + poi_start.toString());
        List<Connection> con_start = poi_start.getConnections();
        ArrayAdapter adapter = new ArrayAdapter(
            this,
            androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, con_start.toArray());
        spinner_con.setAdapter(adapter);
        spinner_con.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Ein neues Element wurde ausgewählt.
                String selectedItem = spinner_con.getSelectedItem().toString();
            }
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    /*public boolean isCorrupt(POIGraph graph) {
        Boolean b = true;
        for (PointOfInterest poi : graph.poiMap.values()) {
            if (poi.getConnections().isEmpty()) {
                Log.e(tag, "CorruptedDings");
                throw new CorruptedMapException("Die Karte ist korrupt.");
                b = false;
            }
        }
        return(b);
    }*/

    public POIGraph readInGraph(JsonNode root) {
        POIGraph graph = new POIGraph();
        // iterate over every point and line
        for (JsonNode jn : root.get("features")) {
            // read type
            String featureType = jn.get("geometry").get("type").asText();
            if (featureType.equals("Point")) {
                //  read coordinates
                BigDecimal lat = jn.get("geometry").get("coordinates").get(0).decimalValue();
                BigDecimal lon = jn.get("geometry").get("coordinates").get(1).decimalValue();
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
                    graph.addConnection(name1, name2, String.valueOf(vehicle));
                    graph.addConnection(name2, name1, String.valueOf(vehicle));
                }
            }
        }
        return(graph);
    }
}