package com.example;

/**
 * Abstraction for job storage.
 * 
 * This is the contract - defines what storage can do,
 * with no implementation details.
 * 
 * Implementations: InMemoryJobRepository, (future) JdbcJobRepository, etc.
 */
public interface JobRepository {
    
    /**
     * Saves a job to storage.
     * If the job already exists, it will be updated.
     */
    void save(Job job);
    
    /**
     * Finds a job by its ID.
     * @return the Job if found, null otherwise
     */
    Job findById(String jobId);
}
