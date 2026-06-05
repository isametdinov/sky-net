package skynet.algorithms;

import skynet.ds.FlightGraph;
import skynet.model.Airport;

import java.util.*;

/**
 * Kruskal's Algorithm — Minimum Spanning Tree for backup communication network.
 *
 * Connects all airports with the lowest possible total infrastructure cost.
 *
 * Time Complexity:  O(E log E)  (sorting edges dominates)
 * Space Complexity: O(V)
 *
 * Uses Union-Find (Disjoint Set Union) for cycle detection.
 */
public class Kruskal {

    public static class MSTEdge {
        public final Airport from;
        public final Airport to;
        public final double  weight;

        MSTEdge(Airport from, Airport to, double weight) {
            this.from   = from;
            this.to     = to;
            this.weight = weight;
        }

        @Override
        public String toString() {
            return String.format("%s ↔ %s  cost: $%.0f",
                    from.getCode(), to.getCode(), weight);
        }
    }

    // ── Union-Find ────────────────────────────────────────────────────────────

    private static class DSU {
        private final Map<Airport, Airport> parent = new HashMap<>();
        private final Map<Airport, Integer> rank   = new HashMap<>();

        void makeSet(Airport a) {
            parent.put(a, a);
            rank.put(a, 0);
        }

        Airport find(Airport a) {
            if (!parent.get(a).equals(a))
                parent.put(a, find(parent.get(a))); // path compression
            return parent.get(a);
        }

        boolean union(Airport a, Airport b) {
            Airport ra = find(a), rb = find(b);
            if (ra.equals(rb)) return false; // cycle
            if (rank.get(ra) < rank.get(rb)) parent.put(ra, rb);
            else if (rank.get(ra) > rank.get(rb)) parent.put(rb, ra);
            else { parent.put(rb, ra); rank.put(ra, rank.get(ra) + 1); }
            return true;
        }
    }

    // ── Main algorithm ────────────────────────────────────────────────────────

    public static class Result {
        public final List<MSTEdge> edges;
        public final double        totalCost;
        public final boolean       isConnected;

        Result(List<MSTEdge> edges, double totalCost, boolean isConnected) {
            this.edges       = edges;
            this.totalCost   = totalCost;
            this.isConnected = isConnected;
        }
    }

    /**
     * Build the MST using all edges in the graph (treated as undirected).
     */
    public static Result run(FlightGraph graph) {
        List<Airport>      vertices = graph.getVertexList();
        int                n        = vertices.size();

        if (n == 0) return new Result(Collections.emptyList(), 0, true);

        // Collect all edges (undirected: include both directions but deduplicate)
        List<MSTEdge> allEdges = new ArrayList<>();
        Set<String>   seen     = new HashSet<>();

        for (Airport src : vertices) {
            for (FlightGraph.Edge e : graph.getNeighbours(src)) {
                String key1 = src.getCode() + "-" + e.destination.getCode();
                String key2 = e.destination.getCode() + "-" + src.getCode();
                if (!seen.contains(key1) && !seen.contains(key2)) {
                    allEdges.add(new MSTEdge(src, e.destination, e.weight));
                    seen.add(key1);
                }
            }
        }

        // Sort edges by weight ascending
        allEdges.sort(Comparator.comparingDouble(e -> e.weight));

        // Kruskal's main loop
        DSU          dsu      = new DSU();
        for (Airport a : vertices) dsu.makeSet(a);

        List<MSTEdge> mst       = new ArrayList<>();
        double        totalCost = 0;

        for (MSTEdge edge : allEdges) {
            if (dsu.union(edge.from, edge.to)) {
                mst.add(edge);
                totalCost += edge.weight;
                if (mst.size() == n - 1) break; // MST complete
            }
        }

        boolean connected = (mst.size() == n - 1);
        return new Result(mst, totalCost, connected);
    }

    /** Pretty-print MST result. */
    public static String format(Result r, int vertexCount) {
        if (!r.isConnected) {
            return "⚠ Graph is disconnected — MST cannot span all airports.";
        }
        StringBuilder sb = new StringBuilder("Minimum Spanning Tree (Backup Network):\n");
        for (MSTEdge e : r.edges) sb.append("  ").append(e).append("\n");
        sb.append(String.format("  Total infrastructure cost: $%.0f  |  Edges: %d",
                r.totalCost, r.edges.size()));
        return sb.toString();
    }
}
