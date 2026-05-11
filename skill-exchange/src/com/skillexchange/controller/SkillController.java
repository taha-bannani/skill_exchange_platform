package com.skillexchange.controller;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.skillexchange.model.Skill;
import com.skillexchange.dao.SkillDAO;
import com.skillexchange.util.JsonUtil;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

public class SkillController implements HttpHandler {
    private SkillDAO skillDAO = new SkillDAO();
    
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
        
        try {
            if (path.equals("/api/skills") && method.equals("GET")) {
                Map<String, String> params = JsonUtil.parseQueryParams(exchange.getRequestURI().getQuery());
                String category = params.get("category");
                String search = params.get("search");
                String trending = params.get("trending");
                
                if (trending != null) {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Trending skills", skillDAO.getTrendingSkills(Integer.parseInt(trending))));
                } else if (category != null) {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Skills filtered", skillDAO.filterByCategory(category)));
                } else if (search != null) {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Skills found", skillDAO.search(search)));
                } else {
                    sendResponse(exchange, 200, JsonUtil.successResponse("All skills", skillDAO.findAll()));
                }
            } else if (path.equals("/api/skills/categories") && method.equals("GET")) {
                sendResponse(exchange, 200, JsonUtil.successResponse("Categories", skillDAO.getAllCategories()));
            } else if (path.equals("/api/skills") && method.equals("POST")) {
                String body = getRequestBody(exchange);
                Map<String, String> params = JsonUtil.parseJson(body);
                Skill skill = new Skill();
                skill.setName(params.get("name"));
                skill.setCategory(params.get("category"));
                skill.setDescription(params.get("description"));
                sendResponse(exchange, 201, JsonUtil.successResponse("Skill created", skillDAO.create(skill)));
            } else if (path.matches("/api/skills/\\d+") && method.equals("GET")) {
                int id = Integer.parseInt(path.split("/")[3]);
                sendResponse(exchange, 200, JsonUtil.successResponse("Skill found", skillDAO.findById(id)));
            } else if (path.matches("/api/skills/\\d+") && method.equals("PUT")) {
                int id = Integer.parseInt(path.split("/")[3]);
                String body = getRequestBody(exchange);
                Map<String, String> params = JsonUtil.parseJson(body);
                Skill skill = skillDAO.findById(id);
                skill.setName(params.get("name"));
                skill.setCategory(params.get("category"));
                skill.setDescription(params.get("description"));
                sendResponse(exchange, 200, JsonUtil.successResponse("Skill updated", skillDAO.update(skill)));
            } else if (path.matches("/api/skills/\\d+") && method.equals("DELETE")) {
                int id = Integer.parseInt(path.split("/")[3]);
                skillDAO.delete(id);
                sendResponse(exchange, 200, JsonUtil.successResponse("Skill deleted", null));
            } else {
                sendResponse(exchange, 404, JsonUtil.errorResponse("Not found"));
            }
        } catch (Exception e) {
            sendResponse(exchange, 500, JsonUtil.errorResponse(e.getMessage()));
        }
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