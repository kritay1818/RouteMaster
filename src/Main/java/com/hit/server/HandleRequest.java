package com.hit.server;

import com.google.gson.Gson;
import com.hit.controller.RouteController;
import com.hit.dm.Request;
import java.io.*;
import java.net.Socket;
import java.util.List;

public class HandleRequest implements Runnable {

    private Socket socket;
    private RouteController controller;

    public HandleRequest(Socket socket, RouteController controller) {
        this.socket = socket;
        this.controller = controller;
    }

    @Override
    public void run() {
        try (
                InputStreamReader reader = new InputStreamReader(socket.getInputStream());
                OutputStreamWriter writer = new OutputStreamWriter(socket.getOutputStream());
                BufferedReader jsonReader = new BufferedReader(reader);
                PrintWriter jsonWriter = new PrintWriter(writer, true)
        ) {
            Gson gson = new Gson();
            String reqString = jsonReader.readLine();

            if (reqString != null) {
                // --- התיקון: המרה ישירה ל-Request פשוט ---
                Request request = gson.fromJson(reqString, Request.class);

                // אנחנו מניחים שכל בקשה שמגיעה היא לחישוב מסלול
                // (מחקנו את הבדיקה של headers/action כי אין headers)

                List<Integer> path = controller.calculateRoute(request);
                String responseJson = gson.toJson(new Response(path));

                jsonWriter.println(responseJson);
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}