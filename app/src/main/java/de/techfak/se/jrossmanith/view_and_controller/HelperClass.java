package de.techfak.se.jrossmanith.view_and_controller;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import org.osmdroid.api.IMapController;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Marker;

import java.beans.PropertyChangeEvent;
import java.util.List;

import de.techfak.se.jrossmanith.R;
import de.techfak.se.jrossmanith.model.Connection;
import de.techfak.se.jrossmanith.model.Model;
import de.techfak.se.jrossmanith.model.PointOfInterest;

public class HelperClass {
    static final Model model = new Model();
    /*static void updateMap(PropertyChangeEvent evt) {
        String str;
        String[] vr;
        ArrayAdapter adapter;
        List<Connection> conStart;
        str = (String) evt.getNewValue();
        vr = str.split(",");
        PointOfInterest poiChosen = model.graph.poiMap.get(vr[0]);
        // update map
        GeoPoint gpOne = new GeoPoint(poiChosen.getLatitude().doubleValue(),
                poiChosen.getLongitude().doubleValue());
        // remove old point
        Startansicht.geoPoints.remove(0);
        // add new point
        Startansicht.geoPoints.add(gpOne);
        // center to selected point
        IMapController finalMapController = Startansicht.map.getController();
        Startansicht.map.post(() -> finalMapController.setCenter(Startansicht.geoPoints.get(1)));
        Startansicht.map.getOverlays().remove(Startansicht.marker);
        Startansicht.marker.setPosition(Startansicht.geoPoints.get(1));
        Startansicht.marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        Startansicht.map.getOverlays().add(Startansicht.marker);
        // get the next chosen point
        conStart = poiChosen.getConnections();
        Spinner spinnerCon = findViewById(R.id.connection_start);
        adapter = new ArrayAdapter(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item,
                conStart.toArray());
        spinnerCon.setAdapter(adapter);
        spinnerCon.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            }
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }*/
}
