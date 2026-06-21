import graphlib.AbstractGraph;
import graphlib.AdjacencyListGraph;
import graphlib.AdjacencyMatrixGraph;
import java.util.Random;
import java.util.Scanner;

public class Demonstracao {

    private static final Scanner in = new Scanner(System.in);
    private static final Random random = new Random();

    public static void main(String[] args) {
        System.out.println("=== Biblioteca de Grafos - Demonstracao ===");
        System.out.println("Escolha o modo:");
        System.out.println("  1 - Interativo");
        System.out.println("  2 - Geracao aleatoria");
        int mode = readInt("Opcao: ");
        System.out.println();

        switch (mode) {
            case 1 -> interactiveMode();
            case 2 -> randomMode();
            default -> interactiveMode();
        }

        System.out.println("Encerrado.");
    }

    private static void interactiveMode() {
        AbstractGraph graph = createGraph();
        boolean running = true;
        while (running) {
            printMenu();
            int option = readInt("Opcao: ");
            System.out.println();
            try {
                running = handle(option, graph);
            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private static void randomMode() {
        System.out.println("Escolha a representacao do grafo:");
        System.out.println("  1 - Matriz de adjacencia");
        System.out.println("  2 - Lista de adjacencia");
        int rep = readInt("Opcao: ");
        int n = readInt("Numero de vertices: ");
        int maxEdges = n * (n - 1);
        int e = readInt("Numero de arestas (0 a " + maxEdges + "): ");
        e = Math.max(0, Math.min(e, maxEdges));

        AbstractGraph graph = (rep == 2)
                ? new AdjacencyListGraph(n)
                : new AdjacencyMatrixGraph(n);

        for (int v = 0; v < n; v++) {
            graph.setVertexWeight(v, randomWeight());
        }

        int added = 0;
        while (added < e) {
            int u = random.nextInt(n);
            int v = random.nextInt(n);
            if (u != v && !graph.hasEdge(u, v)) {
                graph.addEdge(u, v);
                graph.setEdgeWeight(u, v, randomWeight());
                added++;
            }
        }

        System.out.println();
        summary(graph);
        System.out.println("Grafo vazio? " + graph.isEmptyGraph());
        System.out.println("Grafo completo? " + graph.isCompleteGraph());
        System.out.println("Grafo conectado? " + graph.isConnected());

        String path = graph.getClass().getSimpleName() + "-aleatorio.gexf";
        graph.exportToGEPHI(path);
        System.out.println("Grafo exportado para " + path);
        System.out.println();
    }

    private static double randomWeight() {
        return random.nextInt(10) + 1;
    }

    private static AbstractGraph createGraph() {
        System.out.println("Escolha a representacao do grafo:");
        System.out.println("  1 - Matriz de adjacencia");
        System.out.println("  2 - Lista de adjacencia");
        int rep = readInt("Opcao: ");
        int n = readInt("Numero de vertices: ");
        AbstractGraph graph = (rep == 2)
                ? new AdjacencyListGraph(n)
                : new AdjacencyMatrixGraph(n);
        System.out.println("Grafo criado com " + graph.getVertexCount() + " vertices.");
        System.out.println();
        return graph;
    }

    private static void printMenu() {
        System.out.println("---------------------------------------");
        System.out.println(" 1 - Inserir aresta");
        System.out.println(" 2 - Remover aresta");
        System.out.println(" 3 - Consultar sucessores e predecessores");
        System.out.println(" 4 - Grau de entrada e de saida");
        System.out.println(" 5 - Definir/consultar peso de vertice");
        System.out.println(" 6 - Definir/consultar peso de aresta");
        System.out.println(" 7 - Verificar se o grafo e vazio");
        System.out.println(" 8 - Verificar se o grafo e completo");
        System.out.println(" 9 - Verificar se o grafo e conectado");
        System.out.println("10 - Exportar para o Gephi");
        System.out.println("11 - Mostrar resumo do grafo");
        System.out.println(" 0 - Sair");
        System.out.println("---------------------------------------");
    }

    private static boolean handle(int option, AbstractGraph graph) {
        switch (option) {
            case 1 -> insertEdge(graph);
            case 2 -> removeEdge(graph);
            case 3 -> queryNeighbors(graph);
            case 4 -> queryDegrees(graph);
            case 5 -> vertexWeight(graph);
            case 6 -> edgeWeight(graph);
            case 7 -> System.out.println("Grafo vazio? " + graph.isEmptyGraph());
            case 8 -> System.out.println("Grafo completo? " + graph.isCompleteGraph());
            case 9 -> System.out.println("Grafo conectado? " + graph.isConnected());
            case 10 -> exportGraph(graph);
            case 11 -> summary(graph);
            case 0 -> {
                return false;
            }
            default -> System.out.println("Opcao invalida.");
        }
        return true;
    }

    private static void insertEdge(AbstractGraph graph) {
        int u = readInt("Origem (u): ");
        int v = readInt("Destino (v): ");
        graph.addEdge(u, v);
        System.out.println("Aresta (" + u + ", " + v + ") adicionada. Total: " + graph.getEdgeCount());
    }

    private static void removeEdge(AbstractGraph graph) {
        int u = readInt("Origem (u): ");
        int v = readInt("Destino (v): ");
        graph.removeEdge(u, v);
        System.out.println("Aresta (" + u + ", " + v + ") removida. Total: " + graph.getEdgeCount());
    }

    private static void queryNeighbors(AbstractGraph graph) {
        int v = readInt("Vertice: ");
        System.out.println("Sucessores de " + v + ": " + graph.getSuccessors(v));
        System.out.println("Predecessores de " + v + ": " + graph.getPredecessors(v));
    }

    private static void queryDegrees(AbstractGraph graph) {
        int v = readInt("Vertice: ");
        System.out.println("Grau de entrada de " + v + ": " + graph.getVertexInDegree(v));
        System.out.println("Grau de saida de " + v + ": " + graph.getVertexOutDegree(v));
    }

    private static void vertexWeight(AbstractGraph graph) {
        int v = readInt("Vertice: ");
        System.out.println("Peso atual: " + graph.getVertexWeight(v));
        if (readYesNo("Definir novo peso? (s/n): ")) {
            double w = readDouble("Novo peso: ");
            graph.setVertexWeight(v, w);
            System.out.println("Peso do vertice " + v + " atualizado para " + graph.getVertexWeight(v));
        }
    }

    private static void edgeWeight(AbstractGraph graph) {
        int u = readInt("Origem (u): ");
        int v = readInt("Destino (v): ");
        System.out.println("Peso atual da aresta (" + u + ", " + v + "): " + graph.getEdgeWeight(u, v));
        if (readYesNo("Definir novo peso? (s/n): ")) {
            double w = readDouble("Novo peso: ");
            graph.setEdgeWeight(u, v, w);
            System.out.println("Peso da aresta (" + u + ", " + v + ") atualizado para " + graph.getEdgeWeight(u, v));
        }
    }

    private static void exportGraph(AbstractGraph graph) {
        String path = readLine("Caminho do arquivo (ex: grafo.gexf): ");
        graph.exportToGEPHI(path);
        System.out.println("Grafo exportado para " + path);
    }

    private static void summary(AbstractGraph graph) {
        System.out.println("Vertices: " + graph.getVertexCount());
        System.out.println("Arestas: " + graph.getEdgeCount());
        for (int v = 0; v < graph.getVertexCount(); v++) {
            System.out.println("  " + v + " -> " + graph.getSuccessors(v));
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Digite um numero inteiro valido.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Digite um numero valido.");
            }
        }
    }

    private static boolean readYesNo(String prompt) {
        System.out.print(prompt);
        String line = in.nextLine().trim().toLowerCase();
        return line.startsWith("s") || line.startsWith("y");
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }
}
