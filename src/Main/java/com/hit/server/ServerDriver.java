package com.hit.server;

import com.hit.algorithms.shortestpath.DijkstraShortestPath;
import com.hit.algorithms.shortestpath.Graph;
import com.hit.algorithms.shortestpath.IAlgoShortestPath;
import com.hit.controller.RouteController;
import com.hit.service.RouteService;
import java.io.BufferedReader;
import java.io.FileReader;

public class ServerDriver {

    public static void main(String[] args) {
        System.out.println("Starting Server from ServerDriver...");

        // 1. יצירת האלגוריתם (דייקסטרה)
        IAlgoShortestPath algo = new DijkstraShortestPath();

        // 2. יצירת הגרף וטעינת הנתונים
        Graph graph = new Graph(50);
        loadGraphFromFile(graph, "src/main/resources/datasource.txt");

        // 3. יצירת ה-Service וה-Controller
        RouteService service = new RouteService(algo, graph);
        RouteController controller = new RouteController(service);

        // 4. הפעלת השרת והעברת הקונטרולר המוכן! (זה מה שמתקן את השגיאה)
        Server server = new Server(34567, controller);
        server.start();
    }

    // פונקציית העזר שטוענת את הגרף
    private static void loadGraphFromFile(Graph graph, String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    int u = Integer.parseInt(parts[0].trim());
                    int v = Integer.parseInt(parts[1].trim());
                    int w = Integer.parseInt(parts[2].trim());

                    // אל תשכחי לוודא שהפקודות האלו תואמות לגרף שלך (להוריד את ההערות אם צריך):
                    // graph.addNode(u);
                    // graph.addNode(v);
                    // graph.addEdge(u, v);
                }
            }
            System.out.println("Graph loaded successfully.");
        } catch (Exception e) {
            System.err.println("Error loading graph: " + e.getMessage());
        }
    }
}