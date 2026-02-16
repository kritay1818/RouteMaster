package com.hit.dm;

import java.io.Serializable;
import java.util.List;

public class RouteRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private int source;
    private int target;
    private List<Integer> path;

    public RouteRequest(int source, int target) {
        this.source = source;
        this.target = target;
    }

    public int getSource() { return source; }
    public int getTarget() { return target; }

    public List<Integer> getPath() { return path; }
    public void setPath(List<Integer> path) { this.path = path; }
}
