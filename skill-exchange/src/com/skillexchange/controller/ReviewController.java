package com.skillexchange.controller;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.skillexchange.model.Review;
import com.skillexchange.dao.ReviewDAO;
import com.skillexchange.dao.UserDAO;
import com.skillexchange.dao.AuthTokenDAO;
import com.skillexchange.util.JsonUtil;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

public class ReviewController implements HttpHandler {
    private ReviewDAO reviewDAO = new ReviewDAO();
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
            int userId = validateToken(token);
            if (userId == -1 && !path.startsWith("/api/reviews/user/")) {
                sendResponse(exchange, 401, JsonUtil.errorResponse("Unauthorized"));
                return;
            }
            
            if (path.equals("/api/reviews") && method.equals("GET")) {
                Map<String, String> params = JsonUtil.parseQueryParams(exchange.getRequestURI().getQuery());
                String courseId = params.get("courseId");
                String revieweeId = params.get("revieweeId");
                if (courseId != null) {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Reviews found", reviewDAO.findByCourse(Integer.parseInt(courseId))));
                } else if (revieweeId != null) {
                    sendResponse(exchange, 200, JsonUtil.successResponse("Reviews found", reviewDAO.findByReviewee(Integer.parseInt(revieweeId))));
                } else {
                    sendResponse(exchange, 200, JsonUtil.successResponse("All reviews", reviewDAO.findAll()));
                }
            } else if (path.equals("/api/reviews") && method.equals("POST")) {
                String body = getRequestBody(exchange);
                Map<String, String> params = JsonUtil.parseJson(body);
                Review review = new Review();
                review.setCourseId(Integer.parseInt(params.get("courseId")));
                review.setReviewerId(userId);
                review.setRevieweeId(Integer.parseInt(params.get("revieweeId")));
                review.setExchangeId(Integer.parseInt(params.get("exchangeId")));
                review.setRating(Integer.parseInt(params.get("rating")));
                review.setComment(params.get("comment"));
                
                if (!reviewDAO.canReview(userId, review.getCourseId(), review.getExchangeId())) {
                    sendResponse(exchange, 403, JsonUtil.errorResponse("You can only review courses from completed exchanges"));
                    return;
                }
                
                Review created = reviewDAO.create(review);
                userDAO.updateAverageRating(review.getRevieweeId());
                sendResponse(exchange, 201, JsonUtil.successResponse("Review created", created));
            } else if (path.matches("/api/reviews/\\d+") && method.equals("GET")) {
                int id = Integer.parseInt(path.split("/")[3]);
                sendResponse(exchange, 200, JsonUtil.successResponse("Review found", reviewDAO.findById(id)));
            } else if (path.matches("/api/reviews/\\d+") && method.equals("PUT")) {
                int id = Integer.parseInt(path.split("/")[3]);
                String body = getRequestBody(exchange);
                Map<String, String> params = JsonUtil.parseJson(body);
                Review review = reviewDAO.findById(id);
                review.setRating(Integer.parseInt(params.get("rating")));
                review.setComment(params.get("comment"));
                sendResponse(exchange, 200, JsonUtil.successResponse("Review updated", reviewDAO.update(review)));
            } else if (path.matches("/api/reviews/\\d+") && method.equals("DELETE")) {
                int id = Integer.parseInt(path.split("/")[3]);
                reviewDAO.delete(id);
                sendResponse(exchange, 200, JsonUtil.successResponse("Review deleted", null));
            } else if (path.matches("/api/reviews/user/\\d+/average") && method.equals("GET")) {
                int id = Integer.parseInt(path.split("/")[4]);
                sendResponse(exchange, 200, JsonUtil.successResponse("Average rating", reviewDAO.getAverageRatingForUser(id)));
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