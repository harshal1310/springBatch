package com.springbatch.springbatch.BatchPolicies;


import org.springframework.core.retry.RetryPolicy;
import org.springframework.util.backoff.BackOff;

public class CustomRetryPolicy implements RetryPolicy {

    private static int maxRetries = 3;

    public CustomRetryPolicy(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    @Override
    public boolean shouldRetry(Throwable throwable) {
        return false;
    }

    @Override
    public BackOff getBackOff() {
        return RetryPolicy.super.getBackOff();
    }
}
