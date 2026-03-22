package com.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.github.cdimascio.dotenv.Dotenv;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * HTTP entry point. Chooses JobRepository from env / .env and wires JobService.
 */
public class App {

    private static JobService jobService;

    public static void main(String[] args) throws IOException {

        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

        String storage = firstNonBlank(
                dotenv.get("STORAGE"),
                System.getenv("STORAGE"),
                "postgres"
        ).trim().toLowerCase();

        JobRepository repository;
        if ("memory".equals(storage)) {
            repository = new InMemoryJobRepository();
        } else {
            String url = firstNonBlank(
                    dotenv.get("DB_URL"),
                    System.getenv("DB_URL"),
                    "jdbc:postgresql://localhost:5432/backstage"
            );
            String user = firstNonBlank(
                    dotenv.get("DB_USER"),
                    System.getenv("DB_USER"),
                    "postgres"
            );
            String password = firstNonBlank(
                    dotenv.get("DB_PASSWORD"),
                    System.getenv("DB_PASSWORD"),
                    "postgres"
            );
            repository = new PostgresJobRepository(url, user, password);
        }

        jobService = new JobService(repository);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down job service...");
            jobService.shutdown();
            System.out.println("Job service stopped.");
        }));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/health", App::handleHealth);
        server.createContext("/jobs", App::handleJobs);
        server.start();
        System.out.println("Server started on port 8080 (storage=" + storage + ")");
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return "";
    }

    private static void handleHealth(HttpExchange exchange) throws IOException {
        respond(exchange, 200, "OK");
    }

    private static void handleJobs(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        System.out.println("Incoming: " + method + " " + path);

        if (path.startsWith("/jobs/") && "GET".equalsIgnoreCase(method)) {
            String jobId = path.substring("/jobs/".length());
            handleGetJob(exchange, jobId);
            return;
        }

        if ("/jobs".equals(path) && "POST".equalsIgnoreCase(method)) {
            handleCreateJob(exchange);
            return;
        }

        exchange.sendResponseHeaders(405, -1);
        exchange.close();
    }

    private static void handleCreateJob(HttpExchange exchange) throws IOException {
        try {
            Job job = jobService.createJob();
            respond(exchange, 200, "{ \"jobId\": \"" + job.getId() + "\" }");
        } catch (Exception e) {
            e.printStackTrace();
            respond(exchange, 500, "{ \"error\": \"Internal server error\" }");
        }
    }

    private static void handleGetJob(HttpExchange exchange, String jobId) throws IOException {
        Job job = jobService.getJob(jobId);

        if (job == null) {
            respond(exchange, 404, "{ \"error\": \"Job not found\" }");
            return;
        }

        respond(exchange, 200,
                "{ \"jobId\": \"" + job.getId() + "\", \"status\": \"" + job.getStatus() + "\" }");
    }

    private static void respond(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
