package com.skillexchange.controller;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.skillexchange.model.User;
import com.skillexchange.dao.UserDAO;
import com.skillexchange.dao.AuthTokenDAO;
import com.skillexchange.util.JsonUtil;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

import org.mindrot.jbcrypt.BCrypt;

public class UserController implements HttpHandler {
    private UserDAO userDAO = new UserDAO();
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
            User user = validateToken(token);
            if (user == null && !path.equals("/api/users/register")) {
                sendResponse(exchange, 401, JsonUtil.errorResponse("Unauthorized"));
                return;
            }
            
            if (path.equals("/api/users") && method.equals("GET")) {
                Map<String, String> params = JsonUtil.parseQueryParams(exchange.getRequestURI().getQuery());
                String search = params.get("search");
                if (search != null) {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Users found", userDAO.search(search)));
                } else {
                    sendResponse(exchange, 200, JsonUtil.successResponse("User profile", user));
                }
            } else if (path.equals("/api/users") && method.equals("PUT")) {
                String body = getRequestBody(exchange);
                Map<String, String> params = JsonUtil.parseJson(body);
                user.setFullName(params.get("fullName"));
                user.setBio(params.get("bio"));
                user.setUsername(params.get("username"));
                userDAO.update(user);
                sendResponse(exchange, 200, JsonUtil.successResponse("Profile updated", user));
            } else if (path.equals("/api/users/password") && method.equals("PUT")) {
                String body = getRequestBody(exchange);
                Map<String, String> params = JsonUtil.parseJson(body);
                String oldPw = params.get("oldPassword");
                String newPw = params.get("newPassword");
                if (verifyPassword(oldPw, user.getPwHash())) {
                    user.setPwHash(hashPassword(newPw));
                    userDAO.update(user);
                    sendResponse(exchange, 200, JsonUtil.successResponse("Password changed", null));
                } else {
                    sendResponse(exchange, 400, JsonUtil.errorResponse("Invalid old password"));
                }
            } else if (path.matches("/api/users/\\d+") && method.equals("GET")) {
                int id = Integer.parseInt(path.split("/")[3]);
                sendResponse(exchange, 200, JsonUtil.successResponse("User found", userDAO.findById(id)));
            } else {
                sendResponse(exchange, 404, JsonUtil.errorResponse("Not found"));
            }
        } catch (Exception e) {
            sendResponse(exchange, 500, JsonUtil.errorResponse(e.getMessage()));
        }
    }
    
    private User validateToken(String token) throws SQLException {
        if (token == null) return null;
        var authToken = authTokenDAO.findByToken(token);
        if (authToken == null || !authToken.getUserType().equals("user")) return null;
        return userDAO.findById(authToken.getUserId());
    }
    
    private String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    private boolean verifyPassword(String password, String hashed) {
        return BCrypt.checkpw(password, hashed);
    }
    
    private String getAuthToken(HttpExchange exchange) {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) return authHeader.substring(7);
        return null;
    }
    
    private String getRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody();
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }
    
    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(responseBytes); }
    }
}