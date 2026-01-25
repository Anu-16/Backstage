#!/bin/bash

# Test script for the Job Management API

BASE_URL="http://localhost:8080"

echo "=========================================="
echo "Testing Job Management API"
echo "=========================================="
echo ""

# Test 1: Health check
echo "1. Health Check (GET /health)"
curl -s "$BASE_URL/health"
echo -e "\n\n"

# Test 2: Create a job
echo "2. Create Job (POST /jobs)"
JOB_RESPONSE=$(curl -X POST -s "$BASE_URL/jobs")
echo "$JOB_RESPONSE"
echo ""

# Extract job ID (simple extraction - assumes format { "jobId": "..." })
JOB_ID=$(echo "$JOB_RESPONSE" | sed -n 's/.*"jobId": *"\([^"]*\)".*/\1/p')

if [ -n "$JOB_ID" ]; then
    echo "Created job ID: $JOB_ID"
    echo ""
    
    # Test 3: Check job status immediately
    echo "3. Check Job Status - Immediately (GET /jobs/$JOB_ID)"
    curl -s "$BASE_URL/jobs/$JOB_ID"
    echo -e "\n\n"
    
    # Test 4: Wait and check again
    echo "4. Waiting 2 seconds..."
    sleep 2
    echo "Check Job Status - After 2 seconds (GET /jobs/$JOB_ID)"
    curl -s "$BASE_URL/jobs/$JOB_ID"
    echo -e "\n\n"
    
    # Test 5: Wait for completion
    echo "5. Waiting 2 more seconds (total 4 seconds, job should complete in 3)..."
    sleep 2
    echo "Check Job Status - After 4 seconds (GET /jobs/$JOB_ID)"
    curl -s "$BASE_URL/jobs/$JOB_ID"
    echo -e "\n\n"
fi

# Test 6: Non-existent job
echo "6. Check Non-existent Job (GET /jobs/fake-id-12345)"
curl -s "$BASE_URL/jobs/fake-id-12345"
echo -e "\n\n"

# Test 7: Wrong method
echo "7. Wrong Method (GET /jobs - should return 405)"
curl -s "$BASE_URL/jobs"
echo -e "\n\n"

echo "=========================================="
echo "Tests Complete!"
echo "=========================================="
