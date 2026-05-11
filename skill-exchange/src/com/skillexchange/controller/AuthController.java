package com.skillexchange.controller;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.skillexchange.model.Admin;
import com.skillexchange.model.User;
import com.skillexchange.model.AuthToken;
import com.skillexchange.dao.AdminDAO;
import com.skillexchange.dao.UserDAO;
import com.skillexchange.dao.AuthTokenDAO;
import com.skillexchange.util.JsonUtil;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;

public class AuthController implements HttpHandler {
    private AdminDAO adminDAO = new AdminDAO();
    private UserDAO userDAO = new UserDAO();
    private AuthTokenDAO authTokenDAO = new AuthTokenDAO();
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // CORS HEADERS - MUST BE FIRST
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        
        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        
        try {
            if (path.equals("/api/auth/login") && method.equals("POST")) handleLogin(exchange);
            else if (path.equals("/api/auth/register") && method.equals("POST")) handleRegister(exchange);
            else if (path.equals("/api/auth/logout") && method.equals("POST")) handleLogout(exchange);
            else sendResponse(exchange, 404, JsonUtil.errorResponse("Not found"));
        } catch (Exception e) {
            sendResponse(exchange, 500, JsonUtil.errorResponse(e.getMessage()));
        }
    }
    
    private void handleLogin(HttpExchange exchange) throws Exception {
        String body = getRequestBody(exchange);
        Map<String, String> params = JsonUtil.parseJson(body);
        String email = params.get("email");
        String password = params.get("password");
        String type = params.getOrDefault("type", "user");
        
        AuthToken token = null;
        if ("admin".equals(type)) {
            Admin admin = adminDAO.findByEmail(email);
            if (admin != null && verifyPassword(password, admin.getPwHash())) {
                adminDAO.updateLastLogin(admin.getId());
                token = createToken(admin.getId(), "admin");
            }
        } else {
            User user = userDAO.findByEmail(email);
            if (user != null && verifyPassword(password, user.getPwHash())) {
                if (!user.isActive() && user.getBannedUntil() != null && user.getBannedUntil().after(Timestamp.from(Instant.now()))) {
                    sendResponse(exchange, 401, JsonUtil.errorResponse("Account is banned"));
                    return;
                }
                if (!user.isActive() && user.getBannedUntil() != null && user.getBannedUntil().before(Timestamp.from(Instant.now()))) {
                    userDAO.activate(user.getId());
                }
                userDAO.updateLastLogin(user.getId());
                token = createToken(user.getId(), "user");
            }
        }
        
        if (token != null) {
            Map<String, Object> data = new java.util.HashMap<>();
            data.put("token", token.getToken());
            data.put("userType", token.getUserType());
            data.put("userId", token.getUserId());
            sendResponse(exchange, 200, JsonUtil.successResponse("Login successful", data));
        } else {
            sendResponse(exchange, 401, JsonUtil.errorResponse("Invalid credentials"));
        }
    }
    
    private void handleRegister(HttpExchange exchange) throws Exception {
        String body = getRequestBody(exchange);
        Map<String, String> params = JsonUtil.parseJson(body);
        String email = params.get("email");
        String password = params.get("password");
        String username = params.get("username");
        String fullName = params.get("fullName");
        String bio = params.get("bio");
        
        if (userDAO.findByEmail(email) != null || userDAO.findByUsername(username) != null) {
            sendResponse(exchange, 409, JsonUtil.errorResponse("Email or username already exists"));
            return;
        }
        
        User user = new User();
        user.setEmail(email);
        user.setPwHash(hashPassword(password));
        user.setUsername(username);
        user.setFullName(fullName);
        user.setBio(bio);
        user.setActive(true);
        user.setBanCount(0);
        
        User created = userDAO.create(user);
        sendResponse(exchange, 201, JsonUtil.successResponse("Registration successful", created));
    }

    private String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    private boolean verifyPassword(String password, String hashed) {
        return BCrypt.checkpw(password, hashed);
    }
    
    private void handleLogout(HttpExchange exchange) throws Exception {
        String token = getAuthToken(exchange);
        if (token != null) authTokenDAO.deleteByToken(token);
        sendResponse(exchange, 200, JsonUtil.successResponse("Logged out successfully", null));
    }
    
    private AuthToken createToken(int userId, String userType) throws SQLException {
        String tokenStr = UUID.randomUUID().toString();
        AuthToken token = new AuthToken();
        token.setUserId(userId);
        token.setToken(tokenStr);
        token.setUserType(userType);
        token.setExpiresAt(Timestamp.from(Instant.now().plus(24, ChronoUnit.HOURS)));
        return authTokenDAO.create(token);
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