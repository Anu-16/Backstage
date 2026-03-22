package com.example;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Business logic for job management: create jobs, run them asynchronously, update status.
 * Depends only on {@link JobRepository}.
 */
public class JobService {

    private static final int DEFAULT_POOL_SIZE = 2;

    private final JobRepository jobRepository;
    private final ExecutorService executor;

    public JobService() {
        this(new InMemoryJobRepository(), Executors.newFixedThreadPool(DEFAULT_POOL_SIZE));
    }

    public JobService(JobRepository jobRepository) {
        this(jobRepository, Executors.newFixedThreadPool(DEFAULT_POOL_SIZE));
    }

    public JobService(JobRepository jobRepository, ExecutorService executor) {
        this.jobRepository = jobRepository;
        this.executor = executor;
    }

    /**
     * Persists the job and schedules background work. Returns immediately (HTTP can respond before work finishes).
     */
    public Job createJob() {
        String jobId = UUID.randomUUID().toString();
        Job job = new Job(jobId);
        jobRepository.save(job);
        executor.submit(() -> runJob(jobId));
        return job;
    }

    public Job getJob(String jobId) {
        return jobRepository.findById(jobId);
    }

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

    public void shutdown() {
        executor.shutdown();
    
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
