/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * An implementation of Graph that stores a list of vertices, where each vertex
 * keeps track of its own outgoing edges.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {
    
    private final List<Vertex> vertices = new ArrayList<>();
    
    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertices are the labels
    //     v.getLabel() for each v in vertices, and which has, for each entry
    //     (t, w) in v.getTargets(), an edge from v.getLabel() to t with weight w
    // Representation invariant:
    //   - vertices is not null and contains no null elements
    //   - no two vertices have the same label
    //   - every edge target is the label of some vertex in vertices
    // Safety from rep exposure:
    //   - the only field is private and final
    //   - Vertex is mutable, but no Vertex is ever passed in by or returned to
    //     a client; clients only see String labels and Integer weights
    //   - vertices(), sources() and targets() return newly created,
    //     unmodifiable collections
    
    /**
     * Create a new empty graph.
     */
    public ConcreteVerticesGraph() {
        checkRep();
    }
    
    /**
     * Check the representation invariant.
     */
    private void checkRep() {
        assert vertices != null : "vertices is null";
        
        final Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            assert vertex != null : "null vertex";
            assert labels.add(vertex.getLabel()) : "duplicate vertex: " + vertex;
        }
        for (Vertex vertex : vertices) {
            assert labels.containsAll(vertex.getTargets().keySet())
                    : "edge to unknown vertex: " + vertex;
        }
    }
    
    /**
     * Find the vertex with a given label.
     * 
     * @param label label to look for
     * @return the vertex in this graph with that label, or null if there is none
     */
    private Vertex find(String label) {
        for (Vertex vertex : vertices) {
            if (vertex.getLabel().equals(label)) {
                return vertex;
            }
        }
        return null;
    }
    
    @Override public boolean add(String vertex) {
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }
    
    /**
     * {@inheritDoc}
     * 
     * @throws IllegalArgumentException if source or target is null, or weight
     *         is negative; the graph is not modified
     */
    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("invalid edge: "
                    + source + ", " + target + ", " + weight);
        }
        if (weight > 0) {
            add(source);
            add(target);
        }
        final Vertex sourceVertex = find(source);
        if (sourceVertex == null) {
            return 0; // removing an edge from a vertex that does not exist
        }
        final int previousWeight = sourceVertex.setTarget(target, weight);
        checkRep();
        return previousWeight;
    }
    
    @Override public boolean remove(String vertex) {
        final Vertex toRemove = find(vertex);
        if (toRemove == null) {
            return false;
        }
        vertices.remove(toRemove); // also drops its outgoing edges
        for (Vertex other : vertices) {
            other.setTarget(vertex, 0); // drop edges that end at the vertex
        }
        checkRep();
        return true;
    }
    
    /**
     * {@inheritDoc}
     * The returned set is an unmodifiable snapshot of the current vertices.
     */
    @Override public Set<String> vertices() {
        final Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            labels.add(vertex.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }
    
    /**
     * {@inheritDoc}
     * The returned map is an unmodifiable snapshot.
     */
    @Override public Map<String, Integer> sources(String target) {
        final Map<String, Integer> sources = new HashMap<>();
        for (Vertex vertex : vertices) {
            final int weight = vertex.getWeightTo(target);
            if (weight > 0) {
                sources.put(vertex.getLabel(), weight);
            }
        }
        return Collections.unmodifiableMap(sources);
    }
    
    /**
     * {@inheritDoc}
     * The returned map is an unmodifiable snapshot.
     */
    @Override public Map<String, Integer> targets(String source) {
        final Vertex vertex = find(source);
        if (vertex == null) {
            return Collections.emptyMap();
        }
        return vertex.getTargets();
    }
    
    /**
     * Get a human-readable representation of this graph, with one line for each
     * vertex in alphabetical order. Each line has the form
     * "a -> {b=5, c=2}", listing the targets of the edges from that vertex in
     * alphabetical order with their weights. A vertex with no outgoing edges is
     * shown as "a -> {}". The empty graph is shown as "(empty graph)".
     * 
     * @return string representation of this graph
     */
    @Override public String toString() {
        if (vertices.isEmpty()) {
            return "(empty graph)";
        }
        final Map<String, String> lines = new TreeMap<>();
        for (Vertex vertex : vertices) {
            lines.put(vertex.getLabel(), vertex.toString());
        }
        return String.join("\n", lines.values());
    }
    
}

/**
 * A vertex with a fixed String label, together with the weighted directed edges
 * that start at it.
 * Mutable.
 * This class is internal to the rep of ConcreteVerticesGraph.
 * 
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {
    
    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();
    
    // Abstraction function:
    //   AF(label, targets) = the vertex named label, which has, for each entry
    //     (t, w) in targets, an outgoing edge to the vertex t with weight w
    // Representation invariant:
    //   - label and targets are not null
    //   - targets has no null keys or values, and every value is > 0
    // Safety from rep exposure:
    //   - both fields are private and final, and label is an immutable String
    //   - targets is mutable, so getTargets() returns an unmodifiable copy
    
    /**
     * Create a new vertex with no outgoing edges.
     * 
     * @param label label of the vertex
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must not be null");
        }
        this.label = label;
        checkRep();
    }
    
    /**
     * Check the representation invariant.
     */
    private void checkRep() {
        assert label != null : "label is null";
        assert targets != null : "targets is null";
        for (Map.Entry<String, Integer> entry : targets.entrySet()) {
            assert entry.getKey() != null : "null target";
            assert entry.getValue() != null && entry.getValue() > 0
                    : "weight not positive: " + entry;
        }
    }
    
    /**
     * @return label of this vertex
     */
    public String getLabel() {
        return label;
    }
    
    /**
     * @return unmodifiable snapshot of the edges from this vertex, mapping each
     *         target label to the (positive) weight of the edge
     */
    public Map<String, Integer> getTargets() {
        return Collections.unmodifiableMap(new HashMap<>(targets));
    }
    
    /**
     * @param target a label
     * @return weight of the edge from this vertex to target, or zero if there
     *         is no such edge
     */
    public int getWeightTo(String target) {
        return targets.getOrDefault(target, 0);
    }
    
    /**
     * Add, change or remove an edge from this vertex. If weight is zero the
     * edge is removed if it exists; otherwise it is added or updated.
     * 
     * @param target label of the target vertex
     * @param weight weight of the edge
     * @return the previous weight of the edge, or zero if there was none
     * @throws IllegalArgumentException if target is null or weight is negative
     */
    public int setTarget(String target, int weight) {
        if (target == null || weight < 0) {
            throw new IllegalArgumentException("invalid edge: " + target + ", " + weight);
        }
        final int previousWeight = getWeightTo(target);
        if (weight == 0) {
            targets.remove(target);
        } else {
            targets.put(target, weight);
        }
        checkRep();
        return previousWeight;
    }
    
    /**
     * @return this vertex in the form "label -> {t1=w1, t2=w2}", with the
     *         targets in alphabetical order
     */
    @Override public String toString() {
        return label + " -> " + new TreeMap<>(targets);
    }
    
}
