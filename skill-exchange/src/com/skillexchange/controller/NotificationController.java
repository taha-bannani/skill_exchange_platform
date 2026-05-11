package com.skillexchange.controller;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.skillexchange.dao.NotificationDAO;
import com.skillexchange.dao.AuthTokenDAO;
import com.skillexchange.util.JsonUtil;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public class NotificationController implements HttpHandler {
    private NotificationDAO notificationDAO = new NotificationDAO();
    private AuthTokenDAO authTokenDAO = new AuthTokenDAO();
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // CORS
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        
        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        String token = getAuthToken(exchange);
        
        try {
            int userId = validateToken(token);
            if (userId == -1) {
                sendResponse(exchange, 401, JsonUtil.errorResponse("Unauthorized"));
                return;
            }
            
            if (path.equals("/api/notifications") && method.equals("GET")) {
                sendResponse(exchange, 200, JsonUtil.successResponse("Notifications retrieved", notificationDAO.findByUser(userId)));
            } else if (path.equals("/api/notifications/unread") && method.equals("GET")) {
                sendResponse(exchange, 200, JsonUtil.successResponse("Unread notifications", notificationDAO.findUnreadByUser(userId)));
            } else if (path.matches("/api/notifications/\\d+/read") && method.equals("POST")) {
                int id = Integer.parseInt(path.split("/")[3]);
                notificationDAO.markAsRead(id);
                sendResponse(exchange, 200, JsonUtil.successResponse("Notification marked as read", null));
            } else if (path.equals("/api/notifications/read-all") && method.equals("POST")) {
                notificationDAO.markAllAsRead(userId);
                sendResponse(exchange, 200, JsonUtil.successResponse("All notifications marked as read", null));
            } else if (path.matches("/api/notifications/\\d+") && method.equals("DELETE")) {
                int id = Integer.parseInt(path.split("/")[3]);
                notificationDAO.delete(id);
                sendResponse(exchange, 200, JsonUtil.successResponse("Notification deleted", null));
            } else {
                sendResponse(exchange, 404, JsonUtil.errorResponse("Not found"));
            }
        } catch (Exception e) {
            sendResponse(exchange, 500, JsonUtil.errorResponse(e.getMessage()));
        }
    }
    
    private int validateToken(String token) throws SQLException {
        if (token == null) return -1;
        var authToken = authTokenDAO.findByToken(token);
        if (authToken == null) return -1;
        return authToken.getUserId();
    }
    
    private String getAuthToken(HttpExchange exchange) {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) return authHeader.substring(7);
        return null;
    }
    
    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(responseBytes); }
    }
}