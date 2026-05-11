package com.skillexchange;

import com.sun.net.httpserver.HttpServer;
import com.skillexchange.controller.*;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class SkillExchangeServer {
    private static final int PORT = 8090;  // CHANGED FROM 8080 TO 8090
    
    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Auth Routes
        server.createContext("/api/auth/login", new AuthController());
        server.createContext("/api/auth/register", new AuthController());
        server.createContext("/api/auth/logout", new AuthController());
        
        // Admin Routes
        server.createContext("/api/admin", new AdminController());
        
        // User Routes
        server.createContext("/api/users", new UserController());
        
        // Skill Routes
        server.createContext("/api/skills", new SkillController());
        
        // Course Routes
        server.createContext("/api/courses", new CourseController());
        
        // Exchange Routes
        server.createContext("/api/exchanges", new ExchangeController());
        
        // Review Routes
        server.createContext("/api/reviews", new ReviewController());
        
        // Dashboard Routes
        server.createContext("/api/dashboard", new DashboardController());
        
        // Notification Routes
        server.createContext("/api/notifications", new NotificationController());
        
        server.setExecutor(Executors.newFixedThreadPool(100));
        server.start();
        
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║     🚀 Skill Exchange Server Started on port " + PORT + "              ║");
        System.out.println("║     📡 API Base URL: http://localhost:" + PORT + "/api              ║");
        System.out.println("║     🔧 Test with Postman or any HTTP client                 ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
}