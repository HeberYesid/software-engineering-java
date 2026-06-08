package com.university.resilience;

public class TokenBucketRateLimiter {
    private final int maxTokens;
    private final int refillRate;     // tokens por segundo
    private int currentTokens;
    private long lastRefillTime;

    public TokenBucketRateLimiter(int maxTokens, int refillRate) {
        this.maxTokens      = maxTokens;
        this.refillRate     = refillRate;
        this.currentTokens  = maxTokens;
        this.lastRefillTime = System.currentTimeMillis();
    }

    public synchronized boolean tryConsume(int tokens) {
        refill();
        if (currentTokens >= tokens) {
            currentTokens -= tokens;
            return true;
        }
        return false;
    }

    private void refill() {
        long now = System.currentTimeMillis();
        long elapsed = now - lastRefillTime;
        int newTokens = (int)(elapsed * refillRate / 1000);
        if (newTokens > 0) {
            currentTokens = Math.min(maxTokens, currentTokens + newTokens);
            lastRefillTime = now; // It only updates lastRefillTime if newTokens > 0
        }
    }

    public int getTokens() { return currentTokens; }
}