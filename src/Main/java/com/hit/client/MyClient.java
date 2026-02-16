package com.hit.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hit.dm.RouteRequest;
import com.hit.server.HandleRequest;
import com.hit.server.Response;
import com.hit.dm.Request;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class MyClient {
    private static final int PORT = 34567;
    private static final String IP = "localhost";

    public String sendRequest(int source, int target) {
        String responseStr = "";
        try (Socket socket = new Socket(IP, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            Gson gson = new Gson();

            // 1. יצירת הבקשה
            Map<String, String> headers = new HashMap<>();
            headers.put("action", "route/calculate");

            RouteRequest routeRequest = new RouteRequest(source, target);
            Request request = new Request(source, target, null);
            // 2. המרה ל-JSON ושליחה לשרת
            String jsonRequest = gson.toJson(request);
            writer.println(jsonRequest);

            // 3. קבלת התשובה
            String jsonResponse = reader.readLine();

            // המרת התשובה מ-JSON לאובייקט
            Type responseType = new TypeToken<Response>(){}.getType();
            Response response = gson.fromJson(jsonResponse, responseType);

            responseStr = response.getBody().toString();

        } catch (IOException e) {
            e.printStackTrace();
            return "Error: Could not connect to server.";
        }
        return responseStr;
    }
}