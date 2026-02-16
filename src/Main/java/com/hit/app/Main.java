package com.hit.app;

import com.hit.algorithms.shortestpath.DijkstraShortestPath;
import com.hit.algorithms.shortestpath.Graph;
import com.hit.algorithms.shortestpath.IAlgoShortestPath;
import com.hit.controller.RouteController;
import com.hit.service.RouteService;
import com.hit.server.Server;
import java.io.BufferedReader;
import java.io.FileReader;

public class Main {

    public static void main(String[] args) {
        System.out.println("Starting RouteMaster System...");

        // 1. יצירת האלגוריתם (עכשיו באמת משתמשים בו!)
        IAlgoShortestPath algo = new DijkstraShortestPath();

        // 2. יצירת הגרף וטעינת נתונים
        Graph graph = new Graph(50);
        loadGraphFromFile(graph, "src/main/resources/datasource.txt");

        // 3. יצירת ה-Service וה-Controller
        RouteService service = new RouteService(algo, graph);
        RouteController controller = new RouteController(service);

        // 4. יצירת השרת - אנחנו מעבירים לו את הקונטרולר המוכן!
        Server server = new Server(34567, controller);
        server.start();
    }

    private static void loadGraphFromFile(Graph graph, String filePath) {
        java.io.File file = new java.io.File(filePath);
        System.out.println("DEBUG: Looking for file at: " + file.getAbsolutePath()); // בודק איפה המחשב מחפש את הקובץ

        if (!file.exists()) {
            System.err.println("ERROR: The file datasource.txt was NOT FOUND at this path!");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length == 3) {
                    int u = Integer.parseInt(parts[0].trim());
                    int v = Integer.parseInt(parts[1].trim());
                    int w = Integer.parseInt(parts[2].trim());

                    // הדפסה לביקורת - לראות שזה באמת קורא
                    System.out.println("DEBUG: Adding edge: " + u + " -> " + v + " (weight: " + w + ")");

                    graph.addEdge(u, v, w);
                    graph.addEdge(v, u, w); // דו-כיווני
                    count++;
                }
            }
            System.out.println("SUCCESS: Total edges loaded: " + count);
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR while loading graph: " + e.getMessage());
            e.printStackTrace();
        }
    }
}