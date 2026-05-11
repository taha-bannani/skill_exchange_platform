package com.skillexchange.controller;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.skillexchange.dao.AdminDAO;
import com.skillexchange.dao.UserDAO;
import com.skillexchange.dao.SkillDAO;
import com.skillexchange.dao.CourseDAO;
import com.skillexchange.dao.ExchangeDAO;
import com.skillexchange.dao.ReviewDAO;
import com.skillexchange.dao.AuthTokenDAO;
import com.skillexchange.util.JsonUtil;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

public class AdminController implements HttpHandler {
    private AdminDAO adminDAO = new AdminDAO();
    private UserDAO userDAO = new UserDAO();
    private SkillDAO skillDAO = new SkillDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private ExchangeDAO exchangeDAO = new ExchangeDAO();
    private ReviewDAO reviewDAO = new ReviewDAO();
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
        
        String token = getAuthToken(exchange);
        try {
            if (!isAdmin(token)) {
                sendResponse(exchange, 403, JsonUtil.errorResponse("Admin access required"));
                return;
            }
        } catch (Exception e) {
            sendResponse(exchange, 500, JsonUtil.errorResponse(e.getMessage()));
            return;
        }
        
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        
        try {
            if (path.equals("/api/admin/users") && method.equals("GET")) {
                sendResponse(exchange, 200, JsonUtil.successResponse("Users retrieved", userDAO.findAll()));
            } else if (path.matches("/api/admin/users/\\d+/ban") && method.equals("POST")) {
                int id = Integer.parseInt(path.split("/")[4]);
                String body = getRequestBody(exchange);
                Map<String, String> params = JsonUtil.parseJson(body);
                int days = Integer.parseInt(params.getOrDefault("days", "7"));
                userDAO.deactivate(id, days);
                sendResponse(exchange, 200, JsonUtil.successResponse("User banned", null));
            } else if (path.matches("/api/admin/users/\\d+/unban") && method.equals("POST")) {
                int id = Integer.parseInt(path.split("/")[4]);
                userDAO.activate(id);
                sendResponse(exchange, 200, JsonUtil.successResponse("User unbanned", null));
            } else if (path.matches("/api/admin/users/\\d+") && method.equals("DELETE")) {
                int id = Integer.parseInt(path.split("/")[4]);
                userDAO.delete(id);
                sendResponse(exchange, 200, JsonUtil.successResponse("User deleted", null));
            } else if (path.equals("/api/admin/skills") && method.equals("GET")) {
                sendResponse(exchange, 200, JsonUtil.successResponse("Skills retrieved", skillDAO.findAll()));
            } else if (path.equals("/api/admin/courses") && method.equals("GET")) {
                sendResponse(exchange, 200, JsonUtil.successResponse("Courses retrieved", courseDAO.findAll()));
            } else if (path.equals("/api/admin/exchanges") && method.equals("GET")) {
                sendResponse(exchange, 200, JsonUtil.successResponse("Exchanges retrieved", exchangeDAO.findAll()));
            } else if (path.equals("/api/admin/reviews") && method.equals("GET")) {
                sendResponse(exchange, 200, JsonUtil.successResponse("Reviews retrieved", reviewDAO.findAll()));
            } else {
                sendResponse(exchange, 404, JsonUtil.errorResponse("Not found"));
            }
        } catch (Exception e) {
            sendResponse(exchange, 500, JsonUtil.errorResponse(e.getMessage()));
        }
    }
    
    private boolean isAdmin(String token) throws SQLException {
        if (token == null) return false;
        var authToken = authTokenDAO.findByToken(token);
        return authToken != null && "admin".equals(authToken.getUserType());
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