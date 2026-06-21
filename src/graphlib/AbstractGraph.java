package graphlib;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public abstract class AbstractGraph {

    protected final int numVertices;
    protected final double[] vertexWeights;

    protected AbstractGraph(int numVertices) {
        if (numVertices < 0) {
            throw new IllegalArgumentException("Quantidade de vertices não deve ser negativa");
        }
        this.numVertices = numVertices;
        this.vertexWeights = new double[numVertices];
    }

    public abstract int getEdgeCount();

    public abstract boolean hasEdge(int u, int v);

    public abstract void addEdge(int u, int v);

    public abstract void removeEdge(int u, int v);

    public abstract void setEdgeWeight(int u, int v, double w);

    public abstract double getEdgeWeight(int u, int v);

    public abstract List<Integer> getSuccessors(int u);

    public abstract List<Integer> getPredecessors(int u);

    public int getVertexCount() {
        return numVertices;
    }

    public boolean isSuccessor(int u, int v) {
        return hasEdge(u, v);
    }

    public boolean isPredecessor(int u, int v) {
        return hasEdge(u, v);
    }

    public boolean isDivergent(int u1, int v1, int u2, int v2) {
        validateEdgeExists(u1, v1);
        validateEdgeExists(u2, v2);
        return u1 == u2;
    }

    public boolean isConvergent(int u1, int v1, int u2, int v2) {
        validateEdgeExists(u1, v1);
        validateEdgeExists(u2, v2);
        return v1 == v2;
    }

    public boolean isIncident(int u, int v, int x) {
        validateEdgeExists(u, v);
        validateVertex(x);
        return x == u || x == v;
    }

    public int getVertexInDegree(int u) {
        return getPredecessors(u).size();
    }

    public int getVertexOutDegree(int u) {
        return getSuccessors(u).size();
    }

    public void setVertexWeight(int v, double w) {
        validateVertex(v);
        vertexWeights[v] = w;
    }

    public double getVertexWeight(int v) {
        validateVertex(v);
        return vertexWeights[v];
    }

    public boolean isEmptyGraph() {
        return getEdgeCount() == 0;
    }

    public boolean isCompleteGraph() {
        long possible = (long) numVertices * (numVertices - 1);
        return getEdgeCount() == possible;
    }

    public boolean isConnected() {
        if (numVertices == 0) {
            return true;
        }
        boolean[] visited = new boolean[numVertices];
        Deque<Integer> queue = new ArrayDeque<>();
        queue.add(0);
        visited[0] = true;
        int count = 1;
        while (!queue.isEmpty()) {
            int current = queue.poll();
            List<Integer> neighbors = new ArrayList<>();
            neighbors.addAll(getSuccessors(current));
            neighbors.addAll(getPredecessors(current));
            for (int next : neighbors) {
                if (!visited[next]) {
                    visited[next] = true;
                    count++;
                    queue.add(next);
                }
            }
        }
        return count == numVertices;
    }

    protected void validateVertex(int v) {
        if (v < 0 || v >= numVertices) {
            throw new IndexOutOfBoundsException("Vértice inválido: " + v);
        }
    }

    protected void validateEndpoints(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        if (u == v) {
            throw new IllegalArgumentException("Não são permitidos loops: (" + u + ", " + v + ")");
        }
    }


    protected void validateEdgeExists(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        if (!hasEdge(u, v)) {
            throw new IllegalStateException("Aresta não existe: (" + u + ", " + v + ")");
        }
    }

    public void exportToGEPHI(String path) {
        try (Writer writer = Files.newBufferedWriter(Paths.get(path), StandardCharsets.UTF_8)) {
            writeGexf(writer);
        } catch (IOException e) {
            throw new RuntimeException("Falha ao exportar grafo " + path, e);
        }
    }

    private void writeGexf(Writer writer) throws IOException {
        writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        writer.write("<gexf xmlns=\"http://gexf.net/1.2\" version=\"1.2\">\n");
        writer.write("<graph mode=\"static\" defaultedgetype=\"directed\">\n");
        writer.write("<nodes>\n");
        for (int v = 0; v < numVertices; v++) {
            writer.write("<node id=\"" + v + "\" label=\"" + v
                    + "\" weight=\"" + vertexWeights[v] + "\" />\n");
        }
        writer.write("</nodes>\n");
        writer.write("<edges>\n");
        int edgeId = 0;
        for (int u = 0; u < numVertices; u++) {
            for (int v : getSuccessors(u)) {
                writer.write("<edge id=\"" + edgeId + "\" source=\"" + u
                        + "\" target=\"" + v + "\" weight=\"" + getEdgeWeight(u, v) + "\" />\n");
                edgeId++;
            }
        }
        writer.write("</edges>\n");
        writer.write("</graph>\n");
        writer.write("</gexf>\n");
    }
}
