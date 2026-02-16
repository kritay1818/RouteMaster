package com.hit.server;

import java.io.Serializable;
import java.util.Map;

public class Response implements Serializable {
    private Map<String, String> headers;
    private Object body;

    public Response(Map<String, String> headers, Object body) {
        this.headers = headers;
        this.body = body;
    }

    public Response(Object body) {
        this.body = body;
    }

    public Map<String, String> getHeaders() { return headers; }
    public Object getBody() { return body; }
}