package graphlib;

import java.util.ArrayList;
import java.util.List;

public class AdjacencyMatrixGraph extends AbstractGraph {

    private final boolean[][] adjacency;
    private final double[][] weights;
    private int edgeCount;

    public AdjacencyMatrixGraph(int numVertices) {
        super(numVertices);
        this.adjacency = new boolean[numVertices][numVertices];
        this.weights = new double[numVertices][numVertices];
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
        return adjacency[u][v];
    }

    @Override
    public void addEdge(int u, int v) {
        validateEndpoints(u, v);
        if (!adjacency[u][v]) {
            adjacency[u][v] = true;
            weights[u][v] = 1.0;
            edgeCount++;
        }
    }

    @Override
    public void removeEdge(int u, int v) {
        validateEndpoints(u, v);
        if (adjacency[u][v]) {
            adjacency[u][v] = false;
            weights[u][v] = 0.0;
            edgeCount--;
        }
    }

    @Override
    public void setEdgeWeight(int u, int v, double w) {
        validateEdgeExists(u, v);
        weights[u][v] = w;
    }

    @Override
    public double getEdgeWeight(int u, int v) {
        validateEdgeExists(u, v);
        return weights[u][v];
    }

    @Override
    public List<Integer> getSuccessors(int u) {
        validateVertex(u);
        List<Integer> result = new ArrayList<>();
        for (int v = 0; v < numVertices; v++) {
            if (adjacency[u][v]) {
                result.add(v);
            }
        }
        return result;
    }

    @Override
    public List<Integer> getPredecessors(int u) {
        validateVertex(u);
        List<Integer> result = new ArrayList<>();
        for (int v = 0; v < numVertices; v++) {
            if (adjacency[v][u]) {
                result.add(v);
            }
        }
        return result;
    }
}
