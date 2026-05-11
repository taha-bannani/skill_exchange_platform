package com.skillexchange.controller;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.skillexchange.model.Exchange;
import com.skillexchange.model.Notification;
import com.skillexchange.dao.ExchangeDAO;
import com.skillexchange.dao.NotificationDAO;
import com.skillexchange.dao.SkillDAO;
import com.skillexchange.dao.AuthTokenDAO;
import com.skillexchange.util.JsonUtil;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

public class ExchangeController implements HttpHandler {
    private ExchangeDAO exchangeDAO = new ExchangeDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();
    private SkillDAO skillDAO = new SkillDAO();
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
            if (userId == -1 && !path.equals("/api/exchanges")) {
                sendResponse(exchange, 401, JsonUtil.errorResponse("Unauthorized"));
                return;
            }
            
            if (path.equals("/api/exchanges") && method.equals("GET")) {
                Map<String, String> params = JsonUtil.parseQueryParams(exchange.getRequestURI().getQuery());
                String status = params.get("status");
                if (status != null) {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Exchanges retrieved", exchangeDAO.findByStatus(status)));
                } else {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Exchanges retrieved", exchangeDAO.findByUser(userId)));
                }
            } else if (path.equals("/api/exchanges") && method.equals("POST")) {
                String body = getRequestBody(exchange);
                Map<String, String> params = JsonUtil.parseJson(body);
                String matchingType = params.getOrDefault("matchingType", "manual");
                
                if ("automatic".equals(matchingType)) {
                    var matches = exchangeDAO.findMatchingUsers(userId, Integer.parseInt(params.get("skillRequestedId")), Integer.parseInt(params.get("skillOfferedId")));
                    if (matches.isEmpty()) {
                        sendResponse(exchange, 404, JsonUtil.errorResponse("No matching user found"));
                        return;
                    }
                    Exchange ex = new Exchange();
                    ex.setRequesterId(userId);
                    ex.setReceiverId(matches.get(0));
                    ex.setSkillOfferedId(Integer.parseInt(params.get("skillOfferedId")));
                    ex.setSkillRequestedId(Integer.parseInt(params.get("skillRequestedId")));
                    ex.setCourseOfferedId(params.containsKey("courseOfferedId") ? Integer.parseInt(params.get("courseOfferedId")) : null);
                    ex.setStatus("pending");
                    ex.setMatchingType("automatic");
                    exchangeDAO.create(ex);
                    skillDAO.incrementOfferCount(ex.getSkillOfferedId());
                    skillDAO.incrementRequestCount(ex.getSkillRequestedId());
                    sendResponse(exchange, 201, JsonUtil.successResponse("Auto-match successful", ex));
                } else {
                    Exchange ex = new Exchange();
                    ex.setRequesterId(userId);
                    ex.setReceiverId(Integer.parseInt(params.get("receiverId")));
                    ex.setSkillOfferedId(Integer.parseInt(params.get("skillOfferedId")));
                    ex.setSkillRequestedId(Integer.parseInt(params.get("skillRequestedId")));
                    ex.setCourseOfferedId(params.containsKey("courseOfferedId") ? Integer.parseInt(params.get("courseOfferedId")) : null);
                    ex.setCourseRequestedId(params.containsKey("courseRequestedId") ? Integer.parseInt(params.get("courseRequestedId")) : null);
                    ex.setStatus("pending");
                    ex.setMatchingType("manual");
                    exchangeDAO.create(ex);
                    skillDAO.incrementOfferCount(ex.getSkillOfferedId());
                    skillDAO.incrementRequestCount(ex.getSkillRequestedId());
                    
                    Notification notif = new Notification();
                    notif.setUserId(ex.getReceiverId());
                    notif.setTitle("New Exchange Request");
                    notif.setMessage("You have a new skill exchange request!");
                    notif.setType("info");
                    notificationDAO.create(notif);
                    
                    sendResponse(exchange, 201, JsonUtil.successResponse("Exchange request sent", ex));
                }
            } else if (path.matches("/api/exchanges/\\d+/accept") && method.equals("POST")) {
                int id = Integer.parseInt(path.split("/")[3]);
                exchangeDAO.updateStatus(id, "accepted");
                sendResponse(exchange, 200, JsonUtil.successResponse("Exchange accepted", null));
            } else if (path.matches("/api/exchanges/\\d+/reject") && method.equals("POST")) {
                int id = Integer.parseInt(path.split("/")[3]);
                exchangeDAO.updateStatus(id, "rejected");
                sendResponse(exchange, 200, JsonUtil.successResponse("Exchange rejected", null));
            } else if (path.matches("/api/exchanges/\\d+/cancel") && method.equals("POST")) {
                int id = Integer.parseInt(path.split("/")[3]);
                exchangeDAO.updateStatus(id, "cancelled");
                sendResponse(exchange, 200, JsonUtil.successResponse("Exchange cancelled", null));
            } else if (path.matches("/api/exchanges/\\d+/complete") && method.equals("POST")) {
                int id = Integer.parseInt(path.split("/")[3]);
                exchangeDAO.updateStatus(id, "completed");
                sendResponse(exchange, 200, JsonUtil.successResponse("Exchange completed", null));
            } else if (path.matches("/api/exchanges/\\d+") && method.equals("GET")) {
                int id = Integer.parseInt(path.split("/")[3]);
                sendResponse(exchange, 200, JsonUtil.successResponse("Exchange found", exchangeDAO.findById(id)));
            } else if (path.matches("/api/exchanges/\\d+") && method.equals("DELETE")) {
                int id = Integer.parseInt(path.split("/")[3]);
                exchangeDAO.delete(id);
                sendResponse(exchange, 200, JsonUtil.successResponse("Exchange deleted", null));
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