package com.apaas.sdk.utils;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Limit helper wrapping Resilience4j
 */
public class Limiter {

    private final RateLimiter rateLimiter;

    public Limiter() {
        // Match Node.js minTime: 200ms -> 1 request per 200ms = 5 requests/sec
        RateLimiterConfig config = RateLimiterConfig.custom()
                .limitRefreshPeriod(Duration.ofMillis(200))
                .limitForPeriod(1)
                .timeoutDuration(Duration.ofSeconds(60)) // Wait up to 60s for a permit
                .build();

        RateLimiterRegistry registry = RateLimiterRegistry.of(config);
        this.rateLimiter = registry.rateLimiter("apaas-limiter");
    }

    public <T> T execute(Supplier<T> supplier) {
        return RateLimiter.decorateSupplier(rateLimiter, supplier).get();
    }
    
    // Support for void functions
    public void execute(Runnable runnable) {
         RateLimiter.decorateRunnable(rateLimiter, runnable).run();
    }
}
