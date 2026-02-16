package com.hit.dm;

import java.io.Serializable;
import java.util.List;

public class Request implements Serializable {

    private int source;
    private int target;
    private List<Integer> stops; // רשימת העצירות

    public Request() {}

    public Request(int source, int target, List<Integer> stops) {
        this.source = source;
        this.target = target;
        this.stops = stops;
    }

    // Getters & Setters
    public int getSource() { return source; }
    public void setSource(int source) { this.source = source; }

    public int getTarget() { return target; }
    public void setTarget(int target) { this.target = target; }

    public List<Integer> getStops() { return stops; }
    public void setStops(List<Integer> stops) { this.stops = stops; }
}