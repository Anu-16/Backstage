package com.example;

import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation of JobRepository.
 * 
 * This is a detail, not a decision - it knows how jobs are stored
 * (ConcurrentHashMap), but that's hidden from the rest of the app.
 * 
 * Thread-safe for concurrent access.
 */
public class InMemoryJobRepository implements JobRepository {

    private final ConcurrentHashMap<String, Job> jobs = new ConcurrentHashMap<>();

    @Override
    public void save(Job job) {
        jobs.put(job.getId(), job);
    }

    @Override
    public Job findById(String jobId) {
        return jobs.get(jobId);
    }
}
