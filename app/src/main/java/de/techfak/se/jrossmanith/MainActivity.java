package de.techfak.se.jrossmanith;

import androidx.appcompat.app.AppCompatActivity; // Basisklasse für Aktivitäten in Android-Apps

import android.os.Bundle; // Bundle ist spezielle Datenstruktur, die Schlüssel-Wertpaare speichert.
import android.util.Log; // für Log Nachrichten

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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
        ArrayList<String> l_geo;
        l_geo = new ArrayList<>();
        if (!l.isEmpty()) {
            Log.v(tag, "All geojson files in the directory maps:");
            for (int i=0; i<l.size() ; i++) {
                if (isGeojson(l.get(i))) {
                    l_geo.add(l.get(i));
                    Log.v(tag, "Folder " + (i+1) + ": " + l.get(i));
                }
            }
        }
        else {
            Log.v(tag, "The directory maps is empty.");
        }
        for (int i = 0; i<l_geo.size(); i++) {
            // load JSON-file
            String json = "maps/" + l_geo.get(i);
            Log.i(tag, "Contents of Geojson file " + json + ":");
            BufferedReader br = new BufferedReader(new InputStreamReader(getFileInputStream(json)));
            String jsonContent = br.lines().collect(Collectors.joining());
            // initiate Object Mapper
            ObjectMapper om = new ObjectMapper();
            try {
                JsonNode root = om.readTree(jsonContent);
                // iterate over every point and line
                for (JsonNode jn : root.get("features")) {
                    // Typen lesen
                    String featureType = jn.get("geometry").get("type").asText();
                    if (featureType.equals("Point")) {
                        //  Koordinaten lesen
                        BigDecimal lat = jn.get("geometry").get("coordinates").get(0).decimalValue();
                        BigDecimal lon = jn.get("geometry").get("coordinates").get(1).decimalValue();
                        // Namen lesen
                        String name = jn.get("properties").get("name").asText();
                        Log.i(tag, "Name: " + name + ", Lat: " + lat + ", Long: " + lon);
                    }
                }
            } catch (JsonProcessingException e) {
                e.printStackTrace();
                Log.e(tag, "Die Geojson-Datei ist leer!");
            }
        }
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
}