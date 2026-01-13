package com.example;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class App {

    private static final JobService jobService = new JobService();

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/health", App::handleHealth);
        server.createContext("/jobs", App::handleJobs);

        server.start();
        System.out.println("Server started on port 8080");
    }

    private static void handleHealth(HttpExchange exchange) throws IOException {
        respond(exchange, "OK");
    }

    private static void handleJobs(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        System.out.println("Incoming: " + method + " " + path);

        // Handle GET /jobs/{jobId}
        if (path.startsWith("/jobs/") && method.equalsIgnoreCase("GET")) {
            String jobId = path.substring("/jobs/".length());
            handleGetJob(exchange, jobId);
            return;
        }
        
        // Handle POST /jobs
        if (path.equals("/jobs") && method.equalsIgnoreCase("POST")) {
            handleCreateJob(exchange);
            return;
        }

        // Method not allowed
        exchange.sendResponseHeaders(405, -1);
        exchange.close();
    }

    private static void handleCreateJob(HttpExchange exchange) throws IOException {
        Job job = jobService.createJob();
        String response = "{ \"jobId\": \"" + job.getId() + "\" }";
        respond(exchange, response);
    }

    private static void handleGetJob(HttpExchange exchange, String jobId) throws IOException {
        Job job = jobService.getJob(jobId);
        
        if (job == null) {
            String response = "{ \"error\": \"Job not found\" }";
            exchange.sendResponseHeaders(404, response.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
            return;
        }

        String response = "{ \"jobId\": \"" + job.getId() + "\", \"status\": \"" + job.getStatus() + "\" }";
        respond(exchange, response);
    }

    private static void respond(HttpExchange exchange, String body) throws IOException {
        exchange.sendResponseHeaders(200, body.length());
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body.getBytes());
        }
    }
}
