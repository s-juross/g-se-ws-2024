package de.techfak.se.jrossmanith.viewAndController;

import androidx.appcompat.app.AppCompatActivity; // Basisklasse für Aktivitäten in Android-Apps

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle; // Bundle ist spezielle Datenstruktur, die Schlüssel-Wertpaare speichert.
import android.util.Log; // für Log Nachrichten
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
import de.techfak.se.jrossmanith.model.NoMapSelectedException;
import de.techfak.se.jrossmanith.model.Player;

/**
 * This is the MainActivity that is executed when the app is started.
 */
public class MainActivity extends AppCompatActivity implements PropertyChangeListener {
    private static final String tag = "MainActivity";
    private GameApplication gameApplication;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        /*gameApplication = (GameApplication) getApplication();
        gameApplication.setPlayer(new Player(""));
        gameApplication.getPlayer().addListener(this);*/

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
    @SuppressLint("SetTextI18n")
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

    /**
     * @param propertyChangeEvent A PropertyChangeEvent object describing the event source
     *                            and the property that has changed.
     */
    @Override
    public void propertyChange(PropertyChangeEvent propertyChangeEvent) {
        //TextView playerNameTextView = findViewById(R.id.playerNameTextView);
        // HIER UNBEDINGT NOCH ÄNDERN
        // kommen hier die verschiedenen Fälle rein?
        /*TextView playerNameTextView = findViewById(R.id.textView2);
        playerNameTextView.setText((String) propertyChangeEvent.getNewValue());
        switch(propertyChangeEvent.getPropertyName()) {
            case "..." :
                // do something
        }*/
    }

    /*public void saveName(View view) {
        TextView playerNameView = findViewById(R.id.playerNameEditText);
        String name = playerNameView.getText().toString();
        gameApplication.getPlayer().setName(name);
    }*/

    /*@Override
    protected void onDestroy() {
        gameApplication.getPlayer().removeListener(this);
        super.onDestroy();
    }*/
}