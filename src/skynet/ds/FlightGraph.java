package skynet.ds;

import skynet.model.Airport;
import java.util.*;

/**
 * ADT: Weighted Directed Graph using Adjacency List.
 *
 * Formal ADT Specification (Imperative):
 *   Graph = (V, E)
 *   V: set of Airport vertices
 *   E: set of weighted directed edges (Airport src, Airport dst, double weight)
 *
 *   Operations:
 *     addVertex(v: Airport) -> void       [O(1)]
 *     addEdge(u, v: Airport, w: double)   [O(1)]
 *     removeEdge(u, v: Airport)           [O(deg(u))]
 *     getNeighbours(v: Airport)           [O(1)]
 *     contains(v: Airport): boolean       [O(1)]
 *     vertices(): Set<Airport>            [O(1)]
 */
public class FlightGraph {

    /** A single directed edge in the graph */
    public static class Edge {
        public final Airport destination;
        public final double  weight;      // e.g. cost in USD
        public final String  flightNumber;

        public Edge(Airport destination, double weight, String flightNumber) {
            this.destination  = destination;
            this.weight       = weight;
            this.flightNumber = flightNumber;
        }

        @Override
        public String toString() {
            return String.format("->%s (%.0f) [%s]",
                    destination.getCode(), weight, flightNumber);
        }
    }

    // Adjacency list: Airport -> list of outgoing edges
    private final Map<Airport, List<Edge>> adjList;
    // Fast lookup by IATA code
    private final Map<String, Airport>     airportIndex;

    public FlightGraph() {
        adjList      = new LinkedHashMap<>();
        airportIndex = new LinkedHashMap<>();
    }

    // ── Vertex operations ───────────────────────────────────────────────────

    public void addVertex(Airport airport) {
        if (!adjList.containsKey(airport)) {
            adjList.put(airport, new ArrayList<>());
            airportIndex.put(airport.getCode(), airport);
        }
    }

    public boolean containsVertex(Airport airport) {
        return adjList.containsKey(airport);
    }

    public Set<Airport> getVertices() {
        return Collections.unmodifiableSet(adjList.keySet());
    }

    public Airport getAirportByCode(String code) {
        return airportIndex.get(code);
    }

    // ── Edge operations ──────────────────────────────────────────────────────

    public void addEdge(Airport src, Airport dst, double weight, String flightNo) {
        addVertex(src);
        addVertex(dst);
        adjList.get(src).add(new Edge(dst, weight, flightNo));
    }

    public void removeEdge(Airport src, Airport dst) {
        List<Edge> edges = adjList.get(src);
        if (edges != null) {
            edges.removeIf(e -> e.destination.equals(dst));
        }
    }

    public List<Edge> getNeighbours(Airport airport) {
        return adjList.getOrDefault(airport, Collections.emptyList());
    }

    public int vertexCount() { return adjList.size(); }

    public int edgeCount() {
        return adjList.values().stream().mapToInt(List::size).sum();
    }

    /** Returns all undirected edges (each once) for MST algorithms. */
    public List<int[]> getAllEdgesAsIndices() {
        List<Airport> vList = new ArrayList<>(adjList.keySet());
        List<int[]> result  = new ArrayList<>();
        for (int i = 0; i < vList.size(); i++) {
            Airport src = vList.get(i);
            for (Edge e : adjList.get(src)) {
                int j = vList.indexOf(e.destination);
                result.add(new int[]{ i, j, (int) e.weight });
            }
        }
        return result;
    }

    public List<Airport> getVertexList() {
        return new ArrayList<>(adjList.keySet());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("FlightGraph {\n");
        for (Map.Entry<Airport, List<Edge>> entry : adjList.entrySet()) {
            sb.append("  ").append(entry.getKey().getCode()).append(": ");
            sb.append(entry.getValue()).append("\n");
        }
        sb.append("}");
        return sb.toString();
    }
}
