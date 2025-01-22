package de.techfak.se.jrossmanith.view_and_controller;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import de.techfak.se.jrossmanith.R;
import de.techfak.se.jrossmanith.model.Model;


/**
 * This is the MainActivity that is executed when the app is started.
 */
public class MainActivity extends AppCompatActivity implements PropertyChangeListener {
    private final String tag = "MainActivity";
    private final Model model = new Model();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        model.addObservers(this);

        List<String> list = getFolder("maps");
        ArrayList<String> lGeo = new ArrayList<>();
        String str = "Karte";
        lGeo.add(str);
        Spinner spinner = findViewById(R.id.spinner_map);

        if (!list.isEmpty()) {
            Log.v(tag, "All geojson files in the directory maps:");
            for (int i = 0; i < list.size(); i++) {
                if (isGeojson(list.get(i))) {
                    lGeo.add(list.get(i));
                    Log.v(tag, "Folder " + (i + 1) + ": " + list.get(i));
                }
            }
            ArrayAdapter adapter = new ArrayAdapter(
                this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, lGeo.toArray());
            spinner.setAdapter(adapter);
            spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    // a new element was chosen
                    String selectedItem = spinner.getSelectedItem().toString();
                }
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        } else {
            Log.v(tag, "The directory maps is empty.");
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
     * onClick for a button "endMove".
     * sets the transition for a new activity
     * @param view View
     */
    @SuppressLint("SetTextI18n")
    public void goToAnotherActivity(View view) {
        Spinner spinner = findViewById(R.id.spinner_map);
        String selectedItem =  spinner.getSelectedItem().toString();
        Log.i(tag, "selected in goToAnotheractivity: " + selectedItem);
            if (!isGeojson(selectedItem)) {
                Log.e(tag, "NoMapSelected");
                model.checkNoMap();
            } else {
                Intent intent = new Intent(this, Startansicht.class);
                intent.putExtra("Json", selectedItem);
                startActivity(intent);
            }
    }

    /**
     * The methode propertyChange handles the MVC stuff.
     * @param propertyChangeEvent A PropertyChangeEvent object describing the event source
     *                            and the property that has changed.
     */
    @SuppressLint("SetTextI18n")
    @Override
    public void propertyChange(PropertyChangeEvent propertyChangeEvent) {
        String propName = propertyChangeEvent.getPropertyName();
        if (propName.equals("NoMapSelectedException")) {
            Log.e(tag, "Es ist keine Karte ausgewählt worden.");
            TextView error = findViewById(R.id.error_message);
            error.setText("Es ist keine Karte ausgewählt worden. Bitte wähle eine Karte aus!");
        } else {
            throw new IllegalStateException("Unexpected value: " + propName);
        }
    }

}
