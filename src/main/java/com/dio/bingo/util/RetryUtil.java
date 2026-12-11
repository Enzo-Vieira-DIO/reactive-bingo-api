package com.dio.bingo.util;

import reactor.util.retry.Retry;
import reactor.util.retry.RetryBackoffSpec;

import java.time.Duration;

public class RetryUtil {

    public static Retry retrySpec(int maxAttempts, long initialIntervalMs) {
        return Retry.backoff(maxAttempts, Duration.ofMillis(initialIntervalMs))
                .filter(throwable -> throwable instanceof RuntimeException)
                .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> retrySignal.failure());
    }

    public static RetryBackoffSpec retrySpecWithJitter(int maxAttempts, long initialIntervalMs, double jitterFactor) {
        return Retry.backoff(maxAttempts, Duration.ofMillis(initialIntervalMs))
                .jitter(jitterFactor)
                .filter(throwable -> throwable instanceof RuntimeException);
    }
}