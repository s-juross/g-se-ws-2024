package de.techfak.se.jrossmanith;

import androidx.appcompat.app.AppCompatActivity; // Basisklasse für Aktivitäten in Android-Apps

import android.content.Intent;
import android.os.Bundle; // Bundle ist spezielle Datenstruktur, die Schlüssel-Wertpaare speichert.
import android.util.Log; // für Log Nachrichten
import android.view.View;
import android.widget.Adapter;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

/**
 * This is the MainActivity that is executed when the app is started.
 */
public class MainActivity extends AppCompatActivity {
    private static final String tag = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        List<String> l = getFolder("maps");
        ArrayList<String> l_geo = new ArrayList<>();
        String s = "Karte";
        l_geo.add(s);
        Spinner spinner = findViewById(R.id.spinner_map);

        if (!l.isEmpty()) {
            Log.v(tag, "All geojson files in the directory maps:");
            for (int i = 0; i < l.size() ; i++) {
                if (isGeojson(l.get(i))) {
                    l_geo.add(l.get(i));
                    Log.v(tag, "Folder " + (i+1) + ": " + l.get(i));
                }
            }
            ArrayAdapter adapter = new ArrayAdapter(
                this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, l_geo.toArray());
            spinner.setAdapter(adapter);
            spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    // Ein neues Element wurde ausgewählt.
                    String selectedItem = spinner.getSelectedItem().toString();
                }
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        }
        else {
            Log.v(tag, "The directory maps is empty.");
        }
        /*for (int i = 0; i<l_geo.size(); i++) {
            // load JSON-file
            String json = "maps/" + l_geo.get(i);
            //Log.i(tag, "Contents of Geojson file " + json + ":");
            BufferedReader br = new BufferedReader(new InputStreamReader(getFileInputStream(json)));
            String jsonContent = br.lines().collect(Collectors.joining());
            // initiate Object Mapper
            ObjectMapper om = new ObjectMapper();
            try {
                JsonNode root = om.readTree(jsonContent);
                POIGraph graph = new POIGraph();
                POIGraph graph_cor = new POIGraph();
                // iterate over every point and line
                for (JsonNode jn : root.get("features")) {
                    // read type
                    String featureType = jn.get("geometry").get("type").asText();
                    //Log.i(tag, "featureType:" + featureType);
                    if (featureType.equals("Point")) {
                        //  read coordinates
                        BigDecimal lat = jn.get("geometry").get("coordinates").get(0).decimalValue();
                        BigDecimal lon = jn.get("geometry").get("coordinates").get(1).decimalValue();
                        // read names
                        String name = jn.get("properties").get("name").asText();
                        //Log.i(tag, "Name: " + name + ", Lat: " + lat + ", Long: " + lon);
                        if (json.equals("maps/small.geojson")) {
                            graph.addPointOfInterest(name, lat, lon);
                        }
                        if (json.equals("maps/corrupted.geojson")) {
                            graph_cor.addPointOfInterest(name, lat, lon);
                        }

                    }
                    else if (json.equals("maps/small.geojson") && featureType.equals("LineString")) {
                        String name1 = jn.get("properties").get("routePoints").get("p1").asText();
                        String name2 = jn.get("properties").get("routePoints").get("p2").asText();
                        JsonNode transportation;
                        transportation = jn.get("properties").get("typeId");
                        for (JsonNode vehicle : transportation) {
                            graph.addConnection(name1, name2, String.valueOf(vehicle));
                        }
                    }
                    else if (json.equals("maps/corrupted.geojson") && featureType.equals("LineString")) {
                        String name1 = jn.get("properties").get("routePoints").get("p1").asText();
                        String name2 = jn.get("properties").get("routePoints").get("p2").asText();
                        JsonNode transportation;
                        transportation = jn.get("properties").get("typeId");
                        for (JsonNode vehicle : transportation) {
                            graph_cor.addConnection(name1, name2, String.valueOf(vehicle));
                        }
                    }
                }
                // Graph von corrupt_geojson und small_geojson anzeigen
                if (json.equals("maps/corrupted.geojson")) {
                    graph_cor.displayGraph(tag, "corrupted");
                    Log.i(tag, "");

                }
                if (json.equals("maps/small.geojson")) {
                    graph.displayGraph(tag, "small");
                }
            } catch (JsonProcessingException e) {
                e.printStackTrace();
                Log.e(tag, "Die Geojson-Datei ist leer!");
            }
        }*/
    }

    /**
     * Returns a list with all filenames of a folder inside the assets.
     * Pay attention that a empty list is returned if the folder does not exists.
     *
     * @param path The path of the folder. Relative to the assets folder.
     * @return A list of the files inside the folder or null if an error occurred.
     */
    public List<String> getFolder(String path) {
        if (path == null) {
            return null;
        }
        try {
            String[] files = getAssets().list(path);
            if (files == null) {
                return null;
            }
            return Arrays.asList(files);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * This method checks if a given file is a geojson file.
     * Returns a boolean value.
     * @return boolean
     * @param filename file name
     */
    public Boolean isGeojson(String filename) {
        int index = filename.lastIndexOf('.');
        String type = filename.substring(index + 1);
        return type.equals("geojson");
    }

    /**
     * Return the InputStream of a file inside the assets (for example the geojson Files)
     * Pay attention that the InputStream must be closed after use.
     *
     * @param path The path of the file. Relative to the assets folder.
     * @return The file InputStream or null if an error occurred.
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
     * onClick for a button "endMove"
     * sets the transition for a new activity
     * @param view View
     */
    public void goToAnotherActivity(View view) {
        // Evtl. auch Snackbar nutzen
        Spinner spinner = findViewById(R.id.spinner_map);
        String selectedItem =  spinner.getSelectedItem().toString();
        Log.i(tag, "selected in goToAnotheractivity: " + selectedItem);
        try {
            if (!isGeojson(selectedItem)) {
                Log.e(tag, "NoMapSelectedException");
                throw new NoMapSelectedException("Es ist keine Karte ausgewählt worden. " +
                        "Bitte wähle eine Karte aus!");
            }
            else {
                //hier startet er keine neue Aktivity
                Intent intent = new Intent(this, Startansicht.class);
                intent.putExtra("Json", selectedItem);
                startActivity(intent);
            }
        } catch (NoMapSelectedException n) {
            Log.e(tag, "Es ist keine Karte ausgewählt worden." +
                    "Bitte wähle eine Karte aus!");
            TextView error = findViewById(R.id.error_message);
            error.setText("Es ist keine Karte ausgewählt worden. Bitte wähle eine Karte aus!");
        }

    }
}