package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Persists jobs in PostgreSQL via JDBC.
 * <p>
 * Explicitly loads the driver so {@link DriverManager} works from {@code HttpServer} worker threads
 * (avoids "No suitable driver" when the thread context class loader does not see the driver).
 */
public class PostgresJobRepository implements JobRepository {

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final String url;
    private final String user;
    private final String password;

    public PostgresJobRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public void save(Job job) {
        String sql =
                "INSERT INTO jobs (id, status) VALUES (?, ?) "
                        + "ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status";

        try (
                Connection conn = DriverManager.getConnection(url, user, password);
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, job.getId());
            ps.setString(2, job.getStatus().name());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Failed to save job", e);
        }
    }

    @Override
    public Job findById(String jobId) {
        String sql = "SELECT status FROM jobs WHERE id = ?";

        try (
                Connection conn = DriverManager.getConnection(url, user, password);
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, jobId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Job job = new Job(jobId);
                job.setStatus(JobStatus.valueOf(rs.getString("status")));
                return job;
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to find job", e);
        }
    }
}
