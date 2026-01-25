package com.example;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Business logic for job management.
 * 
 * Responsibilities:
 * - Creates jobs
 * - Runs jobs
 * - Updates status
 * 
 * Depends only on JobRepository (the abstraction), not on any concrete storage.
 * This is Dependency Inversion in action.
 */
public class JobService {

    private final JobRepository jobRepository;
    private final ExecutorService executor;

    /**
     * Default constructor: uses in-memory storage.
     */
    public JobService() {
        this(new InMemoryJobRepository(), Executors.newFixedThreadPool(2));
    }

    /**
     * Constructor for injecting a custom repository.
     * Use this for DB-backed storage, testing, etc.
     */
    public JobService(JobRepository jobRepository) {
        this(jobRepository, Executors.newFixedThreadPool(2));
    }

    /**
     * Full control constructor for testing and tuning.
     */
    public JobService(JobRepository jobRepository, ExecutorService executor) {
        this.jobRepository = jobRepository;
        this.executor = executor;
    }

    /**
     * Creates a new job and starts it asynchronously.
     */
    public Job createJob() {
        String jobId = UUID.randomUUID().toString();
        Job job = new Job(jobId);

        // Store job first (so GET /jobs/{id} can find it immediately)
        jobRepository.save(job);

        // Run asynchronously
        executor.submit(() -> runJob(jobId));

        return job;
    }

    /**
     * Retrieves a job by ID.
     */
    public Job getJob(String jobId) {
        return jobRepository.findById(jobId);
    }

    /**
     * Executes job work (runs in background thread).
     */
    private void runJob(String jobId) {
        Job job = jobRepository.findById(jobId);
        if (job == null) {
            System.out.println("Job " + jobId + " not found in repository");
            return;
        }

        try {
            job.setStatus(JobStatus.RUNNING);
            jobRepository.save(job);
            System.out.println("Job " + job.getId() + " started");

            // Simulate work
            Thread.sleep(3000);

            job.setStatus(JobStatus.COMPLETED);
            jobRepository.save(job);
            System.out.println("Job " + job.getId() + " completed");

        } catch (Exception e) {
            job.setStatus(JobStatus.FAILED);
            jobRepository.save(job);
            System.out.println("Job " + job.getId() + " failed");
        }
    }
}
