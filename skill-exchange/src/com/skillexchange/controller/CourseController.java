package com.skillexchange.controller;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.skillexchange.model.Course;
import com.skillexchange.dao.CourseDAO;
import com.skillexchange.dao.AuthTokenDAO;
import com.skillexchange.util.JsonUtil;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

public class CourseController implements HttpHandler {
    private CourseDAO courseDAO = new CourseDAO();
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
            
            if (path.equals("/api/courses") && method.equals("GET")) {
                Map<String, String> params = JsonUtil.parseQueryParams(exchange.getRequestURI().getQuery());
                String search = params.get("search");
                String skillId = params.get("skillId");
                String userIdParam = params.get("userId");
                
                if (search != null) {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Courses found", courseDAO.search(search)));
                } else if (skillId != null) {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Courses found", courseDAO.findBySkill(Integer.parseInt(skillId))));
                } else if (userIdParam != null) {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Courses found", courseDAO.findByUser(Integer.parseInt(userIdParam))));
                }  else {
                    sendResponse(exchange, 200, JsonUtil.successResponse(
                            "User courses",
                            courseDAO.findByUser(userId)
                    ));
                }
            } else if (path.equals("/api/courses") && method.equals("POST")) {
                if (userId == -1) { sendResponse(exchange, 401, JsonUtil.errorResponse("Login required")); return; }
                String body = getRequestBody(exchange);
                Map<String, String> params = JsonUtil.parseJson(body);
                Course course = new Course();
                course.setUserId(userId);
                course.setSkillId(Integer.parseInt(params.get("skillId")));
                course.setTitle(params.get("title"));
                course.setDescription(params.get("description"));
                course.setLevel(params.get("level"));
                course.setFilePath(params.get("filePath"));
                course.setFileName(params.get("fileName"));
                course.setFileType(params.get("fileType"));
                sendResponse(exchange, 201, JsonUtil.successResponse("Course uploaded", courseDAO.create(course)));
            } else if (path.matches("/api/courses/\\d+") && method.equals("GET")) {
                int id = Integer.parseInt(path.split("/")[3]);
                sendResponse(exchange, 200, JsonUtil.successResponse("Course found", courseDAO.findById(id)));
            } else if (path.matches("/api/courses/\\d+") && method.equals("PUT")) {
                int id = Integer.parseInt(path.split("/")[3]);
                String body = getRequestBody(exchange);
                Map<String, String> params = JsonUtil.parseJson(body);
                Course course = courseDAO.findById(id);
                course.setTitle(params.get("title"));
                course.setDescription(params.get("description"));
                course.setLevel(params.get("level"));
                sendResponse(exchange, 200, JsonUtil.successResponse("Course updated", courseDAO.update(course)));
            } else if (path.matches("/api/courses/\\d+") && method.equals("DELETE")) {
                int id = Integer.parseInt(path.split("/")[3]);
                courseDAO.delete(id);
                sendResponse(exchange, 200, JsonUtil.successResponse("Course deleted", null));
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