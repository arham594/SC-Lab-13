/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 * 
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {
    
    // Testing strategy
    //
    //   add(vertex)
    //     vertex: not in graph, already in graph, already in graph with edges
    //     graph:  empty, non-empty
    //   set(source, target, weight)
    //     weight:   0, 1, > 1
    //     edge:     does not exist, exists, only the reverse edge exists
    //     vertices: both in graph, only source, only target, neither
    //     source and target: different, the same (self-loop)
    //   remove(vertex)
    //     vertex: not in graph, in graph
    //     edges at vertex: none, incoming, outgoing, self-loop;
    //                      edges between other vertices are kept
    //   vertices()
    //     number of vertices: 0, 1, > 1
    //   sources(target), targets(source)
    //     vertex: not in graph, in graph
    //     number of sources / targets: 0, 1, > 1
    //
    //   Mutators are observed with vertices(), sources() and targets().
    
    /**
     * Overridden by implementation-specific test classes.
     * 
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    // creating a new graph
    
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }
    
    // add()
    
    @Test
    public void testAddNewVertexToEmptyGraph() {
        Graph<String> graph = emptyInstance();
        assertTrue("expected vertex to be added", graph.add("a"));
        assertEquals(Collections.singleton("a"), graph.vertices());
    }
    
    @Test
    public void testAddSeveralVertices() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("a"));
        assertTrue(graph.add("b"));
        assertTrue(graph.add("c"));
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), graph.vertices());
    }
    
    @Test
    public void testAddDuplicateVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertFalse("expected duplicate to be rejected", graph.add("a"));
        assertEquals(Collections.singleton("a"), graph.vertices());
    }
    
    @Test
    public void testAddDuplicateVertexKeepsEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 4);
        assertFalse("expected duplicate to be rejected", graph.add("a"));
        assertEquals(Collections.singletonMap("b", 4), graph.targets("a"));
    }
    
    // set()
    
    @Test
    public void testSetNewEdgeBothVerticesExist() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        assertEquals("expected no previous weight", 0, graph.set("a", "b", 1));
        assertEquals(Collections.singletonMap("b", 1), graph.targets("a"));
        assertEquals(Collections.singletonMap("a", 1), graph.sources("b"));
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
    }
    
    @Test
    public void testSetNewEdgeAddsBothVertices() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "b", 5));
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
        assertEquals(Collections.singletonMap("b", 5), graph.targets("a"));
    }
    
    @Test
    public void testSetNewEdgeAddsMissingTarget() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.set("a", "b", 5);
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
    }
    
    @Test
    public void testSetNewEdgeAddsMissingSource() {
        Graph<String> graph = emptyInstance();
        graph.add("b");
        graph.set("a", "b", 5);
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
    }
    
    @Test
    public void testSetUpdatesExistingEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        assertEquals("expected previous weight", 5, graph.set("a", "b", 8));
        assertEquals(Collections.singletonMap("b", 8), graph.targets("a"));
        assertEquals(Collections.singletonMap("a", 8), graph.sources("b"));
    }
    
    @Test
    public void testSetZeroRemovesEdgeAndKeepsVertices() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        assertEquals("expected previous weight", 5, graph.set("a", "b", 0));
        assertEquals(Collections.emptyMap(), graph.targets("a"));
        assertEquals(Collections.emptyMap(), graph.sources("b"));
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), graph.vertices());
    }
    
    @Test
    public void testSetZeroWithNoEdgeDoesNotAddVertices() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "b", 0));
        assertEquals(Collections.emptySet(), graph.vertices());
    }
    
    @Test
    public void testSetReverseEdgeIsIndependent() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 2);
        assertEquals("expected no previous weight", 0, graph.set("b", "a", 7));
        assertEquals(Collections.singletonMap("b", 2), graph.targets("a"));
        assertEquals(Collections.singletonMap("a", 7), graph.targets("b"));
    }
    
    @Test
    public void testSetSelfLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "a", 3));
        assertEquals(Collections.singleton("a"), graph.vertices());
        assertEquals(Collections.singletonMap("a", 3), graph.targets("a"));
        assertEquals(Collections.singletonMap("a", 3), graph.sources("a"));
    }
    
    // remove()
    
    @Test
    public void testRemoveMissingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertFalse("expected nothing to be removed", graph.remove("b"));
        assertEquals(Collections.singleton("a"), graph.vertices());
    }
    
    @Test
    public void testRemoveVertexWithoutEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertTrue("expected vertex to be removed", graph.remove("a"));
        assertEquals(Collections.emptySet(), graph.vertices());
    }
    
    @Test
    public void testRemoveVertexRemovesItsEdgesOnly() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1); // incoming to b
        graph.set("b", "c", 2); // outgoing from b
        graph.set("b", "b", 3); // self-loop on b
        graph.set("a", "c", 4); // not connected to b
        
        assertTrue(graph.remove("b"));
        
        assertEquals(new HashSet<>(Arrays.asList("a", "c")), graph.vertices());
        assertEquals(Collections.singletonMap("c", 4), graph.targets("a"));
        assertEquals(Collections.singletonMap("a", 4), graph.sources("c"));
        assertEquals(Collections.emptyMap(), graph.targets("b"));
        assertEquals(Collections.emptyMap(), graph.sources("b"));
    }
    
    // sources() and targets()
    
    @Test
    public void testSourcesAndTargetsOfMissingVertex() {
        Graph<String> graph = emptyInstance();
        assertEquals(Collections.emptyMap(), graph.sources("a"));
        assertEquals(Collections.emptyMap(), graph.targets("a"));
    }
    
    @Test
    public void testSourcesAndTargetsOfVertexWithoutEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertEquals(Collections.emptyMap(), graph.sources("a"));
        assertEquals(Collections.emptyMap(), graph.targets("a"));
    }
    
    @Test
    public void testMultipleSources() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "c", 1);
        graph.set("b", "c", 2);
        graph.set("c", "d", 3);
        
        Map<String, Integer> expected = new HashMap<>();
        expected.put("a", 1);
        expected.put("b", 2);
        assertEquals(expected, graph.sources("c"));
    }
    
    @Test
    public void testMultipleTargets() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.set("a", "c", 2);
        graph.set("d", "a", 3);
        
        Map<String, Integer> expected = new HashMap<>();
        expected.put("b", 1);
        expected.put("c", 2);
        assertEquals(expected, graph.targets("a"));
    }
    
}
