package de.techfak.se.jrossmanith.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class MyOwnMapper {
    Model model;
    ObjectMapper om = new ObjectMapper();
    public void checkForCorruptMap(String jsonContent) {
        try {
            model.root.setRoot(om.readTree(jsonContent));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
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
