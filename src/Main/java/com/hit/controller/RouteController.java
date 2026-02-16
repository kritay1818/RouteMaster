package com.hit.controller;

import com.hit.dm.Request;
import com.hit.service.RouteService;
import java.util.List;

public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    // מקבל Request ישירות
    public List<Integer> calculateRoute(Request request) {

        List<Integer> stops = request.getStops();

        // בדיקה: האם זו בקשה פשוטה או אופטימיזציה?
        if (stops == null || stops.isEmpty()) {
            return routeService.getShortestPath(request.getSource(), request.getTarget());
        } else {
            return routeService.calcOptimizedPath(request.getSource(), request.getTarget(), stops);
        }
    }
}