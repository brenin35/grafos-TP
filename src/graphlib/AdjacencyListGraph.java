package graphlib;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdjacencyListGraph extends AbstractGraph {

    private final List<Map<Integer, Double>> successors;
    private final List<Map<Integer, Double>> predecessors;
    private int edgeCount;

    public AdjacencyListGraph(int numVertices) {
        super(numVertices);
        this.successors = new ArrayList<>(numVertices);
        this.predecessors = new ArrayList<>(numVertices);
        for (int i = 0; i < numVertices; i++) {
            this.successors.add(new LinkedHashMap<>());
            this.predecessors.add(new LinkedHashMap<>());
        }
        this.edgeCount = 0;
    }

    @Override
    public int getEdgeCount() {
        return edgeCount;
    }

    @Override
    public boolean hasEdge(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        return successors.get(u).containsKey(v);
    }

    @Override
    public void addEdge(int u, int v) {
        validateEndpoints(u, v);
        if (!successors.get(u).containsKey(v)) {
            successors.get(u).put(v, 1.0);
            predecessors.get(v).put(u, 1.0);
            edgeCount++;
        }
    }

    @Override
    public void removeEdge(int u, int v) {
        validateEndpoints(u, v);
        if (successors.get(u).containsKey(v)) {
            successors.get(u).remove(v);
            predecessors.get(v).remove(u);
            edgeCount--;
        }
    }

    @Override
    public void setEdgeWeight(int u, int v, double w) {
        validateEdgeExists(u, v);
        successors.get(u).put(v, w);
        predecessors.get(v).put(u, w);
    }

    @Override
    public double getEdgeWeight(int u, int v) {
        validateEdgeExists(u, v);
        return successors.get(u).get(v);
    }

    @Override
    public List<Integer> getSuccessors(int u) {
        validateVertex(u);
        return new ArrayList<>(successors.get(u).keySet());
    }

    @Override
    public List<Integer> getPredecessors(int u) {
        validateVertex(u);
        return new ArrayList<>(predecessors.get(u).keySet());
    }
}
