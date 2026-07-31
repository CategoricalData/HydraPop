package net.fortytwo.hydra.hydrapop;

import hydra.core.Literal;
import hydra.core.LiteralType;
import hydra.overlay.java.dsl.LiteralTypes;
import hydra.overlay.java.dsl.Literals;
import hydra.overlay.java.pg.dsl.Graphs;
import hydra.pg.model.Edge;
import hydra.pg.model.EdgeType;
import hydra.pg.model.Graph;
import hydra.pg.model.GraphSchema;
import hydra.pg.model.Vertex;
import hydra.pg.model.VertexType;

import java.util.Arrays;
import java.util.List;

/**
 * Example property graphs for testing.
 *
 * @see <a href="https://tinkerpop.apache.org/javadocs/current/full/org/apache/tinkerpop/gremlin/tinkergraph/structure/TinkerFactory.html">TinkerFactory</a>
 */
public class ExampleGraphs {

    private ExampleGraphs() {
    }

    /**
     * Builds a GraphSchema for the TinkerPop "Modern" graph.
     *
     * @see <a href="https://tinkerpop.apache.org/javadocs/current/full/org/apache/tinkerpop/gremlin/tinkergraph/structure/TinkerFactory.html">TinkerFactory.createModern()</a>
     */
    public static GraphSchema<LiteralType> buildModernGraphSchema() {
        VertexType<LiteralType> personType = Graphs.vertexType("person", LiteralTypes.int32())
                .property("name", LiteralTypes.string(), true)
                .property("age", LiteralTypes.int32(), false)
                .build();

        VertexType<LiteralType> softwareType = Graphs.vertexType("software", LiteralTypes.int32())
                .property("name", LiteralTypes.string(), true)
                .property("lang", LiteralTypes.string(), true)
                .build();

        EdgeType<LiteralType> knowsType = Graphs.edgeType("knows", LiteralTypes.int32(), "person", "person")
                .property("weight", LiteralTypes.float64(), true)
                .build();

        EdgeType<LiteralType> createdType = Graphs.edgeType("created", LiteralTypes.int32(), "person", "software")
                .property("weight", LiteralTypes.float64(), true)
                .build();

        return Graphs.schema(List.of(personType, softwareType), List.of(knowsType, createdType));
    }

    /**
     * Builds the TinkerPop "Modern" graph.
     *
     * @see <a href="https://tinkerpop.apache.org/javadocs/current/full/org/apache/tinkerpop/gremlin/tinkergraph/structure/TinkerFactory.html">TinkerFactory.createModern()</a>
     */
    static Graph<Literal> buildModernGraph() {
        Literal id1 = Literals.int32(1);
        Literal id2 = Literals.int32(2);
        Literal id3 = Literals.int32(3);
        Literal id4 = Literals.int32(4);
        Literal id5 = Literals.int32(5);
        Literal id6 = Literals.int32(6);

        Vertex<Literal> marko = Graphs.vertex("person", id1)
                .property("name", Literals.string("marko"))
                .property("age", Literals.int32(29))
                .build();
        Vertex<Literal> vadas = Graphs.vertex("person", id2)
                .property("name", Literals.string("vadas"))
                .property("age", Literals.int32(27))
                .build();
        Vertex<Literal> lop = Graphs.vertex("software", id3)
                .property("name", Literals.string("lop"))
                .property("lang", Literals.string("java"))
                .build();
        Vertex<Literal> josh = Graphs.vertex("person", id4)
                .property("name", Literals.string("josh"))
                .property("age", Literals.int32(32))
                .build();
        Vertex<Literal> ripple = Graphs.vertex("software", id5)
                .property("name", Literals.string("ripple"))
                .property("lang", Literals.string("java"))
                .build();
        Vertex<Literal> peter = Graphs.vertex("person", id6)
                .property("name", Literals.string("peter"))
                .property("age", Literals.int32(35))
                .build();

        Edge<Literal> knows1 = Graphs.edge("knows", Literals.int32(7), id1, id2)
                .property("weight", Literals.float64(0.5d))
                .build();
        Edge<Literal> knows2 = Graphs.edge("knows", Literals.int32(8), id1, id4)
                .property("weight", Literals.float64(1.0d))
                .build();
        Edge<Literal> created1 = Graphs.edge("created", Literals.int32(9), id1, id3)
                .property("weight", Literals.float64(0.4d))
                .build();
        Edge<Literal> created2 = Graphs.edge("created", Literals.int32(10), id4, id5)
                .property("weight", Literals.float64(1.0d))
                .build();
        Edge<Literal> created3 = Graphs.edge("created", Literals.int32(11), id4, id3)
                .property("weight", Literals.float64(0.4d))
                .build();
        Edge<Literal> created4 = Graphs.edge("created", Literals.int32(12), id6, id3)
                .property("weight", Literals.float64(0.2d))
                .build();

        return Graphs.graph(
                Arrays.asList(marko, vadas, lop, josh, ripple, peter),
                Arrays.asList(knows1, knows2, created1, created2, created3, created4));
    }
}
