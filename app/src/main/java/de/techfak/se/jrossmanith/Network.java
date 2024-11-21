package de.techfak.se.jrossmanith;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.*;

/**
 * class Network
 */
public class Network {
    private Map<JsonNode, List<Integer>> adjList;

    /**
     * Constructor
     * @param adjList adjlist
     */
    public Network(Map<JsonNode, List<Integer>> adjList) {
        this.adjList = adjList;
    }

    /**
     * Constructor
     */
    public Network() {

    }

    /**
     * Add a node to the graph
     * @param node Node
     */
    public void addNode(JsonNode node) {
        adjList.putIfAbsent(node, new ArrayList<>());
    }

    /**
     * Add a directed edge from source to destination
     * @param source source
     * @param destination destination
     */
    public void addEdge(JsonNode source, int destination) {
        adjList.putIfAbsent(source, new ArrayList<>());
        adjList.get(source).add(destination);
    }

    /**
     * Get the adjacency list
     * @return  Map
     */
    public Map<JsonNode, List<Integer>> getAdjList() {
        return adjList;
    }

    /**
     * Print the graph
     */
    public void printGraph() {
        for (JsonNode node : adjList.keySet()) {
            System.out.print(node + " -> ");
            for (int adjacent : adjList.get(node)) {
                System.out.print(adjacent + " ");
            }
            System.out.println();
        }
    }
}