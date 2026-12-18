/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 * 
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 * 
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {
    
    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }
    
    /*
     * Testing ConcreteVerticesGraph...
     */
    
    // Testing strategy for ConcreteVerticesGraph.toString()
    //   graph: empty, vertices but no edges, several edges
    
    @Test
    public void testToStringEmptyGraph() {
        assertEquals("(empty graph)", emptyInstance().toString());
    }
    
    @Test
    public void testToStringVerticesOnly() {
        Graph<String> graph = emptyInstance();
        graph.add("b");
        graph.add("a");
        assertEquals("a -> {}\nb -> {}", graph.toString());
    }
    
    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "c", 2);
        graph.set("a", "b", 5);
        assertEquals("a -> {b=5, c=2}\nb -> {}\nc -> {}", graph.toString());
    }
    
    // Testing strategy for behavior that ConcreteVerticesGraph adds to the Graph spec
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
     * Testing Vertex...
     */
    
    // Testing strategy for Vertex
    //   constructor: label valid, null
    //   getLabel(): returns the constructor argument
    //   getTargets(): 0, 1, > 1 edges; result cannot be modified
    //   getWeightTo(target): edge exists, does not exist
    //   setTarget(target, weight)
    //     weight: negative, 0, > 0
    //     target: null, edge does not exist, edge exists
    //   toString(): 0, > 1 edges
    
    @Test
    public void testVertexNew() {
        Vertex vertex = new Vertex("a");
        assertEquals("a", vertex.getLabel());
        assertEquals(Collections.emptyMap(), vertex.getTargets());
        assertEquals(0, vertex.getWeightTo("b"));
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }
    
    @Test
    public void testVertexSetTargetAddsEdge() {
        Vertex vertex = new Vertex("a");
        assertEquals(0, vertex.setTarget("b", 5));
        assertEquals(5, vertex.getWeightTo("b"));
        assertEquals(Collections.singletonMap("b", 5), vertex.getTargets());
    }
    
    @Test
    public void testVertexSetTargetUpdatesEdge() {
        Vertex vertex = new Vertex("a");
        vertex.setTarget("b", 5);
        assertEquals(5, vertex.setTarget("b", 8));
        assertEquals(8, vertex.getWeightTo("b"));
    }
    
    @Test
    public void testVertexSetTargetZeroRemovesEdge() {
        Vertex vertex = new Vertex("a");
        vertex.setTarget("b", 5);
        assertEquals(5, vertex.setTarget("b", 0));
        assertEquals(0, vertex.setTarget("b", 0)); // already gone
        assertEquals(Collections.emptyMap(), vertex.getTargets());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVertexSetTargetNegativeWeight() {
        new Vertex("a").setTarget("b", -1);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVertexSetTargetNull() {
        new Vertex("a").setTarget(null, 1);
    }
    
    @Test(expected=UnsupportedOperationException.class)
    public void testVertexGetTargetsUnmodifiable() {
        new Vertex("a").getTargets().put("b", 1);
    }
    
    @Test
    public void testVertexToString() {
        Vertex vertex = new Vertex("a");
        assertEquals("a -> {}", vertex.toString());
        vertex.setTarget("c", 2);
        vertex.setTarget("b", 5);
        assertEquals("a -> {b=5, c=2}", vertex.toString());
    }
    
}
