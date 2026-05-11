package com.skillexchange.controller;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.skillexchange.dao.AuthTokenDAO;
import com.skillexchange.dao.UserDAO;
import com.skillexchange.util.DatabaseConnection;
import com.skillexchange.util.JsonUtil;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class DashboardController implements HttpHandler {
    private AuthTokenDAO authTokenDAO = new AuthTokenDAO();
    private UserDAO userDAO = new UserDAO();
    private DatabaseConnection db = DatabaseConnection.getInstance();
    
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
            if (path.equals("/api/dashboard/user") && method.equals("GET")) {
                var authToken = authTokenDAO.findByToken(token);
                if (authToken == null || !"user".equals(authToken.getUserType())) {
                    sendResponse(exchange, 401, JsonUtil.errorResponse("Unauthorized"));
                    return;
                }
                
                Map<String, Object> stats = new HashMap<>();
                String sql = "SELECT COUNT(*) as total FROM exchanges WHERE requester_id = ? OR receiver_id = ?";
                try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, authToken.getUserId()); stmt.setInt(2, authToken.getUserId());
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) stats.put("totalExchanges", rs.getInt("total"));
                }
                
                sql = "SELECT COUNT(*) as completed FROM exchanges WHERE (requester_id = ? OR receiver_id = ?) AND status = 'completed'";
                try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, authToken.getUserId()); stmt.setInt(2, authToken.getUserId());
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) stats.put("completedExchanges", rs.getInt("completed"));
                }
                
                sql = "SELECT COUNT(*) as pending FROM exchanges WHERE receiver_id = ? AND status = 'pending'";
                try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, authToken.getUserId());
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) stats.put("pendingRequests", rs.getInt("pending"));
                }
                
                sql = "SELECT COUNT(*) as courses FROM courses WHERE user_id = ?";
                try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, authToken.getUserId());
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) stats.put("totalCourses", rs.getInt("courses"));
                }
                
                sql = "SELECT AVG(CAST(rating AS DECIMAL(3,2))) as avg FROM reviews WHERE reviewee_id = ?";
                try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, authToken.getUserId());
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) stats.put("averageRating", rs.getDouble("avg"));
                }
                
                sql = "SELECT COUNT(*) as reviews FROM reviews WHERE reviewee_id = ?";
                try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, authToken.getUserId());
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) stats.put("totalReviews", rs.getInt("reviews"));
                }
                
                sendResponse(exchange, 200, JsonUtil.successResponse("Dashboard stats", stats));
                
            } else if (path.equals("/api/dashboard/admin") && method.equals("GET")) {
                var authToken = authTokenDAO.findByToken(token);
                if (authToken == null || !"admin".equals(authToken.getUserType())) {
                    sendResponse(exchange, 403, JsonUtil.errorResponse("Admin access required"));
                    return;
                }
                
                Map<String, Object> stats = new HashMap<>();
                String sql = "SELECT COUNT(*) as total FROM users WHERE role = 'user'";
                try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) stats.put("totalUsers", rs.getInt("total"));
                }
                
                sql = "SELECT COUNT(*) as banned FROM users WHERE is_active = 0";
                try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) stats.put("bannedUsers", rs.getInt("banned"));
                }
                
                sql = "SELECT COUNT(*) as total FROM skills";
                try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) stats.put("totalSkills", rs.getInt("total"));
                }
                
                sql = "SELECT COUNT(*) as total FROM courses";
                try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) stats.put("totalCourses", rs.getInt("total"));
                }
                
                sql = "SELECT COUNT(*) as total FROM exchanges";
                try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) stats.put("totalExchanges", rs.getInt("total"));
                }
                
                sql = "SELECT COUNT(*) as completed FROM exchanges WHERE status = 'completed'";
                try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) stats.put("completedExchanges", rs.getInt("completed"));
                }
                
                sql = "SELECT COUNT(*) as pending FROM exchanges WHERE status = 'pending'";
                try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) stats.put("pendingExchanges", rs.getInt("pending"));
                }
                
                sql = "SELECT AVG(CAST(rating AS DECIMAL(3,2))) as avg FROM reviews";
                try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) stats.put("platformAvgRating", rs.getDouble("avg"));
                }
                
                sendResponse(exchange, 200, JsonUtil.successResponse("Admin dashboard stats", stats));
            } else {
                sendResponse(exchange, 404, JsonUtil.errorResponse("Not found"));
            }
        } catch (Exception e) {
            sendResponse(exchange, 500, JsonUtil.errorResponse(e.getMessage()));
        }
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