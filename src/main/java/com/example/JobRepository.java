package com.example;

/**
 * Storage contract for jobs. Implementations: {@link InMemoryJobRepository}, {@link PostgresJobRepository}.
 */
public interface JobRepository {

    void save(Job job);

    Job findById(String jobId);
}
