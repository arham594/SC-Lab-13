/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 * 
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 * 
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {
    
    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }
    
    /*
     * Testing ConcreteEdgesGraph...
     */
    
    // Testing strategy for ConcreteEdgesGraph.toString()
    //   graph: empty, vertices but no edges, several edges
    
    @Test
    public void testToStringEmptyGraph() {
        assertEquals("Vertices: []\nEdges: []", emptyInstance().toString());
    }
    
    @Test
    public void testToStringVerticesOnly() {
        Graph<String> graph = emptyInstance();
        graph.add("b");
        graph.add("a");
        assertEquals("Vertices: [a, b]\nEdges: []", graph.toString());
    }
    
    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("b", "c", 2);
        graph.set("a", "b", 5);
        assertEquals("Vertices: [a, b, c]\nEdges: [a -> b (5), b -> c (2)]",
                graph.toString());
    }
    
    // Testing strategy for behavior that ConcreteEdgesGraph adds to the Graph spec
    //   vertices(), sources(), targets(): result cannot be modified
    //   set(): negative weight is rejected and the graph is unchanged
    
    @Test(expected=UnsupportedOperationException.class)
    public void testVerticesUnmodifiable() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.vertices().add("b");
    }
    
    @Test(expected=UnsupportedOperationException.class)
    public void testSourcesUnmodifiable() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.sources("b").put("c", 2);
    }
    
    @Test(expected=UnsupportedOperationException.class)
    public void testTargetsUnmodifiable() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.targets("a").put("c", 2);
    }
    
    @Test
    public void testSetNegativeWeightRejected() {
        Graph<String> graph = emptyInstance();
        try {
            graph.set("a", "b", -1);
            fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals(Collections.emptySet(), graph.vertices());
        }
    }
    
    /*
     * Testing Edge...
     */
    
    // Testing strategy for Edge
    //   constructor
    //     source, target: valid, null
    //     weight: negative, 0, > 0
    //   getSource(), getTarget(), getWeight(): return the constructor arguments
    //   connects(from, to): both match, only one matches, reversed
    //   touches(vertex): source, target, neither
    //   toString(): format "source -> target (weight)"
    
    @Test
    public void testEdgeGetters() {
        Edge edge = new Edge("a", "b", 5);
        assertEquals("a", edge.getSource());
        assertEquals("b", edge.getTarget());
        assertEquals(5, edge.getWeight());
    }
    
    @Test
    public void testEdgeZeroWeightAllowed() {
        assertEquals(0, new Edge("a", "b", 0).getWeight());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("a", "b", -1);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "b", 1);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("a", null, 1);
    }
    
    @Test
    public void testEdgeConnects() {
        Edge edge = new Edge("a", "b", 5);
        assertTrue(edge.connects("a", "b"));
        assertFalse(edge.connects("b", "a"));
        assertFalse(edge.connects("a", "c"));
        assertFalse(edge.connects("c", "b"));
    }
    
    @Test
    public void testEdgeTouches() {
        Edge edge = new Edge("a", "b", 5);
        assertTrue(edge.touches("a"));
        assertTrue(edge.touches("b"));
        assertFalse(edge.touches("c"));
    }
    
    @Test
    public void testEdgeToString() {
        assertEquals("a -> b (5)", new Edge("a", "b", 5).toString());
    }
    
}
