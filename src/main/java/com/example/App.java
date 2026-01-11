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
        server.createContext("/jobs", App::handleCreateJob);

        server.start();
        System.out.println("Server started on port 8080");
    }

    private static void handleHealth(HttpExchange exchange) throws IOException {
        respond(exchange, "OK");
    }

    private static void handleCreateJob(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        Job job = jobService.createJob();
        String response = "{ \"jobId\": \"" + job.getId() + "\" }";
        respond(exchange, response);
    }

    private static void respond(HttpExchange exchange, String body) throws IOException {
        exchange.sendResponseHeaders(200, body.length());
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body.getBytes());
        }
    }
}
