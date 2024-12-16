package de.techfak.se.jrossmanith.model;

import com.fasterxml.jackson.databind.JsonNode;

public class Root {
    JsonNode root;
    /**
     * you can set the JsonNode root
     * @param root JsonNode
     */
    public void setRoot(JsonNode root) {
        this.root = root;
    }
    /**
     * returns root as JsonNode
     * @return JsonNode
     */
    public JsonNode getRoot() {
        return root;
    }

}
