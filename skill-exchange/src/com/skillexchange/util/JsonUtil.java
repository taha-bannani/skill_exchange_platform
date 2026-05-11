package com.skillexchange.util;

import java.util.HashMap;
import java.util.Map;
import com.google.gson.Gson;

public class JsonUtil {

    private static final Gson gson = new Gson();
    
    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }
    
    public static Map<String, String> parseJson(String json) {
        return gson.fromJson(json, Map.class);
    }
    
    public static Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty()) return params;
        
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                params.put(kv[0], kv[1]);
            }
        }
        return params;
    }
    
    public static String successResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        if (data != null) response.put("data", data);
        return toJson(response);
    }
    
    public static String errorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", message);
        return toJson(response);
    }
}