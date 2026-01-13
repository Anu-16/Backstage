package com.example;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JobService {

    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    public Job createJob() {
        String jobId = UUID.randomUUID().toString();
        Job job = new Job(jobId);
        jobs.put(jobId, job);

        executor.submit(() -> runJob(job));

        return job;
    }

    private void runJob(Job job) {
        try {
            job.setStatus(JobStatus.RUNNING);
            System.out.println("Job " + job.getId() + " started");

            // Simulate work
            Thread.sleep(3000);

            job.setStatus(JobStatus.COMPLETED);
            System.out.println("Job " + job.getId() + " completed");

        } catch (Exception e) {
            job.setStatus(JobStatus.FAILED);
            System.out.println("Job " + job.getId() + " failed");
        }
    }

    public Job getJob(String jobId) {
        // 'jobs' is a ConcurrentHashMap (a thread-safe HashMap) where the key is the jobId.
        // We are looking up the job by its jobId key.
        return jobs.get(jobId);
    }
}

