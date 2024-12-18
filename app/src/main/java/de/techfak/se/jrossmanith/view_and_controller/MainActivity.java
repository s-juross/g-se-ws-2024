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
    private static final String Tag = "MainActivity";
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
            Log.v(Tag, "All geojson files in the directory maps:");
            for (int i = 0; i < list.size() ; i++) {
                if (model.isGeojson(list.get(i))) {
                    lGeo.add(list.get(i));
                    Log.v(Tag, "Folder " + (i+1) + ": " + list.get(i));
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
            Log.v(Tag, "The directory maps is empty.");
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
    @SuppressLint("SetTextI18n")
    public void goToAnotherActivity(View view) {
        Spinner spinner = findViewById(R.id.spinner_map);
        String selectedItem =  spinner.getSelectedItem().toString();
        Log.i(Tag, "selected in goToAnotheractivity: " + selectedItem);
            if (!model.isGeojson(selectedItem)) {
                Log.e(Tag, "NoMapSelected");
                model.checkNoMap();
            } else {
                Intent intent = new Intent(this, Startansicht.class);
                intent.putExtra("Json", selectedItem);
                startActivity(intent);
            }
    }

    /**
     * @param propertyChangeEvent A PropertyChangeEvent object describing the event source
     *                            and the property that has changed.
     */
    @Override
    public void propertyChange(PropertyChangeEvent propertyChangeEvent) {
        // change urgent!!
        // here are different cases of property change
        //TextView playerNameTextView = findViewById(R.id.textView2);
        //playerNameTextView.setText((String) propertyChangeEvent.getNewValue());
        String propName = propertyChangeEvent.getPropertyName();
        switch(propName) {
            case "IsGeojson" :
                boolean isGeoJson = (boolean) propertyChangeEvent.getNewValue();
                break;
            case "NoMapSelectedException":
                Log.e(Tag, "Es ist keine Karte ausgewählt worden." +
                        "Bitte wähle eine Karte aus!");
                TextView error = findViewById(R.id.error_message);
                error.setText("Es ist keine Karte ausgewählt worden. Bitte wähle eine Karte aus!");
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + propName);
        }
    }

}
