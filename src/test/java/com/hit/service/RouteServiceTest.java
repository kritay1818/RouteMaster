package com.hit.service;

import com.hit.algorithms.shortestpath.DijkstraShortestPath;
import com.hit.algorithms.shortestpath.Graph;
import com.hit.algorithms.shortestpath.IAlgoShortestPath;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import java.util.List;

public class RouteServiceTest {
    private RouteService service;

    @Before
    public void setUp() {
        // 1. יצירת האלגוריתם
        IAlgoShortestPath algo = new DijkstraShortestPath();

        // 2. יצירת גרף עם 10 צמתים לצורך הטסט
        Graph graph = new Graph(10);

        // 3. הוספת נתונים לגרף כדי שיהיה מסלול בין 1 ל-5
        // (מקור, יעד, משקל)
        graph.addEdge(1, 2, 10);
        graph.addEdge(2, 5, 20);

        // 4. יצירת השרות עם הגרף במקום ה-DAO
        service = new RouteService(algo, graph);
    }

    @Test
    public void testCalculatePath() {
        // שימוש בשם המתודה המעודכן מה-Service שלך
        List<Integer> path = service.getShortestPath(1, 5);

        Assert.assertNotNull("The path should not be null", path);
        Assert.assertFalse("The path should not be empty", path.isEmpty());

        // בדיקה אופציונלית: שהמסלול אכן מכיל את הצמתים הנכונים
        Assert.assertEquals(Integer.valueOf(1), path.get(0));
        Assert.assertEquals(Integer.valueOf(5), path.get(path.size() - 1));
    }
}