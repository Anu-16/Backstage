package com.example;

public class Job {

    private final String id;
    private volatile JobStatus status;

    public Job(String id) {
        this.id = id;
        this.status = JobStatus.PENDING;
    }

    public String getId() {
        return id;
    }

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }
}
