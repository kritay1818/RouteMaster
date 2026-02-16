package com.hit.client;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientGUI extends Application {

    private MyClient client = new MyClient();

    // מילון שממיר שם לתעודת זהות של צומת
    private Map<String, Integer> locationsMap = new HashMap<>();

    // מילון שמחזיק את המשקלים (כדי שהלקוח יוכל לחשב עלות אמיתית)
    // הערה: זה חייב להיות תואם ל-datasource.txt בשרת
    private Map<String, Integer> weightsMap = new HashMap<>();

    // רכיבי UI
    private ComboBox<String> startCombo;
    private ComboBox<String> endCombo;
    private VBox stopsContainer;
    private List<ComboBox<String>> stopsSelectors = new ArrayList<>();
    private TextArea resultArea;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() {
        // 1. הגדרת המקומות (Node ID)
        locationsMap.put("Tel Aviv (Node 1)", 1);
        locationsMap.put("Holon (Node 2)", 2);
        locationsMap.put("Bat Yam (Node 3)", 3);
        locationsMap.put("Rishon (Node 4)", 4);
        locationsMap.put("Jerusalem (Node 5)", 5);

        // 2. הגדרת המשקלים (חייב להתאים לשרת כדי שהחישוב יהיה מדויק!)
        // הפורמט: "מקור-יעד"
        addWeight(1, 2, 10);
        addWeight(1, 3, 15);
        addWeight(2, 3, 35);
        addWeight(2, 4, 20);
        addWeight(3, 4, 10);
        addWeight(4, 5, 20);
        addWeight(3, 5, 10);

        // הוספת כיוונים הפוכים (כי הגרף לא מכוון)
        addWeight(2, 1, 10);
        addWeight(3, 1, 15);
        addWeight(3, 2, 35);
        addWeight(4, 2, 20);
        addWeight(4, 3, 10);
        addWeight(5, 4, 20);
        addWeight(5, 3, 10);
    }

    private void addWeight(int u, int v, int w) {
        weightsMap.put(u + "-" + v, w);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Delivery Optimizer");

        Label title = new Label("Optimized Route Finder");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        // בחירת נקודות
        startCombo = createCombo("Start Point");
        endCombo = createCombo("End Point");

        stopsContainer = new VBox(10);
        Button addStopBtn = new Button("Add Stop");
        addStopBtn.setOnAction(e -> addStopRow());

        // הוספת שורה ראשונה כברירת מחדל
        addStopRow();

        Button calcBtn = new Button("Calculate Best Route");
        calcBtn.setStyle("-fx-background-color: green; -fx-text-fill: white; -fx-font-weight: bold;");
        calcBtn.setPrefWidth(200);

        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefHeight(200);

        calcBtn.setOnAction(e -> calculateOptimizedRoute());

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);
        root.getChildren().addAll(title, new Label("From:"), startCombo, new Label("Stops:"), stopsContainer, addStopBtn, new Label("To:"), endCombo, calcBtn, resultArea);

        primaryStage.setScene(new Scene(root, 400, 600));
        primaryStage.show();
    }

    private ComboBox<String> createCombo(String prompt) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll(locationsMap.keySet());
        cb.setPromptText(prompt);
        return cb;
    }

    private void addStopRow() {
        ComboBox<String> cb = createCombo("Select Stop...");
        stopsSelectors.add(cb);
        stopsContainer.getChildren().add(cb);
    }

    // --- האלגוריתם: בדיקת כל האפשרויות ומציאת הזולה ביותר ---
    private void calculateOptimizedRoute() {
        String startName = startCombo.getValue();
        String endName = endCombo.getValue();

        if (startName == null || endName == null) {
            resultArea.setText("Error: Please select Start and End points.");
            return;
        }

        // 1. אוסף את כל העצירות שהמשתמש בחר
        List<String> stops = new ArrayList<>();
        for (ComboBox<String> cb : stopsSelectors) {
            if (cb.getValue() != null) stops.add(cb.getValue());
        }

        if (stops.isEmpty()) {
            resultArea.setText("Please add at least one stop.");
            return;
        }

        resultArea.setText("Calculating best route based on weights...\n");

        // 2. מייצר את כל הסידורים האפשריים (Permutations)
        List<List<String>> allOrders = new ArrayList<>();
        permute(stops, 0, allOrders);

        List<String> bestOrder = null;
        int minCost = Integer.MAX_VALUE;

        // 3. לולאה שבודקת כמה עולה כל מסלול
        for (List<String> currentOrder : allOrders) {
            int currentCost = 0;
            boolean possible = true;

            // בונים רשימה מלאה: התחלה -> עצירות -> סוף
            List<String> fullPath = new ArrayList<>();
            fullPath.add(startName);
            fullPath.addAll(currentOrder);
            fullPath.add(endName);

            // חישוב עלות מצטברת
            for (int i = 0; i < fullPath.size() - 1; i++) {
                int u = locationsMap.get(fullPath.get(i));
                int v = locationsMap.get(fullPath.get(i+1));

                // בדיקת עלות בטבלת המשקלים
                String key = u + "-" + v;
                if (weightsMap.containsKey(key)) {
                    currentCost += weightsMap.get(key);
                } else {
                    // אם אין קו ישיר בטבלה, נניח מחיר גבוה מאוד (או שנשתמש בשרת)
                    // בפרויקט הזה נניח שיש קו ישיר או שנשתמש בערך ברירת מחדל
                    currentCost += 1000;
                }
            }

            if (currentCost < minCost) {
                minCost = currentCost;
                bestOrder = new ArrayList<>(fullPath);
            }
        }

        // 4. הצגת התוצאה המנצחת
        StringBuilder sb = new StringBuilder();
        sb.append("🏆 BEST ROUTE FOUND!\n");
        sb.append("Total Cost (Weight): ").append(minCost).append("\n\n");
        sb.append("Order of Travel:\n");

        for (int i = 0; i < bestOrder.size(); i++) {
            String location = bestOrder.get(i);
            int nodeId = locationsMap.get(location);
            sb.append(String.format("%d. %s\n", i + 1, location));

            // שליחה לשרת רק כדי לקבל את הויזואליזציה של המסלול (לא בשביל החישוב)
            if (i < bestOrder.size() - 1) {
                int nextNodeId = locationsMap.get(bestOrder.get(i+1));
                try {
                    String serverPath = client.sendRequest(nodeId, nextNodeId);
                    sb.append("   Default Path: ").append(serverPath).append("\n");
                } catch (Exception e) {
                    sb.append("   (Server error)\n");
                }
            }
        }

        resultArea.setText(sb.toString());
    }

    // פונקציית עזר לסידור כל האפשרויות
    private void permute(List<String> arr, int k, List<List<String>> result) {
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