package com.hit.server;

import com.hit.controller.RouteController;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {

    private int port;
    private RouteController controller; // השרת שומר את הקונטרולר שיעבירו לו

    // הבנאי עכשיו דורש לקבל גם את הפורט וגם את הקונטרולר המוכן!
    public Server(int port, RouteController controller) {
        this.port = port;
        this.controller = controller;
    }

    public void start() {
        try {
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Server is running on port " + port + "...");

            ExecutorService executor = Executors.newFixedThreadPool(5);

            while (true) {
                Socket socket = serverSocket.accept();
                // השרת פשוט מעביר ל-HandleRequest את הקונטרולר שהוא קיבל
                executor.execute(new HandleRequest(socket, controller));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}