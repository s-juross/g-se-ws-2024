package de.techfak.se.jrossmanith;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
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
        try {
            JsonNode root = om.readTree(jsonContent);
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
                }
                else if (featureType.equals("LineString")) {
                    String name1 = jn.get("properties").get("routePoints").get("p1").asText();
                    String name2 = jn.get("properties").get("routePoints").get("p2").asText();
                    JsonNode transportation;
                    transportation = jn.get("properties").get("typeId");
                    for (JsonNode vehicle : transportation) {
                        graph.addConnection(name1, name2, String.valueOf(vehicle));
                    }
                }
                else if (0==1) {
                    // Gib CorruptedMapException  aus
                    // dies kommt in eine neue Klasse
                    // Zurückkehren zum Startbildschirm
                    Intent intent = new Intent(this, MainActivity.class);
                    //intent.putExtra("Json", (String) spinner.getSelectedItem().toString());
                    startActivity(intent);
                    Log.i(tag, "CorruptedMap!");
                }
            }
            // Graph von  anzeigen
            graph.displayGraph(tag, "Graph");

        } catch (JsonProcessingException e) {
            e.printStackTrace();
            Log.e(tag, "Die Geojson-Datei ist leer!");
        }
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
