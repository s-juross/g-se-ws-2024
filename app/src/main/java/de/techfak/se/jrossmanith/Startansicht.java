package de.techfak.se.jrossmanith;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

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
    @Override
    protected void onCreate (Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.startansicht);

        String json = "maps/" + getIntent().getStringExtra("Json");
        Log.i(tag, "Contents of Geojson file " + json + ":");
        BufferedReader br = new BufferedReader(new InputStreamReader(getFileInputStream(json)));
        String jsonContent = br.lines().collect(Collectors.joining());
        // initiate Object Mapper
        ObjectMapper om = new ObjectMapper();
        POIGraph graph = null;
        try {
            JsonNode root = om.readTree(jsonContent);
            graph = new POIGraph();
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
                        graph.addConnection(name1, name2, String.valueOf(vehicle));
                    }
                }
            }
            // Graph von  anzeigen
            graph.displayGraph(tag, "Graph");
            // test for corrupted POIs and try/catch them.
            try {
                for (PointOfInterest poi : graph.poiMap.values()) {
                    if (poi.getConnections().isEmpty()) {
                        throw new CorruptedMapException("Die Karte ist korrupt. Bitte wähle eine andere!");
                    }
                }
            } catch(CorruptedMapException c) {
                Log.i(tag, "CorruptedMapException");
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
            }
        } catch (JsonProcessingException e) {
            Log.e(tag, "Die Geojson-Datei ist leer!");
        }
        /*TextView start = findViewById(R.id.startingpoint);
        ArrayList<String> g = new ArrayList<>(graph.poiMap.keySet());
        Random random = new Random(g.size());
        Log.i(tag, "Random point: " + g.get(random.nextInt()));
        // funktioniert noch nicht
        start.setText(g.get(random.nextInt()));*/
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
}
