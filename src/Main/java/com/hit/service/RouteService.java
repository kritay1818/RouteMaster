package com.hit.service;

// --- תיקון ה-Imports: שימוש בחבילה הנכונה מה-JAR שלך ---
import com.hit.algorithms.shortestpath.IAlgoShortestPath;
import com.hit.algorithms.shortestpath.Graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RouteService {

    private IAlgoShortestPath algo;
    private Graph graph;

    public RouteService(IAlgoShortestPath algo, Graph graph) {
        this.algo = algo;
        this.graph = graph;
    }

    // חישוב מסלול רגיל (מקור -> יעד)
    public List<Integer> getShortestPath(int src, int dest) {
        return algo.findShortestPath(graph, src, dest);
    }

    // --- הפונקציה החדשה לאופטימיזציה (TSP) ---
    public List<Integer> calcOptimizedPath(int start, int end, List<Integer> stops) {
        List<List<Integer>> allPermutations = new ArrayList<>();
        permute(stops, 0, allPermutations);

        List<Integer> bestFullRoute = new ArrayList<>();
        int minCost = Integer.MAX_VALUE;

        // בדיקת כל הסידורים האפשריים
        for (List<Integer> currentOrder : allPermutations) {
            int currentCost = 0;
            List<Integer> currentRoute = new ArrayList<>();

            // בניית רשימת המעבר: התחלה -> עצירות -> סוף
            List<Integer> nodesSequence = new ArrayList<>();
            nodesSequence.add(start);
            nodesSequence.addAll(currentOrder);
            nodesSequence.add(end);

            boolean isValid = true;

            // מעבר על כל המקטעים במסלול
            for (int i = 0; i < nodesSequence.size() - 1; i++) {
                int u = nodesSequence.get(i);
                int v = nodesSequence.get(i+1);

                // חישוב מסלול בין שתי נקודות
                List<Integer> path = algo.findShortestPath(graph, u, v);

                // אם המסלול ריק (ואנחנו לא באותה נקודה), סימן שאין דרך
                if (path.isEmpty() && u != v) {
                    isValid = false;
                    break;
                }

                // חישוב מחיר המקטע
                int legCost = calculatePathCost(path);
                currentCost += legCost;

                // הוספה לרשימה הסופית (מונעים כפילות של נקודת החיבור)
                if (!currentRoute.isEmpty()) {
                    currentRoute.remove(currentRoute.size() - 1);
                }
                currentRoute.addAll(path);
            }

            // אם המסלול חוקי והוא הזול ביותר שמצאנו עד כה
            if (isValid && currentCost < minCost) {
                minCost = currentCost;
                bestFullRoute = new ArrayList<>(currentRoute);
            }
        }
        return bestFullRoute;
    }

    // פונקציית עזר לחישוב עלות מסלול
    // הערה: הפונקציה הזו מניחה שיש לך גישה למשקלים.
    // מכיוון שאין ב-IAlgo דרך לקבל משקל, אנחנו נאלץ להשתמש בטריק:
    // נניח שכל צעד עולה "מחיר" לפי המרחק בגרף, או שנשתמש באורך המסלול כמחיר.
    // במימוש הזה אני משתמש באורך המסלול (מספר הצמתים) כקירוב למחיר,
    // אלא אם כן תוסיפי ל-Graph פונקציה getEdgeWeight.
    private int calculatePathCost(List<Integer> path) {
        // אופציה א': אם אין לך getEdgeWeight, נחזיר את מספר הצעדים
        return path.size() - 1;

        // אופציה ב' (הנכונה יותר): אם תוסיפי ל-Graph את הפונקציה getEdgeWeight
        /*
        int cost = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            // זה דורש להוסיף את הפונקציה הזו למחלקת Graph שלך!
            cost += graph.getEdgeWeight(path.get(i), path.get(i+1));
        }
        return cost;
        */
    }

    // פונקציית עזר לפרמוטציות (סידור מחדש של רשימה)
    private void permute(List<Integer> arr, int k, List<List<Integer>> result) {
        if (k == arr.size()) {
            result.add(new ArrayList<>(arr));
        } else {
            for (int i = k; i < arr.size(); i++) {
                Collections.swap(arr, i, k);
                permute(arr, k + 1, result);
                Collections.swap(arr, i, k);
            }
        }
    }
}