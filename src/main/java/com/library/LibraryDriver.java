package com.library;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class LibraryDriver {
    public static void main(String[] args) throws IOException {
        LibraryManager manager = new LibraryManager();
        seedData(manager);

        int port = 8081;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/books", exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, manager.generateReport("TEXT"));
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        });

        server.createContext("/api/borrow", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
                String result = manager.borrowBook(params.get("memberId"), params.get("isbn"));
                int status = result.startsWith("SUCCESS") ? 200 : 400;
                sendResponse(exchange, status, result);
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        });

        server.createContext("/api/return", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
                int days = Integer.parseInt(params.getOrDefault("days", "0"));
                String result = manager.returnBook(params.get("isbn"), days);
                int status = result.startsWith("SUCCESS") ? 200 : 400;
                sendResponse(exchange, status, result);
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        });

        server.createContext("/api/rooms/book", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
                String result = manager.bookStudyRoom(params.get("memberId"), params.get("roomId"), params.get("slot"));
                int status = result.startsWith("SUCCESS") ? 200 : 400;
                sendResponse(exchange, status, result);
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Library Monolith running on http://localhost:" + port);
    }

    public static void seedData(LibraryManager manager) {
        manager.addBook("978-0134685991", "Effective Java", "Joshua Bloch", "STANDARD");
        manager.addBook("978-0201633610", "Design Patterns", "Gamma et al.", "RARE");
        manager.addBook("978-0132350884", "Clean Code", "Robert Martin", "REFERENCE");

        manager.registerMember("M1", "Alice", "alice@campus.edu", "555-0101", "STUDENT", "EMAIL");
        manager.registerMember("M2", "Dr. Bob", "bob@campus.edu", "555-0102", "FACULTY", "SMS");
        manager.registerMember("M3", "Charlie", "charlie@guest.com", "555-0103", "GUEST", "EMAIL");

        manager.addStudyRoom("R101", "Quiet Pod A", 4);
        manager.addStudyRoom("R102", "Group Room B", 8);
    }

    private static void sendResponse(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) {
            return map;
        }
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }
        return map;
    }
}
