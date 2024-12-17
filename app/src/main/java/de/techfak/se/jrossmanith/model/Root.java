package de.techfak.se.jrossmanith.model;

import android.util.Log;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Root {
    Model model;
    JsonNode root;
    ObjectMapper om = new ObjectMapper();

    /**
     * you can set the JsonNode root
     * @param jsonContent JsonNode
     */
    public void setRoot(String jsonContent) {
        try {
            this.root = om.readTree(jsonContent);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        if (model == null) {
            Log.e("Startansicht", "MODEL = NULL");
        }
        checkForCorruptMap(jsonContent);
        // read tickets
        model.ticketDetective = new Ticket(root, "Ticketanzahl Detectives");
        model.ticketDetective.readInAllTickets();
        model.ticketMX = new Ticket(root, "Ticketanzahl M. X");
        model.ticketMX.readInAllTickets();
        model.readInGraph(root);
        model.graph.setStartingPoint();
        model.createBot(jsonContent);
    }
    /**
     * returns root as JsonNode
     * @return JsonNode
     */
    public JsonNode getRoot() {
        return root;
    }
    public void setModel(Model model) {
        this.model = model;
    }
    public void checkForCorruptMap(String jsonContent) {
        try {
            // test for corrupted POIs and try/catch them.
            model.graph.poiMap.values().stream().filter(poi ->
                    poi.getConnections().isEmpty()).forEach(poi -> {
                throw new CorruptedMapException("Die Karte ist korrupt.");
            });
        } catch (CorruptedMapException c) {
            model.observers.firePropertyChange("MapCorrupt",
                    false, true);
        }
    }
}
