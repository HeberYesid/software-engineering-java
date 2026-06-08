package com.university.resilience;

import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

class TokenBucketRateLimiterTest {

    @Test
    void consumesTokensSuccessfully() {
        TokenBucketRateLimiter rateLimiter = new TokenBucketRateLimiter(10, 5);
        assertThat(rateLimiter.tryConsume(5)).isTrue();
        assertThat(rateLimiter.getTokens()).isEqualTo(5);
    }

    @Test
    void rejectsWhenNotEnoughTokens() {
        TokenBucketRateLimiter rateLimiter = new TokenBucketRateLimiter(10, 5);
        assertThat(rateLimiter.tryConsume(15)).isFalse();
        assertThat(rateLimiter.getTokens()).isEqualTo(10);
    }

    @Test
    void refillsTokensOverTime() throws Exception {
        TokenBucketRateLimiter rateLimiter = new TokenBucketRateLimiter(10, 10);
        rateLimiter.tryConsume(10);
        assertThat(rateLimiter.getTokens()).isEqualTo(0);
        
        Thread.sleep(150); // > 100ms should give at least 1 token
        assertThat(rateLimiter.tryConsume(1)).isTrue();
        assertThat(rateLimiter.getTokens()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void maxTokensEnforced() throws Exception {
        TokenBucketRateLimiter rateLimiter = new TokenBucketRateLimiter(10, 100);
        Thread.sleep(100); // 100 tokens/sec, 100ms is 10 tokens
        
        rateLimiter.tryConsume(1); // triggers refill
        assertThat(rateLimiter.getTokens()).isEqualTo(9); // Max is 10, consume 1 -> 9
    }

    @Test
    void doesNotRefillInstantly() {
        TokenBucketRateLimiter rateLimiter = new TokenBucketRateLimiter(10, 10);
        // consume all
        assertThat(rateLimiter.tryConsume(10)).isTrue();
        // try to consume immediately again, elapsed is ~0
        assertThat(rateLimiter.tryConsume(1)).isFalse();
    }

    @Test
    void rejectsMultipleTimesWhenEmpty() {
        TokenBucketRateLimiter rateLimiter = new TokenBucketRateLimiter(5, 5);
        rateLimiter.tryConsume(5);
        for(int i=0; i<5; i++) {
            assertThat(rateLimiter.tryConsume(1)).isFalse();
        }
    }
}