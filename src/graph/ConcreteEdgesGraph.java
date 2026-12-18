/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * An implementation of Graph that stores a set of vertices and a list of edges.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {
    
    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();
    
    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertices are the
    //     labels in vertices, and which has, for each e in edges, an edge from
    //     e.getSource() to e.getTarget() with weight e.getWeight()
    // Representation invariant:
    //   - vertices and edges are not null and contain no null elements
    //   - the source and target of every edge are in vertices
    //   - every edge has weight > 0
    //   - no two edges have the same source and the same target
    // Safety from rep exposure:
    //   - both fields are private and final
    //   - String and Edge are immutable, so elements can be shared safely
    //   - vertices(), sources() and targets() return unmodifiable copies, never
    //     a reference to the mutable set or list in the rep
    
    /**
     * Create a new empty graph.
     */
    public ConcreteEdgesGraph() {
        checkRep();
    }
    
    /**
     * Check the representation invariant.
     */
    private void checkRep() {
        assert vertices != null : "vertices is null";
        assert edges != null : "edges is null";
        assert !vertices.contains(null) : "null vertex";
        
        final Set<List<String>> connected = new HashSet<>();
        for (Edge edge : edges) {
            assert edge != null : "null edge";
            assert vertices.contains(edge.getSource()) : "unknown source: " + edge;
            assert vertices.contains(edge.getTarget()) : "unknown target: " + edge;
            assert edge.getWeight() > 0 : "weight not positive: " + edge;
            assert connected.add(Arrays.asList(edge.getSource(), edge.getTarget()))
                    : "duplicate edge: " + edge;
        }
    }
    
    @Override public boolean add(String vertex) {
        final boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }
    
    /**
     * {@inheritDoc}
     * 
     * @throws IllegalArgumentException if source or target is null, or weight
     *         is negative; the graph is not modified
     */
    @Override public int set(String source, String target, int weight) {
        // created first so that invalid arguments are rejected before any change
        final Edge newEdge = new Edge(source, target, weight);
        
        int previousWeight = 0;
        for (int i = 0; i < edges.size(); i++) {
            if (edges.get(i).connects(source, target)) {
                previousWeight = edges.remove(i).getWeight();
                break; // at most one edge can match
            }
        }
        
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(newEdge);
        }
        checkRep();
        return previousWeight;
    }
    
    @Override public boolean remove(String vertex) {
        final boolean removed = vertices.remove(vertex);
        edges.removeIf(edge -> edge.touches(vertex));
        checkRep();
        return removed;
    }
    
    /**
     * {@inheritDoc}
     * The returned set is an unmodifiable snapshot of the current vertices.
     */
    @Override public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }
    
    /**
     * {@inheritDoc}
     * The returned map is an unmodifiable snapshot.
     */
    @Override public Map<String, Integer> sources(String target) {
        final Map<String, Integer> sources = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getTarget().equals(target)) {
                sources.put(edge.getSource(), edge.getWeight());
            }
        }
        return Collections.unmodifiableMap(sources);
    }
    
    /**
     * {@inheritDoc}
     * The returned map is an unmodifiable snapshot.
     */
    @Override public Map<String, Integer> targets(String source) {
        final Map<String, Integer> targets = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getSource().equals(source)) {
                targets.put(edge.getTarget(), edge.getWeight());
            }
        }
        return Collections.unmodifiableMap(targets);
    }
    
    /**
     * Get a human-readable representation of this graph. The first line is
     * "Vertices: " followed by the labels in alphabetical order, in the form
     * [a, b, c]. The second line is "Edges: " followed by the edges in
     * alphabetical order, in the form [a -> b (5), b -> c (2)].
     * 
     * @return string representation of this graph
     */
    @Override public String toString() {
        final Set<String> sortedEdges = new TreeSet<>();
        for (Edge edge : edges) {
            sortedEdges.add(edge.toString());
        }
        return "Vertices: " + new TreeSet<>(vertices) + "\nEdges: " + sortedEdges;
    }
    
}

/**
 * A weighted directed edge from a source vertex to a target vertex, both
 * labeled with Strings. The source and target may be the same vertex.
 * Immutable.
 * This class is internal to the rep of ConcreteEdgesGraph.
 * 
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Edge {
    
    private final String source;
    private final String target;
    private final int weight;
    
    // Abstraction function:
    //   AF(source, target, weight) = the directed edge from the vertex labeled
    //     source to the vertex labeled target, with the given weight
    // Representation invariant:
    //   - source and target are not null
    //   - weight >= 0
    // Safety from rep exposure:
    //   - all fields are private, final and of immutable types (String, int)
    
    /**
     * Create a new edge.
     * 
     * @param source label of the source vertex
     * @param target label of the target vertex
     * @param weight weight of the edge
     * @throws IllegalArgumentException if source or target is null, or weight
     *         is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must not be negative: " + weight);
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }
    
    /**
     * Check the representation invariant.
     */
    private void checkRep() {
        assert source != null : "source is null";
        assert target != null : "target is null";
        assert weight >= 0 : "negative weight";
    }
    
    /**
     * @return label of the source vertex of this edge
     */
    public String getSource() {
        return source;
    }
    
    /**
     * @return label of the target vertex of this edge
     */
    public String getTarget() {
        return target;
    }
    
    /**
     * @return weight of this edge
     */
    public int getWeight() {
        return weight;
    }
    
    /**
     * Check whether this edge goes from one given vertex to another.
     * 
     * @param from a label
     * @param to a label
     * @return true if and only if this edge's source is from and target is to
     */
    public boolean connects(String from, String to) {
        return source.equals(from) && target.equals(to);
    }
    
    /**
     * Check whether this edge starts or ends at a given vertex.
     * 
     * @param vertex a label
     * @return true if and only if vertex is the source or target of this edge
     */
    public boolean touches(String vertex) {
        return source.equals(vertex) || target.equals(vertex);
    }
    
    /**
     * @return this edge in the form "source -> target (weight)"
     */
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
    
}
